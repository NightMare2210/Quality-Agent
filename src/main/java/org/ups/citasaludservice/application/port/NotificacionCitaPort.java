package org.ups.citasaludservice.application.port;

import org.ups.citasaludservice.domain.Cita;
import org.ups.citasaludservice.domain.Paciente;

public interface NotificacionCitaPort {

    /**
     * Envía la confirmación de la cita al paciente. Devuelve {@code false} si
     * no se pudo enviar (sin número registrado, fallo del proveedor, etc.) —
     * un {@code false} no revierte la Cita ya persistida (ver research.md #3).
     */
    boolean enviarConfirmacion(Paciente paciente, Cita cita);
}
