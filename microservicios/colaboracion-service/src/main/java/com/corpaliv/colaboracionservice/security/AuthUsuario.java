package com.corpaliv.colaboracionservice.security;

public record AuthUsuario(Long id, String correo, String rol, Long empresaId) {

    public AuthUsuario(Long id, String correo, String rol) {
        this(id, correo, rol, null);
    }

    public boolean esAdmin() {
        return "ADMIN".equalsIgnoreCase(rol);
    }

    public boolean esCoordinadorOAdmin() {
        return "COORDINADOR".equalsIgnoreCase(rol) || esAdmin();
    }

    public boolean esEncargadoEmpresa() {
        return "ENCARGADO_EMPRESA".equalsIgnoreCase(rol) && empresaId != null;
    }

    public boolean esDonante() {
        return "DONANTE".equalsIgnoreCase(rol) || "VOLUNTARIO".equalsIgnoreCase(rol)
                || "ALIADO".equalsIgnoreCase(rol);
    }

    public boolean esPropietario(String propietarioCorreo) {
        return propietarioCorreo != null
                && correo != null
                && correo.trim().equalsIgnoreCase(propietarioCorreo.trim());
    }
}

