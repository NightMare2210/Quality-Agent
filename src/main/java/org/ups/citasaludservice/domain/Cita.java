package org.ups.citasaludservice.domain;

import java.time.Instant;
import java.util.UUID;

public record Cita(
        UUID id,
        UUID pacienteId,
        UUID franjaHorariaId,
        EstadoCita estado,
        Instant creadaEn,
        boolean notificacionEnviada
) {

    public Cita {
        if (id == null || pacienteId == null || franjaHorariaId == null) {
            throw new IllegalArgumentException("id, pacienteId y franjaHorariaId son requeridos");
        }
        if (estado == null) {
            throw new IllegalArgumentException("estado es requerido");
        }
        if (creadaEn == null) {
            throw new IllegalArgumentException("creadaEn es requerido");
        }
    }
}
