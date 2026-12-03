package br.com.joaocastro.usuario.infra.security.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil("chave-de-teste-com-mais-de-32-caracteres");

    @Test
    void deveGerarTokenEValidarUsuario() {
        String token = jwtUtil.generateToken("usuario@exemplo.com");

        assertTrue(jwtUtil.validateToken(token, "usuario@exemplo.com"));
        assertEquals("usuario@exemplo.com", jwtUtil.extractUsername(token));
    }

    @Test
    void naoDeveValidarTokenParaOutroUsuario() {
        String token = jwtUtil.generateToken("usuario@exemplo.com");

        assertFalse(jwtUtil.validateToken(token, "outro@exemplo.com"));
    }

    @Test
    void deveRejeitarTokenInvalido() {
        assertThrows(JWTVerificationException.class,
                () -> jwtUtil.extractUsername("token-invalido"));
    }
}
