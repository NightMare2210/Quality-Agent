Feature: Reserva de cita en línea 24/7

  Como paciente quiero reservar una cita en línea en cualquier momento del día,
  para no tener que llamar durante mi horario de almuerzo ni acumular intentos
  fallidos.

  Scenario: Reservar una cita fuera del horario de atención telefónica
    Given el paciente accede al sistema fuera del horario de atención telefónica
    When elige médico, fecha y hora disponibles y confirma la reserva
    Then la cita queda registrada en el sistema
    And el paciente recibe una confirmación por WhatsApp

  Scenario: Intentar seleccionar una franja horaria ya ocupada
    Given el paciente intenta seleccionar una franja horaria ya ocupada
    When intenta confirmarla
    Then el sistema la muestra como no disponible
    And lo invita a elegir otra franja
