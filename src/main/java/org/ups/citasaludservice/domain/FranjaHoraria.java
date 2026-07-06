package org.ups.citasaludservice.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record FranjaHoraria(
        UUID id,
        UUID medicoId,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        EstadoFranjaHoraria estado
) {

    public FranjaHoraria {
        if (id == null || medicoId == null) {
            throw new IllegalArgumentException("id y medicoId son requeridos");
        }
        if (fecha == null || horaInicio == null || horaFin == null) {
            throw new IllegalArgumentException("fecha, horaInicio y horaFin son requeridos");
        }
        if (!horaFin.isAfter(horaInicio)) {
            throw new IllegalArgumentException("horaFin debe ser posterior a horaInicio");
        }
        if (estado == null) {
            throw new IllegalArgumentException("estado es requerido");
        }
    }

    public boolean estaDisponible() {
        return estado == EstadoFranjaHoraria.DISPONIBLE;
    }
}
