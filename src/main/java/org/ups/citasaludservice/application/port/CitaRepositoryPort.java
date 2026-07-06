package org.ups.citasaludservice.application.port;

import org.ups.citasaludservice.domain.Cita;

public interface CitaRepositoryPort {

    Cita guardar(Cita cita);
}
