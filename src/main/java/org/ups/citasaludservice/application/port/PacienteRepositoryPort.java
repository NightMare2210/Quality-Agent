package org.ups.citasaludservice.application.port;

import org.ups.citasaludservice.domain.Paciente;

import java.util.Optional;
import java.util.UUID;

public interface PacienteRepositoryPort {

    Optional<Paciente> buscarPorId(UUID pacienteId);
}
