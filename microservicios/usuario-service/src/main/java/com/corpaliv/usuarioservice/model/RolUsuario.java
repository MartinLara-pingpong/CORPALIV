package com.corpaliv.usuarioservice.model;

public enum RolUsuario {
    DONANTE,
    ENCARGADO_EMPRESA,
    COORDINADOR,
    ADMIN;

    public boolean esPublicoParaRegistro() {
        return this == DONANTE;
    }

    public boolean esCuentaInterna() {
        return this != DONANTE;
    }

    public static RolUsuario desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return DONANTE;
        }
        String normalizado = valor.trim().toUpperCase();
        if (normalizado.equals("VOLUNTARIO") || normalizado.equals("ALIADO")) {
            return DONANTE;
        }
        return RolUsuario.valueOf(normalizado);
    }
}

