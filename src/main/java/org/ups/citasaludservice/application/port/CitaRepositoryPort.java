package org.ups.citasaludservice.application.port;

import org.ups.citasaludservice.domain.Cita;

import java.util.List;
import java.util.UUID;

public interface CitaRepositoryPort {

    Cita guardar(Cita cita);

    List<Cita> buscarPorPaciente(UUID pacienteId);
}
