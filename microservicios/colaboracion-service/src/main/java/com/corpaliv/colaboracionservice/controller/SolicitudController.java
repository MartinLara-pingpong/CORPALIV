package com.corpaliv.colaboracionservice.controller;

import com.corpaliv.colaboracionservice.model.ActualizarEstadoRequest;
import com.corpaliv.colaboracionservice.model.SolicitudColaboracion;
import com.corpaliv.colaboracionservice.security.AuthUsuario;
import com.corpaliv.colaboracionservice.security.JwtAuthInterceptor;
import com.corpaliv.colaboracionservice.service.SolicitudService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "*")
public class SolicitudController {

    private final SolicitudService solicitudService;

    public SolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    private AuthUsuario obtenerActor(HttpServletRequest request) {
        return (AuthUsuario) request.getAttribute(JwtAuthInterceptor.ATTR_AUTH_USUARIO);
    }

    @PostMapping
    public ResponseEntity<SolicitudColaboracion> guardarSolicitud(
            @Valid @RequestBody SolicitudColaboracion solicitud,
            HttpServletRequest request) {
        SolicitudColaboracion nuevaSolicitud =
                solicitudService.guardarSolicitud(solicitud, obtenerActor(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaSolicitud);
    }

    @GetMapping
    public ResponseEntity<List<SolicitudColaboracion>> listarSolicitudes(HttpServletRequest request) {
        AuthUsuario actor = obtenerActor(request);
        List<SolicitudColaboracion> solicitudes = solicitudService.listarSolicitudes(actor);
        if (actor.esEncargadoEmpresa()) {
            solicitudes = solicitudes.stream().map(this::protegerContactoSinConsentimiento).toList();
        }
        return ResponseEntity.ok(solicitudes);
    }

    private SolicitudColaboracion protegerContactoSinConsentimiento(SolicitudColaboracion original) {
        if (Boolean.TRUE.equals(original.getAceptaContacto())) return original;
        SolicitudColaboracion protegida = new SolicitudColaboracion();
        protegida.setId(original.getId());
        protegida.setNombre(original.getNombre());
        protegida.setCorreo("");
        protegida.setEdad(original.getEdad());
        protegida.setFechaDisponibilidad(original.getFechaDisponibilidad());
        protegida.setMotivo(original.getMotivo());
        protegida.setAceptaContacto(false);
        protegida.setTelefono("");
        protegida.setDisponibilidadRegular(original.getDisponibilidadRegular());
        protegida.setRecibirNovedades(original.getRecibirNovedades());
        protegida.setRutaFotografia(original.getRutaFotografia());
        protegida.setPropietarioCorreo("");
        protegida.setEstado(original.getEstado());
        protegida.setTipoColaboracion(original.getTipoColaboracion());
        protegida.setComentarioGestion(original.getComentarioGestion());
        protegida.setEmpresaAsignadaId(original.getEmpresaAsignadaId());
        protegida.setGestionEmpresa(original.getGestionEmpresa());
        return protegida;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudColaboracion> buscarPorId(
            @PathVariable String id,
            HttpServletRequest request) {
        return ResponseEntity.ok(solicitudService.buscarPorId(id, obtenerActor(request)));
    }

    @GetMapping("/propietario/{correo}")
    public ResponseEntity<List<SolicitudColaboracion>> listarPorPropietario(
            @PathVariable String correo,
            HttpServletRequest request) {
        return ResponseEntity.ok(
                solicitudService.listarPorPropietario(correo, obtenerActor(request))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<SolicitudColaboracion> actualizarSolicitud(
            @PathVariable String id,
            @Valid @RequestBody SolicitudColaboracion solicitud,
            HttpServletRequest request) {
        return ResponseEntity.ok(
                solicitudService.actualizarSolicitud(id, solicitud, obtenerActor(request))
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<SolicitudColaboracion> actualizarEstado(
            @PathVariable String id,
            @Valid @RequestBody ActualizarEstadoRequest body,
            HttpServletRequest request) {
        return ResponseEntity.ok(
                solicitudService.actualizarEstado(id, body, obtenerActor(request))
        );
    }

    @PatchMapping("/{id}/empresa/{empresaId}")
    public ResponseEntity<SolicitudColaboracion> asignarEmpresa(
            @PathVariable String id,
            @PathVariable Long empresaId,
            HttpServletRequest request) {
        return ResponseEntity.ok(solicitudService.asignarEmpresa(id, empresaId, obtenerActor(request)));
    }

    @PatchMapping("/{id}/gestion-empresa")
    public ResponseEntity<SolicitudColaboracion> registrarGestionEmpresa(
            @PathVariable String id,
            @RequestBody String gestion,
            HttpServletRequest request) {
        return ResponseEntity.ok(solicitudService.registrarGestionEmpresa(
                id, gestion.replaceAll("^\\\"|\\\"$", ""), obtenerActor(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSolicitud(
            @PathVariable String id,
            HttpServletRequest request) {
        solicitudService.eliminarSolicitud(id, obtenerActor(request));
        return ResponseEntity.noContent().build();
    }
}
