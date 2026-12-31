
import json
from pathlib import Path
from typing import Optional

from schemas.protocol import Protocol
from schemas.classification import Scenario


class MockProtocolClient:

    def __init__(self, file_path=None):

        self.file_path = (
            Path(file_path)
            if file_path is not None
            else Path(__file__).resolve().parent.parent
            / "data"
            / "mock_protocols.json"
        )

    def get_protocol(
        self,
        scenario: str
    ) -> Optional[Protocol]:

        try:
            scenario = Scenario(scenario)

        except ValueError:
            return None

        if scenario == Scenario.INCONNU:
            return None

        with open(
            self.file_path,
            "r",
            encoding="utf-8"
        ) as file:

            protocols = json.load(file)

        data = protocols.get(scenario.value)

        if data is None:
            return None

        protocol = Protocol.model_validate(data)

        if protocol.scenario != scenario:
            raise ValueError("Scénario incohérent")

        if protocol.statut != "TEST":
            raise ValueError("Statut du mock invalide")

        return protocol
