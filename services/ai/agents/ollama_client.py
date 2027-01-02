
import httpx
from app.config import OLLAMA_URL, OLLAMA_MODEL


class OllamaClient:

    def generate(self, prompt: str) -> str:

        response = httpx.post(
            f"{OLLAMA_URL}/api/generate",
            json={
                "model": OLLAMA_MODEL,
                "prompt": prompt,
                "stream": False,
                "format": "json",
                "options": {"temperature": 0}
            },
            timeout=120.0,
            trust_env=False
        )

        response.raise_for_status()

        return response.json()["response"]

    def is_available(self) -> bool:

        try:
            response = httpx.get(
                f"{OLLAMA_URL}/api/tags",
                timeout=5.0,
                trust_env=False
            )

            response.raise_for_status()

            models = response.json().get("models", [])

            return any(
                model["name"] == OLLAMA_MODEL
                for model in models
            )

        except (httpx.HTTPError, ValueError, KeyError):
            return False
