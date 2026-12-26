
from fastapi import FastAPI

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
