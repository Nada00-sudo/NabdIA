package com.nabdia.users.controller;

import com.nabdia.users.dto.*;
import com.nabdia.users.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;

    @PostMapping("/api/auth/register") @ResponseStatus(CREATED)
    public Access register(@Valid @RequestBody Credentials input) {
        return service.register(input);
    }

    @PostMapping("/api/auth/login")
    public Access login(@Valid @RequestBody Credentials input) {
        return service.login(input);
    }
}
