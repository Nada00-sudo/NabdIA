package com.nabdia.users.service;

import com.nabdia.users.dto.*;
import com.nabdia.users.entity.*;
import com.nabdia.users.repository.*;
import com.nabdia.users.security.TokenService;
import jakarta.persistence.EntityManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final UtilisateurRepository accounts;
    private final SessionUrgenceRepository sessions;
    private final ReponseRepository answers;
    private final BilanRepository reports;
    private final TokenService tokens;
    private final EntityManager em;
    private final GuidanceClient guidance;
    private final ObjectMapper mapper;

    private UUID account(Jwt jwt) {
        if ("GUEST".equals(jwt.getClaimAsString("role"))) throw new ResponseStatusException(FORBIDDEN);
        return UUID.fromString(jwt.getSubject());
    }

    @Transactional
    public Opened start(Jwt jwt, Start input) {
        if ((input.latitude()==null) != (input.longitude()==null)) throw new ResponseStatusException(BAD_REQUEST);
        var session = new SessionUrgence();
        if (jwt != null) session.setOwner(accounts.findById(account(jwt))
            .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED)));
        session.setLatitude(input.latitude());
        session.setLongitude(input.longitude());
        session.setLangue(Objects.requireNonNullElse(input.langue(),"fr"));
        em.persist(session);
        var report = new Bilan();
        report.setSession(session);
        report.setScenario(Objects.requireNonNullElse(input.scenario(),Scenario.INCONNU));
        em.persist(report);
        return new Opened(session.getId(),session.getStartedAt(),jwt == null ? tokens.issue(session.getId(),"GUEST") : null);
    }

    private SessionUrgence owned(UUID id, Jwt jwt, boolean write) {
        var session = (write ? sessions.findLockedById(id) : sessions.findById(id))
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        boolean guest = "GUEST".equals(jwt.getClaimAsString("role"));
        boolean allowed = session.getOwner() == null ? guest && id.toString().equals(jwt.getSubject())
            : !guest && session.getOwner().getId().toString().equals(jwt.getSubject());
        if (!allowed) throw new ResponseStatusException(NOT_FOUND);
        if (write && session.getStatus() != Status.ACTIVE) throw new ResponseStatusException(CONFLICT);
        return session;
    }

    @Transactional
    public Answer respond(UUID id, Jwt jwt, Input input) {
        var response = new Reponse();
        var session = owned(id,jwt,true);
        if (session.getGuidanceResult() != null) throw new ResponseStatusException(CONFLICT);
        response.setSession(session);
        if (input.operationId()!=null) {
            var existing = answers.findBySessionIdAndOperationId(id,input.operationId());
            if (existing.isPresent()) {
                var prior = existing.get();
                if (!prior.getQuestion().equals(input.question()) || prior.isAnswer()!=input.answer())
                    throw new ResponseStatusException(CONFLICT);
                return new Answer(prior);
            }
            response.setOperationId(input.operationId());
        }
        response.setQuestion(input.question());
        response.setAnswer(input.answer());
        return new Answer(answers.save(response));
    }

    private JsonNode cached(SessionUrgence session) {
        try { return mapper.readTree(session.getGuidanceResult()); }
        catch (Exception e) { throw new ResponseStatusException(INTERNAL_SERVER_ERROR); }
    }

    private JsonNode storeGuidance(SessionUrgence session, JsonNode result) {
        try {
            reports.findById(session.getId()).orElseThrow().setScenario(Scenario.valueOf(result.path("scenario").asText()));
            session.setGuidanceResult(mapper.writeValueAsString(result));
            return result;
        } catch (Exception e) { throw new ResponseStatusException(BAD_GATEWAY, "Résultat IA invalide"); }
    }

    @Transactional
    public JsonNode guide(UUID id, Jwt jwt, GuidanceStart input) {
        var session = owned(id, jwt, true);
        if (session.getGuidanceResult() != null) return cached(session);
        return storeGuidance(session, guidance.start(id.toString(), input.message()));
    }

    @Transactional
    public JsonNode next(UUID id, Jwt jwt, GuidanceNext input) {
        var session = owned(id, jwt, true);
        if (session.getGuidanceResult() == null) throw new ResponseStatusException(CONFLICT);
        JsonNode current = cached(session);
        if (input.operationId().equals(session.getLastOperationId())) {
            if (!Objects.equals(input.answer(), session.getLastOperationAnswer())
                    || !Objects.equals(input.currentStep(), session.getLastOperationStep()))
                throw new ResponseStatusException(CONFLICT);
            return current;
        }
        if (answers.findBySessionIdAndOperationId(id, input.operationId()).isPresent()
                || current.path("finished").asBoolean() || current.path("current_step").asInt() != input.currentStep())
            throw new ResponseStatusException(CONFLICT);
        String question = current.path("question").asText("");
        if (question.isBlank() || question.length() > 500) throw new ResponseStatusException(CONFLICT);
        var result = guidance.next(id.toString(), input.currentStep(), input.operationId(), input.answer());
        var answer = new Reponse();
        answer.setSession(session);
        answer.setQuestion(question);
        answer.setAnswer(input.answer());
        answer.setOperationId(input.operationId());
        answers.save(answer);
        session.setLastOperationId(input.operationId());
        session.setLastOperationStep(input.currentStep());
        session.setLastOperationAnswer(input.answer());
        return storeGuidance(session, result);
    }

    @Transactional
    public Summary locate(UUID id, Jwt jwt, LocationUpdate location) {
        var session = owned(id, jwt, true);
        session.setLatitude(location.latitude());
        session.setLongitude(location.longitude());
        return summary(session);
    }

    private Summary summary(SessionUrgence s) {
        return new Summary(s.getId(),s.getStartedAt(),s.getEndedAt(),s.getStatus(),s.getLangue(),s.getLatitude(),s.getLongitude(),
            reports.findById(s.getId()).orElseThrow().getScenario());
    }

    @Transactional(readOnly=true)
    public List<Summary> history(Jwt jwt, int page) {
        if (page < 0 || page > 1000000) throw new ResponseStatusException(BAD_REQUEST);
        return sessions.findByOwnerIdOrderByStartedAtDesc(account(jwt),PageRequest.of(page,20))
            .stream().map(this::summary).toList();
    }

    @Transactional(readOnly=true)
    public Report bilan(UUID id, Jwt jwt) {
        return new Report(summary(owned(id,jwt,false)),
            answers.findBySessionIdOrderById(id).stream().map(Answer::new).toList());
    }

    @Transactional
    public Summary close(UUID id, Jwt jwt, Finish input) {
        var session = owned(id,jwt,true);
        session.setStatus(Status.CLOSED);
        session.setEndedAt(Instant.now());
        if (session.getGuidanceResult() == null) reports.findById(id).orElseThrow().setScenario(input.scenario());
        return summary(session);
    }
}
