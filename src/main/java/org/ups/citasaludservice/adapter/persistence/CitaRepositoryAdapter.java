package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.ups.citasaludservice.application.port.CitaRepositoryPort;
import org.ups.citasaludservice.domain.Cita;

@Component
public class CitaRepositoryAdapter implements CitaRepositoryPort {

    private final CitaJpaRepository jpaRepository;
    private final CitaMapper mapper;

    public CitaRepositoryAdapter(CitaJpaRepository jpaRepository, CitaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Cita guardar(Cita cita) {
        CitaJpaEntity guardada = jpaRepository.save(mapper.aEntidad(cita));
        return mapper.aDominio(guardada);
    }
}
