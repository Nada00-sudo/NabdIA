
from uuid import uuid4
from threading import Lock

SESSION_LOCKS = [Lock() for _ in range(64)]

def session_lock(session_id):
    return SESSION_LOCKS[hash(session_id) % len(SESSION_LOCKS)]

from fastapi import FastAPI, HTTPException

from agents.ollama_client import OllamaClient
from agents.classifier import ClassifierAgent
from agents.response_interpreter import ResponseInterpreterAgent

from schemas.classification import (
    ClassificationRequest,
    ClassificationResponse
)

from schemas.interpretation import (
    InterpretationRequest,
    InterpretationResponse
)

from schemas.guidance import (
    MessageRequest,
    NextStepRequest,
    GuidanceResponse
)

from graphs.emergency_graph import emergency_graph
from guardrails.input_guard import InputGuard


app = FastAPI(
    title="NabdIA - AI & Guidance Service",
    version="1.0.0"
)


# Initialisation des composants
ollama_client = OllamaClient()
classifier_agent = ClassifierAgent()
response_interpreter = ResponseInterpreterAgent()
input_guard = InputGuard()


# Validation et anonymisation des messages
def sanitize_message(message: str) -> str:

    try:
        input_guard.validate(message)

    except ValueError as e:
        raise HTTPException(
            status_code=422,
            detail=str(e)
        )

    try:
        return input_guard.sanitize(message)

    except Exception:
        raise HTTPException(
            status_code=503,
            detail="Protection des données indisponible"
        )


# Vérification de l'état du service
@app.get("/health")
def health():

    available = ollama_client.is_available()

    return {
        "status": "UP" if available else "DEGRADED",
        "service": "ai-guidance-service",
        "ollama": "UP" if available else "UNAVAILABLE"
    }


# Classification
@app.post(
    "/ai/classify",
    response_model=ClassificationResponse
)
def classify(request: ClassificationRequest):

    safe_message = sanitize_message(request.message)

    return classifier_agent.classify(safe_message)


# Interprétation
@app.post(
    "/ai/interpret",
    response_model=InterpretationResponse
)
def interpret(request: InterpretationRequest):

    safe_question = sanitize_message(request.question)
    safe_message = sanitize_message(request.message)

    return response_interpreter.interpret(
        question=safe_question,
        message=safe_message
    )


# Démarrage d'une session
@app.post(
    "/ai/message",
    response_model=GuidanceResponse
)
def process_message(request: MessageRequest):

    safe_message = sanitize_message(request.message)

    session_id = request.session_id or str(uuid4())

    config = {
        "configurable": {
            "thread_id": session_id
        }
    }

    with session_lock(session_id):
        state = emergency_graph.get_state(config).values
        if state:
            return GuidanceResponse(**state)
        result = emergency_graph.invoke(
            {"session_id": session_id, "message": safe_message},
            config=config
        )
        return GuidanceResponse(**result)


# Passage à l'étape suivante
@app.post(
    "/ai/next-step",
    response_model=GuidanceResponse
)
def process_next_step(request: NextStepRequest):

    config = {
        "configurable": {
            "thread_id": request.session_id
        }
    }

    with session_lock(request.session_id):
        state = emergency_graph.get_state(config).values
        if not state:
            raise HTTPException(status_code=404, detail="Session introuvable")

        safe_message = sanitize_message(request.message)

        # Identifiant de l'opération: même réponse après une perte réseau.
        if request.operation_id and state.get("operation_id") == request.operation_id:
            if (state.get("operation_message") != safe_message
                    or state.get("operation_step") != request.current_step):
                raise HTTPException(status_code=409, detail="Opération incohérente")
            return GuidanceResponse(**state)

        if state.get("finished"):
            raise HTTPException(status_code=409, detail="Session déjà terminée")
        if state.get("current_step") != request.current_step:
            raise HTTPException(status_code=409, detail="Étape incorrecte")
        if not state.get("question"):
            raise HTTPException(status_code=409, detail="Aucune question en attente")

        result = emergency_graph.invoke(
            {"user_response": safe_message,
             "operation_id": request.operation_id or "",
             "operation_message": safe_message,
             "operation_step": request.current_step},
            config=config
        )
        return GuidanceResponse(**result)
