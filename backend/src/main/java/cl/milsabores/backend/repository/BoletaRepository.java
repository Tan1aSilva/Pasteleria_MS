package cl.milsabores.backend.repository;

import cl.milsabores.backend.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    List<Boleta> findAllByOrderByFechaDesc();
    Optional<Boleta> findByCodigoIgnoreCase(String codigo);
}
