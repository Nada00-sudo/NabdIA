
from unittest.mock import patch
import httpx

from agents.classifier import ClassifierAgent
from schemas.classification import Scenario


def test_classification_valid():

    agent = ClassifierAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value='{"scenario":"HEMORRAGIE","confidence":0.95}'
    ):
        result = agent.classify("Il perd beaucoup de sang")

    assert result.scenario == Scenario.HEMORRAGIE
    assert result.confidence == 0.95


def test_low_confidence():

    agent = ClassifierAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value='{"scenario":"BRULURE","confidence":0.3}'
    ):
        result = agent.classify("Il a mal")

    assert result.scenario == Scenario.INCONNU
    assert result.confidence == 0.0


def test_invalid_json():

    agent = ClassifierAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value="Une réponse invalide"
    ):
        result = agent.classify("Aidez-moi")

    assert result.scenario == Scenario.INCONNU


def test_invalid_scenario():

    agent = ClassifierAgent()

    with patch.object(
        agent.ollama,
        "generate",
        return_value='{"scenario":"ACCIDENT","confidence":0.9}'
    ):
        result = agent.classify("Il y a un accident")

    assert result.scenario == Scenario.INCONNU


def test_ollama_unavailable():

    agent = ClassifierAgent()

    with patch.object(
        agent.ollama,
        "generate",
        side_effect=httpx.ConnectError("Ollama unavailable")
    ):
        result = agent.classify("Aidez-moi")

    assert result.scenario == Scenario.INCONNU
