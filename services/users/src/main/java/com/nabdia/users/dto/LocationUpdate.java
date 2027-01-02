package com.nabdia.users.dto;
import jakarta.validation.constraints.*;
public record LocationUpdate(@NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
                             @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude) {}
