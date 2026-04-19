package com.unir.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Bean detectado automáticamente por Spring gracias a @Component.
 *
 * No necesita estar en una clase @Configuration ni definirse con @Bean.
 * Spring lo descubre mediante el escaneo de componentes (@ComponentScan),
 * que @SpringBootApplication activa automáticamente.
 *
 * Demuestra inyección por atributo con @Value: los valores se leen del application.yml.
 */
@Component
public class AppInfoComponent {

    /**
     * Inyección por atributo con @Value.
     * Spring lee "app.name" del application.yml y lo inyecta directamente en el campo.
     * No necesita constructor ni setter para esto.
     */
    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    @Value("${app.max-connections}")
    private int maxConnections;

    @Value("${app.debug-mode}")
    private boolean debugMode;

    public String getInfo() {
        return String.format("App: %s v%s | Max Connections: %d | Debug: %s",
                appName, appVersion, maxConnections, debugMode);
    }

    public String getAppName() {
        return appName;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public int getMaxConnections() {
        return maxConnections;
    }

    public boolean isDebugMode() {
        return debugMode;
    }
}

