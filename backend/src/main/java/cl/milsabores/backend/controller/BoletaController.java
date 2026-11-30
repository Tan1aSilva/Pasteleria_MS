package cl.milsabores.backend.controller;

import cl.milsabores.backend.dto.BoletaRequest;
import cl.milsabores.backend.dto.SeguimientoResponse;
import cl.milsabores.backend.model.Boleta;
import cl.milsabores.backend.model.Rol;
import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.repository.BoletaRepository;
import cl.milsabores.backend.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas y Órdenes", description = "Gestión de ventas, cálculo de descuentos y seguimiento de envíos")
public class BoletaController {

    private final BoletaService boletaService;
    private final BoletaRepository boletaRepository;

    public BoletaController(BoletaService boletaService, BoletaRepository boletaRepository) {
        this.boletaService = boletaService;
        this.boletaRepository = boletaRepository;
    }

    @GetMapping
    @Operation(summary = "Listar boletas", description = "ADMIN y VENDEDOR ven todas las boletas; CLIENTE solo ve sus propias órdenes.")
    public ResponseEntity<List<Boleta>> listar(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(boletaService.listarSegunRol(usuario));
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar boletas de un usuario", description = "Obtiene el historial de boletas de un usuario específico.")
    public ResponseEntity<List<Boleta>> listarPorUsuario(@PathVariable Long usuarioId,
                                                         @AuthenticationPrincipal Usuario usuario) {
        if (!usuario.getId().equals(usuarioId) && usuario.getRol() == Rol.CLIENTE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permisos para ver pedidos de otro usuario");
        }
        return ResponseEntity.ok(boletaRepository.findByUsuarioIdOrderByFechaDesc(usuarioId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de boleta", description = "Obtiene el detalle completo de productos y montos de una boleta.")
    public ResponseEntity<Boleta> obtenerDetalle(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(boletaService.obtenerPorId(id, usuario));
    }

    @GetMapping("/seguimiento/{codigo}")
    @Operation(summary = "Seguimiento público de envío", description = "Consulta el estado y fecha de entrega de un pedido mediante su código (ej: PED-1001).")
    public ResponseEntity<SeguimientoResponse> seguimiento(@PathVariable String codigo) {
        return ResponseEntity.ok(boletaService.consultarSeguimiento(codigo));
    }

    @PostMapping
    @Operation(summary = "Crear boleta / finalizar compra", description = "Calcula automáticamente descuentos (50%, FELICES50, torta gratis Duoc), descuenta stock y registra la boleta.")
    public ResponseEntity<Boleta> crear(@Valid @RequestBody BoletaRequest request, @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.crearBoleta(request, usuario));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de envío (ADMIN y VENDEDOR)", description = "Cambia el estado entre Preparando, En Camino y Entregado.")
    public ResponseEntity<Boleta> actualizarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(boletaService.actualizarEstado(id, body.get("estado")));
    }

    @PatchMapping("/{id}/fecha-entrega")
    @Operation(summary = "Cambiar fecha de entrega", description = "Permite al cliente dueño del pedido o al ADMIN reprogramar la fecha de entrega.")
    public ResponseEntity<Boleta> actualizarFecha(@PathVariable Long id, @RequestBody Map<String, String> body,
                                                  @AuthenticationPrincipal Usuario usuario) {
        LocalDate nuevaFecha = LocalDate.parse(body.get("fechaEntrega"));
        return ResponseEntity.ok(boletaService.actualizarFechaEntrega(id, nuevaFecha, usuario));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar boleta (Solo ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
