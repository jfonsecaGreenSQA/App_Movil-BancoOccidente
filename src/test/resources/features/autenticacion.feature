# language: es
# Plantilla: las filas de cada tabla "Ejemplos" las llena el Excel de control (hoja = id del caso).
@autenticacion
Característica: Autenticación en Banca Móvil
  Como cliente del Banco de Occidente
  Quiero ingresar y salir de la app de forma segura
  Para consultar mis productos

  @CP_LOGIN_01 @smoke
  Esquema del escenario: Inicio de sesión exitoso [<id_ejecucion>]
    Dado que el cliente está en la pantalla de inicio de sesión
    Cuando inicia sesión con el usuario "<id_usuario>"
    Entonces ve la pantalla principal con sus productos

    Ejemplos: Hoja CP_LOGIN_01 del Excel de control
      | id_ejecucion | id_usuario |

  @CP_LOGOUT_01 @smoke
  Esquema del escenario: Cierre de sesión seguro [<id_ejecucion>]
    Dado que el cliente inició sesión con el usuario "<id_usuario>"
    Cuando realiza la salida segura
    Entonces regresa a la pantalla de inicio de sesión

    Ejemplos: Hoja CP_LOGOUT_01 del Excel de control
      | id_ejecucion | id_usuario |
