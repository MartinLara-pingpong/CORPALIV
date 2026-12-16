package com.example.corpaliv.model

import com.example.corpaliv.data.UsuarioGuardado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainModelTest {

    @Test
    fun rolesAplicanPermisosYNormalizanValoresPublicos() {
        assertTrue(RolUsuario.DONANTE.esRolPublico())
        assertTrue(!RolUsuario.ENCARGADO_EMPRESA.esRolPublico())
        assertTrue(RolUsuario.COORDINADOR.puedeGestionarSolicitudes())
        assertTrue(RolUsuario.ADMIN.puedeGestionarSolicitudes())
        assertTrue(RolUsuario.ADMIN.puedeAdministrarUsuarios())
        assertEquals(RolUsuario.DONANTE, RolUsuario.desdeTexto(null))
        assertEquals(RolUsuario.ADMIN, RolUsuario.desdeTexto(" admin "))
        assertEquals(RolUsuario.DONANTE, RolUsuario.desdeTexto("ALIADO"))
    }

    @Test
    fun enumsDeSolicitudConviertenTextoValidoYDesconocido() {
        assertEquals(EstadoSolicitud.APROBADA, EstadoSolicitud.desdeTexto("aprobada"))
        assertEquals(EstadoSolicitud.PENDIENTE, EstadoSolicitud.desdeTexto(""))
        assertEquals(TipoColaboracion.DONACION, TipoColaboracion.desdeTexto(" DONACION "))
        assertEquals(TipoColaboracion.VOLUNTARIADO, TipoColaboracion.desdeTexto("desconocido"))
    }

    @Test
    fun solicitudResumeSuTipoYEstadoUsandoPolimorfismoDeDominio() {
        val solicitud = SolicitudColaboracion(
            id = "sol-1",
            nombre = "Ana Pérez",
            correo = "ana@example.test",
            edad = 25,
            fechaDisponibilidad = "20/12/2026",
            motivo = "Quiero colaborar",
            aceptaContacto = false,
            disponibilidadRegular = true,
            recibirNovedades = false,
            estado = EstadoSolicitud.EN_REVISION.name,
            tipoColaboracion = TipoColaboracion.ALIANZA_EMPRESARIAL.name
        )
        assertEquals(EstadoSolicitud.EN_REVISION, solicitud.obtenerEstadoEnum())
        assertEquals(TipoColaboracion.ALIANZA_EMPRESARIAL, solicitud.obtenerTipoEnum())
        assertTrue(solicitud.resumenParticipacion().contains("Ana Pérez"))

        val usuario = UsuarioGuardado(nombre = "Ana Pérez", correo = "ana@example.test", rol = RolUsuario.ENCARGADO_EMPRESA)
        assertTrue(usuario.resumenParticipacion().contains("Ana Pérez"))
        assertEquals("AP", usuario.iniciales())
        assertEquals("C", usuario.copy(nombre = " ").iniciales())
    }

    @Test
    fun contenidoInformativoPermitePresentarDistintosSubtiposConElMismoContrato() {
        val programa: ContenidoInformativo = ProgramaInstitucional("Programa", "Descripción", emptyList())
        val historia: ContenidoInformativo = HistoriaImpacto("Historia", "Descripción", emptyList())

        assertEquals("Programa", programa.titulo)
        assertEquals("DESCUBRE CORPALIV", programa.etiquetaSeccion())
        assertTrue(programa.subtituloApartados().isNotBlank())
        assertEquals("TESTIMONIOS E IMPACTO", historia.etiquetaSeccion())
        assertTrue(historia.subtituloApartados().isNotBlank())
    }
}
