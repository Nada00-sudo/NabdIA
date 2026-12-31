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
    @Column(length=8000) private String guidanceResult;
    @Column(length=100) private String lastOperationId;
    private Boolean lastOperationAnswer;
    private Integer lastOperationStep;
    @Enumerated(EnumType.STRING) private Status status = Status.ACTIVE;
}
