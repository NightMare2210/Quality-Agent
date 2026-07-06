package org.ups.citasaludservice.application;

import java.util.UUID;

public class FranjaNoDisponibleException extends RuntimeException {

    public FranjaNoDisponibleException(UUID franjaHorariaId) {
        super("La franja horaria %s ya no está disponible".formatted(franjaHorariaId));
    }
}
