package com.unir.configuration;

import com.unir.model.Car;
import com.unir.model.Engine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

/**
 * Clase de configuración de Spring.
 *
 * Una clase anotada con @Configuration le dice a Spring que contiene definiciones de Beans.
 * Cada método anotado con @Bean registra un objeto en el contenedor de Spring (ApplicationContext).
 *
 * Es equivalente a definir Beans en un fichero XML, pero de forma programática y tipada.
 */
@Slf4j
@Configuration
public class ExampleConfiguration {

    /**
     * Registra un Bean de tipo {@link Engine} con nombre "gasolineEngine".
     * El nombre del Bean es el nombre del método por defecto.
     */
    @Bean
    public Engine gasolineEngine() {
        log.info(">>> Creando Bean 'gasolineEngine' (singleton)");
        return new Engine("V8 Turbo", 450);
    }

    /**
     * Segundo Bean de tipo {@link Engine} con nombre "electricEngine".
     * Ahora hay DOS Beans del mismo tipo (Engine) → Spring necesita @Qualifier
     * para saber cuál inyectar cuando alguien pida un Engine.
     */
    @Bean
    public Engine electricEngine() {
        log.info(">>> Creando Bean 'electricEngine' (singleton)");
        return new Engine("Electric Motor", 300);
    }

    /**
     * Registra un Bean de tipo {@link Car}.
     * Como hay DOS Beans de tipo Engine, usamos @Qualifier para indicar cuál queremos.
     * Sin @Qualifier, Spring lanzaría: NoUniqueBeanDefinitionException.
     */
    @Bean
    public Car car(@Qualifier("gasolineEngine") Engine engine) {
        log.info(">>> Creando Bean 'car' (singleton) con engine: {}", engine.getType());
        return new Car("UNIR Motors", engine);
    }

    /**
     * Segundo Bean de tipo Car que usa el motor eléctrico.
     * Demuestra que @Qualifier permite elegir entre Beans del mismo tipo.
     */
    @Bean
    public Car electricCar(@Qualifier("electricEngine") Engine engine) {
        log.info(">>> Creando Bean 'electricCar' (singleton) con engine: {}", engine.getType());
        return new Car("UNIR Electric", engine);
    }

    /**
     * Bean con scope PROTOTYPE: cada vez que se solicita, Spring crea una NUEVA instancia.
     * A diferencia de singleton, no se reutiliza.
     */
    @Bean
    @Scope("prototype")
    public Engine prototypeEngine() {
        log.info(">>> Creando Bean 'prototypeEngine' (prototype) — nueva instancia cada vez");
        return new Engine("Prototype Hybrid", 200);
    }
}
