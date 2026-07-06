package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.ups.citasaludservice.application.port.FranjaHorariaRepositoryPort;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;
import org.ups.citasaludservice.domain.FranjaHoraria;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class FranjaHorariaRepositoryAdapter implements FranjaHorariaRepositoryPort {

    private final FranjaHorariaJpaRepository jpaRepository;
    private final FranjaHorariaMapper mapper;

    public FranjaHorariaRepositoryAdapter(FranjaHorariaJpaRepository jpaRepository, FranjaHorariaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<FranjaHoraria> buscarDisponibles(UUID medicoId, LocalDate fecha) {
        return jpaRepository.findByMedicoIdAndFechaAndEstado(medicoId, fecha, EstadoFranjaHoraria.DISPONIBLE)
                .stream()
                .map(mapper::aDominio)
                .toList();
    }

    @Override
    public Optional<FranjaHoraria> buscarPorId(UUID franjaHorariaId) {
        return jpaRepository.findById(franjaHorariaId).map(mapper::aDominio);
    }

    @Override
    public boolean intentarReservar(UUID franjaHorariaId) {
        return jpaRepository.reservarSiDisponible(franjaHorariaId) == 1;
    }
}
