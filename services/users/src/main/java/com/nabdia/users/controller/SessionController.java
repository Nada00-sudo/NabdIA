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
    public Answer respond(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Input input) {
        return service.respond(id, jwt, input);
    }

    @GetMapping("/api/sessions/history")
    public List<Summary> history(@AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue="0") int page) {
        return service.history(jwt, page);
    }

    @GetMapping("/api/sessions/{id}/bilan")
    public Report bilan(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return service.bilan(id, jwt);
    }

    @PostMapping("/api/sessions/{id}/close")
    public Summary close(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Finish input) {
        return service.close(id, jwt, input);
    }
}
