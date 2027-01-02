"""Test double only; no medical classification. Never use for a real deployment."""
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

class Handler(BaseHTTPRequestHandler):
    def send_json(self, data, status=200):
        raw = json.dumps(data).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)

    def do_GET(self):
        if self.path == "/api/tags":
            self.send_json({"models": [{"name": "mistral:latest"}]})
        else:
            self.send_json({}, 404)

    def do_POST(self):
        if self.path != "/api/generate":
            self.send_json({}, 404)
            return
        payload = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
        prompt = payload.get("prompt", "")
        try:
            witness = json.loads(prompt.strip().splitlines()[-1])
        except (ValueError, IndexError):
            witness = ""
        if "Tu es un classificateur" in prompt:
            # Only a single test phrase is recognized, all others return unknown.
            result = {"scenario": "HEMORRAGIE", "confidence": 0.99} if witness == "Exercice fictif : une personne saigne" else {"scenario":"INCONNU","confidence":0.0}
        else:
            labels = {"Oui": "OUI", "Non": "NON"}
            if "La personne saigne-t-elle ?" in prompt:
                labels = {"Oui": "SAIGNEMENT_PRESENT", "Non": "SAIGNEMENT_ABSENT"}
            result = {"interpretation": labels.get(witness,"INCONNU"), "confidence": 0.99 if witness in ("Oui","Non") else 0.0}
        self.send_json({"response": json.dumps(result, ensure_ascii=False)})

if __name__ == "__main__":
    ThreadingHTTPServer(("0.0.0.0", 11434), Handler).serve_forever()
