import os
from dotenv import load_dotenv

load_dotenv()

OLLAMA_URL = os.getenv("OLLAMA_URL", "http://localhost:11434")
OLLAMA_MODEL = os.getenv("OLLAMA_MODEL", "mistral:latest")
PROTOCOL_URL = os.getenv("PROTOCOL_URL", "http://localhost:8082").rstrip("/")
PROTOCOL_MODE = os.getenv("PROTOCOL_MODE", "validated")
if PROTOCOL_MODE not in {"validated", "demo", "mock"}:
    raise ValueError("PROTOCOL_MODE doit être validated, demo ou mock")
