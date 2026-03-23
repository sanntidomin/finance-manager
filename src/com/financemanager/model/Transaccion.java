package src.com.financemanager.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaccion {
    private Long id;
    private Long usuarioId;
    private Long categoriaId;
    private BigDecimal monto;
    private String descripcion;
    private LocalDate fecha;
    private String tipo;
    
    public Transaccion(Long usuarioId, Long categoriaId, BigDecimal monto, 
                       String descripcion, LocalDate fecha, String tipo) {
        this.usuarioId = usuarioId;
        this.categoriaId = categoriaId;
        this.monto = monto;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.tipo = tipo;
    }
    
    // Getters
    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public Long getCategoriaId() { return categoriaId; }
    public BigDecimal getMonto() { return monto; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFecha() { return fecha; }
    public String getTipo() { return tipo; }
    
    // Setters
    public void setId(Long id) { this.id = id; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}