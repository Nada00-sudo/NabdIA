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
public class AuthService {
    private final UtilisateurRepository accounts;
    private final com.nabdia.users.security.TokenService tokens;
    private final BCryptPasswordEncoder passwords;

    public Access register(Credentials input) {
        var user = new Utilisateur();
        user.setEmail(input.normalized());
        user.setPasswordHash(passwords.encode(input.password()));
        try {
            accounts.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(CONFLICT);
        }
        return tokens.issue(user.getId(),user.getRole().name());
    }

    public Access login(Credentials input) {
        var user = accounts.findByEmail(input.normalized())
            .filter(u -> passwords.matches(input.password(),u.getPasswordHash()))
            .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED));
        return tokens.issue(user.getId(),user.getRole().name());
    }
}
