# Contrato de esta feature

Fuente de verdad única (canónica): [`/contracts/openapi.yml`](../../../contracts/openapi.yml)
en la raíz del repo — es el archivo que `openApiGenerate` (Gradle) usa para generar
las interfaces. No se duplica el contrato completo acá (ver research.md #5, DRY).

Esta historia (US-01) agregó al contrato raíz:

- `GET /doctors/{doctorId}/slots` — consultar franjas disponibles (`operationId:
  getFranjasDisponibles`).
- `POST /appointments` — reservar una cita (`operationId: reservarCita`), responde
  `201` (éxito), `404` (franja inexistente) o `409` (franja ya no disponible,
  FR-006/FR-007).
- Schemas: `FranjaHorariaDisponible`, `NuevaCitaRequest`, `Cita`, `ErrorResponse`.
- `securitySchemes.bearerAuth`, aplicado a ambos endpoints (el `pacienteId` se
  resuelve del principal autenticado, nunca del body — ver research.md #4).
