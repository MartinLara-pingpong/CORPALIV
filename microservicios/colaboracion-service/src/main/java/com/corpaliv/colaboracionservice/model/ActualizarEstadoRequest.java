package com.corpaliv.colaboracionservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ActualizarEstadoRequest {

    @NotBlank(message = "El estado es obligatorio.")
    private String estado;

    @Size(max = 500, message = "El comentario de gestión no puede superar los 500 caracteres.")
    private String comentarioGestion;

    public ActualizarEstadoRequest() {
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getComentarioGestion() {
        return comentarioGestion;
    }

    public void setComentarioGestion(String comentarioGestion) {
        this.comentarioGestion = comentarioGestion;
    }
}

