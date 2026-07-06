package org.ups.citasaludservice.application;

import org.ups.citasaludservice.application.port.CitaRepositoryPort;
import org.ups.citasaludservice.application.port.FranjaHorariaRepositoryPort;
import org.ups.citasaludservice.application.port.NotificacionCitaPort;
import org.ups.citasaludservice.application.port.PacienteRepositoryPort;
import org.ups.citasaludservice.application.port.TransaccionPort;
import org.ups.citasaludservice.domain.Cita;
import org.ups.citasaludservice.domain.EstadoCita;
import org.ups.citasaludservice.domain.Paciente;

import java.time.Instant;
import java.util.UUID;

public class ReservarCitaUseCase {

    private final FranjaHorariaRepositoryPort franjaHorariaRepositoryPort;
    private final CitaRepositoryPort citaRepositoryPort;
    private final PacienteRepositoryPort pacienteRepositoryPort;
    private final NotificacionCitaPort notificacionCitaPort;
    private final TransaccionPort transaccionPort;

    public ReservarCitaUseCase(
            FranjaHorariaRepositoryPort franjaHorariaRepositoryPort,
            CitaRepositoryPort citaRepositoryPort,
            PacienteRepositoryPort pacienteRepositoryPort,
            NotificacionCitaPort notificacionCitaPort,
            TransaccionPort transaccionPort) {
        this.franjaHorariaRepositoryPort = franjaHorariaRepositoryPort;
        this.citaRepositoryPort = citaRepositoryPort;
        this.pacienteRepositoryPort = pacienteRepositoryPort;
        this.notificacionCitaPort = notificacionCitaPort;
        this.transaccionPort = transaccionPort;
    }

    public Cita ejecutar(UUID pacienteId, UUID franjaHorariaId) {
        franjaHorariaRepositoryPort.buscarPorId(franjaHorariaId)
                .orElseThrow(() -> new FranjaHorariaNoEncontradaException(franjaHorariaId));

        Paciente paciente = pacienteRepositoryPort.buscarPorId(pacienteId)
                .orElseThrow(() -> new IllegalStateException(
                        "Paciente autenticado %s no tiene un registro asociado".formatted(pacienteId)));

        Cita cita = transaccionPort.ejecutar(() -> {
            boolean reservada = franjaHorariaRepositoryPort.intentarReservar(franjaHorariaId);
            if (!reservada) {
                throw new FranjaNoDisponibleException(franjaHorariaId);
            }
            Cita nuevaCita = new Cita(
                    UUID.randomUUID(),
                    pacienteId,
                    franjaHorariaId,
                    EstadoCita.CONFIRMADA,
                    Instant.now(),
                    false
            );
            return citaRepositoryPort.guardar(nuevaCita);
        });

        boolean notificacionEnviada = notificacionCitaPort.enviarConfirmacion(paciente, cita);
        if (notificacionEnviada == cita.notificacionEnviada()) {
            return cita;
        }
        Cita citaConNotificacion = new Cita(
                cita.id(), cita.pacienteId(), cita.franjaHorariaId(), cita.estado(), cita.creadaEn(), notificacionEnviada);
        return citaRepositoryPort.guardar(citaConNotificacion);
    }
}
