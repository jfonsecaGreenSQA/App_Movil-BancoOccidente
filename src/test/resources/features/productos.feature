# language: es
# Plantilla: las filas de cada tabla "Ejemplos" las llena el Excel de control (hoja = id del caso).
@productos
Característica: Consulta de saldo
  Como cliente del Banco de Occidente
  Quiero ver el saldo de mis productos al ingresar a la app
  Para conocer mi disponible

  @CP_SALDO_01 @smoke
  Esquema del escenario: Consulta de saldo en la pantalla principal [<id_ejecucion>]
    Dado que el cliente inició sesión con el usuario "<id_usuario>"
    Cuando consulta el producto terminado en "<ultimos_digitos>"
    Entonces ve el saldo actual del producto en pesos

    Ejemplos: Hoja CP_SALDO_01 del Excel de control
      | id_ejecucion | id_usuario | ultimos_digitos |
