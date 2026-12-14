package com.corpaliv.colaboracionservice.exception;

import org.springframework.http.HttpStatus;

public class DatosInvalidosException extends CorpalivException {

    public DatosInvalidosException(String mensaje) {
        super(mensaje, HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS");
    }
}

