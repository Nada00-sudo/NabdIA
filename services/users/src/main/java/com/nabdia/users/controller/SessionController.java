package com.nabdia.users.controller;

import com.nabdia.users.dto.*;
import com.nabdia.users.service.SessionService;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
public class SessionController {
    private final SessionService service;

    @PostMapping("/api/sessions") @ResponseStatus(CREATED)
    public Opened start(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Start input) {
        return service.start(jwt, input);
    }

    @PostMapping("/api/sessions/{id}/responses") @ResponseStatus(CREATED)
    public Answer respond(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Input input) {
        return service.respond(id, jwt, input);
    }

    @PostMapping("/api/sessions/{id}/guidance")
    public com.fasterxml.jackson.databind.JsonNode guide(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt,
                                                       @Valid @RequestBody GuidanceStart input) {
        return service.guide(id, jwt, input);
    }

    @PostMapping("/api/sessions/{id}/guidance/next")
    public com.fasterxml.jackson.databind.JsonNode next(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt,
                                                      @Valid @RequestBody GuidanceNext input) {
        return service.next(id, jwt, input);
    }

    @PostMapping("/api/sessions/{id}/location")
    public Summary locate(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt,
                          @Valid @RequestBody LocationUpdate input) {
        return service.locate(id, jwt, input);
    }

    @GetMapping("/api/sessions/history")
    public List<Summary> history(@AuthenticationPrincipal Jwt jwt, @RequestParam(value="page", defaultValue="0") int page) {
        return service.history(jwt, page);
    }

    @GetMapping("/api/sessions/{id}/bilan")
    public Report bilan(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt) {
        return service.bilan(id, jwt);
    }

    @PostMapping("/api/sessions/{id}/close")
    public Summary close(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Finish input) {
        return service.close(id, jwt, input);
    }
}
