
from typing import Optional
from pydantic import BaseModel, Field, model_validator

from schemas.classification import Scenario
from schemas.interpretation import Interpretation


class Transition(BaseModel):

    condition: Interpretation
    etape_suivante: int = Field(ge=1)


class ProtocolStep(BaseModel):

    ordre: int = Field(ge=1)
    consigne: str = Field(min_length=1)

    question: Optional[str] = None
    type_question: Optional[str] = None

    transitions: list[Transition] = Field(
        default_factory=list
    )


class Protocol(BaseModel):

    id: int = Field(ge=1)
    scenario: Scenario
    langue: str = "fr"
    version: int = Field(ge=1)
    statut: str

    etapes: list[ProtocolStep] = Field(min_length=1)

    @model_validator(mode="after")
    def validate_steps(self):

        orders = [step.ordre for step in self.etapes]

        if len(orders) != len(set(orders)):
            raise ValueError("Étapes dupliquées")

        if orders[0] != 1:
            raise ValueError("La première étape doit être 1")

        if self.scenario == Scenario.INCONNU:
            raise ValueError("Scénario non autorisé")

        for step in self.etapes:

            if step.transitions and not step.question:
                raise ValueError("Question manquante")

            conditions = [
                t.condition for t in step.transitions
            ]

            if len(conditions) != len(set(conditions)):
                raise ValueError("Conditions dupliquées")

            for transition in step.transitions:

                if transition.etape_suivante not in orders:
                    raise ValueError("Transition invalide")

                if transition.condition == Interpretation.INCONNU:
                    raise ValueError("Transition incertaine interdite")

        # Parcours acyclique et toutes les étapes atteignables.
        by_order = {step.ordre: step for step in self.etapes}
        visited = set()
        pending = [1]
        while pending:
            order = pending.pop()
            if order in visited:
                continue
            visited.add(order)
            for t in by_order[order].transitions:
                if t.etape_suivante <= order:
                    raise ValueError("Boucle interdite")
                pending.append(t.etape_suivante)
        if visited != set(orders):
            raise ValueError("Étape inaccessible")
        return self
