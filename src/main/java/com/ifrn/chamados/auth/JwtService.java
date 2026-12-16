package com.ifrn.chamados.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Service;

import com.ifrn.chamados.auth.dto.LoginResponse;
import com.ifrn.chamados.users.Users;

@Service
@Profile("!legacy-requester")
public class JwtService {
    private final AccountDetailsService accounts;
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final long expiresIn;

    public JwtService(AccountDetailsService accounts, @Value("${JWT_SECRET}") String secret,
            @Value("${JWT_EXPIRATION_SECONDS}") long expiresIn) {
        if (expiresIn <= 0) {
            throw new IllegalArgumentException("JWT_EXPIRATION_SECONDS deve ser positivo.");
        }
        byte[] key = Base64.getDecoder().decode(secret);
        if (key.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET deve conter pelo menos 32 bytes codificados em Base64.");
        }
        SecretKey secretKey = new SecretKeySpec(key, "HmacSHA256");
        this.accounts = accounts;
        this.expiresIn = expiresIn;
        this.encoder = NimbusJwtEncoder.withSecretKey(secretKey).algorithm(MacAlgorithm.HS256).build();
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();
        JwtTimestampValidator timestamps = new JwtTimestampValidator(Duration.ZERO);
        timestamps.setAllowEmptyExpiryClaim(false);
        jwtDecoder.setJwtValidator(timestamps);
        this.decoder = jwtDecoder;
    }

    LoginResponse issue(Users user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .claim("role", user.getUserType().name())
                .claim("uid", user.getId())
                .claim("ver", user.getCredentialVersion())
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new LoginResponse(token, "Bearer", expiresIn);
    }

    JwtDecoder decoder() {
        return decoder;
    }

    AbstractAuthenticationToken authenticate(Jwt jwt) {
        String email = jwt.getSubject();
        Object id = jwt.getClaims().get("uid");
        Object version = jwt.getClaims().get("ver");
        Object role = jwt.getClaims().get("role");
        if (email == null || !(id instanceof Number userId) || !(version instanceof Number credentialVersion)) {
            throw invalidToken();
        }

        Users user;
        try {
            user = accounts.loadUserByUsername(email);
        } catch (UsernameNotFoundException exception) {
            throw invalidToken();
        }
        if (!user.isEnabled() || !email.equals(user.getEmail()) || userId.longValue() != user.getId()
                || credentialVersion.longValue() != user.getCredentialVersion() || !user.getUserType().name().equals(role)) {
            throw invalidToken();
        }

        return UsernamePasswordAuthenticationToken.authenticated(
                AuthenticatedUser.from(user), null, user.getAuthorities());
    }

    private InvalidBearerTokenException invalidToken() {
        return new InvalidBearerTokenException("Token inválido ou expirado.");
    }
}
