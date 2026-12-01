package com.libreria.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 30, nullable = false, unique = true)
    private String codigo;
    @Column(length = 150, nullable = false)
    private String titulo;
    @Column(length = 100)
    private String autor;
    @Column(length = 100)
    private String editorial;
    @Column(length = 50, nullable = false)
    private String categoria;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal precio;
    @Column(nullable = false)
    private int stockFisico;
    @Column(nullable = false)
    private int stockMinimo;
    @Column(nullable = false)
    private boolean activo = true;

    protected Producto() {}

    public Producto(String codigo, String titulo, String autor, String editorial, String categoria,
                    BigDecimal precio, int stockFisico, int stockMinimo) {
        actualizar(codigo, titulo, autor, editorial, categoria, precio, stockMinimo);
        this.stockFisico = stockFisico;
    }

    public void actualizar(String codigo, String titulo, String autor, String editorial,
                           String categoria, BigDecimal precio, int stockMinimo) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.categoria = categoria;
        this.precio = precio;
        this.stockMinimo = stockMinimo;
    }

    public void darDeBaja() { activo = false; }
    public void descontar(int cantidad) { stockFisico -= cantidad; }
    public void incrementar(int cantidad) { stockFisico = Math.addExact(stockFisico, cantidad); }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getEditorial() { return editorial; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecio() { return precio; }
    public int getStockFisico() { return stockFisico; }
    public int getStockMinimo() { return stockMinimo; }
    public boolean isActivo() { return activo; }
}
