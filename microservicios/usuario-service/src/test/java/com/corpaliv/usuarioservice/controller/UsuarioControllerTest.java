package com.corpaliv.usuarioservice.controller;

import com.corpaliv.usuarioservice.exception.AccesoDenegadoException;
import com.corpaliv.usuarioservice.exception.GlobalExceptionHandler;
import com.corpaliv.usuarioservice.model.RolUsuario;
import com.corpaliv.usuarioservice.model.Usuario;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import com.corpaliv.usuarioservice.security.JwtAuthInterceptor;
import com.corpaliv.usuarioservice.security.JwtService;
import com.corpaliv.usuarioservice.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private JwtService jwtService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UsuarioController controller = new UsuarioController(usuarioService, jwtService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registroConDatosInvalidos_retorna400() throws Exception {
        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"A","correo":"no-es-correo","clave":"123","direccion":"x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"));
    }

    @Test
    void loginValido_retornaUsuarioConRolYToken() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Carlos");
        usuario.setCorreo("carlos@corpaliv.cl");
        usuario.setDireccion("Santiago");
        usuario.setRol(RolUsuario.DONANTE);
        usuario.setActivo(true);

        when(usuarioService.iniciarSesion("carlos@corpaliv.cl", "Clave123")).thenReturn(usuario);
        when(jwtService.generarToken(usuario)).thenReturn("jwt.token.demo");

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"carlos@corpaliv.cl","clave":"Clave123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("DONANTE"))
                .andExpect(jsonPath("$.token").value("jwt.token.demo"));
    }

    @Test
    void listarUsuariosSinSerAdmin_retorna403() throws Exception {
        AuthUsuario voluntario = new AuthUsuario(2L, "v@corpaliv.cl", RolUsuario.DONANTE);
        when(usuarioService.listarUsuarios(any())).thenThrow(new AccesoDenegadoException("Solo admin"));

        mockMvc.perform(get("/api/usuarios")
                        .requestAttr(JwtAuthInterceptor.ATTR_AUTH_USUARIO, voluntario))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
    }

    @Test
    void listarUsuariosComoAdmin_retorna200() throws Exception {
        AuthUsuario admin = new AuthUsuario(1L, "admin@corpaliv.cl", RolUsuario.ADMIN);
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Admin");
        u.setCorreo("admin@corpaliv.cl");
        u.setDireccion("Sede");
        u.setRol(RolUsuario.ADMIN);
        u.setActivo(true);

        when(usuarioService.listarUsuarios(admin)).thenReturn(List.of(u));

        mockMvc.perform(get("/api/usuarios")
                        .requestAttr(JwtAuthInterceptor.ATTR_AUTH_USUARIO, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rol").value("ADMIN"));
    }
}

