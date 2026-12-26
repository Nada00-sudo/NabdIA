
from enum import Enum
from pydantic import BaseModel, Field


class Scenario(str, Enum):
    ARRET_CARDIAQUE = "ARRET_CARDIAQUE"
    HEMORRAGIE = "HEMORRAGIE"
    BRULURE = "BRULURE"
    ETOUFFEMENT = "ETOUFFEMENT"
    INCONSCIENCE = "INCONSCIENCE"
    AVC = "AVC"
    INCONNU = "INCONNU"


class ClassificationRequest(BaseModel):
    message: str = Field(min_length=1, max_length=2000)


class ClassificationResponse(BaseModel):
    scenario: Scenario
    confidence: float = Field(ge=0.0, le=1.0)
