package com.nabdia.protocols.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record FicheRequest(
        @NotBlank String scenario,
        @NotBlank @Size(max = 5) String langue,
        String source,
        @NotEmpty @Valid List<EtapeRequest> etapes) {
}