
import pytest

from unittest.mock import patch

from graphs.emergency_graph import build_graph
from graphs.nodes import classifier_agent, response_interpreter

from schemas.classification import (
    Scenario,
    ClassificationResponse
)

from schemas.interpretation import (
    Interpretation,
    InterpretationResponse
)


@pytest.fixture
def graph():
    return build_graph()


def get_config(session_id="test-001"):

    return {
        "configurable": {
            "thread_id": session_id
        }
    }


def start_session(graph, session_id="test-001"):

    with patch.object(
        classifier_agent,
        "classify",
        return_value=ClassificationResponse(
            scenario=Scenario.HEMORRAGIE,
            confidence=0.95
        )
    ):
        return graph.invoke(
            {
                "session_id": session_id,
                "message": "Une personne saigne"
            },
            config=get_config(session_id)
        )


def send_response(
    graph,
    interpretation,
    message="Oui",
    session_id="test-001"
):

    with patch.object(
        response_interpreter,
        "interpret",
        return_value=InterpretationResponse(
            interpretation=interpretation,
            confidence=0.95
        )
    ):
        return graph.invoke(
            {"user_response": message},
            config=get_config(session_id)
        )


# Test 1 : message initial
def test_initial_message(graph):

    result = start_session(graph)

    assert result["scenario"] == "HEMORRAGIE"
    assert result["current_step"] == 1
    assert result["finished"] is False
    assert result["error"] is None


# Test 2 : réponse positive
def test_positive_response(graph):

    start_session(graph)

    result = send_response(
        graph,
        Interpretation.SAIGNEMENT_PRESENT
    )

    assert result["current_step"] == 2
    assert result["finished"] is True
    assert result["error"] is None


# Test 3 : réponse négative
def test_negative_response(graph):

    start_session(graph)

    result = send_response(
        graph,
        Interpretation.SAIGNEMENT_ABSENT,
        message="Non"
    )

    assert result["current_step"] == 3
    assert result["finished"] is True


# Test 4 : réponse incertaine
def test_unknown_response(graph):

    start_session(graph)

    result = send_response(
        graph,
        Interpretation.INCONNU,
        message="Je ne sais pas"
    )

    assert result["current_step"] == 1
    assert result["finished"] is False
    assert result["error"] == "Réponse incertaine"


# Test 5 : scénario inconnu
def test_unknown_scenario(graph):

    with patch.object(
        classifier_agent,
        "classify",
        return_value=ClassificationResponse(
            scenario=Scenario.INCONNU,
            confidence=0.0
        )
    ):
        result = graph.invoke(
            {
                "session_id": "unknown-session",
                "message": "Aidez-moi"
            },
            config=get_config("unknown-session")
        )

    assert result["scenario"] == "INCONNU"
    assert result["finished"] is True
    assert result["error"] == (
        "Situation non identifiée avec suffisamment de confiance"
    )

    assert result["instruction"] is None


# Test 6 : conservation du State
def test_session_memory(graph):

    start_session(graph)

    state = graph.get_state(
        get_config()
    ).values

    assert state["session_id"] == "test-001"
    assert state["scenario"] == "HEMORRAGIE"
    assert state["current_step"] == 1
    assert state["protocol"] is not None


# Test 7 : isolation des sessions
def test_session_isolation(graph):

    start_session(graph, "session-A")
    start_session(graph, "session-B")

    send_response(
        graph,
        Interpretation.SAIGNEMENT_PRESENT,
        session_id="session-A"
    )

    state_a = graph.get_state(
        get_config("session-A")
    ).values

    state_b = graph.get_state(
        get_config("session-B")
    ).values

    assert state_a["current_step"] == 2
    assert state_b["current_step"] == 1

    assert state_a["finished"] is True
    assert state_b["finished"] is False


# Test 8 : session terminée
def test_finished_session(graph):

    start_session(graph)

    send_response(
        graph,
        Interpretation.SAIGNEMENT_PRESENT
    )

    with patch.object(
        response_interpreter,
        "interpret"
    ) as mock_interpreter:

        result = graph.invoke(
            {"user_response": "Non"},
            config=get_config()
        )

        mock_interpreter.assert_not_called()

    assert result["current_step"] == 2
    assert result["finished"] is True
