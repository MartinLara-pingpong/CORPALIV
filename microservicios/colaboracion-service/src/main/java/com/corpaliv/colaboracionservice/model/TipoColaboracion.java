package com.corpaliv.colaboracionservice.model;

public enum TipoColaboracion {
    VOLUNTARIADO,
    ALIANZA_EMPRESARIAL,
    DONACION;

    public static TipoColaboracion desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return VOLUNTARIADO;
        }
        return TipoColaboracion.valueOf(valor.trim().toUpperCase());
    }
}

