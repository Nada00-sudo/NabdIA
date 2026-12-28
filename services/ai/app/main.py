
from fastapi import FastAPI

from agents.ollama_client import OllamaClient
from agents.classifier import ClassifierAgent
from agents.response_interpreter import ResponseInterpreterAgent

from schemas.classification import (
    ClassificationRequest,
    ClassificationResponse
)
from uuid import uuid4

from fastapi import HTTPException

from graphs.emergency_graph import emergency_graph

from schemas.guidance import (
    MessageRequest,
    NextStepRequest,
    GuidanceResponse
)

from schemas.interpretation import (
    InterpretationRequest,
    InterpretationResponse
)
app = FastAPI(
    title="NabdIA - AI & Guidance Service",
    version="1.0.0"
)

ollama_client = OllamaClient()
classifier_agent = ClassifierAgent()
response_interpreter = ResponseInterpreterAgent()

@app.get("/health")
def health_check():

    available = ollama_client.is_available()

    return {
        "status": "UP" if available else "DEGRADED",
        "service": "ai-guidance-service",
        "ollama": "UP" if available else "UNAVAILABLE"
    }

@app.post(
    "/ai/interpret",
    response_model=InterpretationResponse
)
def interpret(request: InterpretationRequest):

    return response_interpreter.interpret(
        request.question,
        request.message
    )

@app.post(
    "/ai/classify",
    response_model=ClassificationResponse
)
def classify(request: ClassificationRequest):

    return classifier_agent.classify(request.message)



@app.post(
    "/ai/message",
    response_model=GuidanceResponse
)
def process_message(request: MessageRequest):

    session_id = str(uuid4())

    config = {
        "configurable": {
            "thread_id": session_id
        }
    }

    result = emergency_graph.invoke(
        {
            "session_id": session_id,
            "message": request.message
        },
        config=config
    )

    return GuidanceResponse(**result)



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

    state = emergency_graph.get_state(config).values

    if not state:
        raise HTTPException(
            status_code=404,
            detail="Session introuvable"
        )

    if state.get("finished"):
        raise HTTPException(
            status_code=409,
            detail="Session déjà terminée"
        )

    if state.get("current_step") != request.current_step:
        raise HTTPException(
            status_code=409,
            detail="Étape incorrecte"
        )

    if not state.get("question"):
        raise HTTPException(
            status_code=409,
            detail="Aucune question en attente"
        )

    result = emergency_graph.invoke(
        {
            "user_response": request.message
        },
        config=config
    )

    return GuidanceResponse(**result)
