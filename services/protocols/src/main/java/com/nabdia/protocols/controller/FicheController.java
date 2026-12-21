package com.nabdia.protocols.controller;

import com.nabdia.protocols.dto.FicheRequest;
import com.nabdia.protocols.dto.FicheResponse;
import com.nabdia.protocols.service.FicheService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/protocols")
@RequiredArgsConstructor
public class FicheController {

    private final FicheService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FicheResponse create(@Valid @RequestBody FicheRequest request) {
        return service.create(request);
    }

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
    public FicheResponse validate(@PathVariable Long id) {
        return service.validate(id);
    }
}