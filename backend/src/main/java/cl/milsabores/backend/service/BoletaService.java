package cl.milsabores.backend.service;

import cl.milsabores.backend.dto.BoletaRequest;
import cl.milsabores.backend.dto.SeguimientoResponse;
import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.BoletaRepository;
import cl.milsabores.backend.repository.ProductoRepository;
import cl.milsabores.backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Set;

@Service
public class BoletaService {

    private static final int COSTO_ENVIO = 3000;
    private static final Set<String> ESTADOS_VALIDOS = Set.of("Preparando", "En Camino", "Entregado");

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public BoletaService(BoletaRepository boletaRepository, ProductoRepository productoRepository, UsuarioRepository usuarioRepository) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Boleta> listarSegunRol(Usuario usuarioActual) {
        if (usuarioActual.getRol() == Rol.ADMIN || usuarioActual.getRol() == Rol.VENDEDOR) {
            return boletaRepository.findAllByOrderByFechaDesc();
        }
        return boletaRepository.findByUsuarioIdOrderByFechaDesc(usuarioActual.getId());
    }

    public Boleta obtenerPorId(Long id, Usuario usuarioActual) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));

        boolean esStaff = usuarioActual.getRol() == Rol.ADMIN || usuarioActual.getRol() == Rol.VENDEDOR;
        if (!esStaff && !boleta.getUsuario().getId().equals(usuarioActual.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para ver esta boleta");
        }
        return boleta;
    }

    public SeguimientoResponse consultarSeguimiento(String codigo) {
        Boleta boleta = boletaRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Código de envío no encontrado"));
        return new SeguimientoResponse(boleta.getCodigo(), boleta.getEstado(), boleta.getFechaEntrega(), boleta.getComuna());
    }

    @Transactional
    public Boleta crearBoleta(BoletaRequest req, Usuario usuarioAuth) {
        Usuario usuario = usuarioRepository.findById(usuarioAuth.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setClienteNombre(req.getClienteNombre() != null && !req.getClienteNombre().isBlank()
                ? req.getClienteNombre().trim() : usuario.getNombre());
        boleta.setDireccion(req.getDireccion() != null ? req.getDireccion().trim() : usuario.getDireccion());
        boleta.setComuna(req.getComuna() != null ? req.getComuna().trim() : "Santiago");
        boleta.setFecha(LocalDateTime.now());
        boleta.setFechaEntrega(req.getFechaEntrega() != null ? req.getFechaEntrega() : LocalDate.now().plusDays(2));
        boleta.setMetodoPago(req.getMetodoPago() != null ? req.getMetodoPago() : "webpay");
        boleta.setEstado("Preparando");

        int subtotal = 0;
        int mayorPrecioTorta = 0;

        for (BoletaRequest.DetalleRequest item : req.getDetalles()) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a 0");
            }

            Producto producto;
            if (item.getProductoId() != null) {
                producto = productoRepository.findById(item.getProductoId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: ID " + item.getProductoId()));
            } else if (item.getProductoCodigo() != null) {
                producto = productoRepository.findByCodigoIgnoreCase(item.getProductoCodigo())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + item.getProductoCodigo()));
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada detalle debe incluir productoId o productoCodigo");
            }

            if (producto.getStock() < item.getCantidad()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock insuficiente para " + producto.getNombre());
            }

            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            int lineaSubtotal = producto.getPrecio() * item.getCantidad();
            subtotal += lineaSubtotal;

            if (producto.getNombre().toLowerCase().contains("torta") && producto.getPrecio() > mayorPrecioTorta) {
                mayorPrecioTorta = producto.getPrecio();
            }

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(lineaSubtotal);
            detalle.setMensaje(item.getMensaje() != null ? item.getMensaje().trim() : "");
            boleta.addDetalle(detalle);
        }

        // Regla 1: Torta gratis estudiante Duoc en cumpleaños (1 vez al año)
        int tortaGratis = 0;
        if (tieneTortaGratis(usuario) && mayorPrecioTorta > 0) {
            tortaGratis = mayorPrecioTorta;
            usuario.setTortaGratisAnio(LocalDate.now().getYear());
            usuarioRepository.save(usuario);
        }

        // Regla 2: 50% mayores de 50 años o 10% FELICES50 (no acumulables)
        int porcentaje = 0;
        if (calcularEdad(usuario.getFechaNacimiento()) >= 50) {
            porcentaje = 50;
        } else if ("FELICES50".equalsIgnoreCase(usuario.getCodigo())) {
            porcentaje = 10;
        }

        int descuento = (int) Math.round((subtotal - tortaGratis) * (porcentaje / 100.0));
        int envio = subtotal > 0 ? COSTO_ENVIO : 0;
        int total = Math.max(0, subtotal - tortaGratis - descuento + envio);

        boleta.setSubtotal(subtotal);
        boleta.setTortaGratis(tortaGratis);
        boleta.setDescuento(descuento);
        boleta.setEnvio(envio);
        boleta.setTotal(total);

        Boleta guardada = boletaRepository.save(boleta);
        guardada.setCodigo("PED-" + (1000 + guardada.getId()));
        return boletaRepository.save(guardada);
    }

    public Boleta actualizarEstado(Long id, String nuevoEstado) {
        if (nuevoEstado == null || !ESTADOS_VALIDOS.contains(nuevoEstado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido. Use: Preparando, En Camino o Entregado");
        }
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));
        boleta.setEstado(nuevoEstado);
        return boletaRepository.save(boleta);
    }

    public Boleta actualizarFechaEntrega(Long id, LocalDate nuevaFecha, Usuario usuarioActual) {
        Boleta boleta = obtenerPorId(id, usuarioActual);
        if ("Entregado".equalsIgnoreCase(boleta.getEstado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede cambiar la fecha de un pedido ya entregado");
        }
        boleta.setFechaEntrega(nuevaFecha);
        return boletaRepository.save(boleta);
    }

    public void eliminar(Long id) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));
        boletaRepository.delete(boleta);
    }

    private int calcularEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) return 0;
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    private boolean tieneTortaGratis(Usuario usuario) {
        if (usuario.getEmail() == null || !usuario.getEmail().toLowerCase().endsWith("@duocuc.cl")) return false;
        if (usuario.getFechaNacimiento() == null) return false;
        LocalDate hoy = LocalDate.now();
        boolean esCumple = hoy.getDayOfMonth() == usuario.getFechaNacimiento().getDayOfMonth()
                && hoy.getMonth() == usuario.getFechaNacimiento().getMonth();
        boolean noUsadaEsteAnio = usuario.getTortaGratisAnio() == null || usuario.getTortaGratisAnio() != hoy.getYear();
        return esCumple && noUsadaEsteAnio;
    }
}
