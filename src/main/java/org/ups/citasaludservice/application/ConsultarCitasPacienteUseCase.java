package org.ups.citasaludservice.application;

import org.ups.citasaludservice.application.port.CitaRepositoryPort;
import org.ups.citasaludservice.domain.Cita;

import java.util.List;
import java.util.UUID;

public class ConsultarCitasPacienteUseCase {

    private final CitaRepositoryPort citaRepositoryPort;

    public ConsultarCitasPacienteUseCase(CitaRepositoryPort citaRepositoryPort) {
        this.citaRepositoryPort = citaRepositoryPort;
    }

    public List<Cita> ejecutar(UUID pacienteId) {
        return citaRepositoryPort.buscarPorPaciente(pacienteId);
    }
}
