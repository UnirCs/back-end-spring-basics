# back-end-spring-basics

Proyecto introductorio de **Spring Boot** para quienes ya conocen Java. Cubre los conceptos fundamentales del framework: **Beans**, **clases de configuración**, **estereotipos** (`@Component`, `@Service`), **inyección de dependencias** (por constructor, por setter y por atributo con `@Value`), **`@Qualifier`** para desambiguar Beans del mismo tipo, **`@ConfigurationProperties`** para mapear bloques completos del YAML, y **scopes** (singleton vs prototype).

---

## Tabla de contenidos

- [Estructura del proyecto](#estructura-del-proyecto)
- [¿Qué es un Bean?](#qué-es-un-bean)
- [Formas de registrar Beans](#formas-de-registrar-beans)
- [Inyección de dependencias](#inyección-de-dependencias)
- [@Qualifier — desambiguando Beans del mismo tipo](#qualifier--desambiguando-beans-del-mismo-tipo)
- [@ConfigurationProperties — mapear un bloque completo del YAML](#configurationproperties--mapear-un-bloque-completo-del-yaml)
- [Scopes: singleton vs prototype](#scopes-singleton-vs-prototype)
- [Referencia de cada fichero](#referencia-de-cada-fichero)
- [Probarlo en acción](#probarlo-en-acción)
- [Configuración](#configuración)

---

## Estructura del proyecto

```
src/main/java/com/unir/
├── SpringBasicsApplication.java          ← Punto de entrada (@SpringBootApplication)
├── configuration/
│   ├── ExampleConfiguration.java         ← Clase @Configuration con @Bean y @Qualifier
│   └── DatabaseProperties.java           ← @ConfigurationProperties (mapeo de bloque YAML)
├── component/
│   ├── AppInfoComponent.java             ← @Component con @Value (inyección por atributo)
│   └── RequestTracker.java               ← @Component con @Scope("prototype")
├── service/
│   ├── GreetingService.java              ← @Service con inyección por CONSTRUCTOR
│   ├── LombokGreetingService.java        ← @Service con @RequiredArgsConstructor (Lombok)
│   └── SetterInjectionService.java       ← @Service con inyección por SETTER
├── controller/
│   └── DemoController.java               ← @RestController que demuestra todo
└── model/
    ├── Car.java                          ← POJO (no es Bean por sí solo)
    └── Engine.java                       ← POJO (no es Bean por sí solo)

src/main/resources/
└── application.yml                       ← Propiedades para @Value y @ConfigurationProperties
```

---

## ¿Qué es un Bean?

Un **Bean** es simplemente un objeto que Spring crea, gestiona y pone a disposición de otros objetos. En lugar de hacer `new MiClase()` manualmente, le dices a Spring _"encárgate tú de crear y mantener esta instancia"_.

Spring almacena todos los Beans en su **ApplicationContext** (el contenedor). Cuando una clase necesita usar otra, Spring se la _inyecta_ automáticamente.

```
┌───────────────────────────────────────────────────────┐
│                ApplicationContext                      │
│                  (Contenedor)                          │
│                                                        │
│   gasolineEngine ──► Engine (singleton, "V8 Turbo")    │
│   electricEngine ──► Engine (singleton, "Electric")    │
│   prototypeEngine ─► Engine (prototype)                │
│   car ─────────────► Car (singleton, usa gasolineEngine)│
│   electricCar ─────► Car (singleton, usa electricEngine)│
│   appInfoComponent ► AppInfoComponent (singleton)      │
│   requestTracker ──► RequestTracker (prototype)        │
│   databaseProperties ► DatabaseProperties (singleton)  │
│   greetingService ─► GreetingService (singleton)       │
│   lombokGreetingService ► LombokGreeting... (singleton)│
│   setterInjectionService ► SetterInjection...(singleton)│
│   demoController ──► DemoController (singleton)        │
└───────────────────────────────────────────────────────┘
```

---

## Formas de registrar Beans

Spring ofrece dos formas principales de decirle _"este objeto es un Bean"_:

### 1. Mediante `@Configuration` + `@Bean` (forma explícita)

Se define una clase anotada con `@Configuration` y dentro, métodos anotados con `@Bean`. Cada método devuelve un objeto que Spring registra en el contenedor.

**Fichero: `ExampleConfiguration.java`**

```java
@Configuration
public class ExampleConfiguration {

    @Bean
    public Engine gasolineEngine() {
        return new Engine("V8 Turbo", 450);       // Bean llamado "gasolineEngine"
    }

    @Bean
    public Engine electricEngine() {
        return new Engine("Electric Motor", 300);  // Bean llamado "electricEngine"
    }

    @Bean
    public Car car(@Qualifier("gasolineEngine") Engine engine) {
        return new Car("UNIR Motors", engine);     // Usa el motor de gasolina
    }

    @Bean
    public Car electricCar(@Qualifier("electricEngine") Engine engine) {
        return new Car("UNIR Electric", engine);  // Usa el motor eléctrico
    }
}
```

**¿Cuándo usar esto?** Cuando la clase **no es tuya** (viene de una librería) o cuando necesitas lógica de construcción personalizada. Las clases `Car` y `Engine` son POJOs normales sin ninguna anotación de Spring.

### 2. Mediante estereotipos: `@Component` / `@Service` (forma automática)

Se anota directamente la clase. Spring la detecta durante el escaneo de componentes que `@SpringBootApplication` activa automáticamente.

```java
@Component                          // Spring: "esto es un Bean"
public class AppInfoComponent { }

@Service                            // Spring: "esto es un Bean de lógica de negocio"
public class GreetingService { }
```

| Anotación | Significado semántico | ¿Diferencia funcional? |
|-----------|----------------------|------------------------|
| `@Component` | Bean genérico | Base de todas |
| `@Service` | Bean de lógica de negocio | No. Es igual que `@Component` |
| `@Repository` | Bean de acceso a datos | Añade traducción de excepciones SQL |
| `@Controller` / `@RestController` | Bean de capa web | Habilita manejo de peticiones HTTP |

> Todas son `@Component` internamente. La diferencia es **semántica**: le dicen al lector (desarrollador) _para qué sirve_ esa clase.

---

## Inyección de dependencias

Inyección de dependencias (DI) significa que **Spring se encarga de pasar las dependencias a tus clases**, en lugar de que tú hagas `new`. Hay tres formas:

### 1. Por constructor ✅ (recomendada)

```java
@Service
public class GreetingService {

    private final AppInfoComponent appInfo;  // final → inmutable

    // Spring llama a este constructor automáticamente pasándole el Bean
    public GreetingService(AppInfoComponent appInfo) {
        this.appInfo = appInfo;
    }
}
```

**Ventajas:**
- Los campos pueden ser `final` → el objeto es inmutable tras la construcción.
- Es imposible tener una instancia con dependencias `null`.
- Es fácil de testear: `new GreetingService(mockAppInfo)`.

> Desde Spring 4.3, si la clase tiene **un solo constructor**, no necesita `@Autowired`.

### 2. Por constructor con Lombok (`@RequiredArgsConstructor`) ✅

```java
@Service
@RequiredArgsConstructor  // Lombok genera el constructor con todos los campos final
public class LombokGreetingService {

    private final AppInfoComponent appInfo;  // Lombok incluye este en el constructor generado
}
```

Lombok genera **en tiempo de compilación** exactamente esto:

```java
public LombokGreetingService(AppInfoComponent appInfo) {
    this.appInfo = appInfo;
}
```

Es la forma más usada en proyectos reales. Mismas ventajas que la inyección por constructor, pero sin escribirlo.

### 3. Por setter ⚠️ (no recomendada)

```java
@Service
public class SetterInjectionService {

    private AppInfoComponent appInfo;  // NO puede ser final

    @Autowired
    public void setAppInfo(AppInfoComponent appInfo) {
        this.appInfo = appInfo;
    }
}
```

Spring crea la instancia primero (con el constructor vacío) y **después** llama al setter anotado con `@Autowired`.

**Desventajas:**
- El campo no puede ser `final` → mutable.
- La dependencia podría ser `null` si algo falla.
- Más difícil de testear sin un framework de mocks.

### 4. Por atributo con `@Value` (para propiedades del `application.yml`)

```java
@Component
public class AppInfoComponent {

    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    @Value("${app.max-connections}")
    private int maxConnections;

    @Value("${app.debug-mode}")
    private boolean debugMode;
}
```

Spring lee los valores del `application.yml` y los inyecta directamente en los campos. Soporta tipos `String`, `int`, `boolean`, etc.

```yaml
# application.yml
app:
  name: "Spring Basics Demo"
  version: "1.0.0"
  max-connections: 10
  debug-mode: true
```

### Tabla resumen

| Tipo | Anotación | ¿Campo `final`? | ¿Recomendada? | Ejemplo en el proyecto |
|------|-----------|-----------------|---------------|------------------------|
| Constructor | _(ninguna)_ | ✅ Sí | ✅ Sí | `GreetingService` |
| Constructor (Lombok) | `@RequiredArgsConstructor` | ✅ Sí | ✅ Sí | `LombokGreetingService` |
| Setter | `@Autowired` en setter | ❌ No | ⚠️ No | `SetterInjectionService` |
| Atributo | `@Value` | ❌ No | ✅ Para config | `AppInfoComponent` |

---

## @Qualifier — desambiguando Beans del mismo tipo

### El problema

Cuando hay **más de un Bean del mismo tipo**, Spring no sabe cuál inyectar y lanza una excepción:

```
NoUniqueBeanDefinitionException: No qualifying bean of type 'Engine':
expected single matching bean but found 3: gasolineEngine, electricEngine, prototypeEngine
```

### La solución: `@Qualifier`

`@Qualifier("nombreDelBean")` le dice a Spring **exactamente cuál Bean** quieres:

```java
@Configuration
public class ExampleConfiguration {

    @Bean
    public Engine gasolineEngine() {              // nombre: "gasolineEngine"
        return new Engine("V8 Turbo", 450);
    }

    @Bean
    public Engine electricEngine() {              // nombre: "electricEngine"
        return new Engine("Electric Motor", 300);
    }

    @Bean
    public Car car(@Qualifier("gasolineEngine") Engine engine) {
        return new Car("UNIR Motors", engine);    // ← usa el V8
    }

    @Bean
    public Car electricCar(@Qualifier("electricEngine") Engine engine) {
        return new Car("UNIR Electric", engine);  // ← usa el eléctrico
    }
}
```

### En el constructor del controlador

Lo mismo aplica al inyectar en constructores. El `DemoController` necesita dos `Car` y dos `Engine`:

```java
@RestController
public class DemoController {

    private final Car car;
    private final Car electricCar;
    private final Engine gasolineEngine;
    private final Engine electricEngine;

    public DemoController(
            @Qualifier("car") Car car,
            @Qualifier("electricCar") Car electricCar,
            @Qualifier("gasolineEngine") Engine gasolineEngine,
            @Qualifier("electricEngine") Engine electricEngine,
            /* ... otros parámetros ... */) {
        this.car = car;
        this.electricCar = electricCar;
        this.gasolineEngine = gasolineEngine;
        this.electricEngine = electricEngine;
    }
}
```

> **Nota:** Cuando se usa `@Qualifier` en parámetros del constructor, **no se puede usar `@RequiredArgsConstructor`** de Lombok porque Lombok no sabe qué `@Qualifier` poner. En esos casos hay que escribir el constructor manualmente.

### ¿Cómo se determina el nombre del Bean?

| Forma de registro | Nombre del Bean |
|-------------------|-----------------|
| `@Bean public Engine gasolineEngine()` | `"gasolineEngine"` (nombre del método) |
| `@Bean("miMotor") public Engine ...` | `"miMotor"` (nombre explícito) |
| `@Component public class AppInfoComponent` | `"appInfoComponent"` (nombre de clase, camelCase) |
| `@Component("tracker") public class ...` | `"tracker"` (nombre explícito) |

---

## @ConfigurationProperties — mapear un bloque completo del YAML

### El problema con `@Value`

`@Value` funciona bien para valores individuales, pero si tienes muchas propiedades relacionadas se vuelve repetitivo y propenso a errores por typos en las claves:

```java
@Value("${database.host}") private String host;
@Value("${database.port}") private int port;
@Value("${database.name}") private String name;
@Value("${database.credentials.username}") private String username;
@Value("${database.credentials.password}") private String password;
```

### La solución: `@ConfigurationProperties`

Mapea un **bloque entero** del `application.yml` a un objeto Java, incluyendo objetos anidados:

**Fichero: `DatabaseProperties.java`**

```java
@Configuration
@ConfigurationProperties(prefix = "database")
@Getter @Setter
public class DatabaseProperties {

    private String host;           // ← database.host
    private int port;              // ← database.port
    private String name;           // ← database.name
    private Credentials credentials;

    @Getter @Setter
    public static class Credentials {
        private String username;   // ← database.credentials.username
        private String password;   // ← database.credentials.password
    }
}
```

**Fichero: `application.yml`**

```yaml
database:
  host: "localhost"
  port: 3306
  name: "spring_basics_db"
  credentials:
    username: "admin"
    password: "secret123"
```

### ¿Cómo funciona?

1. `@ConfigurationProperties(prefix = "database")` le dice a Spring: _"busca todas las propiedades que empiecen por `database.` y mapéalas a los campos de esta clase"_.
2. Spring usa los **setters** para asignar los valores (por eso se necesitan `@Setter` de Lombok o setters manuales).
3. Los objetos anidados (`credentials`) se mapean automáticamente a clases internas con el mismo nombre.
4. La clase debe ser un Bean (anotada con `@Configuration`, `@Component`, etc.).

### @Value vs @ConfigurationProperties

| Característica | `@Value` | `@ConfigurationProperties` |
|----------------|----------|---------------------------|
| Granularidad | Propiedad individual | Bloque completo |
| Objetos anidados | No | ✅ Sí, automáticamente |
| Tipo de campo | Cualquiera | Necesita setters |
| Validación (JSR-303) | No | ✅ Soporta `@NotNull`, `@Min`, etc. |
| Refactorización | Frágil (strings) | Robusta (campos Java) |
| Caso de uso | Pocas propiedades sueltas | Grupos de configuración relacionada |

### Uso en el controlador

`DatabaseProperties` se inyecta como cualquier otro Bean:

```java
public DemoController(DatabaseProperties databaseProperties, /* ... */) {
    this.databaseProperties = databaseProperties;
}

// En el endpoint:
result.put("7_config_properties_summary", databaseProperties.getSummary());
// → "DB: localhost:3306/spring_basics_db (user: admin)"
```

---

## Scopes: singleton vs prototype

El **scope** determina cuántas instancias de un Bean crea Spring.

### Singleton (por defecto)

Spring crea **una sola instancia** y la reutiliza siempre que alguien la pida.

```java
@Bean
public Engine gasolineEngine() {  // scope singleton por defecto
    return new Engine("V8 Turbo", 450);
}
```

```
context.getBean("gasolineEngine") → siempre la MISMA instancia
context.getBean("gasolineEngine") → la MISMA instancia (== true)
```

### Prototype

Spring crea una **nueva instancia** cada vez que se solicita el Bean.

```java
@Bean
@Scope("prototype")
public Engine prototypeEngine() {
    return new Engine("Prototype Hybrid", 200);
}

// O con @Component:
@Component
@Scope("prototype")
public class RequestTracker { }
```

```
context.getBean(RequestTracker.class) → instancia A (id: "a3f2")
context.getBean(RequestTracker.class) → instancia B (id: "7bc1")  ← DIFERENTE
```

### Comparativa

| Scope | Instancias | Cuándo se crea | Caso de uso |
|-------|-----------|----------------|-------------|
| **singleton** | 1 por Bean | Al arrancar la aplicación | Servicios, repositorios, configuración — la mayoría |
| **prototype** | N (una nueva cada vez) | Cada vez que se solicita | Objetos con estado por petición, builders |

> ⚠️ **Importante:** si inyectas un Bean prototype en un Bean singleton mediante constructor, solo se crea UNA vez (cuando se construye el singleton). Para obtener nuevas instancias cada vez, hay que pedirlas al `ApplicationContext` directamente.

---

## Referencia de cada fichero

### `SpringBasicsApplication.java`

```java
@SpringBootApplication
public class SpringBasicsApplication { ... }
```

`@SpringBootApplication` equivale a tres anotaciones juntas:
- `@Configuration` → esta clase puede contener `@Bean`.
- `@EnableAutoConfiguration` → Spring configura automáticamente lo que detecte en el classpath.
- `@ComponentScan` → escanea este paquete y subpaquetes buscando `@Component`, `@Service`, etc.

### `ExampleConfiguration.java` — Clase `@Configuration` con `@Bean` y `@Qualifier`

Define Beans de forma explícita:
- `gasolineEngine()` → `Engine` singleton ("V8 Turbo")
- `electricEngine()` → `Engine` singleton ("Electric Motor")
- `car(@Qualifier("gasolineEngine"))` → `Car` singleton con motor de gasolina
- `electricCar(@Qualifier("electricEngine"))` → `Car` singleton con motor eléctrico
- `prototypeEngine()` → `Engine` prototype

### `DatabaseProperties.java` — `@ConfigurationProperties`

Mapea el bloque `database.*` del `application.yml` a un objeto Java con propiedades anidadas (`Credentials`).

### `AppInfoComponent.java` — `@Component` con `@Value`

Bean singleton detectado por escaneo. Demuestra inyección de propiedades individuales del `application.yml` mediante `@Value`.

### `RequestTracker.java` — `@Component` con `@Scope("prototype")`

Bean prototype. Cada instancia genera un UUID aleatorio para demostrar que son objetos diferentes.

### `GreetingService.java` — `@Service` con inyección por constructor

Inyección manual por constructor. El campo es `final`.

### `LombokGreetingService.java` — `@Service` con `@RequiredArgsConstructor`

Equivalente al anterior pero Lombok genera el constructor. Menos código, mismo resultado.

### `SetterInjectionService.java` — `@Service` con inyección por setter

Demuestra `@Autowired` en un setter. El campo **no** es `final`. Se incluye como ejemplo didáctico de lo que **no se recomienda**.

### `DemoController.java` — `@RestController` con `@Qualifier`

Endpoint `GET /demo?name=Juan` que invoca todos los servicios y Beans para demostrar:
1. Inyección por constructor
2. Inyección por constructor con Lombok
3. Inyección por setter
4. Inyección por `@Value`
5. Beans definidos en `@Configuration`
6. `@Qualifier` para elegir entre Beans del mismo tipo
7. `@ConfigurationProperties` con bloque completo del YAML
8. Scope prototype vs singleton

> El constructor es explícito (no usa `@RequiredArgsConstructor`) porque necesita `@Qualifier` en algunos parámetros.

### `Car.java` y `Engine.java` — POJOs

Clases Java normales **sin ninguna anotación de Spring**. Se convierten en Beans porque `ExampleConfiguration` los registra con `@Bean`.

---

## Probarlo en acción

```bash
# Compilar
mvn clean package -DskipTests

# Ejecutar
java -jar target/spring-basics-0.0.1-SNAPSHOT.jar
```

### Probar el endpoint

```bash
curl http://localhost:8080/demo?name=Juan
```

### Respuesta esperada

```json
{
  "1_constructor_injection": "¡Hola Juan! Bienvenido a Spring Basics Demo",
  "2_lombok_constructor": "¡Hola Juan! (Lombok) — Conectado a Spring Basics Demo v1.0.0",
  "3_setter_injection": "Estado del sistema (setter): Spring Basics Demo | Debug: true",
  "4_value_injection": "App: Spring Basics Demo v1.0.0 | Max Connections: 10 | Debug: true",
  "5_configuration_bean": "Car{brand='UNIR Motors', engine=Engine{type='V8 Turbo', horsepower=450}}",
  "6_qualifier_gasoline_engine": "Engine{type='V8 Turbo', horsepower=450}",
  "6_qualifier_electric_engine": "Engine{type='Electric Motor', horsepower=300}",
  "6_qualifier_car_gasoline": "Car{brand='UNIR Motors', engine=Engine{type='V8 Turbo', horsepower=450}}",
  "6_qualifier_car_electric": "Car{brand='UNIR Electric', engine=Engine{type='Electric Motor', horsepower=300}}",
  "7_config_properties_summary": "DB: localhost:3306/spring_basics_db (user: admin)",
  "7_config_properties_host": "localhost",
  "7_config_properties_port": 3306,
  "7_config_properties_credentials_user": "admin",
  "8_prototype_instance_1": "a3f2b1c9",
  "8_prototype_instance_2": "7bc1d4e8",
  "8_prototype_are_same": false
}
```

> Observa que los `6_qualifier_*` devuelven motores y coches **diferentes** según el `@Qualifier` usado. Y que `8_prototype_*` tienen IDs **diferentes** (son instancias distintas).

### Logs de arranque

En la consola verás los `System.out.println` que confirman cuándo se crea cada Bean:

```
>>> Creando Bean 'gasolineEngine' (singleton)
>>> Creando Bean 'electricEngine' (singleton)
>>> Creando Bean 'car' (singleton) con engine: V8 Turbo
>>> Creando Bean 'electricCar' (singleton) con engine: Electric Motor
>>> Creando GreetingService con inyección por CONSTRUCTOR
>>> SetterInjectionService: inyectando AppInfoComponent por SETTER
```

Los Beans singleton se crean **una vez al arrancar**. Los prototype (`RequestTracker`, `prototypeEngine`) se crean **solo cuando se solicitan**.

---

## Configuración

### `application.yml`

```yaml
server:
  port: ${PORT:8080}

# Propiedades individuales → @Value
app:
  name: "Spring Basics Demo"
  version: "1.0.0"
  max-connections: 10
  debug-mode: true

# Bloque completo → @ConfigurationProperties
database:
  host: "localhost"
  port: 3306
  name: "spring_basics_db"
  credentials:
    username: "admin"
    password: "secret123"
```

| Propiedad | Tipo | Inyectado con | Usado en |
|-----------|------|---------------|----------|
| `server.port` | `int` | Spring Boot | Configuración del servidor |
| `app.name` | `String` | `@Value` | `AppInfoComponent` |
| `app.version` | `String` | `@Value` | `AppInfoComponent` |
| `app.max-connections` | `int` | `@Value` | `AppInfoComponent` |
| `app.debug-mode` | `boolean` | `@Value` | `AppInfoComponent` |
| `database.host` | `String` | `@ConfigurationProperties` | `DatabaseProperties` |
| `database.port` | `int` | `@ConfigurationProperties` | `DatabaseProperties` |
| `database.name` | `String` | `@ConfigurationProperties` | `DatabaseProperties` |
| `database.credentials.username` | `String` | `@ConfigurationProperties` | `DatabaseProperties.Credentials` |
| `database.credentials.password` | `String` | `@ConfigurationProperties` | `DatabaseProperties.Credentials` |
