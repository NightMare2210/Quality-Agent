package org.ups.citasaludservice.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.ups.citasaludservice.domain.EstadoCita;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cita")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CitaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    @Column(name = "franja_horaria_id", nullable = false)
    private UUID franjaHorariaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCita estado;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    @Column(name = "notificacion_enviada", nullable = false)
    private boolean notificacionEnviada;
}
