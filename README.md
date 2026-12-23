# ATM · App Móvil Banco de Occidente

Automatización de pruebas funcionales (Appium + Java 17 + Cucumber) controlada por un Excel.
Corre en Android de tres formas: **emulador**, **celular físico por USB** o **BrowserStack** (dispositivo real en la nube).
La arquitectura está lista para agregar iOS.

> 📘 **Guía paso a paso de instalación y ejecución local:** [docs/GUIA_EJECUCION.md](docs/GUIA_EJECUCION.md)

## Requisitos

| Para | Necesita |
|---|---|
| Todas las opciones | JDK 17+ y Maven 3.9+; Excel de control completo (ver [Preparación](#preparación-una-sola-vez)) |
| Emulador o celular físico | Node.js con Appium 3 y el driver `uiautomator2` (`appium driver install uiautomator2`); Android SDK (`adb`) |
| BrowserStack | Cuenta de App Automate (usuario y Access Key). No necesita Appium ni Android SDK |

## Preparación (una sola vez)

1. Copiar `datos/control_ejecucion.plantilla.xlsx` como `datos/control_ejecucion.xlsx` y completar esa copia (reemplazar `COMPLETAR` en la hoja **Usuarios**). La copia está en `.gitignore` y no se sube al repositorio.
2. Solo para BrowserStack: copiar `config/browserstack.plantilla.properties` como `config/browserstack.local.properties` y colocar el usuario y la Access Key (BrowserStack → App Automate → botón **Access Key**). Este archivo también está en `.gitignore`.

## Opción 1 · Emulador Android

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -list-avds          # ver los AVD disponibles
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Pixel_8         # terminal 1 (ventana visible)
adb devices                                                                   # debe listar emulator-5554  device
appium --port 4723                                                            # terminal 2
mvn clean test                                                                # terminal 3
```

Si la app no está instalada o se quiere probar otra versión: `mvn clean test -Dandroid.app=20261202-regressions-RX-5390-google.apk`.

## Opción 2 · Celular físico por USB

1. En el celular: activar **Opciones de desarrollador** → **Depuración USB**, conectarlo y aceptar la huella del equipo.
2. Obtener el serial con `adb devices` (p. ej. `R5CX1234ABC  device`).
3. Iniciar Appium (`appium --port 4723`) y ejecutar indicando el serial:

```powershell
mvn clean test -Dandroid.udid=R5CX1234ABC
```

La app debe estar instalada en el celular, o se instala en la primera ejecución con `-Dandroid.app=<ruta del APK>`.

## Opción 3 · BrowserStack (dispositivo real en la nube)

Proyecto propio en BrowserStack: **ATM App BancoOccidente** (no se mezcla con otros proyectos de la cuenta).
Dispositivo por defecto: **Samsung Galaxy S25 · Android 15** (marca líder en Colombia, versión reciente de alta adopción).

**Paso 1 · Subir el APK** (cada vez que llegue una versión nueva). Se sube con el `custom_id` `ATMBancoOccidente` y las ejecuciones usan siempre la última versión subida:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\browserstack-subir-apk.ps1 -Apk .\20261202-regressions-RX-5390-google.apk
```

**Paso 2 · Levantar el túnel** (terminal 1, dejarla abierta). El ambiente de pruebas tiene **restricción de IP**: con BrowserStack Local (`--force-local`) todo el tráfico del celular sale por la IP de este equipo (o de su VPN), que es la autorizada. Esperar el mensaje `[SUCCESS]`:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\browserstack-tunel.ps1
```

**Paso 3 · Ejecutar** (terminal 2):

```powershell
mvn clean test -Dejecucion=browserstack
```

Seguimiento en vivo: BrowserStack → App Automate → proyecto **ATM App BancoOccidente** → build `ATM BancoOccidente <fecha>` (una sesión por escenario, marcada como passed/failed).

| Qué | Cómo |
|---|---|
| Otro dispositivo | `mvn clean test -Dejecucion=browserstack "-Dbrowserstack.deviceName=Google Pixel 10" -Dbrowserstack.osVersion=16.0` (ver [lista de dispositivos](https://www.browserstack.com/list-of-browsers-and-platforms/app_automate)) |
| Sin túnel (backend sin restricción de IP) | `-Dbrowserstack.local=false` |
| CI/CD | Variables de entorno `BROWSERSTACK_USERNAME` y `BROWSERSTACK_ACCESS_KEY` en lugar del archivo local |

Seguridad: las credenciales nunca se imprimen ni van en la línea de comandos; en BrowserStack se enmascara el texto escrito (`maskCommands`) y no se capturan logs de red.

## Opciones comunes

| Qué | Cómo |
|---|---|
| Un solo caso por id de ejecución | `mvn clean test "-Dcucumber.filter.name=.*LOGIN_01_001.*"` |
| Filtrar por etiqueta | `mvn clean test -Dcucumber.filter.tags="@smoke"` |
| Otro Excel | `mvn clean test -Ddatos.excel=ruta/otro.xlsx` |
| Validar Excel y steps sin abrir la app | `mvn clean test -Dcucumber.execution.dry-run=true` |

Las opciones se combinan con cualquier forma de ejecución (p. ej. `mvn clean test -Dejecucion=browserstack "-Dcucumber.filter.name=.*LOGIN_01_001.*"`).

## Excel de control

| Hoja | Función |
|---|---|
| Casos | Enciende o apaga cada caso (`ejecutar` = SI/NO). |
| Usuarios | Usuarios de QA: `tipo_doc` (CC, CE, PA, TI), `numero_doc`, `contrasena`. |
| CP_xxx | Una por caso. Cada fila con `ejecutar` = SI es una ejecución. |

Antes de abrir la app se valida el libro (ids duplicados, usuarios inexistentes, datos pendientes).

## Resultados

| Salida | Ubicación |
|---|---|
| Excel por ejecución (contraseñas enmascaradas, columna `observaciones`) | `target/resultados/resultado_ejecucion_<fecha>.xlsx` |
| Captura final de cada ejecución | `target/evidencias/<id_ejecucion>.png` |
| Reporte Allure | `mvn allure:serve` |
| Reporte HTML de Cucumber | `target/cucumber/reporte.html` |
| Video y logs (solo BrowserStack) | Dashboard de App Automate, proyecto **ATM App BancoOccidente** |

Puntos de control: si el saldo muestra **"Error de visualización"**, fallan SALDO y TRANSFERENCIA (en LOGIN/LOGOUT queda como observación). Si tras "Ingresar" la app muestra **"intermitencia en este canal"**, el caso falla como problema de **ambiente**.

**Transferencia Bre-B (`CP_TRANSF_BREB_01`)** — ⚠️ cada ejecución **transfiere dinero real** en el ambiente de QA.
- Datos de entrada obligatorios en la hoja `CP_TRANSF_BREB_01`: `llave_destino`, `monto` (entero, sin separadores) y `cuenta_origen` (últimos dígitos de la cuenta). Si faltan, la ATM falla antes de abrir la app.
- La cuenta origen **no puede ser la KUBO** (es un bolsillo): la ATM se detiene con un fallo de punto de control al ver el nombre de la cuenta y, de nuevo, si el resumen no muestra la cuenta indicada. En ambos casos **nunca toca "Enviar"**.
- La referencia de la transacción queda en la columna `observaciones` del Excel de resultados.

## Estructura

```
config/             browserstack.plantilla.properties (la copia .local.properties no se versiona)
scripts/            browserstack-subir-apk.ps1, browserstack-tunel.ps1
src/test/java/com/greensqa/bancooccidente/
  steps/            Step Definitions (Gherkin → componentes)
  business/         Business Components (tareas de negocio)
  screens/          Contratos de pantalla + fábrica por plataforma
  screens/android/  Page Objects Android (único lugar con locators)
  data/             Excel de control, usuarios, generador de features
  config/           Lectura de config/atm.properties y del archivo local de secretos
  driver/           Creación de la sesión Appium: local o BrowserStack
  hooks/            Sesión por escenario, evidencia, estado en BrowserStack, Excel de resultados
  runners/          Runner JUnit Platform
src/test/resources/
  features/         Plantillas Gherkin (las tablas Ejemplos las llena el Excel)
  config/           atm.properties (sin secretos)
```

## Agregar un caso nuevo

1. Escribir el `Esquema del escenario` en `features/` con la etiqueta `@CP_<ID>` y la tabla `Ejemplos` solo con encabezados.
2. Agregar el caso en la hoja **Casos** y crear la hoja `CP_<ID>` con `id_ejecucion`, `ejecutar` y las columnas del Esquema.
3. Implementar los steps nuevos reutilizando los componentes y las pantallas existentes.
