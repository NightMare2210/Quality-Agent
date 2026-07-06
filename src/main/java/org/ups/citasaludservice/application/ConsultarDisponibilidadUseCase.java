package org.ups.citasaludservice.application;

import org.ups.citasaludservice.application.port.FranjaHorariaRepositoryPort;
import org.ups.citasaludservice.application.port.MedicoRepositoryPort;
import org.ups.citasaludservice.domain.FranjaHoraria;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ConsultarDisponibilidadUseCase {

    private final FranjaHorariaRepositoryPort franjaHorariaRepositoryPort;
    private final MedicoRepositoryPort medicoRepositoryPort;

    public ConsultarDisponibilidadUseCase(
            FranjaHorariaRepositoryPort franjaHorariaRepositoryPort,
            MedicoRepositoryPort medicoRepositoryPort) {
        this.franjaHorariaRepositoryPort = franjaHorariaRepositoryPort;
        this.medicoRepositoryPort = medicoRepositoryPort;
    }

    public List<FranjaHoraria> ejecutar(UUID medicoId, LocalDate fecha) {
        medicoRepositoryPort.buscarPorId(medicoId)
                .orElseThrow(() -> new MedicoNoEncontradoException(medicoId));
        return franjaHorariaRepositoryPort.buscarDisponibles(medicoId, fecha);
    }
}
