package com.nabdia.users.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class SessionUrgence {
    @Id private UUID id = UUID.randomUUID();
    @ManyToOne private Utilisateur owner;
    private Instant startedAt = Instant.now();
    private Instant endedAt;
    private Double latitude, longitude;
    private String langue;
    @Enumerated(EnumType.STRING) private Status status = Status.ACTIVE;
}
