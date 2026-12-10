# ATM · App Móvil Banco de Occidente

Automatización de pruebas funcionales (Appium + Java 17 + Cucumber) controlada por un Excel.
Hoy corre en Android (emulador local); la arquitectura está lista para agregar iOS.

> 📘 **Guía paso a paso de instalación y ejecución local:** [docs/GUIA_EJECUCION.md](docs/GUIA_EJECUCION.md)

## Requisitos

- JDK 17 o superior y Maven 3.9+
- Node.js con Appium 3 y el driver `uiautomator2` (`appium driver install uiautomator2`)
- Emulador o dispositivo Android con la app instalada (`com.grupoavaloc1.bancamovil`)

## Ejecutar

1. Copiar `datos/control_ejecucion.plantilla.xlsx` como `datos/control_ejecucion.xlsx` y completar esa copia (reemplazar `COMPLETAR` en la hoja **Usuarios**). La copia está en `.gitignore` y no se sube al repositorio.
2. Levantar el emulador y verificar `adb devices`.
3. En otra terminal, iniciar Appium: `appium`
4. Ejecutar: `mvn clean test`

Opcionales:

| Qué | Cómo |
|---|---|
| Filtrar por etiqueta | `mvn clean test -Dcucumber.filter.tags="@smoke"` |
| Otro Excel | `mvn clean test -Ddatos.excel=ruta/otro.xlsx` |
| Otro dispositivo | `mvn clean test -Dandroid.udid=<serial de adb>` |
| Validar sin abrir la app | `mvn clean test -Dcucumber.execution.dry-run=true` |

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
| Excel por ejecución (contraseñas enmascaradas) | `target/resultados/resultado_ejecucion_<fecha>.xlsx` |
| Captura final de cada ejecución | `target/evidencias/<id_ejecucion>.png` |
| Reporte Allure | `mvn allure:serve` |
| Reporte HTML de Cucumber | `target/cucumber/reporte.html` |

## Estructura

```
src/test/java/com/greensqa/bancooccidente/
  steps/            Step Definitions (Gherkin → componentes)
  business/         Business Components (tareas de negocio)
  screens/          Contratos de pantalla + fábrica por plataforma
  screens/android/  Page Objects Android (único lugar con locators)
  data/             Excel de control, usuarios, generador de features
  config/           Lectura de config/atm.properties
  driver/           Creación y ciclo de vida de la sesión Appium
  hooks/            Sesión por escenario, evidencia, Excel de resultados
  runners/          Runner JUnit Platform
src/test/resources/
  features/         Plantillas Gherkin (las tablas Ejemplos las llena el Excel)
  config/           atm.properties (sin secretos)
```

## Agregar un caso nuevo

1. Escribir el `Esquema del escenario` en `features/` con la etiqueta `@CP_<ID>` y la tabla `Ejemplos` solo con encabezados.
2. Agregar el caso en la hoja **Casos** y crear la hoja `CP_<ID>` con `id_ejecucion`, `ejecutar` y las columnas del Esquema.
3. Implementar los steps nuevos reutilizando los componentes y las pantallas existentes.
