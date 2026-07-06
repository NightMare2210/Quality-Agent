package org.ups.citasaludservice.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface FranjaHorariaJpaRepository extends JpaRepository<FranjaHorariaJpaEntity, UUID> {

    List<FranjaHorariaJpaEntity> findByMedicoIdAndFechaAndEstado(
            UUID medicoId, LocalDate fecha, EstadoFranjaHoraria estado);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE FranjaHorariaJpaEntity f
            SET f.estado = org.ups.citasaludservice.domain.EstadoFranjaHoraria.RESERVADA
            WHERE f.id = :id AND f.estado = org.ups.citasaludservice.domain.EstadoFranjaHoraria.DISPONIBLE
            """)
    int reservarSiDisponible(@Param("id") UUID id);
}
