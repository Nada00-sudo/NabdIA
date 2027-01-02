package com.nabdia.protocols.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "transition")
@Getter
@Setter
@NoArgsConstructor
public class Transition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Réponse qui déclenche la transition : OUI, NON, ...
    @Column(name = "condition_reponse", nullable = false)
    private String condition;

    // Numéro (ordre) de l'étape vers laquelle on passe
    @Column(name = "etape_suivante_ordre", nullable = false)
    private Integer etapeSuivanteOrdre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etape_id")
    private EtapeProtocole etape;
}