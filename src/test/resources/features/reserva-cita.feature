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

  Scenario: Reservar una cita cuando el paciente no tiene WhatsApp registrado
    Given el paciente no tiene un número de WhatsApp registrado
    When elige médico, fecha y hora disponibles y confirma la reserva
    Then la cita queda registrada en el sistema
    And el sistema informa en pantalla que no se pudo enviar la confirmación

  Scenario: Reingresar después de perder la conexión justo tras confirmar la reserva
    Given el paciente confirmó una reserva pero perdió la conexión antes de ver la respuesta
    When vuelve a ingresar y consulta sus citas
    Then puede ver que la cita ya quedó registrada

  Scenario: Intentar reservar una cita sin estar autenticado
    When intenta confirmar una reserva sin enviar un token de autenticación
    Then el sistema rechaza la petición por falta de autenticación
