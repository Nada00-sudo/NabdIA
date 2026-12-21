package com.nabdia.users.service;

import com.nabdia.users.dto.*;
import com.nabdia.users.entity.*;
import com.nabdia.users.repository.*;
import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;


@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class SessionService {
    private final UtilisateurRepository accounts;
    private final SessionUrgenceRepository sessions;
    private final ReponseRepository answers;
    private final BilanRepository reports;
    private final com.nabdia.users.security.TokenService tokens;
    private final EntityManager em;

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
        response.setSession(owned(id,jwt,true));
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
        reports.findById(id).orElseThrow().setScenario(input.scenario());
        return summary(session);
    }
}
