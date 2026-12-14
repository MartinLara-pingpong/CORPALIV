package com.corpaliv.usuarioservice.service;

import java.time.LocalDateTime;

public interface NotificadorRecuperacion {
    void enviarCodigoRecuperacion(String correo, String nombre, String codigo, LocalDateTime expiraEn);
}

