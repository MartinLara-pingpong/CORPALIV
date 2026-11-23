
package com.corpaliv.colaboracionservice.service;

import com.corpaliv.colaboracionservice.model.SolicitudColaboracion;
import com.corpaliv.colaboracionservice.repository.SolicitudRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;

    public SolicitudService(SolicitudRepository solicitudRepository) {
        this.solicitudRepository = solicitudRepository;
    }


    public SolicitudColaboracion guardarSolicitud(SolicitudColaboracion solicitud) {
        return solicitudRepository.save(solicitud);
    }


    public List<SolicitudColaboracion> listarSolicitudes() {
        return solicitudRepository.findAll();
    }


    public SolicitudColaboracion buscarPorId(String id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("No se encontró la solicitud con ID: " + id));
    }

    public List<SolicitudColaboracion> listarPorPropietario(String propietarioCorreo) {
        return solicitudRepository.findByPropietarioCorreo(propietarioCorreo);
    }

    public SolicitudColaboracion actualizarSolicitud(
            String id,
            SolicitudColaboracion datosActualizados) {

        SolicitudColaboracion solicitud = buscarPorId(id);

        solicitud.setNombre(datosActualizados.getNombre());
        solicitud.setCorreo(datosActualizados.getCorreo());
        solicitud.setEdad(datosActualizados.getEdad());
        solicitud.setFechaDisponibilidad(datosActualizados.getFechaDisponibilidad());
        solicitud.setMotivo(datosActualizados.getMotivo());
        solicitud.setAceptaContacto(datosActualizados.getAceptaContacto());
        solicitud.setTelefono(datosActualizados.getTelefono());
        solicitud.setDisponibilidadRegular(datosActualizados.getDisponibilidadRegular());
        solicitud.setRecibirNovedades(datosActualizados.getRecibirNovedades());
        solicitud.setRutaFotografia(datosActualizados.getRutaFotografia());
        solicitud.setPropietarioCorreo(datosActualizados.getPropietarioCorreo());

        return solicitudRepository.save(solicitud);
    }


    public void eliminarSolicitud(String id) {
        SolicitudColaboracion solicitud = buscarPorId(id);
        solicitudRepository.delete(solicitud);
    }
}
