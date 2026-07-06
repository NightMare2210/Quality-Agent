package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.ups.citasaludservice.domain.FranjaHoraria;

@Component
public class FranjaHorariaMapper {

    public FranjaHoraria aDominio(FranjaHorariaJpaEntity entity) {
        return new FranjaHoraria(
                entity.getId(),
                entity.getMedicoId(),
                entity.getFecha(),
                entity.getHoraInicio(),
                entity.getHoraFin(),
                entity.getEstado()
        );
    }

    public FranjaHorariaJpaEntity aEntidad(FranjaHoraria franjaHoraria) {
        return new FranjaHorariaJpaEntity(
                franjaHoraria.id(),
                franjaHoraria.medicoId(),
                franjaHoraria.fecha(),
                franjaHoraria.horaInicio(),
                franjaHoraria.horaFin(),
                franjaHoraria.estado()
        );
    }
}
