package com.corpaliv.colaboracionservice.controller;

import com.corpaliv.colaboracionservice.exception.AccesoDenegadoException;
import com.corpaliv.colaboracionservice.exception.GlobalExceptionHandler;
import com.corpaliv.colaboracionservice.model.SolicitudColaboracion;
import com.corpaliv.colaboracionservice.security.AuthUsuario;
import com.corpaliv.colaboracionservice.security.JwtAuthInterceptor;
import com.corpaliv.colaboracionservice.service.SolicitudService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SolicitudControllerTest {

    @Mock
    private SolicitudService solicitudService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        SolicitudController controller = new SolicitudController(solicitudService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void guardarSolicitudInvalida_retorna400() throws Exception {
        AuthUsuario user = new AuthUsuario(2L, "v@corpaliv.cl", "VOLUNTARIO");

        mockMvc.perform(post("/api/solicitudes")
                        .requestAttr(JwtAuthInterceptor.ATTR_AUTH_USUARIO, user)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"","correo":"mal","edad":12,"fechaDisponibilidad":"","motivo":"corto","aceptaContacto":false,"disponibilidadRegular":true,"recibirNovedades":false}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"));
    }

    @Test
    void listarSolicitudesSinPrivilegios_retorna403() throws Exception {
        AuthUsuario voluntario = new AuthUsuario(2L, "v@corpaliv.cl", "VOLUNTARIO");
        when(solicitudService.listarSolicitudes(any()))
                .thenThrow(new AccesoDenegadoException("Acceso denegado"));

        mockMvc.perform(get("/api/solicitudes")
                        .requestAttr(JwtAuthInterceptor.ATTR_AUTH_USUARIO, voluntario))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
    }

    @Test
    void guardarSolicitudValida_retorna201() throws Exception {
        AuthUsuario voluntario = new AuthUsuario(2L, "v@corpaliv.cl", "VOLUNTARIO");
        SolicitudColaboracion creada = new SolicitudColaboracion();
        creada.setId("abc-123");
        creada.setNombre("Lucía");
        creada.setCorreo("lucia@corpaliv.cl");

        when(solicitudService.guardarSolicitud(any(), any())).thenReturn(creada);

        mockMvc.perform(post("/api/solicitudes")
                        .requestAttr(JwtAuthInterceptor.ATTR_AUTH_USUARIO, voluntario)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Lucía","correo":"lucia@corpaliv.cl","edad":25,"fechaDisponibilidad":"20/12/2026","motivo":"Deseo apoyar en talleres inclusivos.","aceptaContacto":false,"disponibilidadRegular":true,"recibirNovedades":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("abc-123"));
    }

    @Test
    void encargadoSinConsentimientoRecibeDatosDeContactoRedactados() throws Exception {
        AuthUsuario encargado = new AuthUsuario(8L, "contacto@empresa.cl", "ENCARGADO_EMPRESA", 9L);
        SolicitudColaboracion solicitud = new SolicitudColaboracion();
        solicitud.setId("sin-consentimiento");
        solicitud.setNombre("Donante");
        solicitud.setCorreo("donante@example.cl");
        solicitud.setPropietarioCorreo("donante@example.cl");
        solicitud.setAceptaContacto(false);
        solicitud.setTelefono("+56912345678");
        solicitud.setEmpresaAsignadaId(9L);
        when(solicitudService.listarSolicitudes(encargado)).thenReturn(java.util.List.of(solicitud));

        mockMvc.perform(get("/api/solicitudes")
                        .requestAttr(JwtAuthInterceptor.ATTR_AUTH_USUARIO, encargado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correo").value(""))
                .andExpect(jsonPath("$[0].propietarioCorreo").value(""))
                .andExpect(jsonPath("$[0].telefono").value(""))
                .andExpect(jsonPath("$[0].empresaAsignadaId").value(9));
    }
}

