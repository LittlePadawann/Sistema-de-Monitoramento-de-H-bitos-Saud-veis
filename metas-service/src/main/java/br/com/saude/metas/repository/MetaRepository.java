package br.com.saude.metas.repository;

import br.com.saude.metas.model.MetaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MetaRepository extends JpaRepository<MetaUsuario, Long> {
    Optional<MetaUsuario> findByUsuarioId(Long usuarioId);
}