package com.unir.service;

import com.unir.component.AppInfoComponent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Bean detectado automáticamente gracias a @Service.
 *
 * @Service es una especialización de @Component. Funcionalmente es idéntico,
 * pero semánticamente indica que esta clase contiene lógica de negocio.
 *
 * Demuestra INYECCIÓN POR CONSTRUCTOR (la forma recomendada por Spring):
 * - El constructor recibe las dependencias como parámetros.
 * - Los campos pueden ser final → inmutables, seguros.
 * - Fácil de testear: basta con pasar mocks al constructor.
 */
@Slf4j
@Service
public class GreetingService {

    // Campo final: solo se puede asignar en el constructor
    private final AppInfoComponent appInfo;

    /**
     * Inyección por constructor.
     * Cuando solo hay UN constructor, Spring lo usa automáticamente
     * sin necesidad de @Autowired (desde Spring 4.3).
     */
    public GreetingService(AppInfoComponent appInfo) {
        log.info(">>> Creando GreetingService con inyección por CONSTRUCTOR");
        this.appInfo = appInfo;
    }

    public String greet(String name) {
        return String.format("¡Hola %s! Bienvenido a %s", name, appInfo.getAppName());
    }
}

