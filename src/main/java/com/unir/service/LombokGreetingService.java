package com.unir.service;

import com.unir.component.AppInfoComponent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Demuestra que @RequiredArgsConstructor de Lombok es EQUIVALENTE
 * a escribir manualmente un constructor con todos los campos final.
 *
 * Lombok genera en tiempo de compilación:
 *
 *   public LombokGreetingService(AppInfoComponent appInfo) {
 *       this.appInfo = appInfo;
 *   }
 *
 * Es decir, es inyección por constructor, pero sin escribirlo.
 * Es la forma más usada en proyectos reales con Spring + Lombok.
 */
@Service
@RequiredArgsConstructor
public class LombokGreetingService {

    // Lombok genera un constructor con este campo (porque es final)
    private final AppInfoComponent appInfo;

    public String greet(String name) {
        return String.format("¡Hola %s! (Lombok) — Conectado a %s v%s",
                name, appInfo.getAppName(), appInfo.getAppVersion());
    }
}

