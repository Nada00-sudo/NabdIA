package com.nabdia.users.dto;

import java.time.Instant;
import java.util.*;

public record Opened(UUID id, Instant startedAt, Access guest) {}
