package br.com.joaocastro.usuario.infra.reporitory;

import br.com.joaocastro.usuario.infra.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelefoneRepository extends JpaRepository<Usuario, Long> {
}
