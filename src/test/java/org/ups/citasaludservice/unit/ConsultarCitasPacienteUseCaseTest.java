package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.Test;
import org.ups.citasaludservice.application.ConsultarCitasPacienteUseCase;
import org.ups.citasaludservice.application.port.CitaRepositoryPort;
import org.ups.citasaludservice.domain.Cita;
import org.ups.citasaludservice.domain.EstadoCita;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultarCitasPacienteUseCaseTest {

    private final CitaRepositoryPort citaRepositoryPort = mock(CitaRepositoryPort.class);
    private final ConsultarCitasPacienteUseCase useCase = new ConsultarCitasPacienteUseCase(citaRepositoryPort);

    @Test
    void devuelveLasCitasYaRegistradasDelPaciente() {
        UUID pacienteId = UUID.randomUUID();
        Cita cita = new Cita(UUID.randomUUID(), pacienteId, UUID.randomUUID(),
                EstadoCita.CONFIRMADA, Instant.now(), true);
        when(citaRepositoryPort.buscarPorPaciente(pacienteId)).thenReturn(List.of(cita));

        List<Cita> resultado = useCase.ejecutar(pacienteId);

        assertThat(resultado).containsExactly(cita);
    }

    @Test
    void devuelveListaVaciaSiElPacienteNoTieneCitas() {
        UUID pacienteId = UUID.randomUUID();
        when(citaRepositoryPort.buscarPorPaciente(pacienteId)).thenReturn(List.of());

        List<Cita> resultado = useCase.ejecutar(pacienteId);

        assertThat(resultado).isEmpty();
    }
}
