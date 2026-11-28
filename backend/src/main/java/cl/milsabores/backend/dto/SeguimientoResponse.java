package cl.milsabores.backend.dto;

import java.time.LocalDate;

public class SeguimientoResponse {
    private String codigo;
    private String estado;
    private LocalDate fechaEntrega;
    private String comuna;

    public SeguimientoResponse(String codigo, String estado, LocalDate fechaEntrega, String comuna) {
        this.codigo = codigo;
        this.estado = estado;
        this.fechaEntrega = fechaEntrega;
        this.comuna = comuna;
    }

    public String getCodigo() { return codigo; }
    public String getEstado() { return estado; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public String getComuna() { return comuna; }
}
