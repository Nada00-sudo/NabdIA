package com.nabdia.users.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Component
public class GuidanceClient {
    private final RestClient client;
    public GuidanceClient(@Value("${AI_URL:http://localhost:8000}") String url) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(135));
        client = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }
    public JsonNode start(String id, String message) {
        return post("/ai/message", Map.of("session_id", id, "message", message), id);
    }
    public JsonNode next(String id, int step, String operation, boolean answer) {
        return post("/ai/next-step", Map.of("session_id", id, "current_step", step,
                "operation_id", operation, "message", answer ? "Oui" : "Non"), id);
    }
    private JsonNode post(String path, Map<String,Object> body, String id) {
        try {
            JsonNode result = client.post().uri(path).body(body).retrieve().body(JsonNode.class);
            if (result == null || !id.equals(result.path("session_id").asText())
                    || !result.path("finished").isBoolean() || !result.path("scenario").isTextual())
                throw new ResponseStatusException(BAD_GATEWAY, "Réponse IA invalide");
            boolean content = result.path("question").isTextual() || result.path("instruction").isTextual();
            if (content && (!result.path("protocol_id").isIntegralNumber()
                    || !result.path("protocol_version").isIntegralNumber()
                    || !java.util.Set.of("TEST","VALIDATED").contains(result.path("protocol_status").asText())))
                throw new ResponseStatusException(BAD_GATEWAY, "Protocole non vérifiable");
            if (!result.path("finished").asBoolean() &&
                (!result.path("current_step").isIntegralNumber() || !result.path("question").isTextual()))
                throw new ResponseStatusException(BAD_GATEWAY, "Étape non vérifiable");
            return result;
        } catch (RestClientException ex) {
            // Never disclose internal addresses, model output or user input.
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Guidage indisponible");
        }
    }
}
