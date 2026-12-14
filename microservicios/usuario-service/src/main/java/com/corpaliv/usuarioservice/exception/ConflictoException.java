package com.corpaliv.usuarioservice.exception;

import org.springframework.http.HttpStatus;

public class ConflictoException extends CorpalivException {

    public ConflictoException(String mensaje) {
        super(mensaje, HttpStatus.CONFLICT, "CONFLICTO_DATOS");
    }
}

