package com.unir.model;

/**
 * Clase POJO simple que NO es un Bean de Spring por sí sola.
 * Se registrará como Bean a través de la clase de configuración {@link com.unir.configuration.ExampleConfiguration}.
 */
public class Engine {

    private final String type;
    private final int horsepower;

    public Engine(String type, int horsepower) {
        this.type = type;
        this.horsepower = horsepower;
    }

    public String getType() {
        return type;
    }

    public int getHorsepower() {
        return horsepower;
    }

    @Override
    public String toString() {
        return "Engine{type='" + type + "', horsepower=" + horsepower + "}";
    }
}

