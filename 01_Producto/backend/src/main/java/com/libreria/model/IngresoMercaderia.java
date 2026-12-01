package com.libreria.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ingreso_mercaderia")
public class IngresoMercaderia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime fechaIngreso;
    @Column(nullable = false, length = 100)
    private String proveedor;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @Column(nullable = false)
    private int cantidad;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costoUnitario;
    @Column(nullable = false, precision = 22, scale = 2)
    private BigDecimal costoTotal;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id")
    private Usuario administrador;

    protected IngresoMercaderia() {}

    public IngresoMercaderia(LocalDateTime fechaIngreso, String proveedor, Producto producto,
                            int cantidad, BigDecimal costoUnitario, Usuario administrador) {
        this.fechaIngreso = fechaIngreso;
        this.proveedor = proveedor;
        this.producto = producto;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
        this.costoTotal = costoUnitario.multiply(BigDecimal.valueOf(cantidad));
        this.administrador = administrador;
    }

    public Long getId() { return id; }
    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public String getProveedor() { return proveedor; }
    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public BigDecimal getCostoTotal() { return costoTotal; }
    public Usuario getAdministrador() { return administrador; }
}
