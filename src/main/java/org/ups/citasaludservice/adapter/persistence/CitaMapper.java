package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.ups.citasaludservice.domain.Cita;

@Component
public class CitaMapper {

    public Cita aDominio(CitaJpaEntity entity) {
        return new Cita(
                entity.getId(),
                entity.getPacienteId(),
                entity.getFranjaHorariaId(),
                entity.getEstado(),
                entity.getCreadaEn(),
                entity.isNotificacionEnviada()
        );
    }

    public CitaJpaEntity aEntidad(Cita cita) {
        return new CitaJpaEntity(
                cita.id(),
                cita.pacienteId(),
                cita.franjaHorariaId(),
                cita.estado(),
                cita.creadaEn(),
                cita.notificacionEnviada()
        );
    }
}
