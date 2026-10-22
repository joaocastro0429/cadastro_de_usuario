package br.com.joaocastro.usuario.infra.security.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtUtil {
    private final Algorithm algorithm;

    public JwtUtil(@Value("${jwt.secret:}") String secret) {
        if (secret.isBlank()) {
            // Chave temporária de desenvolvimento: reiniciar invalida os tokens.
            byte[] key = new byte[32];
            new java.security.SecureRandom().nextBytes(key);
            this.algorithm = Algorithm.HMAC256(key);
        } else {
            if (secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
                throw new IllegalArgumentException("jwt.secret deve ter pelo menos 32 bytes");
            }
            this.algorithm = Algorithm.HMAC256(secret);
        }
    }

    public String generateToken(String username) {
        Instant now = Instant.now();
        return JWT.create().withSubject(username).withIssuedAt(now)
                .withExpiresAt(now.plusSeconds(3600)).sign(algorithm);
    }

    public DecodedJWT extractClaims(String token) {
        return JWT.require(algorithm).build().verify(token);
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenExpired(String token) {
        try {
            return !extractClaims(token).getExpiresAtAsInstant().isAfter(Instant.now());
        } catch (com.auth0.jwt.exceptions.TokenExpiredException e) {
            return true;
        }
    }

    public boolean validateToken(String token, String username) {
        return username != null && username.equals(extractUsername(token))
                && !isTokenExpired(token);
    }
}
