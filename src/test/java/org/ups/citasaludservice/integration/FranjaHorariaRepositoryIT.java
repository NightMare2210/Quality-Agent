package org.ups.citasaludservice.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaJpaEntity;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaJpaRepository;
import org.ups.citasaludservice.adapter.persistence.MedicoJpaEntity;
import org.ups.citasaludservice.adapter.persistence.MedicoJpaRepository;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
class FranjaHorariaRepositoryIT {

    @Autowired
    private FranjaHorariaJpaRepository franjaHorariaJpaRepository;

    @Autowired
    private MedicoJpaRepository medicoJpaRepository;

    private MedicoJpaEntity crearMedico() {
        return medicoJpaRepository.save(new MedicoJpaEntity(UUID.randomUUID(), "Dra. Test", "Medicina General"));
    }

    @Test
    void soloUnoDeDosIntentosDeReservaSobreLaMismaFranjaTieneExito() {
        MedicoJpaEntity medico = crearMedico();
        FranjaHorariaJpaEntity franja = franjaHorariaJpaRepository.save(new FranjaHorariaJpaEntity(
                UUID.randomUUID(), medico.getId(), LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), LocalTime.of(10, 30), EstadoFranjaHoraria.DISPONIBLE));

        int primerIntento = franjaHorariaJpaRepository.reservarSiDisponible(franja.getId());
        int segundoIntento = franjaHorariaJpaRepository.reservarSiDisponible(franja.getId());

        assertThat(primerIntento).isEqualTo(1);
        assertThat(segundoIntento).isEqualTo(0);
        assertThat(franjaHorariaJpaRepository.findById(franja.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoFranjaHoraria.RESERVADA);
    }

    @Test
    void elUniqueConstraintRechazaDosFranjasConLaMismaFechaYHoraParaElMismoMedico() {
        MedicoJpaEntity medico = crearMedico();
        LocalDate fecha = LocalDate.now().plusDays(1);

        franjaHorariaJpaRepository.saveAndFlush(new FranjaHorariaJpaEntity(
                UUID.randomUUID(), medico.getId(), fecha, LocalTime.of(11, 0), LocalTime.of(11, 30),
                EstadoFranjaHoraria.DISPONIBLE));

        FranjaHorariaJpaEntity duplicada = new FranjaHorariaJpaEntity(
                UUID.randomUUID(), medico.getId(), fecha, LocalTime.of(11, 0), LocalTime.of(11, 30),
                EstadoFranjaHoraria.DISPONIBLE);

        assertThrows(DataIntegrityViolationException.class,
                () -> franjaHorariaJpaRepository.saveAndFlush(duplicada));
    }
}
