
from schemas.classification import (
    Scenario,
    ClassificationResponse
)

from schemas.interpretation import (
    Interpretation,
    InterpretationResponse
)


class OutputGuard:

    MIN_CONFIDENCE = 0.7

    def validate_classification(
        self,
        result: ClassificationResponse
    ) -> ClassificationResponse:

        if (
            result.confidence < self.MIN_CONFIDENCE
            or result.scenario == Scenario.INCONNU
        ):
            return ClassificationResponse(
                scenario=Scenario.INCONNU,
                confidence=0.0
            )

        return result

    def validate_interpretation(
        self,
        result: InterpretationResponse
    ) -> InterpretationResponse:

        if (
            result.confidence < self.MIN_CONFIDENCE
            or result.interpretation == Interpretation.INCONNU
        ):
            return InterpretationResponse(
                interpretation=Interpretation.INCONNU,
                confidence=0.0
            )

        return result
