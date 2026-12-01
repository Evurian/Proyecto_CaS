package com.libreria.service;

import org.springframework.http.HttpStatus;

public class ReglaNegocio extends RuntimeException {
    private final HttpStatus estado;
    private final String codigo;

    private ReglaNegocio(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public static ReglaNegocio invalida(String codigo, String mensaje) {
        return new ReglaNegocio(HttpStatus.BAD_REQUEST, codigo, mensaje);
    }

    public static ReglaNegocio conflicto(String codigo, String mensaje) {
        return new ReglaNegocio(HttpStatus.CONFLICT, codigo, mensaje);
    }

    public static ReglaNegocio ausente(String mensaje) {
        return new ReglaNegocio(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }

    public HttpStatus estado() { return estado; }
    public String codigo() { return codigo; }
}
