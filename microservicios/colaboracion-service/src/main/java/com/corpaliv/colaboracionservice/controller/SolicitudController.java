
package com.corpaliv.colaboracionservice.controller;

import com.corpaliv.colaboracionservice.model.SolicitudColaboracion;
import com.corpaliv.colaboracionservice.service.SolicitudService;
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

    // Registrar una solicitud
    @PostMapping
    public ResponseEntity<SolicitudColaboracion> guardarSolicitud(
            @RequestBody SolicitudColaboracion solicitud) {

        SolicitudColaboracion nuevaSolicitud =
                solicitudService.guardarSolicitud(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaSolicitud);
    }

    // Obtener todas las solicitudes
    @GetMapping
    public ResponseEntity<List<SolicitudColaboracion>> listarSolicitudes() {
        return ResponseEntity.ok(solicitudService.listarSolicitudes());
    }

    // Buscar una solicitud por ID
    @GetMapping("/{id}")
    public ResponseEntity<SolicitudColaboracion> buscarPorId(
            @PathVariable String id) {

        return ResponseEntity.ok(solicitudService.buscarPorId(id));
    }

    // Obtener solicitudes de un usuario
    @GetMapping("/propietario/{correo}")
    public ResponseEntity<List<SolicitudColaboracion>> listarPorPropietario(
            @PathVariable String correo) {

        return ResponseEntity.ok(
                solicitudService.listarPorPropietario(correo)
        );
    }

    // Actualizar una solicitud
    @PutMapping("/{id}")
    public ResponseEntity<SolicitudColaboracion> actualizarSolicitud(
            @PathVariable String id,
            @RequestBody SolicitudColaboracion solicitud) {

        return ResponseEntity.ok(
                solicitudService.actualizarSolicitud(id, solicitud)
        );
    }

    // Eliminar una solicitud
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSolicitud(@PathVariable String id) {

        solicitudService.eliminarSolicitud(id);

        return ResponseEntity.noContent().build();
    }
}
