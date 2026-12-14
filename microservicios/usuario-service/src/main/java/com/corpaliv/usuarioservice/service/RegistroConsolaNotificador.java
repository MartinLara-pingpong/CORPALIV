package com.corpaliv.usuarioservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Implementación local de notificación para entorno sin servidor SMTP configurado.
 * Emite el código temporal en la consola del servidor para pruebas académicas.
 */
@Component
public class RegistroConsolaNotificador implements NotificadorRecuperacion {

    private static final Logger log = LoggerFactory.getLogger(RegistroConsolaNotificador.class);

    @Override
    public void enviarCodigoRecuperacion(String correo, String nombre, String codigo, LocalDateTime expiraEn) {
        log.info(
                "[CORPALIV RECUPERACION] Destinatario: {} ({}) | Código temporal: {} | Expira: {}",
                correo,
                nombre,
                codigo,
                expiraEn
        );
    }
}

