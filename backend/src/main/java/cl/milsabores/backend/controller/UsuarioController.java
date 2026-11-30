package cl.milsabores.backend.controller;

import cl.milsabores.backend.dto.PerfilUpdateRequest;
import cl.milsabores.backend.model.Rol;
import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gestión de perfiles y administración de usuarios (Solo ADMIN)")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios (Solo ADMIN)")
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID (Solo ADMIN)")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return ResponseEntity.ok(u);
    }

    @PutMapping("/perfil")
    @Operation(summary = "Actualizar perfil propio", description = "Permite al usuario autenticado modificar nombre, teléfono, dirección y sabor favorito.")
    public ResponseEntity<Usuario> actualizarPerfil(@RequestBody PerfilUpdateRequest req,
                                                    @AuthenticationPrincipal Usuario usuarioAuth) {
        Usuario u = usuarioRepository.findById(usuarioAuth.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (req.getNombre() != null && !req.getNombre().isBlank()) u.setNombre(req.getNombre().trim());
        if (req.getTelefono() != null) u.setTelefono(req.getTelefono().trim());
        if (req.getDireccion() != null) u.setDireccion(req.getDireccion().trim());
        if (req.getPreferencia() != null) u.setPreferencia(req.getPreferencia().trim());

        return ResponseEntity.ok(usuarioRepository.save(u));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar perfil por ID", description = "Permite al usuario autenticado actualizar su propio perfil o al ADMIN editar datos básicos.")
    public ResponseEntity<Usuario> actualizarPorId(@PathVariable Long id,
                                                   @RequestBody Map<String, Object> body,
                                                   @AuthenticationPrincipal Usuario usuarioAuth) {
        if (!usuarioAuth.getId().equals(id) && usuarioAuth.getRol() != Rol.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permisos para modificar otro usuario");
        }

        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (body.get("nombre") != null) {
            String nombre = body.get("nombre").toString().trim();
            if (!nombre.isBlank()) u.setNombre(nombre);
        }
        if (body.get("telefono") != null) {
            u.setTelefono(body.get("telefono").toString().trim());
        }
        if (body.get("direccion") != null) {
            u.setDireccion(body.get("direccion").toString().trim());
        }
        if (body.get("preferencia") != null) {
            u.setPreferencia(body.get("preferencia").toString().trim());
        }
        if (body.get("tortaGratisAnio") instanceof Number) {
            u.setTortaGratisAnio(((Number) body.get("tortaGratisAnio")).intValue());
        }

        return ResponseEntity.ok(usuarioRepository.save(u));
    }

    @PutMapping("/{id}/rol")
    @Operation(summary = "Cambiar rol de usuario (Solo ADMIN)")
    public ResponseEntity<Usuario> cambiarRol(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        try {
            Rol nuevoRol = Rol.valueOf(body.get("rol").toUpperCase());
            u.setRol(nuevoRol);
            return ResponseEntity.ok(usuarioRepository.save(u));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol inválido. Use: ADMIN, VENDEDOR o CLIENTE");
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario (Solo ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuarioRepository.delete(u);
        return ResponseEntity.noContent().build();
    }
}
