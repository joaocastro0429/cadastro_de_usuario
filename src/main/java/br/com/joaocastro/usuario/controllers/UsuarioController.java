package br.com.joaocastro.usuario.controllers;

import br.com.joaocastro.usuario.business.UsuarioService;
import br.com.joaocastro.usuario.controllers.dto.LoginRequest;
import br.com.joaocastro.usuario.controllers.dto.UsuarioDTO;
import br.com.joaocastro.usuario.infra.entity.Usuario;
import br.com.joaocastro.usuario.infra.security.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuario")
@RequiredArgsConstructor
@Tag(name = "Usuários")
public class UsuarioController {
    private final UsuarioService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping
    @Operation(summary = "Cadastrar usuário")
    public ResponseEntity<Usuario> salvaUsuario(@Valid @RequestBody Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.salvarUsuario(usuario));
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar e gerar token JWT")
    public String login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.senha())
        );
        return "Bearer " + jwtUtil.generateToken(authentication.getName());
    }

    @GetMapping("/{email}")
    @Operation(summary = "Buscar usuário por e-mail")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Usuario> buscarUsuarioPorEmail(
            @PathVariable("email") String email, Authentication authentication) {
        validarAcessoAoProprioUsuario(email, authentication);
        return ResponseEntity.ok(userService.buscarUsuarioPorEmail(email));
    }

    @DeleteMapping("/{email}")
    @Operation(summary = "Excluir usuário por e-mail")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deletaUsuarioPorEmail(
            @PathVariable("email") String email, Authentication authentication) {
        validarAcessoAoProprioUsuario(email, authentication);
        userService.deletarUsuarioPorEmail(email);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{email}")
    @Operation(summary = "Atualizar usuário por e-mail")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Usuario> atualizarUsuarioPorEmail(
            @PathVariable("email") String email,
            @Valid @RequestBody UsuarioDTO usuarioDTO,
            Authentication authentication) {
        validarAcessoAoProprioUsuario(email, authentication);
        return ResponseEntity.ok(userService.atualizarUsuarioPorEmail(email, usuarioDTO));
    }

    private void validarAcessoAoProprioUsuario(String email, Authentication authentication) {
        if (authentication == null || !email.equalsIgnoreCase(authentication.getName())) {
            throw new AccessDeniedException("Você não tem permissão para acessar este usuário.");
        }
    }
}
