package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.ups.citasaludservice.adapter.rest.CitasController;
import org.ups.citasaludservice.adapter.rest.dto.Cita;
import org.ups.citasaludservice.adapter.rest.dto.FranjaHorariaDisponible;
import org.ups.citasaludservice.adapter.rest.dto.NuevaCitaRequest;
import org.ups.citasaludservice.application.ConsultarCitasPacienteUseCase;
import org.ups.citasaludservice.application.ConsultarDisponibilidadUseCase;
import org.ups.citasaludservice.application.ReservarCitaUseCase;
import org.ups.citasaludservice.domain.EstadoCita;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CitasControllerTest {

    private final ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase = mock(ConsultarDisponibilidadUseCase.class);
    private final ReservarCitaUseCase reservarCitaUseCase = mock(ReservarCitaUseCase.class);
    private final ConsultarCitasPacienteUseCase consultarCitasPacienteUseCase = mock(ConsultarCitasPacienteUseCase.class);
    private final CitasController controller =
            new CitasController(consultarDisponibilidadUseCase, reservarCitaUseCase, consultarCitasPacienteUseCase);

    @AfterEach
    void limpiarContextoDeSeguridad() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getFranjasDisponiblesMapeaLasFranjasDeDominioAlDto() {
        UUID medicoId = UUID.randomUUID();
        LocalDate fecha = LocalDate.now().plusDays(1);
        org.ups.citasaludservice.domain.FranjaHoraria franja = new org.ups.citasaludservice.domain.FranjaHoraria(
                UUID.randomUUID(), medicoId, fecha, LocalTime.of(9, 0), LocalTime.of(9, 30),
                EstadoFranjaHoraria.DISPONIBLE);
        when(consultarDisponibilidadUseCase.ejecutar(medicoId, fecha)).thenReturn(List.of(franja));

        ResponseEntity<List<FranjaHorariaDisponible>> respuesta = controller.getFranjasDisponibles(medicoId, fecha);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).hasSize(1);
        assertThat(respuesta.getBody().get(0).getHoraInicio()).isEqualTo("09:00");
    }

    @Test
    void reservarCitaResuelveElPacienteDelJwtYDevuelve201() {
        UUID pacienteId = UUID.randomUUID();
        UUID franjaId = UUID.randomUUID();
        autenticarComo(pacienteId);

        org.ups.citasaludservice.domain.Cita citaDominio = new org.ups.citasaludservice.domain.Cita(
                UUID.randomUUID(), pacienteId, franjaId, EstadoCita.CONFIRMADA, Instant.now(), true);
        when(reservarCitaUseCase.ejecutar(pacienteId, franjaId)).thenReturn(citaDominio);

        ResponseEntity<Cita> respuesta = controller.reservarCita(new NuevaCitaRequest(franjaId));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(respuesta.getBody().getPacienteId()).isEqualTo(pacienteId);
        assertThat(respuesta.getBody().getEstado()).isEqualTo(Cita.EstadoEnum.CONFIRMADA);
        assertThat(respuesta.getBody().getNotificacionEnviada()).isTrue();
    }

    @Test
    void getCitasDelPacienteDevuelveLasCitasDelPacienteAutenticado() {
        UUID pacienteId = UUID.randomUUID();
        autenticarComo(pacienteId);

        org.ups.citasaludservice.domain.Cita citaDominio = new org.ups.citasaludservice.domain.Cita(
                UUID.randomUUID(), pacienteId, UUID.randomUUID(), EstadoCita.CONFIRMADA, Instant.now(), true);
        when(consultarCitasPacienteUseCase.ejecutar(pacienteId)).thenReturn(List.of(citaDominio));

        ResponseEntity<List<Cita>> respuesta = controller.getCitasDelPaciente();

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).hasSize(1);
        assertThat(respuesta.getBody().get(0).getPacienteId()).isEqualTo(pacienteId);
    }

    private void autenticarComo(UUID pacienteId) {
        Jwt jwt = Jwt.withTokenValue("token-de-prueba")
                .header("alg", "HS256")
                .subject(pacienteId.toString())
                .claim("sub", pacienteId.toString())
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken(jwt, null));
    }
}
