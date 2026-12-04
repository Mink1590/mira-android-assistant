import unittest

from main import valid_client_token


class TokenValidationTests(unittest.TestCase):
    def test_accepts_matching_token(self):
        self.assertTrue(valid_client_token("a-long-token", "a-long-token"))

    def test_rejects_wrong_token(self):
        self.assertFalse(valid_client_token("wrong", "expected"))

    def test_rejects_missing_tokens(self):
        self.assertFalse(valid_client_token(None, "expected"))
        self.assertFalse(valid_client_token("provided", None))
        self.assertFalse(valid_client_token("", "expected"))


if __name__ == "__main__":
    unittest.main()
