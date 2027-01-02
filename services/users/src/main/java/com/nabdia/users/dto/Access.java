package com.nabdia.users.dto;

import java.time.Instant;

public record Access(String token, String role, Instant expiresAt) {}
