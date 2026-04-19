package com.unir.model;

/**
 * POJO simple. Se registrará como Bean desde {@link com.unir.configuration.ExampleConfiguration}.
 * Se usa para demostrar inyección de un Bean en otro.
 */
public class Car {

    private final String brand;
    private final Engine engine;

    public Car(String brand, Engine engine) {
        this.brand = brand;
        this.engine = engine;
    }

    public String getBrand() {
        return brand;
    }

    public Engine getEngine() {
        return engine;
    }

    @Override
    public String toString() {
        return "Car{brand='" + brand + "', engine=" + engine + "}";
    }
}
