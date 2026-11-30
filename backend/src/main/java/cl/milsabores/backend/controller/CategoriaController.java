package cl.milsabores.backend.controller;

import cl.milsabores.backend.model.Categoria;
import cl.milsabores.backend.repository.CategoriaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "CRUD de categorías de productos")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    @Operation(summary = "Listar categorías", description = "Retorna todas las categorías disponibles.")
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(categoriaRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID")
    public ResponseEntity<Categoria> obtenerPorId(@PathVariable Long id) {
        Categoria cat = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        return ResponseEntity.ok(cat);
    }

    @PostMapping
    @Operation(summary = "Crear categoría (Solo ADMIN)")
    public ResponseEntity<Categoria> crear(@RequestBody Categoria request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la categoría es obligatorio");
        }
        if (categoriaRepository.existsByNombreIgnoreCase(request.getNombre().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoría con ese nombre");
        }
        Categoria nueva = new Categoria(request.getNombre().trim(), request.getDescripcion());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaRepository.save(nueva));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría (Solo ADMIN)")
    public ResponseEntity<Categoria> actualizar(@PathVariable Long id, @RequestBody Categoria request) {
        Categoria cat = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        if (request.getNombre() != null && !request.getNombre().isBlank()) {
            cat.setNombre(request.getNombre().trim());
        }
        if (request.getDescripcion() != null) {
            cat.setDescripcion(request.getDescripcion());
        }
        return ResponseEntity.ok(categoriaRepository.save(cat));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría (Solo ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Categoria cat = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        categoriaRepository.delete(cat);
        return ResponseEntity.noContent().build();
    }
}
