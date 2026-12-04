import unittest

from main import ChatMessage, ChatRequest, valid_client_token


class TokenValidationTests(unittest.TestCase):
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


if __name__ == "__main__":
    unittest.main()
