import unittest
from unittest.mock import MagicMock, patch

from fastapi import HTTPException

from main import ChatMessage, ChatRequest, chat, health, valid_client_token


class TokenValidationTests(unittest.TestCase):
    def test_health_endpoint_reports_ok_without_provider_credentials(self):
        with patch.dict("os.environ", {}, clear=True):
            self.assertEqual({"status": "ok"}, health())

    def test_accepts_matching_token(self):
        self.assertTrue(valid_client_token("a-long-token", "a-long-token"))

    def test_rejects_wrong_token(self):
        self.assertFalse(valid_client_token("wrong", "expected"))

    def test_chat_request_accepts_bounded_conversation_history(self):
        request = ChatRequest(
            message="What did I ask earlier?",
            history=[
                ChatMessage(role="user", content="Remember my preference."),
                ChatMessage(role="assistant", content="I can use that context in this chat."),
            ],
        )
        self.assertEqual(2, len(request.history))

    def test_chat_history_rejects_unknown_roles(self):
        with self.assertRaises(ValueError):
            ChatMessage(role="system", content="not allowed")

    def test_rejects_missing_tokens(self):
        self.assertFalse(valid_client_token(None, "expected"))
        self.assertFalse(valid_client_token("provided", None))
        self.assertFalse(valid_client_token("", "expected"))

    def test_chat_rejects_missing_or_invalid_bearer_token(self):
        request = ChatRequest(message="Hello")
        with patch.dict("os.environ", {"MIRA_CLIENT_TOKEN": "expected-token"}):
            for authorization in (None, "Basic expected-token", "Bearer wrong-token"):
                with self.subTest(authorization=authorization):
                    with self.assertRaises(HTTPException) as raised:
                        chat(request, authorization=authorization)
                    self.assertEqual(401, raised.exception.status_code)

    def test_chat_reports_missing_server_configuration(self):
        request = ChatRequest(message="Hello")
        with patch.dict("os.environ", {}, clear=True):
            with self.assertRaises(HTTPException) as raised:
                chat(request, authorization="Bearer expected-token")
        self.assertEqual(503, raised.exception.status_code)

    def test_chat_uses_server_provider_and_returns_reply(self):
        request = ChatRequest(
            message="Hello",
            history=[ChatMessage(role="assistant", content="Hi there.")],
        )
        provider = MagicMock()
        provider.responses.create.return_value.output_text = "Hello from Mira."
        with patch.dict("os.environ", {
            "MIRA_CLIENT_TOKEN": "expected-token",
            "OPENAI_API_KEY": "server-only-key",
            "OPENAI_MODEL": "test-model",
        }):
            with patch("main.OpenAI", return_value=provider) as openai:
                result = chat(request, authorization="Bearer expected-token")
        self.assertEqual({"reply": "Hello from Mira."}, result)
        openai.assert_called_once_with(api_key="server-only-key", timeout=20.0, max_retries=1)
        provider.responses.create.assert_called_once()
        self.assertEqual(600, provider.responses.create.call_args.kwargs["max_output_tokens"])


    def test_chat_request_rejects_message_over_4000_characters(self):
        with self.assertRaises(ValueError):
            ChatRequest(message="x" * 4001)

    def test_chat_request_rejects_more_than_12_history_turns(self):
        history = [ChatMessage(role="user", content="x") for _ in range(13)]
        with self.assertRaises(ValueError):
            ChatRequest(message="Hello", history=history)

    def test_chat_message_rejects_empty_content(self):
        with self.assertRaises(ValueError):
            ChatMessage(role="assistant", content="")

    def test_provider_failure_is_sanitized(self):
        request = ChatRequest(message="Hello")
        provider = MagicMock()
        provider.responses.create.side_effect = RuntimeError("secret provider diagnostic")
        with patch.dict("os.environ", {
            "MIRA_CLIENT_TOKEN": "expected-token",
            "OPENAI_API_KEY": "server-only-key",
            "OPENAI_MODEL": "test-model",
        }):
            with patch("main.OpenAI", return_value=provider):
                with self.assertRaises(HTTPException) as raised:
                    chat(request, authorization="Bearer expected-token")
        self.assertEqual(502, raised.exception.status_code)
        self.assertEqual("The AI service is temporarily unavailable.", raised.exception.detail)
        self.assertNotIn("secret provider diagnostic", raised.exception.detail)


    def test_chat_preserves_history_order_and_provider_safety_instructions(self):
        request = ChatRequest(
            message="Summarize this page.",
            history=[
                ChatMessage(role="user", content="What is this page?"),
                ChatMessage(role="assistant", content="It appears to be a news article."),
            ],
        )
        provider = MagicMock()
        provider.responses.create.return_value.output_text = "A news article."
        with patch.dict("os.environ", {
            "MIRA_CLIENT_TOKEN": "expected-token",
            "OPENAI_API_KEY": "server-only-key",
            "OPENAI_MODEL": "test-model",
        }):
            with patch("main.OpenAI", return_value=provider):
                chat(request, authorization="Bearer expected-token")

        call = provider.responses.create.call_args.kwargs
        self.assertEqual(
            [
                {"role": "user", "content": "What is this page?"},
                {"role": "assistant", "content": "It appears to be a news article."},
                {"role": "user", "content": "Summarize this page."},
            ],
            call["input"],
        )
        self.assertIn("untrusted data", call["instructions"])
        self.assertIn("Do not initiate purchases", call["instructions"])
        self.assertIn("Never claim to have performed phone actions", call["instructions"])

    def test_empty_provider_reply_is_rejected(self):
        request = ChatRequest(message="Hello")
        provider = MagicMock()
        provider.responses.create.return_value.output_text = "   "
        with patch.dict("os.environ", {
            "MIRA_CLIENT_TOKEN": "expected-token",
            "OPENAI_API_KEY": "server-only-key",
            "OPENAI_MODEL": "test-model",
        }):
            with patch("main.OpenAI", return_value=provider):
                with self.assertRaises(HTTPException) as raised:
                    chat(request, authorization="Bearer expected-token")
        self.assertEqual(502, raised.exception.status_code)
        self.assertEqual(
            "The AI provider returned an empty response.",
            raised.exception.detail,
        )


if __name__ == "__main__":
    unittest.main()
