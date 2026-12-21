package com.nabdia.users.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Bilan {
    @Id private UUID id;
    @OneToOne @MapsId SessionUrgence session;
    @Enumerated(EnumType.STRING) private Scenario scenario;
}
