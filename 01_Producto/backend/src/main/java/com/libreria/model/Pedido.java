package com.libreria.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaConfirmacion;
    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado = EstadoPedido.REGISTRADO;
    @Column(nullable = false, precision = 22, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;
    private String motivoRechazo;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registrado_por")
    private Usuario registradoPor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private Usuario administrador;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.PERSIST)
    @OrderBy("id ASC")
    private List<DetallePedido> detalles = new ArrayList<>();

    protected Pedido() {}

    public Pedido(Usuario registradoPor, LocalDateTime fechaRegistro) {
        this.registradoPor = registradoPor;
        this.fechaRegistro = fechaRegistro;
        this.fechaActualizacion = fechaRegistro;
    }

    public void agregar(Producto producto, int cantidad) {
        var detalle = new DetallePedido(this, producto, cantidad);
        detalles.add(detalle);
        total = total.add(detalle.getSubtotal());
    }

    public void transicion(EstadoPedido destino, Usuario administrador, LocalDateTime fecha, String motivo) {
        estado = destino;
        this.administrador = administrador;
        fechaActualizacion = fecha;
        if (destino == EstadoPedido.CONFIRMADO) fechaConfirmacion = fecha;
        if (destino == EstadoPedido.RECHAZADO) motivoRechazo = motivo;
    }

    public Long getId() { return id; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public LocalDateTime getFechaConfirmacion() { return fechaConfirmacion; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public EstadoPedido getEstado() { return estado; }
    public BigDecimal getTotal() { return total; }
    public String getMotivoRechazo() { return motivoRechazo; }
    public Usuario getRegistradoPor() { return registradoPor; }
    public Usuario getAdministrador() { return administrador; }
    public List<DetallePedido> getDetalles() { return detalles; }
}
