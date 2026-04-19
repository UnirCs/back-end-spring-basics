package com.unir.service;

import com.unir.component.AppInfoComponent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Demuestra INYECCIÓN POR SETTER.
 *
 * Spring llama al método anotado con @Autowired DESPUÉS de crear la instancia.
 * A diferencia de la inyección por constructor:
 *   - El campo NO puede ser final (se asigna después de la construcción).
 *   - La dependencia podría ser null si algo falla silenciosamente.
 *   - Es más difícil de testear sin un framework de mocks.
 *
 * ⚠️ NO es la forma recomendada. Se muestra con fines didácticos.
 */
@Slf4j
@Service
public class SetterInjectionService {

    // No puede ser final: se asigna después del constructor
    private AppInfoComponent appInfo;

    /**
     * Spring detecta @Autowired en el setter y lo invoca automáticamente
     * tras construir la instancia, pasándole el Bean de AppInfoComponent.
     */
    @Autowired
    public void setAppInfo(AppInfoComponent appInfo) {
        log.info(">>> SetterInjectionService: inyectando AppInfoComponent por SETTER");
        this.appInfo = appInfo;
    }

    public String getStatus() {
        return String.format("Estado del sistema (setter): %s | Debug: %s",
                appInfo.getAppName(), appInfo.isDebugMode());
    }
}

