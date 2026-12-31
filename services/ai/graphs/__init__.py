
from typing import TypedDict, Optional

from schemas.classification import Scenario
from schemas.interpretation import Interpretation


class EmergencyState(TypedDict, total=False):

    # Identification de la session
    session_id: str

    # Message initial du témoin
    message: str

    # Classification
    scenario: Scenario
    classification_confidence: float

    # Fiche réflexe
    protocol: dict

    # Étape actuelle
    current_step: int
    instruction: str
    question: Optional[str]

    # Réponse du témoin
    user_response: str

    # Interprétation
    interpretation: Interpretation
    interpretation_confidence: float

    # État du parcours
    finished: bool
    error: Optional[str]
