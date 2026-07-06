package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.Test;
import org.ups.citasaludservice.application.FranjaHorariaNoEncontradaException;
import org.ups.citasaludservice.application.FranjaNoDisponibleException;
import org.ups.citasaludservice.application.ReservarCitaUseCase;
import org.ups.citasaludservice.application.port.CitaRepositoryPort;
import org.ups.citasaludservice.application.port.FranjaHorariaRepositoryPort;
import org.ups.citasaludservice.application.port.NotificacionCitaPort;
import org.ups.citasaludservice.application.port.PacienteRepositoryPort;
import org.ups.citasaludservice.application.port.TransaccionPort;
import org.ups.citasaludservice.domain.Cita;
import org.ups.citasaludservice.domain.EstadoCita;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;
import org.ups.citasaludservice.domain.FranjaHoraria;
import org.ups.citasaludservice.domain.Paciente;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReservarCitaUseCaseTest {

    private final FranjaHorariaRepositoryPort franjaHorariaRepositoryPort = mock(FranjaHorariaRepositoryPort.class);
    private final CitaRepositoryPort citaRepositoryPort = mock(CitaRepositoryPort.class);
    private final PacienteRepositoryPort pacienteRepositoryPort = mock(PacienteRepositoryPort.class);
    private final NotificacionCitaPort notificacionCitaPort = mock(NotificacionCitaPort.class);
    private final TransaccionPort transaccionPort = ejecucionInmediata();

    private final ReservarCitaUseCase useCase = new ReservarCitaUseCase(
            franjaHorariaRepositoryPort, citaRepositoryPort, pacienteRepositoryPort, notificacionCitaPort, transaccionPort);

    private static TransaccionPort ejecucionInmediata() {
        TransaccionPort port = mock(TransaccionPort.class);
        when(port.ejecutar(any())).thenAnswer(invocation -> {
            Supplier<?> accion = invocation.getArgument(0);
            return accion.get();
        });
        return port;
    }

    private static FranjaHoraria franjaDisponible(UUID id, UUID medicoId) {
        return new FranjaHoraria(id, medicoId, LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE);
    }

    @Test
    void reservaExitosaMarcaLaFranjaYEnviaNotificacion() {
        UUID franjaId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();
        Paciente paciente = new Paciente(pacienteId, "Ana Paciente", "+593999999999");

        when(franjaHorariaRepositoryPort.buscarPorId(franjaId))
                .thenReturn(Optional.of(franjaDisponible(franjaId, medicoId)));
        when(pacienteRepositoryPort.buscarPorId(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepositoryPort.intentarReservar(franjaId)).thenReturn(true);
        when(citaRepositoryPort.guardar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(notificacionCitaPort.enviarConfirmacion(any(), any())).thenReturn(true);

        Cita resultado = useCase.ejecutar(pacienteId, franjaId);

        assertThat(resultado.estado()).isEqualTo(EstadoCita.CONFIRMADA);
        assertThat(resultado.notificacionEnviada()).isTrue();
        assertThat(resultado.pacienteId()).isEqualTo(pacienteId);
        assertThat(resultado.franjaHorariaId()).isEqualTo(franjaId);
    }

    @Test
    void reservaSinWhatsappRegistradoSeConfirmaIgualYNotificacionEnviadaEsFalse() {
        UUID franjaId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();
        Paciente paciente = new Paciente(pacienteId, "Ana Paciente", null);

        when(franjaHorariaRepositoryPort.buscarPorId(franjaId))
                .thenReturn(Optional.of(franjaDisponible(franjaId, medicoId)));
        when(pacienteRepositoryPort.buscarPorId(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepositoryPort.intentarReservar(franjaId)).thenReturn(true);
        when(citaRepositoryPort.guardar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(notificacionCitaPort.enviarConfirmacion(any(), any())).thenReturn(false);

        Cita resultado = useCase.ejecutar(pacienteId, franjaId);

        assertThat(resultado.estado()).isEqualTo(EstadoCita.CONFIRMADA);
        assertThat(resultado.notificacionEnviada()).isFalse();
        verify(citaRepositoryPort).guardar(any());
    }

    @Test
    void reservaSobreFranjaYaNoDisponibleLanzaExcepcionYNoPersisteCita() {
        UUID franjaId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();
        Paciente paciente = new Paciente(pacienteId, "Ana Paciente", "+593999999999");

        when(franjaHorariaRepositoryPort.buscarPorId(franjaId))
                .thenReturn(Optional.of(franjaDisponible(franjaId, medicoId)));
        when(pacienteRepositoryPort.buscarPorId(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepositoryPort.intentarReservar(franjaId)).thenReturn(false);

        assertThatThrownBy(() -> useCase.ejecutar(pacienteId, franjaId))
                .isInstanceOf(FranjaNoDisponibleException.class);

        verify(citaRepositoryPort, never()).guardar(any());
        verify(notificacionCitaPort, never()).enviarConfirmacion(any(), any());
    }

    @Test
    void reservaSobreFranjaInexistenteLanzaExcepcion() {
        UUID franjaId = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();

        when(franjaHorariaRepositoryPort.buscarPorId(franjaId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.ejecutar(pacienteId, franjaId))
                .isInstanceOf(FranjaHorariaNoEncontradaException.class);

        verify(franjaHorariaRepositoryPort, never()).intentarReservar(any());
    }
}
