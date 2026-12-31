package com.nabdia.protocols.controller;

import com.nabdia.protocols.dto.FicheRequest;
import com.nabdia.protocols.dto.FicheResponse;
import com.nabdia.protocols.service.FicheService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/protocols")
@RequiredArgsConstructor
public class FicheController {

    private final FicheService service;

    @Value("${NABDIA_PROTOCOL_ADMIN_KEY:}")
    private String adminKey;

    private void requireAdmin(String key) {
        if (adminKey.isBlank() || key == null || !MessageDigest.isEqual(
            adminKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FicheResponse create(@RequestHeader(value = "X-Protocol-Admin-Key", required = false) String key,
                                @Valid @RequestBody FicheRequest request) {
        requireAdmin(key);
        return service.create(request);
    }

    @GetMapping("/health")
    public java.util.Map<String,String> health() { return java.util.Map.of("status", "UP"); }

    @GetMapping("/search")
    public FicheResponse search(@RequestParam String scenario,
                                @RequestParam(defaultValue = "fr") String lang) {
        return service.search(scenario, lang);
    }

    @GetMapping("/{id}")
    public FicheResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping("/{id}/validate")
    public FicheResponse validate(@RequestHeader(value = "X-Protocol-Admin-Key", required = false) String key,
                                  @PathVariable Long id) {
        requireAdmin(key);
        return service.validate(id);
    }
}