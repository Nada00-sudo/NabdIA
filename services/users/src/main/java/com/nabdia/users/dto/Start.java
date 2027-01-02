package com.nabdia.users.dto;

import com.nabdia.users.entity.*;
import jakarta.validation.constraints.*;

public record Start(@DecimalMin("-90") @DecimalMax("90") Double latitude,
                 @DecimalMin("-180") @DecimalMax("180") Double longitude,
                 @Pattern(regexp="[a-z]{2,3}") String langue, Scenario scenario) {}
