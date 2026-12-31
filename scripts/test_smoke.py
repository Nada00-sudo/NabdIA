"""Regression checks for the HTTP client used by the integration smoke test."""
import io
import json
import unittest
from unittest.mock import Mock, patch
from urllib.error import HTTPError

from smoke import call


class SmokeClientTest(unittest.TestCase):
    @patch("smoke.OPENER.open")
    def test_expected_html_error_from_gateway(self, open_request):
        open_request.side_effect = HTTPError(
            "http://localhost/ai/message", 404, "Not Found",
            {"Content-Type": "text/html"}, io.BytesIO(b"<html>404</html>")
        )
        self.assertIsNone(call("/ai/message", 404, {"message": "test"}))

    @patch("smoke.OPENER.open")
    def test_unexpected_status_still_fails(self, open_request):
        response = Mock(status=200)
        response.read.return_value = b'{"status":"UP"}'
        open_request.return_value.__enter__.return_value = response
        with self.assertRaisesRegex(AssertionError, "attendu HTTP 404, reçu 200"):
            call("/api/protocols/search", 404)

    @patch("smoke.OPENER.open")
    def test_success_requires_json(self, open_request):
        response = Mock(status=200)
        response.read.return_value = b'{"status":"UP"}'
        open_request.return_value.__enter__.return_value = response
        self.assertEqual(call("/health"), {"status": "UP"})
        response.read.return_value = b"<html>unexpected</html>"
        with self.assertRaises(json.JSONDecodeError):
            call("/health")


if __name__ == "__main__":
    unittest.main()
