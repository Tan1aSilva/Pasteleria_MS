package cl.milsabores.backend.controller;

import cl.milsabores.backend.model.Boleta;
import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.repository.BoletaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/v1/envios")
public class EnvioController {
    private final BoletaRepository repo;
    public EnvioController(BoletaRepository repo) { this.repo = repo; }

    private Map<String, Object> mapear(Boleta b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", b.getId());
        m.put("boletaId", b.getId());
        m.put("usuarioId", b.getUsuario() != null ? b.getUsuario().getId() : null);
        m.put("codigo", b.getCodigo() != null ? b.getCodigo() : "BOL-" + b.getId());
        m.put("direccion", b.getDireccion() != null ? b.getDireccion() : "Sin direccion");
        m.put("comuna", b.getComuna() != null ? b.getComuna() : "");
        m.put("fechaEntrega", b.getFechaEntrega() != null ? b.getFechaEntrega().toString() : "");
        m.put("estado", b.getEstado() != null ? b.getEstado() : "Preparando");
        return m;
    }
    @GetMapping
    public ResponseEntity<Object> listar() {
        var lista = repo.findAllByOrderByFechaDesc().stream().map(this::mapear).toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<Object> actualizar(@RequestBody Map<String, Object> body, @AuthenticationPrincipal Usuario auth) {
        if (auth == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autorizado");
        Optional<Boleta> opt = Optional.empty();
        if (body.get("boletaId") != null) {
            try { opt = repo.findById(Long.valueOf(body.get("boletaId").toString())); } catch (Exception ignored) {}
        }
        if (opt.isEmpty() && body.get("codigo") != null) {
            String cod = body.get("codigo").toString().trim();
            if (!cod.isBlank()) opt = repo.findByCodigoIgnoreCase(cod);
        }
        Boleta b = opt.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        String rol = String.valueOf(auth.getRol()).toUpperCase();
        boolean op = rol.contains("ADMIN") || rol.contains("VENDEDOR");
        boolean dueno = b.getUsuario() != null && b.getUsuario().getId().equals(auth.getId());
        if (!op && !dueno) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sin permisos");
        if (body.get("estado") != null) {
            String est = body.get("estado").toString().trim();
            if (!est.isBlank() && !est.equals(b.getEstado())) {
                if (!op) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo ADMIN o VENDEDOR");
                b.setEstado(est);
            }
        }
        if (body.get("fechaEntrega") != null) {
            String f = body.get("fechaEntrega").toString().trim();
            if (!f.isBlank()) {
                try { b.setFechaEntrega(LocalDate.parse(f)); }
                catch (Exception e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha invalida"); }
            }
        }
        return ResponseEntity.ok(mapear(repo.save(b)));
    }
}
