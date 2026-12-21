package com.nabdia.users.dto;

import com.nabdia.users.entity.*;
import java.time.Instant;
import java.util.*;

public record Summary(UUID id, Instant startedAt, Instant endedAt, Status status, String langue,
                   Double latitude, Double longitude, Scenario scenario) {}
