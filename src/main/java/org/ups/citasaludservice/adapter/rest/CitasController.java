package org.ups.citasaludservice.adapter.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import org.ups.citasaludservice.adapter.rest.api.CitasApi;
import org.ups.citasaludservice.adapter.rest.dto.Cita;
import org.ups.citasaludservice.adapter.rest.dto.FranjaHorariaDisponible;
import org.ups.citasaludservice.adapter.rest.dto.NuevaCitaRequest;
import org.ups.citasaludservice.application.ConsultarCitasPacienteUseCase;
import org.ups.citasaludservice.application.ConsultarDisponibilidadUseCase;
import org.ups.citasaludservice.application.ReservarCitaUseCase;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RestController
public class CitasController implements CitasApi {

    private final ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase;
    private final ReservarCitaUseCase reservarCitaUseCase;
    private final ConsultarCitasPacienteUseCase consultarCitasPacienteUseCase;

    public CitasController(
            ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase,
            ReservarCitaUseCase reservarCitaUseCase,
            ConsultarCitasPacienteUseCase consultarCitasPacienteUseCase) {
        this.consultarDisponibilidadUseCase = consultarDisponibilidadUseCase;
        this.reservarCitaUseCase = reservarCitaUseCase;
        this.consultarCitasPacienteUseCase = consultarCitasPacienteUseCase;
    }

    @Override
    public ResponseEntity<List<FranjaHorariaDisponible>> getFranjasDisponibles(UUID doctorId, LocalDate fecha) {
        List<FranjaHorariaDisponible> franjas = consultarDisponibilidadUseCase.ejecutar(doctorId, fecha).stream()
                .map(this::aDto)
                .toList();
        return ResponseEntity.ok(franjas);
    }

    @Override
    public ResponseEntity<Cita> reservarCita(NuevaCitaRequest nuevaCitaRequest) {
        UUID pacienteId = pacienteAutenticadoId();
        org.ups.citasaludservice.domain.Cita cita =
                reservarCitaUseCase.ejecutar(pacienteId, nuevaCitaRequest.getFranjaHorariaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(aDto(cita));
    }

    @Override
    public ResponseEntity<List<Cita>> getCitasDelPaciente() {
        UUID pacienteId = pacienteAutenticadoId();
        List<Cita> citas = consultarCitasPacienteUseCase.ejecutar(pacienteId).stream()
                .map(this::aDto)
                .toList();
        return ResponseEntity.ok(citas);
    }

    private UUID pacienteAutenticadoId() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return UUID.fromString(jwt.getSubject());
    }

    private FranjaHorariaDisponible aDto(org.ups.citasaludservice.domain.FranjaHoraria franja) {
        return new FranjaHorariaDisponible()
                .id(franja.id())
                .medicoId(franja.medicoId())
                .fecha(franja.fecha())
                .horaInicio(franja.horaInicio().toString())
                .horaFin(franja.horaFin().toString());
    }

    private Cita aDto(org.ups.citasaludservice.domain.Cita cita) {
        return new Cita()
                .id(cita.id())
                .pacienteId(cita.pacienteId())
                .franjaHorariaId(cita.franjaHorariaId())
                .estado(Cita.EstadoEnum.CONFIRMADA)
                .creadaEn(OffsetDateTime.ofInstant(cita.creadaEn(), ZoneOffset.UTC))
                .notificacionEnviada(cita.notificacionEnviada());
    }
}
