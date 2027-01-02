
from langgraph.graph import StateGraph, START, END

from graphs.state import EmergencyState
from graphs.nodes import safe_fallback
from graphs.nodes import (
    classify_message,
    fetch_protocol,
    interpret_response,
    select_next_step
)

from langgraph.checkpoint.memory import InMemorySaver

def route_request(state: EmergencyState) -> str:

    if state.get("finished"):
        return "end"

    if state.get("protocol"):

        if state.get("question") and state.get("user_response"):
            return "response"

        return "end"

    return "initial"

def route_classification(state: EmergencyState) -> str:

    if (
        not state.get("scenario")
        or state.get("scenario") == "INCONNU"
        or state.get("classification_confidence", 0.0) < 0.7
    ):
        return "fallback"

    return "protocol"
def build_graph():

    graph = StateGraph(EmergencyState)

    # Ajouter les nœuds
    graph.add_node("classify_message", classify_message)
    graph.add_node("fetch_protocol", fetch_protocol)
    graph.add_node("interpret_response", interpret_response)
    graph.add_node("select_next_step", select_next_step)
    graph.add_node("safe_fallback", safe_fallback)
    # Choisir le parcours
    graph.add_conditional_edges(
        START,
        route_request,
        {
            "initial": "classify_message",
            "response": "interpret_response",
            "end": END
        }
    )

    # Parcours initial
    graph.add_conditional_edges(
        "classify_message",
        route_classification,
        {
            "protocol": "fetch_protocol",
            "fallback": "safe_fallback"
        }
    )

    graph.add_edge("safe_fallback", END)
    graph.add_edge("fetch_protocol", END)

    # Parcours de réponse
    graph.add_edge("interpret_response", "select_next_step")
    graph.add_edge("select_next_step", END)

    # Compiler le graphe
    memory = InMemorySaver()

    return graph.compile(checkpointer=memory)


emergency_graph = build_graph()
