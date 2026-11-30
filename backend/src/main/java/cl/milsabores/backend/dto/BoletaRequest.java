package cl.milsabores.backend.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDate;
import java.util.List;

public class BoletaRequest {

    @JsonAlias({"cliente"})
    private String clienteNombre;
    private String direccion;
    private String comuna;
    private LocalDate fechaEntrega;
    private String metodoPago;

    @JsonAlias({"items"})
    @NotEmpty(message = "La boleta debe incluir al menos un producto")
    private List<DetalleRequest> detalles;

    public static class DetalleRequest {
        private Long productoId;
        private String productoCodigo;
        private Integer cantidad;
        private String mensaje;

        public Long getProductoId() { return productoId; }
        public void setProductoId(Long productoId) { this.productoId = productoId; }

        public String getProductoCodigo() { return productoCodigo; }
        public void setProductoCodigo(String productoCodigo) { this.productoCodigo = productoCodigo; }

        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }

    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public List<DetalleRequest> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleRequest> detalles) { this.detalles = detalles; }
}
