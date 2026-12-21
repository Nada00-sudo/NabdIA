package com.nabdia.users.security;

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
public class TokenService {
    private final JwtEncoder encoder;

    public Access issue(UUID subject, String role) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(7200);
        var claims = JwtClaimsSet.builder().subject(subject.toString()).issuer("nabdia-users")
            .issuedAt(now).expiresAt(expiry).claim("role",role).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new Access(encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue(),role,expiry);
    }

}
