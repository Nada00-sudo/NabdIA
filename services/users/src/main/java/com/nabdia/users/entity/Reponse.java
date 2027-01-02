package com.nabdia.users.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"session_id","operation_id"}))
public class Reponse {
    @Id @GeneratedValue Long id;
    @ManyToOne(optional=false) private SessionUrgence session;
    @Column(length=500) private String question;
    private boolean answer;
    private Instant recordedAt = Instant.now();
    @Column(length=100) private String operationId;
}
