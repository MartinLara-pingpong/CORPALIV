package com.corpaliv.usuarioservice.service;

import com.corpaliv.usuarioservice.exception.*;
import com.corpaliv.usuarioservice.model.*;
import com.corpaliv.usuarioservice.repository.TokenRecuperacionRepository;
import com.corpaliv.usuarioservice.repository.UsuarioRepository;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TokenRecuperacionRepository tokenRecuperacionRepository;

    @Mock
    private NotificadorRecuperacion notificadorRecuperacion;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioService(
                usuarioRepository,
                tokenRecuperacionRepository,
                passwordEncoder,
                notificadorRecuperacion
        );
    }

    @Test
    void registrarUsuario_conRolPublico_guardaConClaveEncriptada() {
        RegistroRequest req = new RegistroRequest();
        req.setNombre("Ana Pérez");
        req.setCorreo("ANA@corpaliv.cl ");
        req.setClave("Clave123");
        req.setDireccion("Av. Central 123");
        req.setRol("ADMIN");

        when(usuarioRepository.existsByCorreoIgnoreCase("ana@corpaliv.cl")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        Usuario guardado = usuarioService.registrarUsuario(req);

        assertEquals("ana@corpaliv.cl", guardado.getCorreo());
        assertEquals(RolUsuario.DONANTE, guardado.getRol());
        assertTrue(passwordEncoder.matches("Clave123", guardado.getClaveHash()));
    }

    @Test
    void registrarUsuario_publicoIgnoraElRolAdminSolicitado() {
        RegistroRequest req = new RegistroRequest();
        req.setNombre("Intruso");
        req.setCorreo("intruso@corpaliv.cl");
        req.setClave("Clave123");
        req.setDireccion("Calle Falsa 123");
        req.setRol("ADMIN");

        when(usuarioRepository.existsByCorreoIgnoreCase("intruso@corpaliv.cl")).thenReturn(false);

        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(RolUsuario.DONANTE, usuarioService.registrarUsuario(req).getRol());
    }

    @Test
    void actualizarPerfil_otroUsuarioSinSerAdmin_lanzaAccesoDenegado() {
        AuthUsuario actor = new AuthUsuario(1L, "uno@corpaliv.cl", RolUsuario.DONANTE);
        ActualizarPerfilRequest datos = new ActualizarPerfilRequest();
        datos.setNombre("Nombre");
        datos.setCorreo("uno@corpaliv.cl");
        datos.setDireccion("Dir 123");

        assertThrows(AccesoDenegadoException.class,
                () -> usuarioService.actualizarPerfil(2L, datos, actor));
    }

    @Test
    void solicitarYConfirmarRecuperacion_actualizaClaveConTokenValido() {
        Usuario usuario = new Usuario();
        usuario.setId(5L);
        usuario.setNombre("Ana Pérez");
        usuario.setCorreo("ana@corpaliv.cl");
        usuario.setClaveHash(passwordEncoder.encode("Antigua123"));
        usuario.setActivo(true);

        when(usuarioRepository.findByCorreoIgnoreCase("ana@corpaliv.cl")).thenReturn(Optional.of(usuario));
        when(tokenRecuperacionRepository.findByCorreoIgnoreCaseAndUsadoFalse("ana@corpaliv.cl"))
                .thenReturn(List.of());

        ArgumentCaptor<String> codigoCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<TokenRecuperacion> tokenCaptor = ArgumentCaptor.forClass(TokenRecuperacion.class);

        usuarioService.solicitarRecuperacion("ana@corpaliv.cl", "ana pérez");

        verify(tokenRecuperacionRepository).save(tokenCaptor.capture());
        verify(notificadorRecuperacion).enviarCodigoRecuperacion(
                eq("ana@corpaliv.cl"), eq("Ana Pérez"), codigoCaptor.capture(), any());

        TokenRecuperacion tokenGuardado = tokenCaptor.getValue();
        String codigoEmitido = codigoCaptor.getValue();

        when(tokenRecuperacionRepository.findTopByCorreoIgnoreCaseAndUsadoFalseOrderByCreadoEnDesc("ana@corpaliv.cl"))
                .thenReturn(Optional.of(tokenGuardado));
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(usuario));

        usuarioService.confirmarRecuperacion("ana@corpaliv.cl", codigoEmitido, "NuevaClave456");

        assertTrue(tokenGuardado.isUsado());
        assertTrue(passwordEncoder.matches("NuevaClave456", usuario.getClaveHash()));
    }

    @Test
    void confirmarRecuperacion_tokenExpirado_lanzaDatosInvalidos() {
        TokenRecuperacion token = new TokenRecuperacion();
        token.setUsuarioId(5L);
        token.setCorreo("ana@corpaliv.cl");
        token.setCodigoHash(passwordEncoder.encode("123456"));
        token.setExpiraEn(LocalDateTime.now().minusMinutes(1));
        token.setUsado(false);

        when(tokenRecuperacionRepository.findTopByCorreoIgnoreCaseAndUsadoFalseOrderByCreadoEnDesc("ana@corpaliv.cl"))
                .thenReturn(Optional.of(token));

        assertThrows(DatosInvalidosException.class,
                () -> usuarioService.confirmarRecuperacion("ana@corpaliv.cl", "123456", "Nueva123"));
        assertTrue(token.isUsado());
    }
}

