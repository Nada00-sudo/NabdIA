package com.nabdia.protocols.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fiche_reflexe")
@Getter
@Setter
@NoArgsConstructor
public class FicheReflexe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String scenario;

    @Column(nullable = false, length = 5)
    private String langue;

    @Column(nullable = false)
    private Integer version = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutFiche statut = StatutFiche.DRAFT;

    private String source;

    @OneToMany(mappedBy = "fiche", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<EtapeProtocole> etapes = new ArrayList<>();

    public void addEtape(EtapeProtocole etape) {
        etapes.add(etape);
        etape.setFiche(this);
    }
}