from typing import TypedDict, Optional

from schemas.classification import Scenario
from schemas.interpretation import Interpretation


class EmergencyState(TypedDict, total=False):

    session_id: str

    message: str

    scenario: str
    classification_confidence: float

    protocol: dict

    current_step: int
    instruction: Optional[str]
    question: Optional[str]

    user_response: str

    interpretation: str
    interpretation_confidence: float

    finished: bool
    error: Optional[str]