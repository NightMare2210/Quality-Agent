package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.Test;
import org.ups.citasaludservice.domain.Cita;
import org.ups.citasaludservice.domain.EstadoCita;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;
import org.ups.citasaludservice.domain.FranjaHoraria;
import org.ups.citasaludservice.domain.Medico;
import org.ups.citasaludservice.domain.Paciente;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainRecordsTest {

    @Test
    void medicoRequiereNombreYEspecialidad() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico(id, "Dra. Torres", "Medicina General");

        assertThat(medico.id()).isEqualTo(id);

        assertThatThrownBy(() -> new Medico(null, "x", "y")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Medico(id, " ", "y")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Medico(id, "x", " ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void pacienteEsValidoConYSinWhatsapp() {
        UUID id = UUID.randomUUID();
        Paciente conWhatsapp = new Paciente(id, "Ana", "+593999999999");
        Paciente sinWhatsapp = new Paciente(id, "Ana", null);

        assertThat(conWhatsapp.tieneWhatsappRegistrado()).isTrue();
        assertThat(sinWhatsapp.tieneWhatsappRegistrado()).isFalse();
        assertThat(new Paciente(id, "Ana", "  ").tieneWhatsappRegistrado()).isFalse();

        assertThatThrownBy(() -> new Paciente(null, "Ana", null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Paciente(id, "", null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void franjaHorariaValidaHoraFinPosteriorAHoraInicioYEstaDisponible() {
        UUID id = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        LocalDate fecha = LocalDate.now().plusDays(1);

        FranjaHoraria disponible = new FranjaHoraria(
                id, medicoId, fecha, LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE);
        FranjaHoraria reservada = new FranjaHoraria(
                id, medicoId, fecha, LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.RESERVADA);

        assertThat(disponible.estaDisponible()).isTrue();
        assertThat(reservada.estaDisponible()).isFalse();

        assertThatThrownBy(() -> new FranjaHoraria(
                id, medicoId, fecha, LocalTime.of(10, 0), LocalTime.of(9, 0), EstadoFranjaHoraria.DISPONIBLE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FranjaHoraria(
                null, medicoId, fecha, LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FranjaHoraria(
                id, medicoId, null, LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FranjaHoraria(
                id, medicoId, fecha, LocalTime.of(9, 0), LocalTime.of(9, 30), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void citaRequiereIdsYEstadoYFechaDeCreacion() {
        UUID id = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();
        UUID franjaId = UUID.randomUUID();
        Instant ahora = Instant.now();

        Cita cita = new Cita(id, pacienteId, franjaId, EstadoCita.CONFIRMADA, ahora, true);
        assertThat(cita.notificacionEnviada()).isTrue();

        assertThatThrownBy(() -> new Cita(null, pacienteId, franjaId, EstadoCita.CONFIRMADA, ahora, true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Cita(id, pacienteId, franjaId, null, ahora, true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Cita(id, pacienteId, franjaId, EstadoCita.CONFIRMADA, null, true))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
