package com.nabdia.protocols.dto;

import com.nabdia.protocols.entity.TypeQuestion;

import java.util.List;

public record EtapeResponse(
        Long id,
        Integer ordre,
        String consigne,
        TypeQuestion typeQuestion,
        List<TransitionResponse> transitions) {
}