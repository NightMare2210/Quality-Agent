package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.Test;
import org.ups.citasaludservice.application.ConsultarDisponibilidadUseCase;
import org.ups.citasaludservice.application.MedicoNoEncontradoException;
import org.ups.citasaludservice.application.port.FranjaHorariaRepositoryPort;
import org.ups.citasaludservice.application.port.MedicoRepositoryPort;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;
import org.ups.citasaludservice.domain.FranjaHoraria;
import org.ups.citasaludservice.domain.Medico;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultarDisponibilidadUseCaseTest {

    private final FranjaHorariaRepositoryPort franjaHorariaRepositoryPort = mock(FranjaHorariaRepositoryPort.class);
    private final MedicoRepositoryPort medicoRepositoryPort = mock(MedicoRepositoryPort.class);
    private final ConsultarDisponibilidadUseCase useCase =
            new ConsultarDisponibilidadUseCase(franjaHorariaRepositoryPort, medicoRepositoryPort);

    @Test
    void listaLasFranjasDisponiblesDeUnMedicoExistente() {
        UUID medicoId = UUID.randomUUID();
        LocalDate fecha = LocalDate.now().plusDays(1);
        FranjaHoraria franja = new FranjaHoraria(UUID.randomUUID(), medicoId, fecha,
                LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE);

        when(medicoRepositoryPort.buscarPorId(medicoId))
                .thenReturn(Optional.of(new Medico(medicoId, "Dra. Torres", "Medicina General")));
        when(franjaHorariaRepositoryPort.buscarDisponibles(medicoId, fecha)).thenReturn(List.of(franja));

        List<FranjaHoraria> resultado = useCase.ejecutar(medicoId, fecha);

        assertThat(resultado).containsExactly(franja);
    }

    @Test
    void lanzaExcepcionSiElMedicoNoExiste() {
        UUID medicoId = UUID.randomUUID();
        LocalDate fecha = LocalDate.now().plusDays(1);
        when(medicoRepositoryPort.buscarPorId(medicoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.ejecutar(medicoId, fecha))
                .isInstanceOf(MedicoNoEncontradoException.class);
    }
}
