---

description: "Task list for Reserva de cita en línea 24/7 (US-01)"
---

# Tasks: Reserva de cita en línea 24/7

**Input**: Design documents from `/specs/001-reserva-cita-online/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/,
quickstart.md

**Tests**: Incluidas y OBLIGATORIAS — la constitución (Principio II, BDD Testing
Discipline) exige unit + integration + functional para toda historia, no son
opcionales en este proyecto.

**Organization**: Una sola historia de usuario (US1, P1) — es todo el alcance de esta
feature.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Puede correr en paralelo (archivos distintos, sin dependencias entre sí)
- **[Story]**: US1 (única historia de esta feature)
- Se incluye la ruta de archivo exacta en cada tarea

## Path Conventions

Proyecto Gradle único (ver plan.md → Project Structure):

- `src/main/resources/` (schema.sql, data.sql, application.yaml)
- `src/main/java/org/ups/citasaludservice/{domain,application,adapter,config}`
- `src/test/java/org/ups/citasaludservice/{unit,integration,functional}`
- `src/test/resources/features/`
- `contracts/openapi.yml` (raíz — ya extendido en la fase de plan)

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Preparar el esqueleto de paquetes y la configuración externa que esta
historia necesita (Twilio, Cucumber). El contrato OpenAPI y JaCoCo/openapi-generator
ya quedaron configurados en `build.gradle` en un paso previo — no se repiten acá.

- [ ] T001 Crear el esqueleto de paquetes de Clean Architecture: `domain/`,
      `application/`, `application/port/`, `adapter/rest/`, `adapter/persistence/`,
      `adapter/notification/`, `config/` dentro de
      `src/main/java/org/ups/citasaludservice/`
- [ ] T002 [P] Agregar dependencia del Twilio Java SDK en `build.gradle` y las
      propiedades de configuración del sandbox de WhatsApp (`account.sid`,
      `auth.token`, `from.number`) en `src/main/resources/application.yaml`
- [ ] T003 [P] Crear el scaffolding de Cucumber: `RunCucumberTest.java` (JUnit
      Platform Suite, `@Suite` + `@IncludeEngines("cucumber")`) y
      `CucumberSpringConfiguration.java` (`@CucumberContextConfiguration` +
      `@SpringBootTest(webEnvironment = RANDOM_PORT)`) en
      `src/test/java/org/ups/citasaludservice/functional/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Esquema de base de datos, datos precargados, dominio, puertos,
persistencia y seguridad mínima que la historia necesita antes de poder
implementar el flujo de reserva.

**⚠️ CRITICAL**: Ningún task de la Fase 3 puede empezar hasta que esta fase esté
completa.

- [ ] T004 [P] Crear las entidades de dominio `Paciente`, `Medico`,
      `FranjaHoraria` (con `estado`: `DISPONIBLE`/`RESERVADA`) y `Cita` como POJOs,
      según data-model.md, en `src/main/java/org/ups/citasaludservice/domain/`
- [ ] T005 [P] Definir los puertos `FranjaHorariaRepositoryPort`,
      `CitaRepositoryPort` y `NotificacionCitaPort` (interfaces) en
      `src/main/java/org/ups/citasaludservice/application/port/`
- [ ] T006 [P] Crear `src/main/resources/schema.sql` con el DDL de las tablas
      `medico`, `paciente`, `franja_horaria` (con el `UNIQUE constraint` sobre
      `medico_id`, `fecha`, `hora_inicio` — research.md #2 y #7) y `cita` (con
      `franja_horaria_id` único); fijar `spring.jpa.hibernate.ddl-auto: none` y
      `spring.sql.init.mode: always` en `src/main/resources/application.yaml` para
      que `schema.sql` sea la única fuente del esquema
- [ ] T007 Crear las entidades JPA (`FranjaHorariaJpaEntity`, `CitaJpaEntity`) y
      sus `Repository` de Spring Data, mapeando 1:1 contra `schema.sql`, en
      `src/main/java/org/ups/citasaludservice/adapter/persistence/`
      (depende de: T004, T006)
