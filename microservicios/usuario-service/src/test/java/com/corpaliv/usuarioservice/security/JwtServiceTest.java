package com.corpaliv.usuarioservice.security;

import com.corpaliv.usuarioservice.exception.CredencialesInvalidasException;
import com.corpaliv.usuarioservice.model.RolUsuario;
import com.corpaliv.usuarioservice.model.Usuario;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            new ObjectMapper(),
            "clave-de-prueba-super-segura-para-tests-unitarios-2026",
            3_600_000L
    );

    @Test
    void generarYValidarToken_retornaUsuarioAutenticado() {
        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setCorreo("ana@corpaliv.cl");
        usuario.setRol(RolUsuario.COORDINADOR);

        String token = jwtService.generarToken(usuario);
        AuthUsuario auth = jwtService.validarToken(token);

        assertEquals(42L, auth.id());
        assertEquals("ana@corpaliv.cl", auth.correo());
        assertEquals(RolUsuario.COORDINADOR, auth.rol());
    }

    @Test
    void validarTokenAlterado_lanzaCredencialesInvalidas() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo("user@corpaliv.cl");
        usuario.setRol(RolUsuario.DONANTE);

        String token = jwtService.generarToken(usuario) + "tamper";

        assertThrows(CredencialesInvalidasException.class, () -> jwtService.validarToken(token));
    }

    @Test
    void validarTokenExpirado_lanzaCredencialesInvalidas() {
        JwtService jwtExpirado = new JwtService(
                new ObjectMapper(),
                "clave-de-prueba-super-segura-para-tests-unitarios-2026",
                -10_000L
        );
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo("user@corpaliv.cl");
        usuario.setRol(RolUsuario.DONANTE);

        String token = jwtExpirado.generarToken(usuario);

        assertThrows(CredencialesInvalidasException.class, () -> jwtExpirado.validarToken(token));
    }
}

