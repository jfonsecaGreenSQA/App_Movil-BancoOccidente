# Guía de ejecución local · ATM App Móvil Banco de Occidente

Paso a paso para ejecutar las pruebas en un equipo local con IntelliJ IDEA y el emulador de Android.

---

## 1. Preparar el equipo (una sola vez)

| # | Qué | Cómo comprobarlo |
|---|---|---|
| 1 | **JDK 17 o 21 LTS** (por ejemplo Eclipse Temurin), con `JAVA_HOME` configurado | `java -version` |
| 2 | **Maven 3.9+** en el `PATH` | `mvn -v` |
| 3 | **Android Studio** con SDK, Emulator y un AVD (por ejemplo `Pixel_8`); `ANDROID_HOME` apuntando al SDK y `platform-tools` en el `PATH` | `adb version` |
| 4 | **Node.js LTS** | `node -v` |
| 5 | **Appium 3** y el driver de Android | `appium -v` y `appium driver list --installed` |
| 6 | **IntelliJ IDEA** (Community es suficiente) con el plugin **Cucumber for Java** | Settings → Plugins |

Instalación de Appium y su driver (paso 5):

```powershell
npm install -g appium
```

```powershell
appium driver install uiautomator2
```

## 2. Abrir el proyecto en IntelliJ (una sola vez)

1. **File → Open** → seleccionar `pom.xml` → **Open as Project**.
2. **File → Project Structure → Project → SDK**: elegir el JDK 17/21.
3. Esperar a que Maven descargue las dependencias. Si algo queda en rojo: panel **Maven** (derecha) → 🔄 **Reload All Maven Projects**.
4. **Settings → Plugins → Marketplace** → instalar **Cucumber for Java** y reiniciar el IDE.
5. Comprobar que en el selector de ejecución (arriba a la derecha) aparezcan:
   - **ATM - Validar sin abrir la app**
   - **ATM - Ejecutar segun Excel**

> ⚠️ No ejecute un `.feature` con clic derecho → Run. Las plantillas no tienen filas en *Ejemplos* y no correría nada.
> Ejecute siempre con Maven (`mvn clean test` o las configuraciones de arriba), que primero lee el Excel y genera los escenarios.

## 3. Preparar los datos

1. Solo la primera vez, después de clonar el repositorio: copiar `datos/control_ejecucion.plantilla.xlsx` como `datos/control_ejecucion.xlsx`. Esa copia tiene credenciales de QA, está en `.gitignore` y **no se sube a Git**.
   ```powershell
   Copy-Item datos\control_ejecucion.plantilla.xlsx datos\control_ejecucion.xlsx
   ```
   Abrir `datos/control_ejecucion.xlsx`.
2. Hoja **Usuarios**: reemplazar `COMPLETAR` por el número de documento y la contraseña del usuario QA.
3. Hoja **Casos** y hojas **CP_xxx**: marcar con `SI` lo que se quiera ejecutar y con `NO` lo que no.
4. **Guardar y cerrar** el Excel.

## 4. Ejecutar (cada vez)

Abrir la terminal de IntelliJ: **View → Tool Windows → Terminal** (`Alt + F12`).
Se usan varias pestañas; se abre una nueva con el botón **+**.

| # | Pestaña | Comando | Para qué | ¿Queda abierta? |
|---|---|---|---|---|
| 1 | 1 | `emulator.exe -avd Pixel_8` (ruta completa abajo) | Encender el teléfono virtual | Sí |
| 2 | 2 | `adb devices` | Confirmar que el teléfono está conectado | No |
| 3 | 2 | `appium` | Servidor que controla el teléfono | Sí |
| 4 | 3 | `mvn clean test "-Dcucumber.execution.dry-run=true"` | Revisar el Excel y el código sin abrir la app | No |
| 5 | 3 | `mvn clean test` | Ejecutar las pruebas | No |
| 6 | 3 | `mvn allure:serve` | Ver el reporte en el navegador | Hasta `Ctrl + C` |

La próxima vez basta con repetir **1, 3 y 5** (y el 6 si se quiere el reporte).