- [ ] T008 Crear `src/main/resources/data.sql` con datos precargados (un médico +
      franjas horarias en estado `DISPONIBLE` para los próximos días) para que
      `quickstart.md` corra sin pasos manuales (research.md #7)
      (depende de: T006)
- [ ] T009 [P] Configurar la resolución del paciente autenticado (sin implementar
      login completo — fuera de alcance): un `Principal`/`SecurityContext` mínimo
      que expone el `pacienteId` a los controllers, en
      `src/main/java/org/ups/citasaludservice/config/SecurityConfig.java`
- [ ] T010 [P] Crear un manejador global de excepciones que traduzca los
      resultados de dominio "franja no disponible" / "franja no encontrada" a
      `409`/`404` con el schema `ErrorResponse` del contrato, en
      `src/main/java/org/ups/citasaludservice/adapter/rest/GlobalExceptionHandler.java`

**Checkpoint**: esquema, datos, dominio, puertos, persistencia y seguridad listos —
puede empezar la implementación de US1.

---

## Phase 3: User Story 1 - Reservar una cita fuera del horario de atención telefónica (Priority: P1) 🎯 MVP

**Goal**: el paciente consulta franjas disponibles de un médico, confirma una, y el
sistema registra la cita de forma atómica (sin dobles reservas) y envía la
confirmación por WhatsApp.

**Independent Test**: ejecutar los dos escenarios de `quickstart.md` — reservar una
franja disponible (201 + notificación) e intentar reservar una franja ya ocupada
(409 + invitación a elegir otra).

### Tests for User Story 1 ⚠️ (obligatorios — constitución Principio II)

> **Escribir estos tests PRIMERO y verificar que fallan antes de implementar
> (Red-Green-Refactor)**

- [ ] T011 [P] [US1] Escribir el `.feature` Gherkin con los dos Acceptance
      Scenarios de spec.md, literales, en
      `src/test/resources/features/reserva-cita.feature`
- [ ] T012 [P] [US1] Unit test de `ReservarCitaUseCase` (caso éxito y caso "franja
      no disponible") con dobles de prueba de los tres ports, en
      `src/test/java/org/ups/citasaludservice/unit/ReservarCitaUseCaseTest.java`
      (depende de: T005)
- [ ] T013 [P] [US1] Integration test `@DataJpaTest` sobre el repositorio de
      `FranjaHorariaJpaEntity` verificando que el `UNIQUE constraint` de
      `schema.sql` rechaza una segunda reserva concurrente de la misma franja, en
      `src/test/java/org/ups/citasaludservice/integration/FranjaHorariaRepositoryIT.java`
      (depende de: T006, T007)
- [ ] T014 [US1] Step definitions de Cucumber para `reserva-cita.feature`
      (Given-When-Then contra el contrato HTTP real vía
      `CucumberSpringConfiguration`), con el adapter de WhatsApp reemplazado por un
      test double, en
      `src/test/java/org/ups/citasaludservice/functional/ReservaCitaStepDefinitions.java`
      (depende de: T011)

### Implementation for User Story 1

- [ ] T015 [P] [US1] Implementar `ConsultarDisponibilidadUseCase` (lista franjas en
      estado `DISPONIBLE` de un médico para una fecha) en
      `src/main/java/org/ups/citasaludservice/application/ConsultarDisponibilidadUseCase.java`
      (depende de: T005)
- [ ] T016 [US1] Implementar `ReservarCitaUseCase` (transacción: intenta marcar la
      franja como `RESERVADA` apoyándose en el `UNIQUE constraint` de
      `schema.sql`, crea la `Cita`, invoca `NotificacionCitaPort`; si la franja ya
      no está disponible, propaga el resultado de dominio correspondiente sin
      crear la `Cita`) en
      `src/main/java/org/ups/citasaludservice/application/ReservarCitaUseCase.java`
      (depende de: T004, T005, T007)
- [ ] T017 [P] [US1] Implementar `TwilioWhatsAppNotificationAdapter` (implementa
      `NotificacionCitaPort`; si el envío falla, lo registra pero no revierte la
      cita ya persistida, según research.md #3) en
      `src/main/java/org/ups/citasaludservice/adapter/notification/TwilioWhatsAppNotificationAdapter.java`
      (depende de: T002, T005)
- [ ] T018 [US1] Implementar `CitasController`, que implementa las interfaces
      generadas por `openApiGenerate` (`getFranjasDisponibles`, `reservarCita`) y
      resuelve el `pacienteId` desde el principal autenticado (nunca del body — ver
      research.md #4), en
      `src/main/java/org/ups/citasaludservice/adapter/rest/CitasController.java`
      (depende de: T009, T015, T016)
- [ ] T019 [P] [US1] Implementar los mappers dominio ↔ JPA (`FranjaHorariaMapper`,
      `CitaMapper`) en `src/main/java/org/ups/citasaludservice/adapter/persistence/`
      (depende de: T004, T007)

**Checkpoint**: US1 queda completo y probable de forma independiente vía
`quickstart.md` — este es el alcance total del MVP de esta feature.

---

## Phase Final: Polish & Cross-Cutting Concerns

- [ ] T020 Ejecutar `./gradlew check` y ajustar los tests hasta cumplir el gate de
      JaCoCo (80% por clase, 80% global — constitución Principio V)
- [ ] T021 Ejecutar los pasos de `quickstart.md` contra la implementación real
      (arranque con `schema.sql`/`data.sql` precargados) y corregir cualquier
      path/nombre de campo que haya cambiado durante la implementación

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: sin dependencias — puede arrancar de inmediato
- **Foundational (Phase 2)**: depende de Setup — bloquea toda la Fase 3
- **User Story 1 (Phase 3)**: depende de Foundational completo
- **Polish (Final Phase)**: depende de que la Fase 3 esté completa

### Dentro de la Fase 2 (Foundational)

- T004, T005 y T006 no dependen entre sí — pueden correr en paralelo
- T007 (JPA + repos) depende de T004 y T006
- T008 (seed `data.sql`) depende de T006
- T009 (seguridad) y T010 (exception handler) son independientes de todo lo demás
  en esta fase

### Dentro de la Fase 3 (US1)

- Tests (T011–T014) se escriben y deben fallar antes de implementar
- T011, T012 y T013 pueden correr en paralelo (archivos distintos); T014 depende
  de T011
- T015 y T017 pueden implementarse en paralelo (archivos distintos, ambos
  dependen solo de T005/T002)
- T016 depende de T004, T005 y T007
- T018 depende de T009, T015 y T016 (necesita ambos Use Cases y la seguridad
  resuelta)
- T019 puede hacerse en paralelo con T015/T016/T017 (depende solo de T004 y T007)

### Parallel Opportunities

- Setup: T002 y T003 en paralelo
- Foundational: T004, T005 y T006 en paralelo; T009 y T010 en paralelo
- Tests de US1: T011, T012 y T013 en paralelo (archivos distintos)
- Implementación de US1: T015, T017 y T019 en paralelo

---

## Parallel Example: User Story 1

```bash
# Tests en paralelo (antes de implementar):
Task: "Escribir reserva-cita.feature en src/test/resources/features/reserva-cita.feature"
Task: "Unit test ReservarCitaUseCase en src/test/java/.../unit/ReservarCitaUseCaseTest.java"
Task: "Integration test UNIQUE constraint en src/test/java/.../integration/FranjaHorariaRepositoryIT.java"

# Implementación en paralelo (tras Foundational):
Task: "ConsultarDisponibilidadUseCase en src/main/java/.../application/ConsultarDisponibilidadUseCase.java"
Task: "TwilioWhatsAppNotificationAdapter en src/main/java/.../adapter/notification/TwilioWhatsAppNotificationAdapter.java"
Task: "Mappers dominio↔JPA en src/main/java/.../adapter/persistence/"
```

---

## Implementation Strategy

### MVP First (única historia)

1. Completar Fase 1: Setup
2. Completar Fase 2: Foundational (bloqueante — incluye `schema.sql`/`data.sql`)
3. Completar Fase 3: User Story 1 — esto ES el MVP completo de esta feature
4. **Parar y validar**: correr `quickstart.md` de punta a punta
5. Completar Fase Final: Polish (gate de cobertura + validación de quickstart)

### Parallel Team Strategy

Con más de una persona disponible, tras completar Foundational:

- Persona A: T015 (ConsultarDisponibilidadUseCase) + T018 (Controller)
- Persona B: T016 (ReservarCitaUseCase) + T017 (Twilio adapter)
- Persona C: T019 (mappers) + los tests T011–T014

---

## Notes

- [P] = archivos distintos, sin dependencias entre sí
- [US1] = única historia de esta feature (no hay US2/US3 en este alcance)
- Los tests (T011–T014) son obligatorios por constitución, no opcionales — deben
  escribirse y fallar antes de las tareas de implementación (T015–T019)
- El esquema y los datos precargados (T006/T008) viven versionados en
  `src/main/resources/` (`schema.sql`/`data.sql`), no en `ddl-auto` de Hibernate ni
  en un seed manual bajo un profile aparte (research.md #7)
- Confirmar el gate de JaCoCo (T020) antes de dar por cerrada la historia
- Evitar: tareas vagas, dos tareas [P] tocando el mismo archivo
