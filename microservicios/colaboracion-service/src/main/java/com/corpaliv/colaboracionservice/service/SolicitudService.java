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
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;

    public SolicitudService(SolicitudRepository solicitudRepository) {
        this.solicitudRepository = solicitudRepository;
    }

    public SolicitudColaboracion guardarSolicitud(SolicitudColaboracion solicitud, AuthUsuario actor) {
        if (!actor.esDonante()) {
            throw new AccesoDenegadoException("Solo los donantes pueden crear colaboraciones.");
        }
        validarTelefonoSiAceptaContacto(solicitud);

        if (solicitud.getId() == null || solicitud.getId().isBlank()) {
            solicitud.setId(UUID.randomUUID().toString());
        }
        solicitud.setNombre(solicitud.getNombre().trim());
        solicitud.setCorreo(solicitud.getCorreo().trim().toLowerCase());
        solicitud.setMotivo(solicitud.getMotivo().trim());
        solicitud.setPropietarioCorreo(actor.correo().trim().toLowerCase());
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setComentarioGestion(null);
        solicitud.setEmpresaAsignadaId(null);
        solicitud.setGestionEmpresa(null);
        solicitud.setTelefono(Boolean.TRUE.equals(solicitud.getAceptaContacto())
                ? solicitud.getTelefono() : "");

        if (solicitud.getTipoColaboracion() == null) {
            solicitud.setTipoColaboracion(
                    actor.esDonante() ? TipoColaboracion.VOLUNTARIADO : TipoColaboracion.ALIANZA_EMPRESARIAL
            );
        }

        return solicitudRepository.save(solicitud);
    }

    public List<SolicitudColaboracion> listarSolicitudes(AuthUsuario actor) {
        if (actor.esEncargadoEmpresa()) {
            return solicitudRepository.findByEmpresaAsignadaId(actor.empresaId());
        }
        if (!actor.esCoordinadorOAdmin()) {
            throw new AccesoDenegadoException(
                    "Solo coordinadores o administradores pueden ver todas las solicitudes.");
        }
        return solicitudRepository.findAll();
    }

    public SolicitudColaboracion asignarEmpresa(String id, Long empresaId, AuthUsuario actor) {
        if (!actor.esCoordinadorOAdmin()) {
            throw new AccesoDenegadoException("Solo coordinación puede asignar una colaboración a una empresa.");
        }
        if (empresaId == null || empresaId <= 0) {
            throw new DatosInvalidosException("Debes indicar una empresa válida.");
        }
        SolicitudColaboracion solicitud = buscarEntidad(id);
        solicitud.setEmpresaAsignadaId(empresaId);
        solicitud.setGestionEmpresa(null);
        return solicitudRepository.save(solicitud);
    }

    public SolicitudColaboracion registrarGestionEmpresa(String id, String gestion, AuthUsuario actor) {
        if (!actor.esEncargadoEmpresa()) {
            throw new AccesoDenegadoException("Esta función es exclusiva del encargado de empresa.");
        }
        SolicitudColaboracion solicitud = buscarEntidad(id);
        if (!actor.empresaId().equals(solicitud.getEmpresaAsignadaId())) {
            throw new AccesoDenegadoException("La colaboración no está asignada a tu empresa.");
        }
        if (!Boolean.TRUE.equals(solicitud.getAceptaContacto())) {
            throw new AccesoDenegadoException("La persona no autorizó que la contacten.");
        }
        if (gestion == null || gestion.isBlank() || gestion.trim().length() > 500) {
            throw new DatosInvalidosException("Registra una nota de contacto de hasta 500 caracteres.");
        }
        solicitud.setGestionEmpresa(gestion.trim());
        return solicitudRepository.save(solicitud);
    }

    public SolicitudColaboracion buscarPorId(String id, AuthUsuario actor) {
        SolicitudColaboracion solicitud = buscarEntidad(id);
        if (!actor.esCoordinadorOAdmin() && !actor.esPropietario(solicitud.getPropietarioCorreo())) {
            throw new AccesoDenegadoException("No tienes permiso para ver esta solicitud.");
        }
        return solicitud;
    }

    public List<SolicitudColaboracion> listarPorPropietario(String propietarioCorreo, AuthUsuario actor) {
        String correoNormalizado = propietarioCorreo == null ? "" : propietarioCorreo.trim().toLowerCase();
        if (!actor.esCoordinadorOAdmin() && !actor.esPropietario(correoNormalizado)) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para consultar las solicitudes de otro usuario.");
        }
        return solicitudRepository.findByPropietarioCorreo(correoNormalizado);
    }

    public SolicitudColaboracion actualizarSolicitud(
            String id,
            SolicitudColaboracion datosActualizados,
            AuthUsuario actor) {
        SolicitudColaboracion solicitud = buscarEntidad(id);

        if (!actor.esCoordinadorOAdmin() && !actor.esPropietario(solicitud.getPropietarioCorreo())) {
            throw new AccesoDenegadoException("No tienes permiso para modificar esta solicitud.");
        }

        validarTelefonoSiAceptaContacto(datosActualizados);

        solicitud.setNombre(datosActualizados.getNombre().trim());
        solicitud.setCorreo(datosActualizados.getCorreo().trim().toLowerCase());
        solicitud.setEdad(datosActualizados.getEdad());
        solicitud.setFechaDisponibilidad(datosActualizados.getFechaDisponibilidad().trim());
        solicitud.setMotivo(datosActualizados.getMotivo().trim());
        solicitud.setAceptaContacto(datosActualizados.getAceptaContacto());
        solicitud.setTelefono(Boolean.TRUE.equals(datosActualizados.getAceptaContacto())
                ? datosActualizados.getTelefono()
                : "");
        solicitud.setDisponibilidadRegular(datosActualizados.getDisponibilidadRegular());
        solicitud.setRecibirNovedades(datosActualizados.getRecibirNovedades());
        solicitud.setRutaFotografia(datosActualizados.getRutaFotografia());

        if (datosActualizados.getTipoColaboracion() != null) {
            solicitud.setTipoColaboracion(datosActualizados.getTipoColaboracion());
        }

        return solicitudRepository.save(solicitud);
    }

    public SolicitudColaboracion actualizarEstado(
            String id,
            ActualizarEstadoRequest request,
            AuthUsuario actor) {
        if (!actor.esCoordinadorOAdmin()) {
            throw new AccesoDenegadoException(
                    "Solo coordinadores o administradores pueden cambiar el estado de una solicitud.");
        }

        SolicitudColaboracion solicitud = buscarEntidad(id);
        EstadoSolicitud nuevoEstado;
        try {
            nuevoEstado = EstadoSolicitud.desdeTexto(request.getEstado());
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException("El estado indicado no es válido.");
        }

        solicitud.setEstado(nuevoEstado);
        solicitud.setComentarioGestion(
                request.getComentarioGestion() == null ? null : request.getComentarioGestion().trim()
        );
        return solicitudRepository.save(solicitud);
    }

    public void eliminarSolicitud(String id, AuthUsuario actor) {
        SolicitudColaboracion solicitud = buscarEntidad(id);
        if (!actor.esAdmin() && !actor.esPropietario(solicitud.getPropietarioCorreo())) {
            throw new AccesoDenegadoException("No tienes permiso para eliminar esta solicitud.");
        }
        solicitudRepository.delete(solicitud);
    }

    private SolicitudColaboracion buscarEntidad(String id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la solicitud con ID: " + id));
    }

    private void validarTelefonoSiAceptaContacto(SolicitudColaboracion solicitud) {
        if (Boolean.TRUE.equals(solicitud.getAceptaContacto())) {
            String tel = solicitud.getTelefono() == null ? "" : solicitud.getTelefono().replaceAll("\\D", "");
            if (tel.length() < 8) {
                throw new DatosInvalidosException(
                        "Si aceptas contacto, debes proporcionar un teléfono válido de al menos 8 dígitos.");
            }
        }
    }
}
