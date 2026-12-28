
import json
import httpx
import pytest

from unittest.mock import patch

from agents.response_interpreter import ResponseInterpreterAgent
from schemas.interpretation import Interpretation


@pytest.mark.parametrize(
    "question,message,expected",
    [
        (
            "La personne répond-elle ?",
            "Oui",
            Interpretation.OUI
        ),
        (
            "La personne répond-elle ?",
            "Non",
            Interpretation.NON
        ),
        (
            "La personne respire-t-elle normalement ?",
            "Oui, normalement",
            Interpretation.RESPIRATION_PRESENTE
        ),
        (
            "La personne respire-t-elle ?",
            "Non",
            Interpretation.RESPIRATION_ABSENTE
        ),
        (
            "La personne saigne-t-elle ?",
            "Oui",
            Interpretation.SAIGNEMENT_PRESENT
        ),
        (
            "La personne saigne-t-elle ?",
            "Non",
            Interpretation.SAIGNEMENT_ABSENT
        ),
        (
            "La personne respire-t-elle ?",
            "Je ne sais pas",
            Interpretation.INCONNU
        )
    ]
)
def test_valid_interpretation(question, message, expected):

    agent = ResponseInterpreterAgent()

    mock_response = json.dumps({
        "interpretation": expected.value,
        "confidence": 0.95
    })

    with patch.object(
        agent.ollama,
        "generate",
        return_value=mock_response
    ):
        result = agent.interpret(question, message)

    assert result.interpretation == expected

    if expected == Interpretation.INCONNU:
        assert result.confidence == 0.0
    else:
        assert result.confidence == 0.95


def test_low_confidence():

    agent = ResponseInterpreterAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value='{"interpretation":"OUI","confidence":0.3}'
    ):
        result = agent.interpret(
            "La personne répond-elle ?",
            "Peut-être"
        )

    assert result.interpretation == Interpretation.INCONNU
    assert result.confidence == 0.0


def test_invalid_json():

    agent = ResponseInterpreterAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value="Réponse invalide"
    ):
        result = agent.interpret(
            "La personne répond-elle ?",
            "Oui"
        )

    assert result.interpretation == Interpretation.INCONNU
    assert result.confidence == 0.0


def test_invalid_interpretation():

    agent = ResponseInterpreterAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value='{"interpretation":"AUTRE","confidence":0.9}'
    ):
        result = agent.interpret(
            "La personne répond-elle ?",
            "Oui"
        )

    assert result.interpretation == Interpretation.INCONNU
    assert result.confidence == 0.0


def test_invalid_confidence():

    agent = ResponseInterpreterAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value='{"interpretation":"OUI","confidence":1.5}'
    ):
        result = agent.interpret(
            "La personne répond-elle ?",
            "Oui"
        )

    assert result.interpretation == Interpretation.INCONNU
    assert result.confidence == 0.0


def test_ollama_unavailable():

    agent = ResponseInterpreterAgent()

    with patch.object(
        agent.ollama,
        "generate",
        side_effect=httpx.ConnectError("Ollama unavailable")
    ):
        result = agent.interpret(
            "La personne répond-elle ?",
            "Oui"
        )

    assert result.interpretation == Interpretation.INCONNU
    assert result.confidence == 0.0
