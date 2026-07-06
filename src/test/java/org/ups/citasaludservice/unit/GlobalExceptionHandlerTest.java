package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.ups.citasaludservice.adapter.rest.GlobalExceptionHandler;
import org.ups.citasaludservice.adapter.rest.dto.ErrorResponse;
import org.ups.citasaludservice.application.FranjaHorariaNoEncontradaException;
import org.ups.citasaludservice.application.FranjaNoDisponibleException;
import org.ups.citasaludservice.application.MedicoNoEncontradoException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void franjaNoDisponibleMapeaA409() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.manejarFranjaNoDisponible(new FranjaNoDisponibleException(UUID.randomUUID()));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(respuesta.getBody().getCodigo()).isEqualTo("FRANJA_NO_DISPONIBLE");
    }

    @Test
    void franjaNoEncontradaMapeaA404() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.manejarFranjaNoEncontrada(new FranjaHorariaNoEncontradaException(UUID.randomUUID()));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(respuesta.getBody().getCodigo()).isEqualTo("FRANJA_NO_ENCONTRADA");
    }

    @Test
    void medicoNoEncontradoMapeaA404() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.manejarMedicoNoEncontrado(new MedicoNoEncontradoException(UUID.randomUUID()));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(respuesta.getBody().getCodigo()).isEqualTo("MEDICO_NO_ENCONTRADO");
    }
}
