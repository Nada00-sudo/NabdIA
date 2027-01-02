
import httpx
from pydantic import ValidationError
from app.config import PROTOCOL_MODE
from clients.protocol_client import ProtocolClient

from graphs.state import EmergencyState
from agents.classifier import ClassifierAgent
from agents.response_interpreter import ResponseInterpreterAgent
from schemas.interpretation import Interpretation
from clients.mock_protocol_client import MockProtocolClient


# Initialisation des composants
classifier_agent = ClassifierAgent()
response_interpreter = ResponseInterpreterAgent()
protocol_client = MockProtocolClient() if PROTOCOL_MODE == "mock" else ProtocolClient()


# ==========================================
# 1. Classification du message
# ==========================================

def classify_message(state: EmergencyState) -> dict:

    result = classifier_agent.classify(
        state["message"]
    )

    return {
        "scenario": result.scenario.value,
        "classification_confidence": result.confidence
    }


# ==========================================
# 2. Récupération du protocole
# ==========================================

def fetch_protocol(state: EmergencyState) -> dict:

    try:

        protocol = protocol_client.get_protocol(
            state["scenario"]
        )

        if protocol is None:

            return {
                "error": "Protocole introuvable",
                "finished": True,
                "instruction": None,
                "question": None
            }

        first_step = protocol.etapes[0]

        return {
            "protocol": protocol.model_dump(mode="json"),
            "protocol_id": protocol.id,
            "protocol_version": protocol.version,
            "protocol_status": protocol.statut,
            "current_step": first_step.ordre,
            "instruction": first_step.consigne,
            "question": first_step.question,
            "finished": not first_step.transitions,
            "error": None
        }

    except (
        httpx.HTTPError,
        OSError,
        ValueError,
        KeyError,
        TypeError,
        ValidationError
    ):

        return {
            "error": "Erreur de récupération du protocole",
            "finished": True,
            "instruction": None,
            "question": None
        }


# ==========================================
# 3. Interprétation de la réponse
# ==========================================

def interpret_response(state: EmergencyState) -> dict:

    result = response_interpreter.interpret(
        question=state["question"],
        message=state["user_response"]
    )

    return {
        "interpretation": result.interpretation.value,
        "interpretation_confidence": result.confidence
    }


# ==========================================
# 4. Sélection de la prochaine étape
# ==========================================

def select_next_step(state: EmergencyState) -> dict:

    if state.get("finished"):
        return {}

    if (
        state.get("interpretation") == Interpretation.INCONNU.value
        or state.get("interpretation_confidence", 0.0) < 0.7
    ):

        return {
            "error": "Réponse incertaine",
            "finished": False,
            "instruction": None
        }

    try:

        protocol = state["protocol"]
        current_step = state["current_step"]
        interpretation = state["interpretation"]

        steps = protocol["etapes"]

        current = next(
            step for step in steps
            if step["ordre"] == current_step
        )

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
                "finished": False,
                "instruction": None
            }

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

    except (
        KeyError,
        StopIteration,
        TypeError,
        AttributeError
    ):

        return {
            "error": "Protocole invalide",
            "finished": True,
            "instruction": None,
            "question": None
        }


# ==========================================
# 5. Fallback de sécurité
# ==========================================

def safe_fallback(state: EmergencyState) -> dict:

    return {
        "finished": True,
        "instruction": None,
        "question": None,
        "error": "Situation non identifiée avec suffisamment de confiance"
    }
