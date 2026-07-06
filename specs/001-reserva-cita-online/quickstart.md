# Quickstart: Reserva de cita en línea 24/7

Valida de punta a punta los dos escenarios de aceptación de US-01 (ver [spec.md](./spec.md)).

## Prerrequisitos

- Java 17 (toolchain configurado en `build.gradle`).
- Contrato regenerado: `./gradlew openApiGenerate` (se ejecuta automáticamente antes
  de `compileJava`).
- Datos de prueba: no requiere pasos manuales — `src/main/resources/schema.sql` y
  `data.sql` se ejecutan automáticamente al arrancar y ya dejan al menos un `Medico`
  y una `FranjaHoraria` en estado `DISPONIBLE` cargados (ver research.md #7). Se
  puede inspeccionar el resultado en `/h2-console` si hace falta.

## Levantar el servicio

```bash
./gradlew bootRun
```

## Escenario 1 — Reservar una franja disponible (Acceptance Scenario 1)

```bash
# 1. Consultar franjas disponibles del médico para una fecha
curl -s http://localhost:8080/api/doctors/<doctorId>/slots?fecha=2026-07-10 \
  -H "Authorization: Bearer <token-paciente>"

# 2. Confirmar la reserva sobre una de las franjas devueltas
curl -s -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer <token-paciente>" \
  -H "Content-Type: application/json" \
  -d '{"franjaHorariaId": "<id-de-la-franja>"}'
```

**Resultado esperado**: `201 Created` con el `Cita` creado
(`estado: CONFIRMADA`). En un entorno con Twilio sandbox configurado,
`notificacionEnviada: true` y el paciente recibe el WhatsApp; sin configurar,
`notificacionEnviada: false` (ver research.md #3 y Edge Cases del spec).

## Escenario 2 — Intentar reservar una franja ya ocupada (Acceptance Scenario 2)

```bash
# Repetir el mismo POST anterior con el mismo franjaHorariaId ya reservado
curl -s -i -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer <token-paciente>" \
  -H "Content-Type: application/json" \
  -d '{"franjaHorariaId": "<id-de-la-franja-ya-reservada>"}'
```

**Resultado esperado**: `409 Conflict` con `ErrorResponse.codigo =
FRANJA_NO_DISPONIBLE`. Un segundo `GET .../slots` para esa fecha ya NO debe listar
esa franja como disponible.

## Correr las pruebas BDD de esta historia

```bash
./gradlew test --tests "*Cucumber*"
```

Los `.feature` de esta historia viven en
`src/test/resources/features/reserva-cita.feature` y usan literalmente los dos
escenarios Given-When-Then de `spec.md`.

## Verificar el gate de cobertura

```bash
./gradlew check
```

Falla si la cobertura de alguna clase nueva de esta historia baja de 80%, o si la
cobertura global del proyecto baja de 80% (ver constitución, Principio V).
