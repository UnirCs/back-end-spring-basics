package com.unir.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Bean con scope PROTOTYPE registrado mediante @Component + @Scope("prototype").
 *
 * Cada vez que Spring necesita inyectar o resolver este Bean,
 * crea una NUEVA instancia. Se puede comprobar porque cada instancia
 * tiene un instanceId diferente.
 *
 * Comparar con AppInfoComponent, que es SINGLETON (por defecto):
 * siempre se obtiene la misma instancia.
 */
@Slf4j
@Component
@Scope("prototype")
public class RequestTracker {

    private final String instanceId;

    public RequestTracker() {
        this.instanceId = UUID.randomUUID().toString().substring(0, 8);
        log.info(">>> Creando RequestTracker PROTOTYPE — instanceId: {}", instanceId);
    }

    public String getInstanceId() {
        return instanceId;
    }

    @Override
    public String toString() {
        return "RequestTracker{instanceId='" + instanceId + "'}";
    }
}

