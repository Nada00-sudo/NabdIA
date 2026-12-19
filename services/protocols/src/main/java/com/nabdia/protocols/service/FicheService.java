package com.nabdia.protocols.service;

import com.nabdia.protocols.dto.*;
import com.nabdia.protocols.entity.*;
import com.nabdia.protocols.exception.BusinessException;
import com.nabdia.protocols.exception.ResourceNotFoundException;
import com.nabdia.protocols.repository.FicheReflexeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FicheService {

    private final FicheReflexeRepository repository;

    @Transactional
    public FicheResponse create(FicheRequest request) {
        FicheReflexe fiche = new FicheReflexe();
        fiche.setScenario(request.scenario().trim().toUpperCase());
        fiche.setLangue(request.langue().trim().toLowerCase());
        fiche.setSource(request.source());
        // version = 1 et statut = DRAFT par défaut (définis dans l'entité)

        for (EtapeRequest e : request.etapes()) {
            EtapeProtocole etape = new EtapeProtocole();
            etape.setOrdre(e.ordre());
            etape.setConsigne(e.consigne());
            etape.setTypeQuestion(e.typeQuestion());

            if (e.transitions() != null) {
                for (TransitionRequest t : e.transitions()) {
                    Transition transition = new Transition();
                    transition.setCondition(t.condition().trim().toUpperCase());
                    transition.setEtapeSuivanteOrdre(t.etapeSuivanteOrdre());
                    etape.addTransition(transition);
                }
            }
            fiche.addEtape(etape);
        }
        return toResponse(repository.save(fiche));
    }

    @Transactional(readOnly = true)
    public FicheResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public FicheResponse search(String scenario, String langue) {
        FicheReflexe fiche = repository
                .findFirstByScenarioAndLangueAndStatutOrderByVersionDesc(
                        scenario.trim().toUpperCase(),
                        langue.trim().toLowerCase(),
                        StatutFiche.VALIDATED)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune fiche validée pour le scénario " + scenario + " en langue " + langue));
        return toResponse(fiche);
    }

    @Transactional
    public FicheResponse validate(Long id) {
        FicheReflexe fiche = findOrThrow(id);
        if (fiche.getStatut() == StatutFiche.VALIDATED || fiche.getStatut() == StatutFiche.REJECTED) {
            throw new BusinessException(
                    "Impossible de valider une fiche au statut " + fiche.getStatut());
        }
        fiche.setStatut(StatutFiche.VALIDATED);
        return toResponse(repository.save(fiche));
    }

    // ---------- méthodes privées ----------

    private FicheReflexe findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fiche introuvable : id " + id));
    }

    private FicheResponse toResponse(FicheReflexe f) {
        List<EtapeResponse> etapes = f.getEtapes().stream()
                .map(e -> new EtapeResponse(
                        e.getId(),
                        e.getOrdre(),
                        e.getConsigne(),
                        e.getTypeQuestion(),
                        e.getTransitions().stream()
                                .map(t -> new TransitionResponse(t.getCondition(), t.getEtapeSuivanteOrdre()))
                                .toList()))
                .toList();
        return new FicheResponse(f.getId(), f.getScenario(), f.getLangue(),
                f.getVersion(), f.getStatut(), f.getSource(), etapes);
    }
}