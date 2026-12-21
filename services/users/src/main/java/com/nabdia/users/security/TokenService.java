package com.nabdia.users.security;

import com.nabdia.users.dto.Access;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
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
