package org.ups.citasaludservice.application.port;

import org.ups.citasaludservice.domain.Medico;

import java.util.Optional;
import java.util.UUID;

public interface MedicoRepositoryPort {

    Optional<Medico> buscarPorId(UUID medicoId);
}
