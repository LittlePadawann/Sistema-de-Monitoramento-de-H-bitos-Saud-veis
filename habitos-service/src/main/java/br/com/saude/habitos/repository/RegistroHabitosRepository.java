package br.com.saude.habitos.repository;

import br.com.saude.habitos.model.RegistroHabitos;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistroHabitosRepository extends JpaRepository<RegistroHabitos, Long> {
    List<RegistroHabitos> findByUsuarioId(Long usuarioId);
}