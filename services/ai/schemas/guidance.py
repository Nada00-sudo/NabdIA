
from typing import Optional
from pydantic import BaseModel, Field

from schemas.classification import Scenario
from schemas.interpretation import Interpretation

class MessageRequest(BaseModel):
    session_id: Optional[str] = Field(default=None, min_length=1, max_length=100)

    message: str = Field(
        min_length=1,
        max_length=2000
    )

class NextStepRequest(BaseModel):

    session_id: str = Field(min_length=1, max_length=100)
    operation_id: Optional[str] = Field(default=None, min_length=1, max_length=100)

    message: str = Field(
        min_length=1,
        max_length=2000
    )

    current_step: int = Field(ge=1)

class GuidanceResponse(BaseModel):

    session_id: str

    scenario: Optional[Scenario] = None

    classification_confidence: Optional[float] = None

    current_step: Optional[int] = None
    protocol_id: Optional[int] = None
    protocol_version: Optional[int] = None
    protocol_status: Optional[str] = None

    instruction: Optional[str] = None

    question: Optional[str] = None

    interpretation: Optional[Interpretation] = None

    interpretation_confidence: Optional[float] = None

    finished: bool = False

    error: Optional[str] = None