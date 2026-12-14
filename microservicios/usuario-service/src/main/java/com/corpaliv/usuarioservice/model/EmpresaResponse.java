package com.corpaliv.usuarioservice.model;

public record EmpresaResponse(Long id, String nombre, String correoContacto, Boolean activa) {
    public static EmpresaResponse desde(Empresa empresa) {
        return new EmpresaResponse(
                empresa.getId(), empresa.getNombre(), empresa.getCorreoContacto(), empresa.getActiva());
    }
}
