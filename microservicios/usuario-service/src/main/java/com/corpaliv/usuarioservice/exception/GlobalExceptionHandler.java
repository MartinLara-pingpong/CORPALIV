package com.corpaliv.usuarioservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CorpalivException.class)
    public ResponseEntity<Map<String, Object>> manejarExcepcionCorpaliv(CorpalivException ex) {
        return construirRespuesta(ex.getEstado(), ex.getCodigo(), ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> erroresCampos = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erroresCampos.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        String primerMensaje = erroresCampos.values().stream().findFirst()
                .orElse("Los datos enviados no son válidos.");
        return construirRespuesta(HttpStatus.BAD_REQUEST, "VALIDACION_FALLIDA", primerMensaje, erroresCampos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "FORMATO_JSON_INVALIDO",
                "El cuerpo de la solicitud no tiene un formato JSON válido.",
                null
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> manejarIllegalArgument(IllegalArgumentException ex) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, "ARGUMENTO_INVALIDO", ex.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarErrorInesperado(Exception ex) {
        return construirRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "ERROR_INTERNO",
                "Ocurrió un error interno en el servidor.",
                null
        );
    }

    private ResponseEntity<Map<String, Object>> construirRespuesta(
            HttpStatus status,
            String codigo,
            String mensaje,
            Map<String, String> campos) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("timestamp", LocalDateTime.now().toString());
        cuerpo.put("status", status.value());
        cuerpo.put("codigo", codigo);
        cuerpo.put("mensaje", mensaje);
        if (campos != null && !campos.isEmpty()) {
            cuerpo.put("errores", campos);
        }
        return ResponseEntity.status(status).body(cuerpo);
    }
}

