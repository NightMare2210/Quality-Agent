package org.ups.citasaludservice.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CitaJpaRepository extends JpaRepository<CitaJpaEntity, UUID> {

    List<CitaJpaEntity> findByPacienteIdOrderByCreadaEnDesc(UUID pacienteId);
}
