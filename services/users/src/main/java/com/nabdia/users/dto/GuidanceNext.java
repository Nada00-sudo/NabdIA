package com.nabdia.users.dto;
import jakarta.validation.constraints.*;
public record GuidanceNext(@NotNull @Positive Integer currentStep,
                           @NotBlank @Size(max=100) String operationId,
                           @NotNull Boolean answer) {}
