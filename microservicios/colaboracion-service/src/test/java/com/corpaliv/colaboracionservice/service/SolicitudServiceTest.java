package com.corpaliv.colaboracionservice.service;

import com.corpaliv.colaboracionservice.exception.AccesoDenegadoException;
import com.corpaliv.colaboracionservice.exception.DatosInvalidosException;
import com.corpaliv.colaboracionservice.exception.RecursoNoEncontradoException;
import com.corpaliv.colaboracionservice.model.ActualizarEstadoRequest;
import com.corpaliv.colaboracionservice.model.EstadoSolicitud;
import com.corpaliv.colaboracionservice.model.SolicitudColaboracion;
import com.corpaliv.colaboracionservice.model.TipoColaboracion;
import com.corpaliv.colaboracionservice.repository.SolicitudRepository;
import com.corpaliv.colaboracionservice.security.AuthUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    @Mock
    private SolicitudRepository solicitudRepository;

    private SolicitudService solicitudService;

    @BeforeEach
    void setUp() {
        solicitudService = new SolicitudService(solicitudRepository);
    }

    private SolicitudColaboracion crearSolicitudBase() {
        SolicitudColaboracion s = new SolicitudColaboracion();
        s.setId("sol-1");
        s.setNombre("Carlos Soto");
        s.setCorreo("carlos@corpaliv.cl");
        s.setEdad(28);
        s.setFechaDisponibilidad("20/12/2026");
        s.setMotivo("Quiero colaborar en talleres de inclusión laboral.");
        s.setAceptaContacto(true);
        s.setTelefono("+56 9 1234 5678");
        s.setDisponibilidadRegular(true);
        s.setRecibirNovedades(true);
        s.setPropietarioCorreo("carlos@corpaliv.cl");
        return s;
    }

    @Test
    void guardarSolicitud_fuerzaPropietarioYEstadoPendiente() {
        AuthUsuario aliado = new AuthUsuario(3L, "aliado@empresa.cl", "DONANTE");
        SolicitudColaboracion s = crearSolicitudBase();
        s.setEstado(EstadoSolicitud.APROBADA);
        s.setTipoColaboracion(null);

        when(solicitudRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SolicitudColaboracion guardada = solicitudService.guardarSolicitud(s, aliado);

        assertEquals("aliado@empresa.cl", guardada.getPropietarioCorreo());
        assertEquals(EstadoSolicitud.PENDIENTE, guardada.getEstado());
        assertEquals(TipoColaboracion.VOLUNTARIADO, guardada.getTipoColaboracion());
    }

    @Test
    void listarSolicitudes_comoVoluntario_lanzaAccesoDenegado() {
        AuthUsuario voluntario = new AuthUsuario(2L, "v@corpaliv.cl", "VOLUNTARIO");

        assertThrows(AccesoDenegadoException.class, () -> solicitudService.listarSolicitudes(voluntario));
        verify(solicitudRepository, never()).findAll();
    }

    @Test
    void actualizarSolicitud_aliadoNoPuedeModificarSolicitudAjena() {
        AuthUsuario aliado = new AuthUsuario(3L, "aliado@empresa.cl", "ALIADO");
        SolicitudColaboracion ajena = crearSolicitudBase();
        ajena.setPropietarioCorreo("otra-persona@corpaliv.cl");
        when(solicitudRepository.findById("sol-1")).thenReturn(Optional.of(ajena));

        assertThrows(AccesoDenegadoException.class,
                () -> solicitudService.actualizarSolicitud("sol-1", crearSolicitudBase(), aliado));
        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void encargadoEmpresa_soloListaColaboracionesAsignadasASuEmpresa() {
        AuthUsuario encargado = new AuthUsuario(9L, "contacto@empresa.cl", "ENCARGADO_EMPRESA", 12L);
        solicitudService.listarSolicitudes(encargado);
        verify(solicitudRepository).findByEmpresaAsignadaId(12L);
        verify(solicitudRepository, never()).findAll();
    }

    @Test
    void encargadoEmpresa_noRegistraContactoSinConsentimiento() {
        AuthUsuario encargado = new AuthUsuario(9L, "contacto@empresa.cl", "ENCARGADO_EMPRESA", 12L);
        SolicitudColaboracion solicitud = crearSolicitudBase();
        solicitud.setEmpresaAsignadaId(12L);
        solicitud.setAceptaContacto(false);
        when(solicitudRepository.findById("sol-1")).thenReturn(Optional.of(solicitud));
        assertThrows(AccesoDenegadoException.class,
                () -> solicitudService.registrarGestionEmpresa("sol-1", "Se llamó", encargado));
        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void encargadoEmpresa_noPuedeVerSolicitudAsignadaAOtraEmpresa() {
        AuthUsuario encargado = new AuthUsuario(9L, "contacto@empresa.cl", "ENCARGADO_EMPRESA", 12L);
        SolicitudColaboracion solicitud = crearSolicitudBase();
        solicitud.setEmpresaAsignadaId(30L);
        solicitud.setAceptaContacto(true);
        when(solicitudRepository.findById("sol-1")).thenReturn(Optional.of(solicitud));
        assertThrows(AccesoDenegadoException.class,
                () -> solicitudService.registrarGestionEmpresa("sol-1", "Se llamó", encargado));
    }

    @Test
    void actualizarEstado_comoCoordinador_cambiaEstadoYComentario() {
        AuthUsuario coordinador = new AuthUsuario(4L, "coord@corpaliv.cl", "COORDINADOR");
        SolicitudColaboracion existente = crearSolicitudBase();

        when(solicitudRepository.findById("sol-1")).thenReturn(Optional.of(existente));
        when(solicitudRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ActualizarEstadoRequest req = new ActualizarEstadoRequest();
        req.setEstado("APROBADA");
        req.setComentarioGestion("Perfil adecuado para Alba Lab.");

        SolicitudColaboracion actualizada = solicitudService.actualizarEstado("sol-1", req, coordinador);

        assertEquals(EstadoSolicitud.APROBADA, actualizada.getEstado());
        assertEquals("Perfil adecuado para Alba Lab.", actualizada.getComentarioGestion());
    }

    @Test
    void guardarSolicitud_aceptaContactoSinTelefonoValido_lanzaDatosInvalidos() {
        AuthUsuario voluntario = new AuthUsuario(2L, "v@corpaliv.cl", "VOLUNTARIO");
        SolicitudColaboracion s = crearSolicitudBase();
        s.setTelefono("123");

        assertThrows(DatosInvalidosException.class, () -> solicitudService.guardarSolicitud(s, voluntario));
    }

    @Test
    void buscarPorId_noExiste_lanzaRecursoNoEncontrado() {
        AuthUsuario admin = new AuthUsuario(1L, "admin@corpaliv.cl", "ADMIN");
        when(solicitudRepository.findById("inexistente")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> solicitudService.buscarPorId("inexistente", admin));
    }
}

