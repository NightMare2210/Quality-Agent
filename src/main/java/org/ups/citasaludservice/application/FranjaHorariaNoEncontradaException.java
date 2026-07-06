package org.ups.citasaludservice.application;

import java.util.UUID;

public class FranjaHorariaNoEncontradaException extends RuntimeException {

    public FranjaHorariaNoEncontradaException(UUID franjaHorariaId) {
        super("La franja horaria %s no existe".formatted(franjaHorariaId));
    }
}
