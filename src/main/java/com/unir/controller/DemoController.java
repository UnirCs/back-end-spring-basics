package com.unir.controller;

import com.unir.component.AppInfoComponent;
import com.unir.component.RequestTracker;
import com.unir.configuration.DatabaseProperties;
import com.unir.model.Car;
import com.unir.model.Engine;
import com.unir.service.GreetingService;
import com.unir.service.LombokGreetingService;
import com.unir.service.SetterInjectionService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador REST que permite probar todos los conceptos de Beans e inyección de dependencias.
 * No usa @RequiredArgsConstructor porque necesita @Qualifier en algunos parámetros,
 * lo cual requiere un constructor explícito.
 */
@RestController
public class DemoController {

    private final GreetingService greetingService;
    private final LombokGreetingService lombokGreetingService;
    private final SetterInjectionService setterInjectionService;
    private final AppInfoComponent appInfo;
    private final Car car;
    private final Car electricCar;
    private final Engine gasolineEngine;
    private final Engine electricEngine;
    private final DatabaseProperties databaseProperties;
    private final ApplicationContext context;

    /**
     * Constructor con @Qualifier para desambiguar Beans del mismo tipo.
     * Hay dos Beans de tipo Car y tres de tipo Engine → necesitamos indicar cuál queremos.
     */
    public DemoController(
            GreetingService greetingService,
            LombokGreetingService lombokGreetingService,
            SetterInjectionService setterInjectionService,
            AppInfoComponent appInfo,
            @Qualifier("car") Car car,
            @Qualifier("electricCar") Car electricCar,
            @Qualifier("gasolineEngine") Engine gasolineEngine,
            @Qualifier("electricEngine") Engine electricEngine,
            DatabaseProperties databaseProperties,
            ApplicationContext context) {
        this.greetingService = greetingService;
        this.lombokGreetingService = lombokGreetingService;
        this.setterInjectionService = setterInjectionService;
        this.appInfo = appInfo;
        this.car = car;
        this.electricCar = electricCar;
        this.gasolineEngine = gasolineEngine;
        this.electricEngine = electricEngine;
        this.databaseProperties = databaseProperties;
        this.context = context;
    }

    /**
     * GET /demo?name=Juan
     * Muestra en acción todos los tipos de inyección, qualifiers, scopes y config properties.
     */
    @GetMapping("/demo")
    public Map<String, Object> demo(@RequestParam(defaultValue = "Estudiante") String name) {
        Map<String, Object> result = new LinkedHashMap<>();

        // 1. Inyección por constructor
        result.put("1_constructor_injection", greetingService.greet(name));

        // 2. Inyección por constructor con Lombok
        result.put("2_lombok_constructor", lombokGreetingService.greet(name));

        // 3. Inyección por setter
        result.put("3_setter_injection", setterInjectionService.getStatus());

        // 4. Inyección por @Value (dentro de AppInfoComponent)
        result.put("4_value_injection", appInfo.getInfo());

        // 5. Bean definido en @Configuration (Car con Engine inyectado)
        result.put("5_configuration_bean", car.toString());

        // 6. @Qualifier: elegir entre Beans del mismo tipo
        result.put("6_qualifier_gasoline_engine", gasolineEngine.toString());
        result.put("6_qualifier_electric_engine", electricEngine.toString());
        result.put("6_qualifier_car_gasoline", car.toString());
        result.put("6_qualifier_car_electric", electricCar.toString());

        // 7. @ConfigurationProperties: bloque completo del yml mapeado a un objeto
        result.put("7_config_properties_summary", databaseProperties.getSummary());
        result.put("7_config_properties_host", databaseProperties.getHost());
        result.put("7_config_properties_port", databaseProperties.getPort());
        result.put("7_config_properties_credentials_user", databaseProperties.getCredentials().getUsername());

        // 8. Scope prototype: cada llamada a getBean crea una nueva instancia
        RequestTracker tracker1 = context.getBean(RequestTracker.class);
        RequestTracker tracker2 = context.getBean(RequestTracker.class);
        result.put("8_prototype_instance_1", tracker1.getInstanceId());
        result.put("8_prototype_instance_2", tracker2.getInstanceId());
        result.put("8_prototype_are_same", tracker1 == tracker2); // siempre false

        return result;
    }
}
