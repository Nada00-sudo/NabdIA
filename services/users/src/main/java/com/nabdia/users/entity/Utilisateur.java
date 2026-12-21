package com.nabdia.users.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Utilisateur {
    @Id private UUID id = UUID.randomUUID();
    @Column(unique=true,nullable=false) private String email;
    @Column(nullable=false) private String passwordHash;
    @Enumerated(EnumType.STRING) private Role role = Role.USER;
}
