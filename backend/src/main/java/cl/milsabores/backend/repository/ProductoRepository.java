package cl.milsabores.backend.repository;

import cl.milsabores.backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigoIgnoreCase(String codigo);
    List<Producto> findByCategoriaId(Long categoriaId);
}
