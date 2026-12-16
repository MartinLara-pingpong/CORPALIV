package com.corpaliv.usuarioservice.exception;

import org.springframework.http.HttpStatus;

public class CredencialesInvalidasException extends CorpalivException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje, HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS");
    }
}