### Paso 1 · Encender el emulador

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Pixel_8
```

También se puede abrir desde Android Studio → *Device Manager* → ▶ junto a `Pixel_8`.

> ⚠️ **VPN:** si se usa VPN, conectarla **antes** de encender el emulador. El emulador toma la configuración de red al arrancar.

### Paso 2 · Comprobar el dispositivo

```powershell
adb devices
```

Debe responder `emulator-5554   device`. Si aparece `offline` o vacío, esperar unos segundos y repetir.
Si el serial no es `emulator-5554`, actualizar `android.udid` en `src/test/resources/config/atm.properties`.

**Solo la primera vez, o cuando llegue un APK nuevo:**

```powershell
adb install -r 20260908-regressions-RX-5330-google.apk
```

### Paso 3 · Iniciar Appium

```powershell
appium
```

Queda listo cuando muestra `Appium REST http interface listener started on http://0.0.0.0:4723`.

### Paso 4 · Validar sin abrir la app (recomendado)

```powershell
mvn clean test "-Dcucumber.execution.dry-run=true"
```

Valida el Excel (usuarios, ids, SI/NO) y que cada paso Gherkin tenga código. Debe terminar en `BUILD SUCCESS`.

### Paso 5 · Ejecutar las pruebas

```powershell
mvn clean test
```

Al inicio muestra cuántas ejecuciones se generaron desde el Excel:

```
[ATM] Ejecuciones generadas desde el Excel de control:
[ATM]   CP_LOGIN_01: 1
[ATM]   CP_LOGOUT_01: 1
[ATM]   CP_SALDO_01: 1
```

Y al final, el resumen `Tests run: 3, Failures: 0, ...`.

Variantes útiles:

| Necesidad | Comando |
|---|---|
| Solo los casos con una etiqueta | `mvn clean test "-Dcucumber.filter.tags=@smoke"` |
| Usar otro Excel | `mvn clean test "-Ddatos.excel=datos/otro.xlsx"` |
| Otro dispositivo | `mvn clean test "-Dandroid.udid=<serial>"` |

### Paso 6 · Ver los resultados

| Salida | Dónde |
|---|---|
| Excel con estado por ejecución (contraseñas enmascaradas) | `target/resultados/resultado_ejecucion_<fecha>.xlsx` |
| Captura final de cada ejecución | `target/evidencias/<id_ejecucion>.png` |
| Reporte Allure | `mvn allure:serve` |
| Reporte HTML de Cucumber | `target/cucumber/reporte.html` |

## 5. Problemas frecuentes

| Síntoma | Causa | Solución |
|---|---|---|
| `El Excel de control ... tiene errores: falta 'contrasena'` | Quedó `COMPLETAR` o una celda vacía | Completar la hoja **Usuarios** |
| `Connection refused` / `Could not start a new session` | Appium no está corriendo | Paso 3 |
| `Could not find a connected Android device` | Emulador apagado o con otro serial | Pasos 1 y 2 |
| La app muestra **"Sin conexión de red"** | El emulador arrancó sin red o antes de la VPN | Cerrar el emulador, conectar la VPN y volver a encenderlo. Si persiste: `adb shell settings put global private_dns_mode off` |
| Carrusel de novedades ("Postales personalizadas", botón **Entendido**) | Aparece en el primer arranque o tras instalar un APK nuevo | La ATM lo cierra sola. Para reproducirlo: `adb shell pm clear com.grupoavaloc1.bancamovil` |
| `El botón 'Iniciar sesión' sigue deshabilitado` | La app no aceptó el tipo, el número o la contraseña del Excel | Revisar el usuario en la hoja **Usuarios** (sin espacios; `numero_doc` como texto) |
| `socket hang up` o `timeout of 240000ms exceeded` | El servidor UiAutomator2 del emulador quedó bloqueado | Cerrar Appium (`Ctrl + C`), reiniciar el emulador y volver a iniciar Appium |
| El Home se queda cargando (rectángulos grises) | El backend de QA tarda en responder | La ATM espera hasta `timeout.home` (90 s) en `atm.properties`; ajustarlo si QA está más lento |
| `No se pudo leer el Excel de control` | El archivo está dañado o no existe | Verificar `datos.excel` en `atm.properties` |
| Falla "ve el saldo actual del producto en pesos" | "Ocultar saldos" quedó activo en la app | Desactivarlo manualmente en la app |

## 6. Depurar un caso

1. Dejar en el Excel solo la fila a depurar con `SI`.
2. Poner un punto de quiebre en el Step o Page Object.
3. Clic derecho en **ATM - Ejecutar segun Excel** → **Debug**.
