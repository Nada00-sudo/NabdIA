
from graphs.state import EmergencyState
from schemas.interpretation import Interpretation
from agents.classifier import ClassifierAgent
from agents.response_interpreter import ResponseInterpreterAgent
import json
from pathlib import Path

classifier_agent = ClassifierAgent()
response_interpreter = ResponseInterpreterAgent()


def classify_message(state: EmergencyState) -> dict:

    result = classifier_agent.classify(
        state["message"]
    )

    return {
        "scenario": result.scenario,
        "classification_confidence": result.confidence
    }


def interpret_response(state: EmergencyState) -> dict:

    result = response_interpreter.interpret(
        question=state["question"],
        message=state["user_response"]
    )

    return {
        "interpretation": result.interpretation,
        "interpretation_confidence": result.confidence
    }



def fetch_protocol(state: EmergencyState) -> dict:

    file_path = (
        Path(__file__).resolve().parent.parent
        / "data"
        / "mock_protocols.json"
    )

    try:
        with open(file_path, "r", encoding="utf-8") as file:
            protocols = json.load(file)

        scenario = state["scenario"].value

        protocol = protocols.get(scenario)

        if protocol is None:
            return {
                "error": "Protocole introuvable",
                "finished": True
            }

        first_step = protocol["etapes"][0]

        return {
            "protocol": protocol,
            "current_step": first_step["ordre"],
            "instruction": first_step["consigne"],
            "question": first_step.get("question"),
            "finished": False,
            "error": None
        }

    except (OSError, ValueError, KeyError, IndexError, TypeError):

        return {
            "error": "Erreur de récupération du protocole",
            "finished": True
        }



def select_next_step(state: EmergencyState) -> dict:

    if state.get("finished"):
        return {}

    if state.get("interpretation") == Interpretation.INCONNU:
        return {
            "error": "Réponse incertaine",
            "finished": False
        }

    try:
        protocol = state["protocol"]
        current_step = state["current_step"]
        interpretation = state["interpretation"].value

        steps = protocol["etapes"]

        # Récupérer l'étape actuelle
        current = next(
            step for step in steps
            if step["ordre"] == current_step
        )

        # Rechercher la transition correspondante
        transition = next(
            (
                t for t in current["transitions"]
                if t["condition"] == interpretation
            ),
            None
        )

        if transition is None:
            return {
                "error": "Transition introuvable",
                "finished": False
            }

        # Récupérer la prochaine étape
        next_step = next(
            step for step in steps
            if step["ordre"] == transition["etape_suivante"]
        )

        return {
            "current_step": next_step["ordre"],
            "instruction": next_step["consigne"],
            "question": next_step.get("question"),
            "finished": not next_step["transitions"],
            "error": None
        }

    except (KeyError, StopIteration, TypeError, AttributeError):

        return {
            "error": "Protocole invalide",
            "finished": True,
            "instruction": "",
            "question": None
        }
def safe_fallback(state: EmergencyState) -> dict:

    return {
        "finished": True,
        "instruction": None,
        "question": None,
        "error": "Situation non identifiée avec suffisamment de confiance"
    }