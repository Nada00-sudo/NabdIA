
from enum import Enum
from pydantic import BaseModel, Field


class Interpretation(str, Enum):

    OUI = "OUI"
    NON = "NON"

    RESPIRATION_PRESENTE = "RESPIRATION_PRESENTE"
    RESPIRATION_ABSENTE = "RESPIRATION_ABSENTE"

    SAIGNEMENT_PRESENT = "SAIGNEMENT_PRESENT"
    SAIGNEMENT_ABSENT = "SAIGNEMENT_ABSENT"

    INCONNU = "INCONNU"


class InterpretationRequest(BaseModel):

    question: str = Field(min_length=1, max_length=1000)
    message: str = Field(min_length=1, max_length=2000)


class InterpretationResponse(BaseModel):

    interpretation: Interpretation
    confidence: float = Field(ge=0.0, le=1.0)
