package br.com.joaocastro.usuario.business;

import br.com.joaocastro.usuario.controllers.dto.UsuarioDTO;
import br.com.joaocastro.usuario.exceptions.ConflictExpection;
import br.com.joaocastro.usuario.exceptions.ResourceNotFoundException;
import br.com.joaocastro.usuario.infra.entity.Usuario;
import br.com.joaocastro.usuario.infra.reporitory.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public Usuario salvarUsuario(Usuario usuario) {
        emailExiste(usuario.getEmail());
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return usuarioRepository.save(usuario);
    }

    public void emailExiste(String email) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictExpection("Email já cadastrado: " + email);
        }
    }

    public boolean verificarEmailExistente(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public Usuario buscarUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Email não encontrado: " + email));
    }

    @Transactional
    public void deletarUsuarioPorEmail(String email) {
        Usuario usuario = buscarUsuarioPorEmail(email);
        usuarioRepository.delete(usuario);
    }

    public Usuario atualizarUsuarioPorEmail(String email, UsuarioDTO usuarioDTO) {
        Usuario usuario = buscarUsuarioPorEmail(email);

        if (usuarioDTO.getEmail() != null && !usuarioDTO.getEmail().equals(usuario.getEmail())) {
            emailExiste(usuarioDTO.getEmail());
            usuario.setEmail(usuarioDTO.getEmail());
        }
        if (usuarioDTO.getNome() != null) {
            usuario.setNome(usuarioDTO.getNome());
        }
        if (usuarioDTO.getSenha() != null && !usuarioDTO.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
        }

        return usuarioRepository.save(usuario);
    }
}
