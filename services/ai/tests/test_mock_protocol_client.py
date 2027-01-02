
import json
import pytest

from pydantic import ValidationError

from clients.mock_protocol_client import MockProtocolClient
from schemas.classification import Scenario
from schemas.protocol import Protocol


@pytest.fixture
def client():
    return MockProtocolClient()


@pytest.mark.parametrize(
    "scenario",
    [
        "HEMORRAGIE",
        "ARRET_CARDIAQUE",
        "BRULURE",
        "ETOUFFEMENT",
        "INCONSCIENCE",
        "AVC"
    ]
)
def test_get_protocol(client, scenario):

    protocol = client.get_protocol(scenario)

    assert protocol is not None
    assert protocol.scenario == Scenario(scenario)
    assert protocol.statut == "TEST"
    assert len(protocol.etapes) == 3
    assert protocol.etapes[0].ordre == 1


def test_unknown_scenario(client):

    assert client.get_protocol("INCONNU") is None


def test_invalid_scenario(client):

    assert client.get_protocol("AUTRE") is None


def test_missing_protocol(tmp_path):

    file = tmp_path / "protocols.json"

    file.write_text("{}", encoding="utf-8")

    client = MockProtocolClient(file)

    assert client.get_protocol("HEMORRAGIE") is None


def test_invalid_transition(client):

    protocol = client.get_protocol("HEMORRAGIE")

    data = protocol.model_dump(mode="json")

    data["etapes"][0]["transitions"][0][
        "etape_suivante"
    ] = 999

    with pytest.raises(ValidationError):
        Protocol.model_validate(data)


def test_duplicate_steps(client):

    protocol = client.get_protocol("HEMORRAGIE")

    data = protocol.model_dump(mode="json")

    data["etapes"][1]["ordre"] = 1

    with pytest.raises(ValidationError):
        Protocol.model_validate(data)


def test_missing_file(tmp_path):

    client = MockProtocolClient(
        tmp_path / "missing.json"
    )

    with pytest.raises(FileNotFoundError):
        client.get_protocol("HEMORRAGIE")


def test_invalid_json(tmp_path):

    file = tmp_path / "protocols.json"

    file.write_text("invalid json", encoding="utf-8")

    client = MockProtocolClient(file)

    with pytest.raises(json.JSONDecodeError):
        client.get_protocol("HEMORRAGIE")


def test_inconsistent_scenario(client, tmp_path):

    protocol = client.get_protocol("AVC")

    file = tmp_path / "protocols.json"

    file.write_text(
        json.dumps({
            "HEMORRAGIE": protocol.model_dump(mode="json")
        }),
        encoding="utf-8"
    )

    invalid_client = MockProtocolClient(file)

    with pytest.raises(ValueError):
        invalid_client.get_protocol("HEMORRAGIE")
