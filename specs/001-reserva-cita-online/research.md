# Research: Reserva de cita en línea 24/7

**Date**: 2026-07-06
**Feature**: [spec.md](./spec.md)

## 1. Persistencia: ¿qué base de datos usamos, y para qué entornos?

- **Decision**: H2 (modo archivo, `~/citasalud-db` o similar) como único almacenamiento
  para este proyecto académico, para todos los entornos (dev, test, "producción" de la
  práctica). No se introduce un motor productivo distinto (Postgres/MySQL) porque no
  hay un entorno de despliegue real fuera del alcance de la materia.
- **Rationale**: `build.gradle` ya trae `com.h2database:h2` como `runtimeOnly` y
  `spring-boot-h2console`. La constitución (Sección "Technology & Tooling
  Constraints") exige que esta elección se documente explícitamente en vez de
  asumirse — queda registrada acá como decisión explícita, no como default implícito.
- **Alternatives considered**: PostgreSQL (rechazado: agrega infraestructura de
  despliegue sin que el alcance de la práctica lo requiera); persistencia en memoria
  pura sin JPA (rechazado: rompe el principio de Interface Adapters con puertos de
  persistencia reales y dificulta probar con `@DataJpaTest`).
- **⚠️ Nota de alineación con la constitución (hallazgo D1 de `/speckit-analyze`)**:
  la constitución (Sección "Technology & Tooling Constraints") dice literalmente
  que *"H2 is permitted for tests and local development only"*. Esta feature usa H2
  también como el único almacenamiento para el equivalente de "producción" de la
  práctica, porque **no existe un entorno de despliegue productivo real** fuera de
  la materia — no hay una segunda base de datos que documentar. Esto queda anotado
  acá como una tensión conocida y aceptada para el alcance académico de este
  proyecto, no como un default silencioso: si en algún momento este proyecto
  adquiere un entorno de despliegue real separado del académico, la constitución
  deberá enmendarse explícitamente (vía `/speckit.constitution`) para reconocer
  este caso, o el proyecto deberá adoptar un motor productivo real en ese momento.

## 2. Concurrencia: ¿cómo se garantiza 0% de dobles reservas (SC-003 / FR-006)?

- **Decision**: Restricción de unicidad a nivel de base de datos sobre
  (`medico_id`, `fecha`, `hora_inicio`) en la tabla de franjas/citas, más una
  transacción que intenta el `INSERT`/actualización de estado de la franja y captura
  la violación de unicidad como resultado de negocio (franja no disponible), no como
  error técnico no controlado.
- **Rationale**: Un `UNIQUE constraint` es la única garantía que sobrevive a
  condiciones de carrera reales (dos requests casi simultáneos); una verificación
  "leer disponibilidad, luego escribir" sin el constraint puede dejar pasar ambas
  escrituras. El Use Case (`ReservarCitaUseCase`) traduce esa violación en el
  resultado de dominio "franja no disponible", cumpliendo FR-007 sin filtrar detalles
  de infraestructura (SQL) hacia capas internas — el puerto de persistencia devuelve un
  resultado de dominio (`SlotNoDisponibleException` o similar), no una excepción JPA.
- **Alternatives considered**: Lock pesimista (`SELECT ... FOR UPDATE`) sobre la fila
  de la franja (rechazado como único mecanismo: más costoso y no cubre el caso de alta
  concurrencia sin el constraint como respaldo; se puede combinar pero el constraint es
  el mínimo no negociable); lock optimista con `@Version` (rechazado como mecanismo
  principal: sigue permitiendo que ambas transacciones "ganen" la lectura inicial y
  solo se resuelve en el commit, generando reintentos innecesarios para un caso de uso
  que es, en esencia, una inserción única).

## 3. Notificación por WhatsApp (FR-005)

- **Decision**: Definir un puerto de dominio `NotificacionCitaPort` (Use Case
  layer) con una única implementación concreta en Interface Adapters usando la
  **Twilio WhatsApp Business API (sandbox)** como proveedor.
- **Rationale**: Twilio tiene un sandbox gratuito para WhatsApp pensado para
  desarrollo/pruebas (sin aprobación previa de Meta), lo cual encaja con el alcance
  académico de la práctica, y su SDK de Java es directo de integrar como un adapter
  Spring. Al quedar detrás de un puerto (Dependency Inversion, Principio III de la
  constitución), cambiar de proveedor en el futuro no toca el Use Case.
- **Alternatives considered**: WhatsApp Cloud API directa de Meta (rechazada para
  este alcance: requiere verificación de negocio más pesada); email/SMS como canal
  principal (rechazado: el criterio de aceptación pide explícitamente WhatsApp).
- **Note**: Si el envío a Twilio falla (número inválido, sandbox no unido, etc.), el
  Use Case **no** revierte la reserva ya persistida — la cita ya es válida (ver Edge
  Cases del spec) y el fallo de notificación se registra pero no bloquea FR-003/FR-004.

## 4. Identidad del paciente (FR-008)

- **Decision**: El `patientId` (o equivalente) se resuelve del principal
  autenticado en el servidor (por ejemplo, vía `SecurityContext` o un `Principal`
  inyectado), **nunca** se recibe como campo en el body de `POST /appointments`.
- **Rationale**: Aceptar un `patientId` provisto por el cliente permitiría que un
  paciente reserve (o consulte) en nombre de otro — una violación de autorización, no
  solo un detalle de implementación. El contrato OpenAPI declara el endpoint protegido
  (`security: bearerAuth`) sin implementar aquí el mecanismo de autenticación completo,
  que queda fuera de alcance de esta historia (ver Assumptions del spec).
- **Alternatives considered**: Recibir `patientId` en el body (rechazado por el
  riesgo de autorización descrito arriba).

## 5. Contrato OpenAPI: ¿un contrato por feature o uno solo para todo el servicio?

- **Decision**: Un único contrato fuente de verdad en `contracts/openapi.yml` (raíz
  del repo), que es el que ya está cableado a la tarea Gradle `openApiGenerate`. Esta
  feature **extiende** ese archivo raíz (agrega paths/schemas), y
  `specs/001-reserva-cita-online/contracts/openapi.yml` contiene el fragmento
  correspondiente a esta historia como registro de trazabilidad, no como una segunda
  fuente de verdad.
- **Rationale**: Mantener dos contratos completos y "vivos" en paralelo violaría DRY
  (Principio III) y generaría el riesgo de que el generador use un contrato
  desactualizado. La constitución permite ambas ubicaciones; se elige la raíz como
  única fuente ejecutable.
- **Alternatives considered**: Contrato completo duplicado por feature (rechazado:
  DRY); mover el contrato a `specs/.../contracts/` y repuntar el plugin de Gradle ahí
  (rechazado: rompe la referencia ya configurada para features futuras que también
  necesitan aportar a un contrato único de servicio).

## 6. Testing BDD: mapeo de niveles

- **Decision**: Los dos escenarios Gherkin del spec (`spec.md`) se llevan
  literalmente a un `.feature` file. Nivel **unit**: `ReservarCitaUseCase` con el
  puerto de persistencia y notificación mockeados (JUnit 5 + Mockito, sin Cucumber).
  Nivel **integration**: adapter de persistencia contra H2 real vía `@DataJpaTest`,
  probando el `UNIQUE constraint` de la Decisión 2. Nivel **functional**: Cucumber +
  `@SpringBootTest(webEnvironment = RANDOM_PORT)` ejercitando el contrato HTTP
  completo (`POST /appointments`, `GET .../slots`) con el adapter de WhatsApp
  reemplazado por un test double (no se llama a Twilio real en tests).
- **Rationale**: Cumple Principio II de la constitución (unit + integration +
  functional, todo en Given-When-Then) sin acoplar los tests unitarios a Spring ni los
  tests funcionales a un proveedor externo real.

## 7. Esquema y datos precargados: ¿dónde y cómo?

- **Decision**: El DDL vive en `src/main/resources/schema.sql` (tablas `medico`,
  `paciente`, `franja_horaria`, `cita`, con el `UNIQUE constraint` de la Decisión 2
  explícito ahí) y los datos precargados en `src/main/resources/data.sql`
  (médicos y franjas `DISPONIBLE` de ejemplo para poder correr `quickstart.md` sin
  pasos manuales). Se fija `spring.jpa.hibernate.ddl-auto: none` y
  `spring.sql.init.mode: always` en `application.yaml`, para que **`schema.sql` sea
  la única fuente del esquema** — Hibernate no genera ni valida DDL por su cuenta.
- **Rationale**: Spring Boot ejecuta `schema.sql`/`data.sql` automáticamente al
  arrancar contra una base embebida (H2) sin código adicional. Dejar que Hibernate
  genere el esquema (`ddl-auto: update`) en paralelo a un `schema.sql` manual es una
  fuente clásica de bugs (dos definiciones de la misma tabla que pueden divergir, o
  Hibernate fallando al chocar con una tabla que `schema.sql` ya creó) — con
  `ddl-auto: none` el `UNIQUE constraint` que garantiza FR-006 queda definido en un
  solo lugar, versionado, legible sin levantar la app. Esto reemplaza la idea inicial
  de un `data-dev.sql` bajo un profile `dev` (una versión anterior de `tasks.md`,
  ya reemplazada): ahora el seed es parte del arranque estándar del módulo, no de
  un perfil opcional.
- **Alternatives considered**: `ddl-auto: update` generando el esquema desde las
  entidades JPA (rechazado: el `UNIQUE constraint` multi-columna terminaría definido
  implícitamente vía anotaciones `@Table(uniqueConstraints = ...)`, más difícil de
  auditar a simple vista y con el riesgo de divergencia descrito arriba); herramienta
  de migraciones tipo Flyway/Liquibase (rechazada por YAGNI: para el alcance de esta
  práctica, con una sola base H2 y sin múltiples entornos versionados, agregar un
  motor de migraciones es complejidad que nadie pidió).

## 8. Mecanismo mínimo de autenticación (FR-008, hallazgo C1 de `/speckit-analyze`)

- **Decision**: Validar el `bearerAuth` ya declarado en el contrato con un JWT
  firmado con un **secreto simétrico de desarrollo** (HS256), usando
  `NimbusJwtDecoder.withSecretKey(secretKey).build()` de Spring Security (sin
  `issuer-uri` ni JWK set — no hay un Identity Provider real en este alcance). El
  `pacienteId` se extrae del claim estándar `sub` del token. Para los tests
  Cucumber (T014), se crea una pequeña utilidad de test que firma tokens válidos
  con el mismo secreto (vía `NimbusJwtEncoder.withSecretKey(...)`), para poder
  simular "el paciente X está autenticado" sin implementar login real.
- **Rationale**: El contrato OpenAPI de esta historia ya declara
  `security: bearerAuth` (research.md #4) — cambiarlo ahora a otro esquema
  reabriría un archivo ya validado contra `openApiGenerate`. Un secreto simétrico
  evita construir un Identity Provider completo (fuera de alcance, ver Assumptions
  de spec.md) mientras sigue siendo un JWT real y verificable, no un header de
  confianza ciega. Es el mínimo necesario para que T009 (`SecurityConfig`) y T014
  (tests funcionales) sean implementables sin ambigüedad.
- **Alternatives considered**: Header custom sin validación (ej. `X-Paciente-Id`)
  — más simple, pero exige reabrir y cambiar el `securityScheme` del contrato ya
  extendido, y no protege ni siquiera mínimamente el endpoint (cualquiera podría
  poner el id que quiera); Identity Provider externo (Keycloak, Auth0, etc.) —
  rechazado por YAGNI, es infraestructura que esta historia no necesita.
- **Note**: el secreto simétrico se configura como propiedad de aplicación
  (`app.security.jwt.secret`, solo para desarrollo/test) — no se implementa emisión
  de tokens para usuarios reales (login), eso sigue fuera de alcance de esta
  historia.

## 9. Dependencias de runtime que `openapi-generator` da por sentadas

- **Decision**: Se agregaron a `build.gradle`: `spring-boot-starter-validation`
  (jakarta.validation, usado por `@Valid`/`@NotNull` en el código generado),
  `io.swagger.core.v3:swagger-annotations-jakarta` (anotaciones `@Schema`/
  `@Operation` del código generado) y `org.openapitools:jackson-databind-nullable`
  (tipo `JsonNullable` que el generador importa siempre, aunque no se use).
- **Rationale**: `openapi-generator` con `interfaceOnly: true` asume que el
  proyecto consumidor ya trae estas tres dependencias — no las agrega por su
  cuenta. Sin ellas, `compileJava` falla con ~100 errores en código que uno nunca
  escribió a mano (`CitasApi.java`, los DTOs), lo cual puede confundirse con un
  bug propio si no se lee con cuidado el `symbol: class X location:` de cada
  error.

## 10. Fragmentación de módulos de test en Spring Boot 4 (hallazgos al correr T020/T021)

- **Decision**: Además de `spring-boot-starter-webmvc-test`/`data-jpa-test`, se
  agregó `spring-boot-starter-test` (trae JUnit Jupiter/Mockito/AssertJ, que los
  módulos de test-slice ya NO incluyen por separado) y
  `spring-boot-restclient` (provee `RestTemplateBuilder`, requerido por la
  auto-configuración de `TestRestTemplate`). `CucumberSpringConfiguration` quedó
  con `@AutoConfigureTestRestTemplate` explícito, y las importaciones de
  `@DataJpaTest`/`TestRestTemplate` apuntan a sus paquetes nuevos:
  `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` y
  `org.springframework.boot.resttestclient.TestRestTemplate` (no los paquetes
  "clásicos" de Spring Boot 2/3, que ya no existen en la 4.x).
- **Rationale**: Spring Boot 4 modularizó el testing framework en piezas más
  chicas; varias clases que antes venían "gratis" con `spring-boot-starter-test`
  ahora requieren una dependencia y/o una anotación explícitas. Esto no es
  discoverable leyendo el código — solo aparece al compilar/correr contra un JDK
  real, que es exactamente lo que este entorno no permitía hacer hasta instalar
  JDK 17.
- **Cucumber-JVM 7.34.0 no descubre escenarios bajo JUnit 6**: Spring Boot 4.1
  fuerza `junit-platform`/`junit-jupiter` a la versión 6.0.3; `cucumber-bom`
  7.34.0 (compilado contra JUnit Platform 1.14.x) fallaba silenciosamente
  (`NoTestsDiscoveredException`, sin más detalle). Se resolvió subiendo a
  `cucumber-bom:7.34.4` (parche más reciente disponible), que sí descubre y
  ejecuta los escenarios correctamente.
- **`server.servlet.context-path: /api`**: el contrato declara
  `servers: - url: /api` (research.md), pero nada en la implementación hacía que
  el servidor real sirviera bajo ese prefijo — las rutas vivían en `/appointments`,
  no `/api/appointments`. Se agregó `server.servlet.context-path: /api` en
  `application.yaml` para que el servicio real cumpla lo que su propio contrato
  documenta. Nota para quien escriba clientes de prueba: `TestRestTemplate`
  auto-configurado ya incluye el context-path en su URI raíz, así que dentro de
  tests se llama a `/appointments` (sin `/api`); `curl` contra el servidor real
  sí necesita `/api/appointments` completo.
- **`@Modifying` de Spring Data JPA exige una transacción activa en el punto de
  llamada**: a diferencia de `save()`/`findById()` (que Spring Data envuelve en
  su propia transacción por defecto), un método de repositorio con `@Query` +
  `@Modifying` no arranca transacción propia — si se llama desde un método sin
  `@Transactional` (como un step de Cucumber), falla con
  `TransactionRequiredException`. Se agregó `@Transactional` (de Spring, código
  de test) al step que reserva una franja directamente contra el repositorio
  para simular "franja ya ocupada".
- **`ConsultarDisponibilidadUseCase`/`ReservarCitaUseCase` no se registraban como
  bean**: al ser POJOs sin anotaciones de Spring (Principio I), nada los
  registraba en el contenedor. Se agregó `config/UseCaseConfig.java`
  (`@Configuration` con métodos `@Bean` que hacen `new` explícito) — el Use Case
  sigue sin saber que Spring existe, pero alguien en la capa externa tiene que
  construirlo igual.
- **Cobertura de JaCoCo**: se excluyó del cómputo el código generado por
  `openapi-generator` (`adapter/rest/api/**`, `adapter/rest/dto/**`) y la clase
  `CitasaludServiceApplication` (solo `main()`, sin lógica propia) — exigirles
  80% de cobertura a getters/setters/toString autogenerados no mide nada útil.
  Con esa exclusión más tests nuevos para dominio, `TwilioWhatsAppNotification
  Adapter`, `GlobalExceptionHandler`, `CitasController` y los adapters de
  persistencia, `./gradlew check` pasa con 80%/clase y 80%/global reales.
