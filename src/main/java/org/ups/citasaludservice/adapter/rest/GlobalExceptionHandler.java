package org.ups.citasaludservice.adapter.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.ups.citasaludservice.adapter.rest.dto.ErrorResponse;
import org.ups.citasaludservice.application.FranjaHorariaNoEncontradaException;
import org.ups.citasaludservice.application.FranjaNoDisponibleException;
import org.ups.citasaludservice.application.MedicoNoEncontradoException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FranjaNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> manejarFranjaNoDisponible(FranjaNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse()
                        .codigo("FRANJA_NO_DISPONIBLE")
                        .mensaje("La franja seleccionada ya no está disponible. Elegí otra franja."));
    }

    @ExceptionHandler(FranjaHorariaNoEncontradaException.class)
    public ResponseEntity<ErrorResponse> manejarFranjaNoEncontrada(FranjaHorariaNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse()
                        .codigo("FRANJA_NO_ENCONTRADA")
                        .mensaje(ex.getMessage()));
    }

    @ExceptionHandler(MedicoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarMedicoNoEncontrado(MedicoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse()
                        .codigo("MEDICO_NO_ENCONTRADO")
                        .mensaje(ex.getMessage()));
    }
}
