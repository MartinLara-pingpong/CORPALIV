package com.corpaliv.colaboracionservice.model;

public enum EstadoSolicitud {
    PENDIENTE,
    EN_REVISION,
    APROBADA,
    RECHAZADA;

    public static EstadoSolicitud desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return PENDIENTE;
        }
        return EstadoSolicitud.valueOf(valor.trim().toUpperCase());
    }
}

