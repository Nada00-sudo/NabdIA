from typing import TypedDict, Optional

from schemas.classification import Scenario
from schemas.interpretation import Interpretation


class EmergencyState(TypedDict, total=False):

    session_id: str

    message: str

    scenario: str
    classification_confidence: float

    protocol: dict
    protocol_id: int
    protocol_version: int
    protocol_status: str
    operation_id: str
    operation_message: str
    operation_step: int

    current_step: int
    instruction: Optional[str]
    question: Optional[str]

    user_response: str

    interpretation: str
    interpretation_confidence: float

    finished: bool
    error: Optional[str]