package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.Test;
import org.ups.citasaludservice.adapter.notification.TwilioWhatsAppNotificationAdapter;
import org.ups.citasaludservice.domain.Cita;
import org.ups.citasaludservice.domain.EstadoCita;
import org.ups.citasaludservice.domain.Paciente;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TwilioWhatsAppNotificationAdapterTest {

    private final Cita cita = new Cita(
            UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), EstadoCita.CONFIRMADA, Instant.now(), false);

    @Test
    void noEnviaSiElPacienteNoTieneWhatsappRegistrado() {
        TwilioWhatsAppNotificationAdapter adapter =
                new TwilioWhatsAppNotificationAdapter("AC123", "token", "whatsapp:+14155238886");
        Paciente sinWhatsapp = new Paciente(UUID.randomUUID(), "Ana", null);

        assertThat(adapter.enviarConfirmacion(sinWhatsapp, cita)).isFalse();
    }

    @Test
    void noEnviaSiTwilioNoEstaConfigurado() {
        TwilioWhatsAppNotificationAdapter adapter = new TwilioWhatsAppNotificationAdapter("", "", "whatsapp:+1");
        Paciente paciente = new Paciente(UUID.randomUUID(), "Ana", "+593999999999");

        assertThat(adapter.enviarConfirmacion(paciente, cita)).isFalse();
    }

    @Test
    void devuelveFalseSiTwilioFallaEnVezDePropagarLaExcepcion() {
        TwilioWhatsAppNotificationAdapter adapter =
                new TwilioWhatsAppNotificationAdapter("AC-invalido", "token-invalido", "whatsapp:+14155238886");
        Paciente paciente = new Paciente(UUID.randomUUID(), "Ana", "+593999999999");

        // No se llama a Twilio.init(...): el cliente estático de Twilio queda sin
        // configurar, así que Message.creator(...).create() lanza una excepción que
        // el adapter debe capturar y traducir a "false", no propagar.
        assertThat(adapter.enviarConfirmacion(paciente, cita)).isFalse();
    }
}
