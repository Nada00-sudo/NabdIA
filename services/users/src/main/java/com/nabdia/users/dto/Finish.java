package com.nabdia.users.dto;

import com.nabdia.users.entity.*;
import jakarta.validation.constraints.*;

public record Finish(@NotNull Scenario scenario) {}
