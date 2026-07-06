package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.ups.citasaludservice.application.port.CitaRepositoryPort;
import org.ups.citasaludservice.domain.Cita;

import java.util.List;
import java.util.UUID;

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

    @Override
    public List<Cita> buscarPorPaciente(UUID pacienteId) {
        return jpaRepository.findByPacienteIdOrderByCreadaEnDesc(pacienteId).stream()
                .map(mapper::aDominio)
                .toList();
    }
}
