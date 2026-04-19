package com.unir.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Clase que demuestra @ConfigurationProperties.
 *
 * A diferencia de @Value (que inyecta propiedades una a una),
 * @ConfigurationProperties mapea un BLOQUE COMPLETO del application.yml
 * a un objeto Java con sus campos, incluyendo objetos anidados.
 *
 * Spring asocia automáticamente las propiedades bajo el prefijo "database"
 * a los campos de esta clase (por nombre, usando los setters).
 *
 * application.yml:
 *   database:
 *     host: "localhost"       → this.host
 *     port: 3306              → this.port
 *     name: "spring_basics_db" → this.name
 *     credentials:
 *       username: "admin"     → this.credentials.username
 *       password: "secret123" → this.credentials.password
 *
 * Requisitos:
 *   - Los campos deben tener SETTERS (Spring los usa para asignar valores).
 *   - La clase debe estar registrada como Bean (@Configuration o @Component).
 */
@Configuration
@ConfigurationProperties(prefix = "database")
@Getter
@Setter
public class DatabaseProperties {

    private String host;
    private int port;
    private String name;
    private Credentials credentials;

    /**
     * Clase interna para mapear el bloque anidado "database.credentials".
     * También necesita getters y setters.
     */
    @Getter
    @Setter
    public static class Credentials {
        private String username;
        private String password;
    }

    /**
     * Devuelve un resumen de la configuración (sin exponer la contraseña completa).
     */
    public String getSummary() {
        return String.format("DB: %s:%d/%s (user: %s)",
                host, port, name,
                credentials != null ? credentials.getUsername() : "N/A");
    }
}

