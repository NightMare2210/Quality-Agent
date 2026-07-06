package org.ups.citasaludservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ups.citasaludservice.application.ConsultarCitasPacienteUseCase;
import org.ups.citasaludservice.application.ConsultarDisponibilidadUseCase;
import org.ups.citasaludservice.application.ReservarCitaUseCase;
import org.ups.citasaludservice.application.port.CitaRepositoryPort;
import org.ups.citasaludservice.application.port.FranjaHorariaRepositoryPort;
import org.ups.citasaludservice.application.port.MedicoRepositoryPort;
import org.ups.citasaludservice.application.port.NotificacionCitaPort;
import org.ups.citasaludservice.application.port.PacienteRepositoryPort;
import org.ups.citasaludservice.application.port.TransaccionPort;

/**
 * Los Use Cases son POJOs sin anotaciones de Spring (constitución, Principio I),
 * así que se registran como beans acá en vez de con @Component sobre la clase.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase(
            FranjaHorariaRepositoryPort franjaHorariaRepositoryPort,
            MedicoRepositoryPort medicoRepositoryPort) {
        return new ConsultarDisponibilidadUseCase(franjaHorariaRepositoryPort, medicoRepositoryPort);
    }

    @Bean
    public ReservarCitaUseCase reservarCitaUseCase(
            FranjaHorariaRepositoryPort franjaHorariaRepositoryPort,
            CitaRepositoryPort citaRepositoryPort,
            PacienteRepositoryPort pacienteRepositoryPort,
            NotificacionCitaPort notificacionCitaPort,
            TransaccionPort transaccionPort) {
        return new ReservarCitaUseCase(
                franjaHorariaRepositoryPort, citaRepositoryPort, pacienteRepositoryPort,
                notificacionCitaPort, transaccionPort);
    }

    @Bean
    public ConsultarCitasPacienteUseCase consultarCitasPacienteUseCase(CitaRepositoryPort citaRepositoryPort) {
        return new ConsultarCitasPacienteUseCase(citaRepositoryPort);
    }
}
