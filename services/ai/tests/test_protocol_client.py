import httpx
import pytest
from clients.protocol_client import ProtocolClient
from clients.mock_protocol_client import MockProtocolClient
from pydantic import ValidationError
from schemas.protocol import Protocol

def fixture(status="TEST"):
    raw = MockProtocolClient().get_protocol("HEMORRAGIE").model_dump(mode="json")
    raw["statut"] = status
    for step in raw["etapes"]:
        step["typeQuestion"] = step.pop("type_question")
        for transition in step["transitions"]:
            transition["etapeSuivanteOrdre"] = transition.pop("etape_suivante")
    return raw

def client(payload, mode="demo", code=200):
    def handler(request):
        assert request.url.path == "/api/protocols/search"
        assert request.url.params["scenario"] == "HEMORRAGIE"
        assert request.url.params["lang"] == "fr"
        return httpx.Response(code, json=payload)
    return ProtocolClient("http://protocols", mode, httpx.MockTransport(handler))

def test_java_dto():
    result = client(fixture()).get_protocol("HEMORRAGIE")
    assert result.statut == "TEST"
    assert result.etapes[0].question == "La personne saigne-t-elle ?"
    assert result.etapes[0].transitions[0].etape_suivante == 2

def test_validated_dto():
    assert client(fixture("VALIDATED"), "validated").get_protocol("HEMORRAGIE").statut == "VALIDATED"

@pytest.mark.parametrize("status", ["DRAFT", "TEST", "REJECTED"])
def test_nonvalidated_rejected(status):
    with pytest.raises(ValueError):
        client(fixture(status), "validated").get_protocol("HEMORRAGIE")

def test_demo_rejects_validated():
    with pytest.raises(ValueError):
        client(fixture("VALIDATED"), "demo").get_protocol("HEMORRAGIE")

def test_missing_and_outage():
    assert client({}, code=404).get_protocol("HEMORRAGIE") is None
    with pytest.raises(httpx.HTTPStatusError):
        client({}, code=503).get_protocol("HEMORRAGIE")

def test_bad_scenario():
    data = fixture()
    data["scenario"] = "AVC"
    with pytest.raises(ValueError):
        client(data).get_protocol("HEMORRAGIE")

def test_cycle():
    data = MockProtocolClient().get_protocol("HEMORRAGIE").model_dump(mode="json")
    data["etapes"][0]["transitions"][0]["etape_suivante"] = 1
    with pytest.raises(ValidationError):
        Protocol.model_validate(data)
