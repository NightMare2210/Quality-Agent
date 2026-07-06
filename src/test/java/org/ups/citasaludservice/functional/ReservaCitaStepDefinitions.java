package org.ups.citasaludservice.functional;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaJpaEntity;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaJpaRepository;
import org.ups.citasaludservice.adapter.persistence.MedicoJpaEntity;
import org.ups.citasaludservice.adapter.persistence.MedicoJpaRepository;
import org.ups.citasaludservice.adapter.persistence.PacienteJpaEntity;
import org.ups.citasaludservice.adapter.persistence.PacienteJpaRepository;
import org.ups.citasaludservice.application.port.NotificacionCitaPort;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;

import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class ReservaCitaStepDefinitions {

    @Value("${app.security.jwt.secret}")
    private String jwtSecret;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private MedicoJpaRepository medicoJpaRepository;

    @Autowired
    private PacienteJpaRepository pacienteJpaRepository;

    @Autowired
    private FranjaHorariaJpaRepository franjaHorariaJpaRepository;

    @Autowired
    private NotificacionCitaPort notificacionCitaPort;

    private UUID pacienteId;
    private UUID medicoId;
    private UUID franjaId;
    private ResponseEntity<Map> respuesta;

    @Before
    public void prepararDatosDePrueba() {
        when(notificacionCitaPort.enviarConfirmacion(any(), any())).thenReturn(true);

        pacienteId = UUID.randomUUID();
        pacienteJpaRepository.save(new PacienteJpaEntity(pacienteId, "Paciente Cucumber", "+593999999999"));

        medicoId = UUID.randomUUID();
        medicoJpaRepository.save(new MedicoJpaEntity(medicoId, "Dra. Cucumber", "Medicina General"));

        franjaId = UUID.randomUUID();
        franjaHorariaJpaRepository.save(new FranjaHorariaJpaEntity(
                franjaId, medicoId, LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE));
    }

    @Given("el paciente accede al sistema fuera del horario de atención telefónica")
    public void elPacienteAccedeFueraDeHorario() {
        // El backend no distingue horario de atención: está disponible 24/7 por diseño (FR-001).
    }

    @When("elige médico, fecha y hora disponibles y confirma la reserva")
    public void eligeYConfirmaLaReserva() {
        respuesta = confirmarReserva(franjaId);
    }

    @Then("la cita queda registrada en el sistema")
    public void laCitaQuedaRegistrada() {
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(respuesta.getBody().get("estado")).isEqualTo("CONFIRMADA");
    }

    @Then("el paciente recibe una confirmación por WhatsApp")
    public void elPacienteRecibeConfirmacionPorWhatsapp() {
        assertThat(respuesta.getBody().get("notificacionEnviada")).isEqualTo(true);
    }

    @Given("el paciente intenta seleccionar una franja horaria ya ocupada")
    @Transactional
    public void laFranjaYaEstaOcupada() {
        int reservada = franjaHorariaJpaRepository.reservarSiDisponible(franjaId);
        assertThat(reservada).isEqualTo(1);
    }

    @When("intenta confirmarla")
    public void intentaConfirmarla() {
        respuesta = confirmarReserva(franjaId);
    }

    @Then("el sistema la muestra como no disponible")
    public void elSistemaLaMuestraComoNoDisponible() {
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(respuesta.getBody().get("codigo")).isEqualTo("FRANJA_NO_DISPONIBLE");
    }

    @Then("lo invita a elegir otra franja")
    public void loInvitaAElegirOtraFranja() {
        assertThat((String) respuesta.getBody().get("mensaje")).isNotBlank();
    }

    private ResponseEntity<Map> confirmarReserva(UUID franjaHorariaId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(tokenParaPaciente(pacienteId));
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(Map.of("franjaHorariaId", franjaHorariaId), headers);
        return restTemplate.postForEntity("/appointments", request, Map.class);
    }

    private String tokenParaPaciente(UUID pacienteId) {
        SecretKeySpec secretKey = new SecretKeySpec(jwtSecret.getBytes(), "HmacSHA256");
        NimbusJwtEncoder encoder = NimbusJwtEncoder.withSecretKey(secretKey).build();
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(pacienteId.toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        Jwt jwt = encoder.encode(JwtEncoderParameters.from(jwsHeader, claims));
        return jwt.getTokenValue();
    }
}
