package com.nabdia.users.dto;

import jakarta.validation.constraints.*;

public record Input(@NotBlank @Size(max=500) String question, @NotNull Boolean answer, @Size(min=1,max=100) String operationId) {}
