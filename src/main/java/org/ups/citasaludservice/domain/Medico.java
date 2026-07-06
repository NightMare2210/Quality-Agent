package org.ups.citasaludservice.domain;

import java.util.UUID;

public record Medico(UUID id, String nombre, String especialidad) {

    public Medico {
        if (id == null) {
            throw new IllegalArgumentException("id es requerido");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("nombre es requerido");
        }
        if (especialidad == null || especialidad.isBlank()) {
            throw new IllegalArgumentException("especialidad es requerida");
        }
    }
}
