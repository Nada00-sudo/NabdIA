import pytest
from clients.mock_protocol_client import MockProtocolClient
from graphs import nodes

@pytest.fixture(autouse=True)
def fixture_protocols(monkeypatch):
    # Existing unit tests intentionally exercise the original fictional fixture.
    monkeypatch.setattr(nodes, "protocol_client", MockProtocolClient())
