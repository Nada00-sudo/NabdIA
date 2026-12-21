package com.nabdia.users.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

public record Credentials(@Email @NotBlank @Size(max=254) String email,
                   @NotBlank @Size(min=8,max=72) String password) {
    public String normalized() {
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(BAD_REQUEST);
        return email.toLowerCase(Locale.ROOT);
    }
}
