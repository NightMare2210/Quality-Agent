package org.ups.citasaludservice.domain;

import java.util.UUID;

public record Paciente(UUID id, String nombre, String numeroWhatsapp) {

    public Paciente {
        if (id == null) {
            throw new IllegalArgumentException("id es requerido");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("nombre es requerido");
        }
    }

    public boolean tieneWhatsappRegistrado() {
        return numeroWhatsapp != null && !numeroWhatsapp.isBlank();
    }
}
