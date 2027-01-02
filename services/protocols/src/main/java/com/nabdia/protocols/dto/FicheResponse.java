package com.nabdia.protocols.dto;

import com.nabdia.protocols.entity.StatutFiche;

import java.util.List;

public record FicheResponse(
        Long id,
        String scenario,
        String langue,
        Integer version,
        StatutFiche statut,
        String source,
        List<EtapeResponse> etapes) {
}