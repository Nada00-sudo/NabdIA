package com.nabdia.users.dto;
import jakarta.validation.constraints.*;
public record GuidanceStart(@NotBlank @Size(max=2000) String message) {}
