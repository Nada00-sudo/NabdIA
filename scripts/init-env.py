"""Generate local secrets, without touching an existing .env file."""
from pathlib import Path
import base64
import secrets

root = Path(__file__).resolve().parents[1]
target = root / ".env"
if target.exists():
    raise SystemExit(".env existe déjà ; aucune modification.")
text = (root / ".env.example").read_text()
for placeholder, value in {
    "REPLACE_WITH_RANDOM_PASSWORD": secrets.token_hex(24),
    "REPLACE_WITH_BASE64_32_RANDOM_BYTES": base64.b64encode(secrets.token_bytes(32)).decode(),
    "REPLACE_WITH_RANDOM_KEY": secrets.token_hex(32),
}.items():
    text = text.replace(placeholder, value)
with target.open("x") as f:
    f.write(text)
print(".env créé (ne jamais committer ce fichier).")
