from uuid import uuid4
from unittest.mock import patch
from fastapi.testclient import TestClient
from app.main import app
from graphs import nodes
from schemas.classification import ClassificationResponse, Scenario
from schemas.interpretation import InterpretationResponse, Interpretation
from test_protocol_client import client as protocol_client, fixture

http = TestClient(app)

def test_spring_contract_and_retry(monkeypatch):
    monkeypatch.setattr(nodes, "protocol_client", protocol_client(fixture()))
    sid = str(uuid4())
    with patch.object(nodes.classifier_agent, "classify", return_value=ClassificationResponse(
            scenario=Scenario.HEMORRAGIE, confidence=0.95)) as classify:
        payload = {"session_id": sid, "message": "Exercice fictif de saignement"}
        initial = http.post("/ai/message", json=payload).json()
        assert initial["protocol_status"] == "TEST" and initial["current_step"] == 1
        assert http.post("/ai/message", json=payload).json() == initial
        classify.assert_called_once()
    with patch.object(nodes.response_interpreter, "interpret", return_value=InterpretationResponse(
            interpretation=Interpretation.SAIGNEMENT_PRESENT, confidence=0.95)) as interpret:
        next_payload = {"session_id": sid, "current_step": 1,
                        "operation_id": "operation-1", "message": "Oui"}
        result = http.post("/ai/next-step", json=next_payload).json()
        assert result["finished"] and result["current_step"] == 2
        assert http.post("/ai/next-step", json=next_payload).json() == result
        assert http.post("/ai/next-step", json={**next_payload, "message": "Non"}).status_code == 409
        assert http.post("/ai/next-step", json={**next_payload, "operation_id": "other"}).status_code == 409
        interpret.assert_called_once()

def test_protocol_outage_is_closed(monkeypatch):
    monkeypatch.setattr(nodes, "protocol_client", protocol_client({}, code=503))
    with patch.object(nodes.classifier_agent, "classify", return_value=ClassificationResponse(
            scenario=Scenario.HEMORRAGIE, confidence=.95)):
        result = http.post("/ai/message", json={"message": "Exercice fictif"}).json()
        assert result["finished"] and result["instruction"] is None
        assert result["error"]
