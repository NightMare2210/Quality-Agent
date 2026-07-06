package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.ups.citasaludservice.application.port.PacienteRepositoryPort;
import org.ups.citasaludservice.domain.Paciente;

import java.util.Optional;
import java.util.UUID;

@Component
public class PacienteRepositoryAdapter implements PacienteRepositoryPort {

    private final PacienteJpaRepository jpaRepository;

    public PacienteRepositoryAdapter(PacienteJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Paciente> buscarPorId(UUID pacienteId) {
        return jpaRepository.findById(pacienteId)
                .map(entity -> new Paciente(entity.getId(), entity.getNombre(), entity.getNumeroWhatsapp()));
    }
}
