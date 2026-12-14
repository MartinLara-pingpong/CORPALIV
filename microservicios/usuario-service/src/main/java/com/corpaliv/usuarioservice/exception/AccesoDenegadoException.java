package com.corpaliv.usuarioservice.exception;

import org.springframework.http.HttpStatus;

public class AccesoDenegadoException extends CorpalivException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje, HttpStatus.FORBIDDEN, "ACCESO_DENEGADO");
    }
}

