package org.ups.citasaludservice.unit;

import org.junit.jupiter.api.Test;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaJpaEntity;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaJpaRepository;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaMapper;
import org.ups.citasaludservice.adapter.persistence.FranjaHorariaRepositoryAdapter;
import org.ups.citasaludservice.adapter.persistence.MedicoJpaEntity;
import org.ups.citasaludservice.adapter.persistence.MedicoJpaRepository;
import org.ups.citasaludservice.adapter.persistence.MedicoRepositoryAdapter;
import org.ups.citasaludservice.domain.EstadoFranjaHoraria;
import org.ups.citasaludservice.domain.FranjaHoraria;
import org.ups.citasaludservice.domain.Medico;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PersistenceAdapterTest {

    private final FranjaHorariaMapper franjaHorariaMapper = new FranjaHorariaMapper();

    @Test
    void franjaHorariaMapperConvierteEnAmbasDirecciones() {
        UUID id = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        LocalDate fecha = LocalDate.now().plusDays(1);
        FranjaHoraria dominio = new FranjaHoraria(
                id, medicoId, fecha, LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE);

        FranjaHorariaJpaEntity entidad = franjaHorariaMapper.aEntidad(dominio);
        assertThat(entidad.getId()).isEqualTo(id);
        assertThat(entidad.getEstado()).isEqualTo(EstadoFranjaHoraria.DISPONIBLE);

        FranjaHoraria vueltaADominio = franjaHorariaMapper.aDominio(entidad);
        assertThat(vueltaADominio).isEqualTo(dominio);
    }

    @Test
    void franjaHorariaRepositoryAdapterListaBuscaYReserva() {
        FranjaHorariaJpaRepository jpaRepository = mock(FranjaHorariaJpaRepository.class);
        FranjaHorariaRepositoryAdapter adapter = new FranjaHorariaRepositoryAdapter(jpaRepository, franjaHorariaMapper);

        UUID medicoId = UUID.randomUUID();
        UUID franjaId = UUID.randomUUID();
        LocalDate fecha = LocalDate.now().plusDays(1);
        FranjaHorariaJpaEntity entidad = new FranjaHorariaJpaEntity(
                franjaId, medicoId, fecha, LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranjaHoraria.DISPONIBLE);

        when(jpaRepository.findByMedicoIdAndFechaAndEstado(medicoId, fecha, EstadoFranjaHoraria.DISPONIBLE))
                .thenReturn(List.of(entidad));
        when(jpaRepository.findById(franjaId)).thenReturn(Optional.of(entidad));
        when(jpaRepository.reservarSiDisponible(franjaId)).thenReturn(1);

        assertThat(adapter.buscarDisponibles(medicoId, fecha)).hasSize(1);
        assertThat(adapter.buscarPorId(franjaId)).isPresent();
        assertThat(adapter.intentarReservar(franjaId)).isTrue();

        when(jpaRepository.reservarSiDisponible(franjaId)).thenReturn(0);
        assertThat(adapter.intentarReservar(franjaId)).isFalse();
        when(jpaRepository.findById(any())).thenReturn(Optional.empty());
        assertThat(adapter.buscarPorId(UUID.randomUUID())).isEmpty();
    }

    @Test
    void medicoRepositoryAdapterBuscaPorId() {
        MedicoJpaRepository jpaRepository = mock(MedicoJpaRepository.class);
        MedicoRepositoryAdapter adapter = new MedicoRepositoryAdapter(jpaRepository);
        UUID medicoId = UUID.randomUUID();

        when(jpaRepository.findById(medicoId))
                .thenReturn(Optional.of(new MedicoJpaEntity(medicoId, "Dra. Torres", "Medicina General")));

        Optional<Medico> resultado = adapter.buscarPorId(medicoId);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().nombre()).isEqualTo("Dra. Torres");

        when(jpaRepository.findById(any())).thenReturn(Optional.empty());
        assertThat(adapter.buscarPorId(UUID.randomUUID())).isEmpty();
    }
}
