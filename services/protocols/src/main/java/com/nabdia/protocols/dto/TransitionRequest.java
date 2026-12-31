package com.nabdia.protocols.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TransitionRequest(
        @NotBlank String condition,
        @NotNull @jakarta.validation.constraints.Min(1) Integer etapeSuivanteOrdre) {
}