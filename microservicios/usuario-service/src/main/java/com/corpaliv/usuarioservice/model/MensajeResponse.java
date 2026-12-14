package com.corpaliv.usuarioservice.model;

public class MensajeResponse {

    private String mensaje;
    private Integer expiraEnMinutos;

    public MensajeResponse() {
    }

    public MensajeResponse(String mensaje, Integer expiraEnMinutos) {
        this.mensaje = mensaje;
        this.expiraEnMinutos = expiraEnMinutos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Integer getExpiraEnMinutos() {
        return expiraEnMinutos;
    }
}

