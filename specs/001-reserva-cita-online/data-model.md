# Data Model: Reserva de cita en línea 24/7

**Feature**: [spec.md](./spec.md) | **Research**: [research.md](./research.md)

Todas las entidades de esta sección viven en la capa **Domain (Entities)** de Clean
Architecture: son POJOs sin anotaciones de framework. El mapeo a JPA (anotaciones
`@Entity`, `@Table`, etc.) se hace en la capa de **Interface Adapters**
(`adapter/persistence`), sobre clases separadas que el adapter traduce hacia/desde
estas entidades de dominio.

El DDL real de las tablas descritas abajo (incluido el `UNIQUE constraint` de
`FranjaHoraria`) vive en `src/main/resources/schema.sql`, no en anotaciones
`@Table(uniqueConstraints = ...)` ni en `ddl-auto` de Hibernate — ver research.md
#7. Los campos de cada entidad de dominio de esta sección deben corresponder 1:1
con las columnas de ese `schema.sql`.

## Paciente

Persona que reserva la cita.

| Campo | Tipo | Reglas |
|---|---|---|
| `id` | identificador | Requerido, inmutable |
| `nombre` | texto | Requerido |
| `numeroWhatsapp` | texto (E.164, ej. `+593987654321`) | Opcional — ver Assumptions del spec: si falta, la confirmación se muestra en pantalla en vez de enviarse |

## Medico

Profesional de salud que ofrece franjas horarias.

| Campo | Tipo | Reglas |
|---|---|---|
| `id` | identificador | Requerido, inmutable |
| `nombre` | texto | Requerido |
| `especialidad` | texto | Requerido |

## FranjaHoraria

Bloque de fecha/hora de un médico que puede reservarse. Es la entidad que resuelve la
concurrencia (ver research.md #2).

| Campo | Tipo | Reglas |
|---|---|---|
| `id` | identificador | Requerido, inmutable |
| `medicoId` | referencia a Medico | Requerido |
| `fecha` | fecha (`YYYY-MM-DD`) | Requerido |
| `horaInicio` | hora (`HH:mm`) | Requerido |
| `horaFin` | hora (`HH:mm`) | Requerido, `> horaInicio` |
| `estado` | enum: `DISPONIBLE`, `RESERVADA` | Transición única y no reversible por esta historia: `DISPONIBLE → RESERVADA` |

**Restricción de unicidad**: (`medicoId`, `fecha`, `horaInicio`) es única — no puede
haber dos franjas iguales para el mismo médico, y una franja `RESERVADA` no puede
volver a reservarse (ver FR-006).

## Cita

Reserva confirmada que vincula paciente, médico y franja horaria.

| Campo | Tipo | Reglas |
|---|---|---|
| `id` | identificador | Requerido, inmutable |
| `pacienteId` | referencia a Paciente | Requerido |
| `franjaHorariaId` | referencia a FranjaHoraria | Requerido, única (una franja solo puede tener una Cita) |
| `estado` | enum: `CONFIRMADA` | Único estado posible en esta historia (cancelación queda fuera de alcance, ver Assumptions) |
| `creadaEn` | timestamp | Asignado por el sistema al confirmarse |
| `notificacionEnviada` | booleano | `true` si la confirmación por WhatsApp se envió correctamente; `false` si falló o no había número registrado (ver Edge Cases) |

### Transición de estados (FranjaHoraria → Cita)

```text
FranjaHoraria(DISPONIBLE)
        │  ReservarCitaUseCase.reservar(pacienteId, franjaHorariaId)
        │  [franja sigue DISPONIBLE al confirmar]
        ▼
FranjaHoraria(RESERVADA) + Cita(CONFIRMADA) ── creados atómicamente en la misma transacción
```

Si al confirmar la franja ya cambió a `RESERVADA` (por otro paciente que llegó
primero), la transacción se rechaza y no se crea ninguna `Cita` (FR-006/FR-007) — no
existe un estado intermedio "en proceso" en esta historia.

## Puertos usados por esta historia (Application layer)

Estos son los puntos de extensión (interfaces) que el Use Case `ReservarCitaUseCase`
declara y que los adapters implementan — no son entidades de datos, se documentan acá
porque delimitan el modelo:

- `FranjaHorariaRepositoryPort`: consultar franjas disponibles por médico/fecha,
  intentar reservar una franja (operación atómica que devuelve éxito o "no
  disponible").
- `CitaRepositoryPort`: persistir la `Cita` confirmada.
- `NotificacionCitaPort`: enviar la confirmación de la cita al paciente (WhatsApp).
