# Feature Specification: Reserva de cita en línea 24/7

**Feature Branch**: `001-reserva-cita-online`

**Created**: 2026-07-06

**Status**: Draft

**Input**: User description: "US-01 · Reserva de cita en línea 24/7 · épica E-01 · 8 pts. Como paciente, quiero reservar una cita en línea en cualquier momento del día, para no tener que llamar durante mi horario de almuerzo ni acumular intentos fallidos."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Reservar una cita fuera del horario de atención telefónica (Priority: P1)

Como paciente, quiero reservar una cita en línea en cualquier momento del día, para no
tener que llamar durante mi horario de almuerzo ni acumular intentos fallidos.

**Why this priority**: Es la única historia de este alcance y es el flujo base de todo
el sistema de citas: sin poder reservar en línea de forma autónoma, no existe producto.
Se prioriza P1 porque entrega valor completo por sí sola (MVP).

**Independent Test**: Puede probarse por completo ingresando al sistema fuera del
horario de atención telefónica del centro (por ejemplo, de noche o un fin de semana),
eligiendo un médico, fecha y hora disponibles, confirmando la reserva, y verificando que
la cita queda registrada y que llega la confirmación por WhatsApp — sin que haya
intervenido ningún operador humano.

**Acceptance Scenarios**:

1. **Given** el paciente accede al sistema fuera del horario de atención telefónica,
   **When** elige médico, fecha y hora disponibles y confirma la reserva, **Then** la
   cita queda registrada en el sistema y el paciente recibe una confirmación por
   WhatsApp.
2. **Given** el paciente intenta seleccionar una franja horaria ya ocupada, **When**
   intenta confirmarla, **Then** el sistema la muestra como no disponible y lo invita a
   elegir otra franja.

---

### Edge Cases

- ¿Qué pasa si dos pacientes seleccionan la misma franja (mismo médico, fecha y hora)
  y confirman casi al mismo tiempo? El sistema MUST garantizar que solo una de las dos
  confirmaciones resulte en una cita registrada; la otra MUST ser rechazada y tratada
  como franja no disponible (ver FR-006).
- ¿Qué pasa si el paciente no tiene un número de WhatsApp válido registrado en su
  perfil? El sistema MUST igualmente registrar la cita y MUST informarlo al paciente en
  pantalla, ya que la reserva no puede depender de un canal de notificación opcional.
- ¿Qué pasa si el paciente pierde la conexión justo después de confirmar pero antes de
  ver la respuesta en pantalla? Al volver a ingresar, el paciente MUST poder ver que la
  cita ya quedó registrada (no debe poder duplicarla ni quedar en un estado ambiguo).
- ¿Qué pasa si el médico deja de tener esa franja disponible (por ejemplo, por licencia)
  después de que un paciente ya la reservó? Queda fuera del alcance de esta historia;
  se asume que la gestión de disponibilidad del médico se cubre en otra historia.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema MUST permitir a un paciente consultar médicos y franjas
  horarias disponibles en cualquier momento del día, todos los días, sin depender de que
  haya personal de recepción/telefónico disponible.
- **FR-002**: El sistema MUST permitir a un paciente seleccionar un médico, una fecha y
  una hora entre las franjas actualmente disponibles.
- **FR-003**: El sistema MUST permitir a un paciente confirmar la franja seleccionada
  para registrar la reserva de la cita.
- **FR-004**: El sistema MUST persistir la cita confirmada y marcar esa franja como no
  disponible para otros pacientes de forma inmediata al confirmarse.
- **FR-005**: El sistema MUST enviar al paciente una confirmación de la reserva por
  WhatsApp inmediatamente después de registrar la cita exitosamente.
- **FR-006**: El sistema MUST impedir que dos pacientes reserven la misma franja
  (mismo médico, fecha y hora): si al momento de confirmar la franja ya fue tomada por
  otro paciente, la confirmación MUST ser rechazada.
- **FR-007**: Cuando un paciente intenta confirmar una franja que ya no está disponible,
  el sistema MUST mostrarla como no disponible e invitar al paciente a elegir otra
  franja, sin obligarlo a reiniciar todo el proceso de selección.
- **FR-008**: El sistema MUST identificar al paciente que realiza la reserva (el
  paciente debe estar registrado/autenticado) para poder asociar la cita y enviar la
  confirmación.

### Key Entities

- **Paciente**: Persona que reserva la cita; tiene datos de contacto, incluido un
  número de WhatsApp para recibir confirmaciones.
- **Médico**: Profesional de salud que ofrece franjas horarias para ser reservadas.
- **Franja horaria (disponibilidad)**: Bloque de fecha/hora asociado a un médico que
  puede estar disponible u ocupado.
- **Cita**: Reserva confirmada que vincula a un paciente, un médico y una franja
  horaria específica; una vez creada, la franja asociada deja de estar disponible.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Los pacientes pueden completar una reserva de cita fuera del horario de
  atención telefónica (por ejemplo, durante la noche o el fin de semana) sin necesitar
  contacto telefónico ni intervención de un operador.
- **SC-002**: El paciente recibe la confirmación de su cita por WhatsApp dentro del
  primer minuto posterior a confirmar la reserva.
- **SC-003**: El sistema nunca permite que dos pacientes queden con una cita
  confirmada para la misma franja (mismo médico, fecha y hora) — 0% de dobles reservas.
- **SC-004**: Cuando una franja ya está ocupada, el paciente lo ve en el momento de
  confirmar y puede elegir otra franja sin perder la selección de médico y fecha ya
  hecha.
- **SC-005**: Se reduce en al menos 50% los intentos de reserva fallidos por líneas
  telefónicas ocupadas durante el horario de almuerzo, medido a los 30 días de
  lanzada la funcionalidad.

## Assumptions

- El paciente ya cuenta con una cuenta/identidad registrada en el sistema (la creación
  de cuenta no es parte de esta historia).
- El paciente tiene un número de WhatsApp registrado en su perfil; si no lo tiene, la
  cita se registra igual y la confirmación se muestra en pantalla (ver Edge Cases).
- La duración estándar de una franja horaria y la agenda de cada médico ya existen como
  configuración previa del sistema; esta historia no cubre cómo se define esa
  disponibilidad, solo cómo se consulta y se reserva.
- "En cualquier momento del día" implica disponibilidad 24/7 del sistema de reservas en
  línea; no implica disponibilidad 24/7 de atención médica presencial.
