package org.ups.citasaludservice.application.port;

import org.ups.citasaludservice.domain.FranjaHoraria;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FranjaHorariaRepositoryPort {

    List<FranjaHoraria> buscarDisponibles(UUID medicoId, LocalDate fecha);

    Optional<FranjaHoraria> buscarPorId(UUID franjaHorariaId);

    /**
     * Intenta marcar la franja como RESERVADA de forma atómica (apoyado en el
     * UNIQUE constraint de schema.sql). Devuelve {@code true} si esta llamada
     * fue la que reservó la franja, {@code false} si ya no estaba DISPONIBLE.
     */
    boolean intentarReservar(UUID franjaHorariaId);
}
