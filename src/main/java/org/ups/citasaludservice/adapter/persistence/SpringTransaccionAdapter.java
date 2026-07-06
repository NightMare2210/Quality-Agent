package org.ups.citasaludservice.adapter.persistence;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.ups.citasaludservice.application.port.TransaccionPort;

import java.util.function.Supplier;

@Component
public class SpringTransaccionAdapter implements TransaccionPort {

    @Override
    @Transactional
    public <T> T ejecutar(Supplier<T> accion) {
        return accion.get();
    }
}
