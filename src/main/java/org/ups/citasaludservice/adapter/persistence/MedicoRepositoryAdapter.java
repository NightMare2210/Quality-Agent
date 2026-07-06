package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.ups.citasaludservice.application.port.MedicoRepositoryPort;
import org.ups.citasaludservice.domain.Medico;

import java.util.Optional;
import java.util.UUID;

@Component
public class MedicoRepositoryAdapter implements MedicoRepositoryPort {

    private final MedicoJpaRepository jpaRepository;

    public MedicoRepositoryAdapter(MedicoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Medico> buscarPorId(UUID medicoId) {
        return jpaRepository.findById(medicoId)
                .map(entity -> new Medico(entity.getId(), entity.getNombre(), entity.getEspecialidad()));
    }
}
