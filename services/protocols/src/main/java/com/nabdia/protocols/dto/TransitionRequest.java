package com.nabdia.protocols.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TransitionRequest(
        @NotBlank String condition,
        @NotNull Integer etapeSuivanteOrdre) {
}