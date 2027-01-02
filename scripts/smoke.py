"""Integration smoke test. Use ONLY a local fictional demo environment."""
import json
import os
import time
import uuid
import urllib.request
import urllib.error

BASE = os.environ.get("NABDIA_BASE_URL", "http://127.0.0.1:8080").rstrip("/")
DIRECT = os.environ.get("NABDIA_DIRECT") == "1"
OPENER = urllib.request.build_opener(urllib.request.ProxyHandler({}))

def call(path, expected=200, body=None, token=None, base=BASE):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(base + path, headers=headers,
                                 data=None if body is None else json.dumps(body).encode())
    try:
        with OPENER.open(req, timeout=145) as response:
            status, raw = response.status, response.read()
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read()
    if status != expected:
        raise AssertionError(f"{path}: attendu HTTP {expected}, reçu {status}")
    # A denied gateway route returns Nginx's HTML error page. The expected
    # HTTP status is the contract for negative tests; successful API calls
    # must still return valid JSON when a body is present.
    if expected >= 400:
        return None
    return json.loads(raw) if raw else None

def wait():
    checks = [("http://127.0.0.1:8081", "/health"),
              ("http://127.0.0.1:8082", "/api/protocols/health"),
              ("http://127.0.0.1:8000", "/health"), (BASE, "/health")]
    deadline = time.monotonic() + 240
    for base, path in checks:
        while True:
            try:
                value = call(path, base=base)
                if base.endswith(":8000") and value["status"] != "UP":
                    raise RuntimeError("Ollama indisponible")
                break
            except Exception:
                if time.monotonic() >= deadline:
                    raise RuntimeError(f"Service non prêt : {base}{path}") from None
                time.sleep(3)

def finish_demo(path, token, state, answer):
    for n in range(2, 7):
        assert not state["finished"] and state["question"], state.get("error")
        state = call(path + "/guidance/next", 200, {
            "currentStep": state["current_step"], "operationId": f"smoke-{n}",
            "answer": answer}, token)
    assert state["finished"] and state["current_step"] == (10 if answer else 11)


def main():
    wait()
    inbox = "smoke-" + uuid.uuid4().hex + "@example.invalid"
    password = "Test-only-" + uuid.uuid4().hex[:12]
    token = call("/api/auth/register", 201, {"email": inbox, "password": password})["token"]
    assert call("/api/auth/login", 200, {"email": inbox, "password": password})["role"] == "USER"
    opened = call("/api/sessions", 201, {"langue": "fr"}, token)
    sid = opened["id"]
    path = "/api/sessions/" + sid
    guest = call("/api/sessions", 201, {}, None)
    foreign = guest["guest"]["token"]
    call(path + "/bilan", 404, token=foreign)
    call(path + "/guidance", 404, {"message": "Exercice fictif"}, foreign)
    start = call(path + "/guidance", 200, {"message": "Exercice fictif : une personne saigne"}, token)
    assert start["scenario"] == "HEMORRAGIE", start.get("error")
    assert start["protocol_status"] == "TEST" and start["protocol_id"] and start["protocol_version"]
    assert start["session_id"] == sid and start["current_step"] == 1 and not start["finished"]
    call(path + "/location", 200, {"latitude": 35.7, "longitude": -5.8}, token)
    op = {"currentStep": 1, "operationId": "smoke-yes", "answer": True}
    final = call(path + "/guidance/next", 200, op, token)
    assert not final["finished"] and final["current_step"] == 2, final.get("error")
    assert call(path + "/guidance/next", 200, op, token) == final
    call(path + "/guidance/next", 409, {**op, "answer": False}, token)
    finish_demo(path, token, final, True)
    call(path + "/close", 200, {"scenario": "HEMORRAGIE"}, token)
    report = call(path + "/bilan", token=token)
    assert report["session"]["scenario"] == "HEMORRAGIE"
    assert report["session"]["latitude"] == 35.7 and report["session"]["longitude"] == -5.8
    assert len(report["responses"]) == 6 and report["responses"][0]["answer"] is True
    assert any(x["id"] == sid for x in call("/api/sessions/history", token=token))
    # Negative branch and independent guest session.
    guest_path = "/api/sessions/" + guest["id"]
    neg = call(guest_path + "/guidance", 200, {"message": "Exercice fictif : une personne saigne"}, foreign)
    assert neg["current_step"] == 1 and neg["protocol_status"] == "TEST"
    end = call(guest_path + "/guidance/next", 200, {
        "currentStep": 1, "operationId": "smoke-no", "answer": False}, foreign)
    assert not end["finished"] and end["current_step"] == 3, end.get("error")
    finish_demo(guest_path, foreign, end, False)
    call(guest_path + "/close", 200, {"scenario": "HEMORRAGIE"}, foreign)
    call("/api/sessions/history", 403, token=foreign)
    if not DIRECT:
        call("/ai/message", 404, {"message":"test"})
        call("/api/protocols/search?scenario=HEMORRAGIE", 404)
    print("PASS: inscription, JWT, isolation, protocols TEST, graphe oui/non, retry, GPS, bilan, historique." + (" Gateway non testé (mode direct)." if DIRECT else " Gateway vérifié."))

if __name__ == "__main__":
    main()
