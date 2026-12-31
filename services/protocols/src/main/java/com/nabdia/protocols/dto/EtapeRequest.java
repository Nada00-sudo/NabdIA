package com.nabdia.protocols.dto;

import com.nabdia.protocols.entity.TypeQuestion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record EtapeRequest(
        @NotNull @jakarta.validation.constraints.Min(1) Integer ordre,
        @NotBlank @Size(max = 500) String consigne,
        @Size(max = 500) String question,
        @NotNull TypeQuestion typeQuestion,
        @Valid List<TransitionRequest> transitions) {
}