"""Read-only HTTP client: no local fallback when the service is unavailable."""
import httpx
from app.config import PROTOCOL_URL, PROTOCOL_MODE
from schemas.classification import Scenario
from schemas.protocol import Protocol


class ProtocolClient:
    def __init__(self, url=PROTOCOL_URL, mode=PROTOCOL_MODE, transport=None):
        self.url = url.rstrip("/")
        self.mode = mode
        self.transport = transport

    def get_protocol(self, scenario):
        try:
            scenario = Scenario(scenario)
        except ValueError:
            return None
        if scenario == Scenario.INCONNU:
            return None
        with httpx.Client(timeout=5, transport=self.transport, trust_env=False) as client:
            response = client.get(self.url + "/api/protocols/search",
                                  params={"scenario": scenario.value, "lang": "fr"})
        if response.status_code == 404:
            return None
        response.raise_for_status()
        data = response.json()
        # DTO Java camelCase -> contrat interne Python.
        protocol = Protocol.model_validate({
            **data,
            "etapes": [
                {**step, "type_question": step.get("typeQuestion"),
                 "transitions": [
                     {"condition": t["condition"], "etape_suivante": t["etapeSuivanteOrdre"]}
                     for t in step["transitions"]
                 ]}
                for step in data["etapes"]
            ]
        })
        expected = "TEST" if self.mode == "demo" else "VALIDATED"
        if protocol.scenario != scenario or protocol.statut != expected or protocol.langue != "fr":
            raise ValueError("Protocole non autorisé")
        return protocol
