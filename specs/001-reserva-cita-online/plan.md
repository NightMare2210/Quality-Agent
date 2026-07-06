# Implementation Plan: Reserva de cita en línea 24/7

**Branch**: `001-reserva-cita-online` | **Date**: 2026-07-06 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-reserva-cita-online/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

El paciente consulta franjas horarias disponibles de un médico y confirma una de
ellas; el sistema registra la cita de forma atómica (garantizando que dos pacientes
nunca reserven la misma franja) y envía la confirmación por WhatsApp. Se implementa
como un Use Case de Clean Architecture (`ReservarCitaUseCase`) sobre puertos de
persistencia y notificación, expuesto vía un contrato OpenAPI (`GET
/doctors/{doctorId}/slots`, `POST /appointments`) generado con `openapi-generator`, con
concurrencia resuelta por una restricción de unicidad en base de datos (ver
research.md).

## Technical Context

**Language/Version**: Java 17

**Primary Dependencies**: Spring Boot 4.1.0 (`spring-boot-starter-webmvc`,
`spring-boot-starter-data-jpa`, `spring-boot-starter-oauth2-resource-server` para
validar el JWT de `bearerAuth` — research.md #8), Lombok, `openapi-generator`
(generador `spring`, `interfaceOnly`), Cucumber-JVM 7.34.0 + JUnit 5 Platform
(BDD), JaCoCo (cobertura), Twilio Java SDK (adapter de notificación WhatsApp —
ver research.md #3)

**Storage**: H2 (modo archivo), única base de datos del proyecto — decisión
explícita en research.md #1, no asumida del `runtimeOnly` en `build.gradle`. El
esquema y los datos precargados viven versionados en `src/main/resources/`
(`schema.sql` + `data.sql`), con `ddl-auto: none` para que Hibernate no genere el
DDL por su cuenta (research.md #7). **Nota de alineación** (hallazgo D1 de
`/speckit-analyze`): la constitución restringe H2 a tests/desarrollo; esta
historia lo usa también como el único almacenamiento del alcance académico
completo porque no existe un entorno de producción separado — queda documentado
como tensión aceptada en research.md #1, pendiente de una enmienda explícita de
la constitución si el proyecto adquiere un despliegue real en el futuro

**Testing**: JUnit 5 (unit, Use Cases con dobles de prueba), `@DataJpaTest` H2
(integration, adapter de persistencia y su `UNIQUE constraint`), Cucumber-JVM +
`@SpringBootTest(webEnvironment = RANDOM_PORT)` (functional, contrato HTTP completo)
— los tres niveles exigidos por la constitución (Principio II)

**Target Platform**: Servicio web backend, Tomcat embebido (Spring Boot), sin
requisitos de plataforma específicos más allá de un JVM 17

**Project Type**: web-service (proyecto Gradle único, capas de Clean Architecture
como paquetes internos, no módulos separados)

**Performance Goals**: Confirmación por WhatsApp enviada dentro del primer minuto
tras confirmar la reserva (SC-002); sin meta de throughput explícita — escala
académica (decenas de reservas concurrentes, no miles)

**Constraints**: Cero tolerancia a doble reserva de una misma franja (SC-003/FR-006) —
resuelto con restricción de unicidad transaccional, no con validación aplicativa
"leer-luego-escribir" (ver research.md #2)

**Scale/Scope**: Una clínica, un número reducido de médicos y franjas por día; sin
requisito de multi-tenant en esta historia

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Evaluación |
|---|---|
| I. Clean Architecture | **PASS**. `FranjaHoraria`/`Cita`/`Paciente`/`Medico` son POJOs de dominio (data-model.md); `ReservarCitaUseCase` depende de los puertos `FranjaHorariaRepositoryPort`, `CitaRepositoryPort`, `NotificacionCitaPort` (interfaces), implementados por adapters JPA y Twilio en la capa externa. Ningún tipo de Spring/JPA se filtra al dominio o al Use Case. |
| II. BDD Testing Discipline | **PASS**. Los dos Acceptance Scenarios de spec.md se llevan literalmente a un `.feature` Given-When-Then (quickstart.md); se cubren los tres niveles (unit/integration/functional) descritos en research.md #6. |
| III. SOLID, YAGNI & DRY | **PASS**. Un solo adapter de notificación (Twilio) detrás de un puerto — no se construye una abstracción multi-proveedor que nadie pidió (YAGNI). El contrato OpenAPI vive en un único archivo raíz, no duplicado por feature (DRY, research.md #5). |
| IV. API-First Contract Design | **PASS**. `contracts/openapi.yml` (raíz) se extendió con los endpoints de esta historia antes de escribir cualquier controller; `openApiGenerate` ya corrió exitosamente contra el contrato actualizado. |
| V. Quality Gates (Coverage & JaCoCo) | **PASS**. `jacocoTestCoverageVerification` (80% por clase, 80% global) ya está wireado a `check` desde el setup de build; esta historia no lo modifica, solo debe cumplirlo. |

**Tensión conocida (no bloqueante)**: la Sección "Technology & Tooling Constraints"
de la constitución restringe H2 a tests/desarrollo; esta historia lo usa como
único almacenamiento para todo el alcance académico (ver Storage arriba y
research.md #1). Se documenta explícitamente en vez de asumirse en silencio —
queda pendiente una enmienda formal de esa sección si el proyecto adquiere un
entorno de producción real. No se trata como violación de un Core Principle
(I–V), sino de la sección de constraints tecnológicos.

No hay violaciones de los cinco Core Principles — la tabla de Complexity
Tracking queda vacía.

## Project Structure

### Documentation (this feature)

```text
specs/001-reserva-cita-online/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md        # Phase 1 output (/speckit-plan command)
├── quickstart.md        # Phase 1 output (/speckit-plan command)
├── contracts/           # Phase 1 output (/speckit-plan command) — fragmento de
│                         # trazabilidad; el contrato ejecutable vive en /contracts (raíz)
└── tasks.md             # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)

```text
contracts/
└── openapi.yml                              # fuente de verdad única (API-First)

src/main/resources/
├── application.yaml                          # ddl-auto: none, sql.init.mode: always
├── schema.sql                                # DDL: medico, paciente, franja_horaria
│                                              # (con el UNIQUE constraint de FR-006),
│                                              # cita — ver research.md #7
└── data.sql                                  # datos precargados (médicos + franjas
                                               # DISPONIBLE) para correr quickstart.md
                                               # sin pasos manuales

src/main/java/org/ups/citasaludservice/
├── domain/
│   ├── Paciente.java
│   ├── Medico.java
│   ├── FranjaHoraria.java
│   └── Cita.java
├── application/
│   ├── ReservarCitaUseCase.java
│   ├── ConsultarDisponibilidadUseCase.java
│   └── port/
│       ├── FranjaHorariaRepositoryPort.java
│       ├── CitaRepositoryPort.java
│       └── NotificacionCitaPort.java
├── adapter/
│   ├── rest/                                 # implementa las interfaces generadas
│   │   └── CitasController.java              # por openApiGenerate (interfaceOnly)
│   ├── persistence/                          # JPA entities + repos, implementan
│   │   └── ...                               # los *RepositoryPort
│   └── notification/
│       └── TwilioWhatsAppNotificationAdapter.java
└── config/
    └── ...

src/test/java/org/ups/citasaludservice/
├── unit/                 # ReservarCitaUseCase con dobles de prueba (JUnit 5)
├── integration/          # @DataJpaTest contra H2 (UNIQUE constraint)
└── functional/           # Cucumber runners + step definitions (@SpringBootTest)

src/test/resources/features/
└── reserva-cita.feature   # Given-When-Then tomado literal de spec.md
```

**Structure Decision**: proyecto Gradle único (no hay frontend/mobile en este
alcance), con las capas de Clean Architecture como paquetes (`domain`,
`application`, `adapter`, `config`) dentro de
`src/main/java/org/ups/citasaludservice`, siguiendo el `group` ya definido en
`build.gradle`. Las interfaces REST generadas por `openApiGenerate` (`interfaceOnly:
true`) se implementan en `adapter/rest`; el dominio no depende de ningún paquete
generado ni de Spring. El esquema de base de datos y los datos de prueba dejan de
depender de que Hibernate los genere o de un seed manual: quedan versionados como
`schema.sql`/`data.sql` en `src/main/resources`, cargados automáticamente por
Spring Boot al arrancar (research.md #7).

## Complexity Tracking

> No aplica — el Constitution Check no tuvo violaciones (ver tabla arriba).
