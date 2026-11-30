package cl.milsabores.backend.service;

import cl.milsabores.backend.dto.ProductoRequest;
import cl.milsabores.backend.model.Categoria;
import cl.milsabores.backend.model.Producto;
import cl.milsabores.backend.repository.CategoriaRepository;
import cl.milsabores.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Producto crear(ProductoRequest req) {
        Long catId = req.resolveCategoriaId();
        if (catId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar una categoría válida");
        }
        Categoria categoria = categoriaRepository.findById(catId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));

        Producto p = new Producto();
        p.setCodigo(req.getCodigo() != null && !req.getCodigo().isBlank()
                ? req.getCodigo().trim().toUpperCase()
                : "PROD-" + System.currentTimeMillis() % 100000);
        p.setNombre(req.getNombre().trim());
        p.setForma(req.getForma() != null ? req.getForma() : "Circular");
        p.setTamano(req.getTamano() != null ? req.getTamano() : "Mediano");
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());
        p.setImagen(req.getImagen() != null ? req.getImagen() : "");
        p.setDescripcion(req.getDescripcion() != null ? req.getDescripcion() : "");
        p.setHistoria(req.getHistoria() != null ? req.getHistoria() : "");
        p.setCategoria(categoria);

        return productoRepository.save(p);
    }

    public Producto actualizar(Long id, ProductoRequest req) {
        Producto existente = obtenerPorId(id);

        Long catId = req.resolveCategoriaId();
        if (catId != null) {
            Categoria categoria = categoriaRepository.findById(catId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
            existente.setCategoria(categoria);
        }

        existente.setNombre(req.getNombre().trim());
        existente.setPrecio(req.getPrecio());
        existente.setStock(req.getStock());
        if (req.getDescripcion() != null) existente.setDescripcion(req.getDescripcion());
        if (req.getImagen() != null) existente.setImagen(req.getImagen());
        if (req.getForma() != null) existente.setForma(req.getForma());
        if (req.getTamano() != null) existente.setTamano(req.getTamano());
        if (req.getHistoria() != null) existente.setHistoria(req.getHistoria());

        return productoRepository.save(existente);
    }

    public void eliminar(Long id) {
        Producto existente = obtenerPorId(id);
        productoRepository.delete(existente);
    }
}
