package com.corpaliv.colaboracionservice.exception;

import org.springframework.http.HttpStatus;

public class RecursoNoEncontradoException extends CorpalivException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje, HttpStatus.NOT_FOUND, "RECURSO_NO_ENCONTRADO");
    }
}

