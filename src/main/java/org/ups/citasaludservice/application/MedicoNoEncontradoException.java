package org.ups.citasaludservice.application;

import java.util.UUID;

public class MedicoNoEncontradoException extends RuntimeException {

    public MedicoNoEncontradoException(UUID medicoId) {
        super("El médico %s no existe".formatted(medicoId));
    }
}
