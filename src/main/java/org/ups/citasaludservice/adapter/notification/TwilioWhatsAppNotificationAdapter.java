package org.ups.citasaludservice.adapter.notification;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.ups.citasaludservice.application.port.NotificacionCitaPort;
import org.ups.citasaludservice.domain.Cita;
import org.ups.citasaludservice.domain.Paciente;

@Component
public class TwilioWhatsAppNotificationAdapter implements NotificacionCitaPort {

    private static final Logger log = LoggerFactory.getLogger(TwilioWhatsAppNotificationAdapter.class);

    private final String accountSid;
    private final String authToken;
    private final String fromNumber;

    public TwilioWhatsAppNotificationAdapter(
            @Value("${app.twilio.account-sid}") String accountSid,
            @Value("${app.twilio.auth-token}") String authToken,
            @Value("${app.twilio.from-number}") String fromNumber) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromNumber = fromNumber;
    }

    @PostConstruct
    void inicializarCliente() {
        if (!accountSid.isBlank() && !authToken.isBlank()) {
            Twilio.init(accountSid, authToken);
        }
    }

    @Override
    public boolean enviarConfirmacion(Paciente paciente, Cita cita) {
        if (!paciente.tieneWhatsappRegistrado()) {
            log.info("Cita {} confirmada sin número de WhatsApp registrado para el paciente {}", cita.id(), paciente.id());
            return false;
        }
        if (accountSid.isBlank() || authToken.isBlank()) {
            log.warn("Twilio no está configurado; no se envía WhatsApp para la cita {}", cita.id());
            return false;
        }
        try {
            Message.creator(
                    new PhoneNumber("whatsapp:" + paciente.numeroWhatsapp()),
                    new PhoneNumber(fromNumber),
                    "Tu cita fue confirmada. Código de reserva: " + cita.id()
            ).create();
            return true;
        } catch (RuntimeException e) {
            log.warn("No se pudo enviar la confirmación por WhatsApp para la cita {}", cita.id(), e);
            return false;
        }
    }
}
