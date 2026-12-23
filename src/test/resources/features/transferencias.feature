# language: es
# Plantilla: las filas de cada tabla "Ejemplos" las llena el Excel de control (hoja = id del caso).
@transferencias
Característica: Transferencias Bre-B
  Como cliente del Banco de Occidente
  Quiero transferir dinero a una llave o Tag Aval
  Para enviar dinero de forma inmediata

  # Cada ejecución realiza una transferencia real en el ambiente de QA (aprobado por el usuario el 2026-12-22).
  @CP_TRANSF_BREB_01
  Esquema del escenario: Transferencia Bre-B a una llave [<id_ejecucion>]
    Dado que el cliente inició sesión con el usuario "<id_usuario>"
    Y los saldos de sus productos se visualizan sin error
    Cuando inicia una transferencia Bre-B a la llave "<llave_destino>"
    Entonces ve el titular de la llave enmascarado
    Cuando ingresa el monto "<monto>" desde la cuenta terminada en "<cuenta_origen>" con el mensaje "<mensaje>"
    Entonces continúa la transferencia desde una cuenta disponible
    Y el resumen muestra el monto "<monto>" y el destinatario enmascarado
    Cuando confirma el envío de la transferencia desde la cuenta terminada en "<cuenta_origen>"
    Entonces ve el comprobante con el monto "<monto>" desde la cuenta terminada en "<cuenta_origen>"

    Ejemplos: Hoja CP_TRANSF_BREB_01 del Excel de control
      | id_ejecucion | id_usuario | llave_destino | monto | cuenta_origen | mensaje |
