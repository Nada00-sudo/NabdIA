
from unittest.mock import patch
from fastapi.testclient import TestClient

from app.main import app
from graphs.emergency_graph import emergency_graph
from graphs.nodes import classifier_agent, response_interpreter

from schemas.classification import (
    Scenario,
    ClassificationResponse
)

from schemas.interpretation import (
    Interpretation,
    InterpretationResponse
)


client = TestClient(app)


def test_initial_message_privacy():

    message = (
        "Ma CIN est AB123456, "
        "mon téléphone est 0612345678, "
        "une personne saigne abondamment."
    )

    with patch.object(
        classifier_agent,
        "classify",
        return_value=ClassificationResponse(
            scenario=Scenario.HEMORRAGIE,
            confidence=0.95
        )
    ) as mock_classifier:

        response = client.post(
            "/ai/message",
            json={"message": message}
        )

        assert response.status_code == 200

        session_id = response.json()["session_id"]

        config = {
            "configurable": {
                "thread_id": session_id
            }
        }

        state = emergency_graph.get_state(config).values

        saved_message = state["message"]

        assert "AB123456" not in saved_message
        assert "0612345678" not in saved_message

        assert "[CIN]" in saved_message
        assert "[TELEPHONE]" in saved_message

        assert "saigne abondamment" in saved_message

        mock_classifier.assert_called_once_with(
            saved_message
        )


def test_user_response_privacy():

    with patch.object(
        classifier_agent,
        "classify",
        return_value=ClassificationResponse(
            scenario=Scenario.HEMORRAGIE,
            confidence=0.95
        )
    ):
        response = client.post(
            "/ai/message",
            json={"message": "Une personne saigne"}
        )

    assert response.status_code == 200

    session_id = response.json()["session_id"]

    with patch.object(
        response_interpreter,
        "interpret",
        return_value=InterpretationResponse(
            interpretation=Interpretation.SAIGNEMENT_PRESENT,
            confidence=0.95
        )
    ) as mock_interpreter:

        response = client.post(
            "/ai/next-step",
            json={
                "session_id": session_id,
                "message": "Oui, mon email est test@example.com",
                "current_step": 1
            }
        )

        assert response.status_code == 200

        config = {
            "configurable": {
                "thread_id": session_id
            }
        }

        state = emergency_graph.get_state(config).values

        saved_response = state["user_response"]

        assert "test@example.com" not in saved_response
        assert "[EMAIL]" in saved_response

        assert state["current_step"] == 2

        mock_interpreter.assert_called_once_with(
            question="La personne saigne-t-elle ?",
            message=saved_response
        )
