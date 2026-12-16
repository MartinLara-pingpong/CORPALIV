package com.corpaliv.colaboracionservice.exception;

import org.springframework.http.HttpStatus;

public abstract class CorpalivException extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;

    protected CorpalivException(String mensaje, HttpStatus estado, String codigo) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public String getCodigo() {
        return codigo;
    }
}

