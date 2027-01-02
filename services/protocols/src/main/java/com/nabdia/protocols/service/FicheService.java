package com.nabdia.protocols.service;

import com.nabdia.protocols.dto.*;
import com.nabdia.protocols.entity.*;
import com.nabdia.protocols.exception.BusinessException;
import com.nabdia.protocols.exception.ResourceNotFoundException;
import com.nabdia.protocols.repository.FicheReflexeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;

@Service
@RequiredArgsConstructor
public class FicheService {

    private final FicheReflexeRepository repository;

    @Value("${NABDIA_DEMO_MODE:false}")
    private boolean demo;

    @Transactional
    public FicheResponse create(FicheRequest request) {
        validateStructure(request);
        FicheReflexe fiche = new FicheReflexe();
        fiche.setScenario(request.scenario().trim().toUpperCase());
        fiche.setLangue(request.langue().trim().toLowerCase());
        fiche.setSource(request.source());
        fiche.setVersion(repository.findFirstByScenarioAndLangueOrderByVersionDesc(fiche.getScenario(), fiche.getLangue())
                .map(f -> f.getVersion() + 1).orElse(1));
        // version = 1 et statut = DRAFT par défaut (définis dans l'entité)

        for (EtapeRequest e : request.etapes()) {
            EtapeProtocole etape = new EtapeProtocole();
            etape.setOrdre(e.ordre());
            etape.setConsigne(e.consigne());
            etape.setQuestion(e.question());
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

    @Transactional
    public FicheResponse update(Long id, FicheRequest request) {
        FicheReflexe fiche = findOrThrow(id);
        if (fiche.getStatut() != StatutFiche.DRAFT) throw new BusinessException("Seul un brouillon est modifiable");
        validateStructure(request);
        if (!fiche.getScenario().equals(request.scenario().trim().toUpperCase(Locale.ROOT))
                || !fiche.getLangue().equals(request.langue().trim().toLowerCase(Locale.ROOT)))
            throw new BusinessException("Le scénario et la langue ne changent pas ; créer une nouvelle fiche");
        fiche.setSource(request.source());
        fiche.getEtapes().clear();
        for (var e : request.etapes()) {
            var step = new EtapeProtocole();
            step.setOrdre(e.ordre());
            step.setConsigne(e.consigne());
            step.setQuestion(e.question());
            step.setTypeQuestion(e.typeQuestion());
            if (e.transitions() != null) for (var t : e.transitions()) {
                var transition = new Transition();
                transition.setCondition(t.condition().trim().toUpperCase(Locale.ROOT));
                transition.setEtapeSuivanteOrdre(t.etapeSuivanteOrdre());
                step.addTransition(transition);
            }
            fiche.addEtape(step);
        }
        return toResponse(repository.saveAndFlush(fiche));
    }

    @Transactional(readOnly = true)
    public List<FicheResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public FicheResponse submit(Long id) {
        var fiche = findOrThrow(id);
        if (fiche.getStatut() != StatutFiche.DRAFT) throw new BusinessException("Brouillon requis");
        fiche.setStatut(StatutFiche.PENDING_VALIDATION);
        return toResponse(fiche);
    }

    @Transactional
    public FicheResponse reject(Long id) {
        var fiche = findOrThrow(id);
        if (fiche.getStatut() != StatutFiche.PENDING_VALIDATION) throw new BusinessException("Validation en attente requise");
        fiche.setStatut(StatutFiche.REJECTED);
        return toResponse(fiche);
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
                        demo ? StatutFiche.TEST : StatutFiche.VALIDATED)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune fiche validée pour le scénario " + scenario + " en langue " + langue));
        return toResponse(fiche);
    }

    @Transactional
    public FicheResponse validate(Long id) {
        FicheReflexe fiche = findOrThrow(id);
        if (fiche.getStatut() != StatutFiche.DRAFT && fiche.getStatut() != StatutFiche.PENDING_VALIDATION) {
            throw new BusinessException(
                    "Impossible de valider une fiche au statut " + fiche.getStatut());
        }
        if (fiche.getSource() == null || fiche.getSource().isBlank())
            throw new BusinessException("Une source vérifiée est obligatoire");
        // Les anciennes fiches sans question doivent être recréées avant validation.
        validateStructure(new FicheRequest(fiche.getScenario(), fiche.getLangue(), fiche.getSource(),
                fiche.getEtapes().stream().map(e -> new EtapeRequest(e.getOrdre(), e.getConsigne(), e.getQuestion(),
                        e.getTypeQuestion(), e.getTransitions().stream()
                        .map(t -> new TransitionRequest(t.getCondition(), t.getEtapeSuivanteOrdre())).toList())).toList()));
        fiche.setStatut(StatutFiche.VALIDATED);
        return toResponse(repository.save(fiche));
    }

    @Transactional
    public void seedTest(FicheRequest request) {
        if (!demo) return;
        var latest = repository.findFirstByScenarioAndLangueAndStatutOrderByVersionDesc(
                request.scenario(), request.langue(), StatutFiche.TEST);
        // Upgrade only the original bundled demo. Preserve custom fixtures and old sessions.
        if (latest.isPresent() && (!"Exercice fictif NabdIA — non médical".equals(latest.get().getSource())
                || Objects.equals(latest.get().getSource(), request.source()))) return;
        FicheResponse created = create(request);
        findOrThrow(created.id()).setStatut(StatutFiche.TEST);
    }

    private void validateStructure(FicheRequest request) {
        if (!Set.of("HEMORRAGIE", "ARRET_CARDIAQUE", "BRULURE", "ETOUFFEMENT", "INCONSCIENCE", "AVC")
                .contains(request.scenario().trim().toUpperCase(Locale.ROOT)))
            throw new BusinessException("Scénario non autorisé");
        var steps = new HashMap<Integer, EtapeRequest>();
        for (var e : request.etapes()) {
            if (e.ordre() == null || e.ordre() < 1 || steps.put(e.ordre(), e) != null)
                throw new BusinessException("Ordre invalide ou dupliqué");
        }
        if (!steps.containsKey(1)) throw new BusinessException("Étape 1 obligatoire");
        for (var e : steps.values()) {
            var transitions = e.transitions() == null ? List.<TransitionRequest>of() : e.transitions();
            if (transitions.isEmpty()) {
                if (e.question() != null && !e.question().isBlank())
                    throw new BusinessException("Une étape finale ne doit pas poser de question");
                continue;
            }
            if (e.question() == null || e.question().isBlank())
                throw new BusinessException("Question obligatoire");
            Set<String> expected = switch (e.typeQuestion()) {
                case OUI_NON -> Set.of("OUI", "NON");
                case RESPIRATION -> Set.of("RESPIRATION_PRESENTE", "RESPIRATION_ABSENTE");
                case SAIGNEMENT -> Set.of("SAIGNEMENT_PRESENT", "SAIGNEMENT_ABSENT");
                default -> Set.of();
            };
            Set<String> seen = new HashSet<>();
            for (var t : transitions) {
                String condition = t.condition().trim().toUpperCase(Locale.ROOT);
                if (!expected.contains(condition) || !seen.add(condition)
                        || !steps.containsKey(t.etapeSuivanteOrdre()) || t.etapeSuivanteOrdre() <= e.ordre())
                    throw new BusinessException("Transition invalide");
            }
            if (!seen.equals(expected)) throw new BusinessException("Deux transitions distinctes sont obligatoires");
        }
        Set<Integer> reached = new HashSet<>();
        var queue = new ArrayDeque<Integer>(); queue.add(1);
        while (!queue.isEmpty()) {
            int order = queue.remove();
            if (!reached.add(order)) continue;
            var transitions = steps.get(order).transitions();
            if (transitions != null) transitions.forEach(t -> queue.add(t.etapeSuivanteOrdre()));
        }
        if (reached.size() != steps.size()) throw new BusinessException("Étape inaccessible");
    }

    // ---------- méthodes privées ----------

    private FicheReflexe findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fiche introuvable : id " + id));
    }

    private FicheResponse toResponse(FicheReflexe f) {
        List<EtapeResponse> etapes = f.getEtapes().stream()
                .sorted(Comparator.comparing(EtapeProtocole::getOrdre))
                .map(e -> new EtapeResponse(
                        e.getId(),
                        e.getOrdre(),
                        e.getConsigne(),
                        e.getQuestion(),
                        e.getTypeQuestion(),
                        e.getTransitions().stream()
                                .map(t -> new TransitionResponse(t.getCondition(), t.getEtapeSuivanteOrdre()))
                                .toList()))
                .toList();
        return new FicheResponse(f.getId(), f.getScenario(), f.getLangue(),
                f.getVersion(), f.getStatut(), f.getSource(), etapes);
    }
}