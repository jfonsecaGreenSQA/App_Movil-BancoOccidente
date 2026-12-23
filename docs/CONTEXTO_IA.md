# Contexto de traspaso para asistentes de IA

> Documento para que otro asistente de IA (o una persona nueva) continúe la automatización **con la misma estrategia**.
> Léelo completo antes de proponer o escribir código. Última actualización: 2026-12-21.

---

## 1. Cómo se trabaja en este proyecto (obligatorio)

1. **Protocolo:** se trabaja según [`PROMPT_MAESTRO_SDET_Mobile_v2.0.md`](../PROMPT_MAESTRO_SDET_Mobile_v2.0.md) (raíz del repo). Rol: *SDET Architect de automatización móvil*. Léelo primero; manda sobre este documento si hay conflicto.
2. **Idioma:** español profesional, dirigido a un SDET de GreenSQA.
3. **Un caso a la vez**, con etapas y **confirmaciones 🔒** con el usuario antes de avanzar (entender caso → Gherkin → Test IDs → esqueleto → código → ejecución → estabilización).
4. **Etiquetas de evidencia** en cada afirmación relevante: `[DATO]` (lo dijo el usuario), `[OBSERVADO]` (visto en dump, captura, log, APK), `[INFERENCIA]`, `[SUPUESTO]`, `[RECOMENDACIÓN]`.
5. **Confianza de selectores:** Alta (id propio observado en ejecución), Media (id sacado del código del APK o patrón genérico), Baja (XPath/texto frágil).
6. Cada respuesta termina con **"Siguiente paso:"**.
7. **Reglas de seguridad del prompt maestro:**
   - Solo datos de prueba. No pedir ni repetir contraseñas, documentos, nombres o saldos en el chat ni en logs.
   - **No** automatizar el bypass de controles (biometría, OTP, CAPTCHA, SSL pinning, root/jailbreak).
   - El APK es confidencial: si hay secretos embebidos, se reportan sin reproducir su valor.
   - Confirmar ambiente y datos de prueba antes de acciones con efecto. **No hacer transacciones**, solo consultas.
8. **Git:** commit/push solo cuando el usuario lo pida. Antes de cada commit, verificar que no se cuelen credenciales ni evidencias.

---

## 2. Proyecto

| Parámetro | Valor |
|---|---|
| Cliente / app | Banco de Occidente – Banca Móvil (Grupo Aval) |
| Paquete / actividad | `com.grupoavaloc1.bancamovil` / `.MainActivity` |
| Build bajo prueba | `20260908-regressions-RX-5330-google.apk`, versión 5.33.0 (7106), minSdk 26, targetSdk 35. No se versiona |
| Tipo de app | **Híbrida Capacitor** (Angular dentro de WebView). Los `id` HTML aparecen como `resource-id` sin paquete en el árbol NATIVE_APP |
| Plataforma | **Solo Android por ahora.** iOS llegará después (no hay IPA): la arquitectura ya está preparada |
| Ejecución | Local: emulador AVD `Pixel_8` (Android 17 / API 37), `emulator-5554`, Appium 3.3.1 (`appium.cmd`, puerto 4723) + UiAutomator2 · Celular USB: `-Dandroid.udid=<serial>` · **BrowserStack** (`-Dejecucion=browserstack`): proyecto "ATM App BancoOccidente", Samsung Galaxy S25 / Android 15, APK con `custom_id=ATMBancoOccidente`, túnel BrowserStack Local `--force-local` con `local-identifier=ATMBancoOccidente` (el ambiente tiene **restricción de IP**: sin túnel el login no responde) |
| Stack | Java (JDK 18 instalado, compila con `release 17`), Maven, Cucumber 7.20.1 (Gherkin en español), JUnit Platform Suite, PicoContainer, Appium java-client 9.3.0, **Selenium fijado en 4.25.0**, Apache POI 5.3.0, Allure 2.29, AssertJ |
| IDE recomendado | IntelliJ IDEA (configuraciones de ejecución en `.run/`) |
| Repositorio | https://github.com/jfonsecaGreenSQA/App_Movil-BancoOccidente, rama `main` |
| Ambiente | La ATM no define URLs: usa el APK instalado. Indicios de **no producción** (`production:false`, servicios `stg`, usuario QA). Falta la confirmación escrita de Desarrollo |
| CI/CD | Pendiente (posterior) |

---

## 3. Decisiones tomadas con el usuario

| Decisión | Detalle |
|---|---|
| Casos iniciales | Login, Logout (salida segura) y Consulta de saldo |
| Login genérico | Un solo escenario; el tipo de documento (CC, CE, PA, TI), el número y la contraseña vienen de datos. **No** un escenario por tipo |
| **Excel como control** | Un único Excel decide **qué casos corren, cuántas veces y con qué datos**. El `.feature` define el comportamiento; el Excel, la ejecución |
| Contraseñas | El usuario decidió dejarlas **en el Excel** (son datos de QA). Se enmascaran en logs, Allure y en el Excel de resultados |
| Excel en Git | Se versiona solo `datos/control_ejecucion.plantilla.xlsx` (con `COMPLETAR`). El real `datos/control_ejecucion.xlsx` está en `.gitignore` |
| Ambiente | Toda la ATM corre en un solo ambiente; si cambia, se ajusta en código/config. **Un solo Excel** sin columna de ambiente |
| Resultados | Se genera una **copia** del Excel con estado, duración, error y evidencia por ejecución. El original no se modifica |
| Aislamiento | Cada escenario abre la app desde cero y hace login (más lento, pero un fallo no arrastra a otros) |

---

## 4. Arquitectura

```
.feature (plantilla) ──► GeneradorFeatures (lee Excel) ──► target/generated-features
        │
Steps (es) ──► Business Components ──► Contratos de pantalla (interfaces) ──► Page Objects Android
                                              ▲
                                     Pantallas (único switch Android/iOS)
```

Paquete base `com.greensqa.bancooccidente` en `src/test/java`:

| Paquete | Contenido |
|---|---|
| `config` | `Configuracion` (lee `config/atm.properties`; cualquier clave se sobrescribe con `-Dclave=valor`), `Plataforma` |
| `driver` | `DriverFactory` (UiAutomator2Options / XCUITestOptions; `waitForIdleTimeout=0` por el WebView), `DriverManager` (ThreadLocal) |
| `data` | `ControlEjecucionExcel` (lee y valida el Excel), `GeneradorFeatures` (rellena `Ejemplos`), `Usuario` (enmascara documento), `TipoDocumento`, `ProductoConsultado`, `ProveedorDatos` |
| `screens` | Contratos: `LoginHomeScreen` (bienvenida / usuario recordado), `LoginScreen`, `OnboardingScreen`, `PublicidadScreen`, `AvisoSistemaScreen`, `HomeScreen`, `PerfilClienteScreen`, `TransferirScreen`, `TransferenciaBreBScreen`; fábrica `Pantallas` (para iOS lanza "pendiente IPA") |
| `screens.android` | `BaseScreenAndroid` (porId, porTexto, porTextoRegex, esperas, `estaVisibleAlguno`, `existe`, `tocar`, `tocarPresente`, `escribir`, `ocultarTeclado`) y un Page Object por contrato |
| `business` | `AutenticacionComponent` (inicio, despeje de interrupciones, olvidar usuario recordado, login, salida segura), `ProductosComponent` (saldo y "Error de visualización"), `TransferenciasComponent` (Bre-B) |
| `steps` | `AutenticacionSteps`, `ProductosSteps`, `TransferenciasSteps`, `ContextoEscenario` (producto consultado y observaciones) |
| `hooks` | `Hooks` (driver, observaciones, captura y XML de UI al fallar), `ResultadosExcelPlugin` (columna `observaciones`), `IdEjecucion` |
| `runners` | `AtmRunnerTest` (Suite JUnit; lee `target/generated-features`) |

**Para iOS:** crear `screens/ios/*ScreenIos` que implementen los mismos contratos y conectarlos en `Pantallas`. Features, steps y componentes no cambian.

### Flujo del Excel
- Hojas: `Instrucciones`, `Casos` (id_caso + ejecutar SI/NO), `Usuarios` (id_usuario, tipo_doc, numero_doc, contrasena, descripcion), y una hoja por caso `CP_xxx` con las filas de ejecución (`id_ejecucion`, `id_usuario`, …, ejecutar).
- Las plantillas `.feature` tienen escenarios `@CP_xxx` con `Ejemplos` **solo con encabezado**. `GeneradorFeatures` corre en la fase Maven `process-test-classes` (exec-maven-plugin) y genera las filas. El nombre de cada escenario lleva `[<id_ejecucion>]`.
- Validación previa: ids duplicados, usuarios faltantes, `COMPLETAR` sin llenar, caso activo sin escenario `@CP`, 0 ejecuciones. **Falla antes de abrir la app.**
- Para agregar un caso: (1) escenario `@CP_NUEVO` en un `.feature`, (2) fila en `Casos`, (3) hoja `CP_NUEVO` con sus columnas, (4) steps, componente y Page Objects.

---

## 5. Casos automatizados (app v5.39.0, build RX-5390; flujos grabados el 2026-12-22)

| Caso | Flujo | Validación |
|---|---|---|
| `CP_LOGIN_01` | Abrir app → despejar interrupciones → si hay usuario recordado: **Olvidar usuario** + confirmar → "Ingresa con tu contraseña" → tarjeta del tipo de documento (CC/TI/CE/PA) → número → Continuar → contraseña → Ingresar | Home y productos cargados. "Error de visualización" queda solo como **observación** |
| `CP_LOGOUT_01` | Login → menú del Home → perfil → "Salida Segura" → **Aceptar** en el modal "SALIDA SEGURA" | Vuelve a la entrada del login: usuario recordado (lo normal) o bienvenida. "Error de visualización" = observación |
| `CP_SALDO_01` | Login → tarjeta del producto por últimos dígitos | **Punto de control:** el saldo no dice "Error de visualización"; formato de moneda (`^-?\$\s?\d{1,3}(\.\d{3})*(,\d{2})?$`). **No** se compara un valor exacto |
| `CP_TRANSF_BREB_01` | Login → **punto de control** "Error de visualización" → Transferir (toque por geometría) → Bre-B → llave → titular enmascarado → monto → **punto de control: la cuenta origen no puede ser KUBO** (bolsillo; se detiene antes de seleccionarla) → cuenta origen (últimos dígitos) → mensaje → Continuar → resumen (**punto de control**: cuenta del resumen = la del Excel, nunca KUBO) → Enviar (una sola vez) → comprobante | Comprobante: mensaje "… recibio tu dinero", referencia numérica (va a `observaciones`), valor enviado = monto del Excel, cuenta origen termina en `cuenta_origen` y no es KUBO. Datos obligatorios en el Excel: `llave_destino`, `monto`, `cuenta_origen` (ejemplo QA: 8080813, 1000, 6863). **Cada ejecución transfiere dinero real en QA** |

Login por tipo de documento: filas `LOGIN_01_002..004` (TI, PA, CE) con `ejecutar=NO` hasta que se completen los usuarios `USR_QA_TI_01`, `USR_QA_PA_01`, `USR_QA_CE_01`.

### Selectores y Test IDs (grabación del 2026-12-22)

| Elemento | Selector | Confianza |
|---|---|---|
| Bienvenida | `btn_login-home_password` ("Ingresa con tu contraseña") | Alta |
| Usuario recordado | `btn_login-home_password-recalled`, `btn_login-home_remove` ("Olvidar usuario") | Alta |
| Modal "Remover usuario" | `btn_remove-user_confirm` / `btn_remove-user_cancel` | Alta |
| Tipo de documento | Texto de la tarjeta: "Cédula de Ciudadanía", "Tarjeta de Identidad", "Cédula de Extranjería", "Pasaporte" | Media |
| Número / Continuar | `txt_login-document_number`, `btn_login-document_continue` | Alta |
| Contraseña / Ingresar | `txt_login-password_password`, `btn_login-password_submit` | Alta |
| Carrusel de novedades | `btn_onboarding_finish` ("Entendido") | Alta |
| Publicidad de campaña | `adl-prelogin-dual-close` (patrón `^adl-.*-close$`). **Nunca tocar `adl-*-link`: abre Chrome** | Alta / Media (patrón) |
| Aviso "no responde" de Android | `android:id/aerr_wait` ("Wait") | Alta |
| Home / Transferir | `btn_bottom-navigation_products`, `btn_bottom-navigation_transfers` | Alta |
| Menú del Home → perfil | `btn_home_profile-menu` | Alta |
| Nombre y saldo de la tarjeta | XPath desde el texto de los últimos dígitos (sin id) | Media |
| Error de saldo | Texto "Error de visualización" (`textMatches`, sin distinguir mayúsculas) | Alta |
| Salida segura | `btn_customer-profile_logout` (con `tocarPresente`) | Alta |
| Modal de confirmación (salida segura) | `btn_modal-confirmation_accept` / `_decline` (`ConfirmacionScreen`) | Alta (BrowserStack) |
| Home cargado | `btn_home_profile-menu` o `btn_bottom-navigation_products` (en el Galaxy S25 la barra inferior a veces no está en el árbol) | Alta |
| Transferir (barra inferior) | Etiqueta "Transferir" dentro de `btn_bottom-navigation_transfers` (tocar el contenedor cayó sobre el QR) | Alta |
| Bre-B: opción / llave / continuar | `btn_transfer-main_breb`, EditText dentro de `txt_transfer-breb-destination_key`, `btn_transfer-breb-destination-page_submit` | Alta |
| Bre-B: titular / monto / mensaje | XPath desde las etiquetas "LLAVE", "¿Cuánto dinero vas a enviar?", "Mensaje" (los EditText llegan con id `undefined`) | Media |
| Bre-B: sin cuentas / continuar | Texto "no hay cuentas disponible(s)", `btn_transfer-breb-source-page_submit` | Alta |

**Ids solicitados a Desarrollo:** `lbl_product-card_name`, `lbl_product-card_balance`, `opt_login_document-type_<codigo>`, `txt_transfer-breb-source_amount`, `txt_transfer-breb-source_message`, `lbl_transfer-breb-source_holder` (y un id real en lugar de `undefined` en los EditText).

---

## 6. Lecciones aprendidas (no repetir errores)

| Problema | Solución aplicada |
|---|---|
| Selenium 4.50 rompe java-client 9.3 (`ContextAware` ausente) | `selenium-bom` fijado en 4.25.0 |
| `sendKeys` en inputs numéricos web lanza `InvalidElementStateException (ACTION_SET_PROGRESS)`; `Actions.sendKeys` es muy lento (una tecla por comando) | `escribir()`: tocar el campo y `mobile: type` con todo el texto |
| `driver.hideKeyboard()` envía "Atrás" en este WebView y saca a la app de la pantalla; con el teclado abierto "Continuar" sale del árbol de UI | `ocultarTeclado()` usa `mobile: performEditorAction` con `done` ("Listo") |
| El WebView nunca está "idle" (socket hang up, timeouts) | `waitForIdleTimeout=0` en `DriverFactory` |
| El Home tarda más de 45 s | `timeout.home=90` en `atm.properties` |
| Botón "Iniciar sesión" deshabilitado con datos inválidos | `iniciarSesion` falla rápido con un mensaje claro |
| Elementos animados (perfil del cliente, modales) no se reportan "visibles" | `tocarPresente()` (basta con que existan) |
| La app recuerda el último usuario autenticado y ya no pide el documento | `AutenticacionComponent.iniciarSesion()` olvida el usuario recordado (con su modal) antes de ingresar |
| Se lanzó el emulador con un AVD inexistente (`Pixel_6_API_30`) y Appium por `appium.ps1` (Windows abre el `.ps1` con el Bloc de notas) | Usar el AVD `Pixel_8` (`emulator -list-avds`), `appium.cmd` en el puerto **4723** (`appium.url`) y esperar `sys.boot_completed=1` |
| **Instalación limpia:** carrusel, publicidad de campaña y ANR del sistema tapan el login. La publicidad puede cargar segundos después | `AutenticacionComponent.despejarInterrupciones()` antes del login, más una vigilancia de publicidad tardía (`timeout.corto`) |
| El emulador Android 17 es inestable (ANR de System UI, NFC en bucle) | Recomendación: AVD con Android 14 o 15 |
| La VPN conectada después del emulador lo deja sin DNS | Conectar la VPN **antes** del emulador; `adb shell settings put global private_dns_mode off` |
| Los recorridos grabados no muestran pantallas de primer arranque | Probar siempre también con una instalación limpia (`adb install -r` / `pm clear`) |

---

## 7. Cómo ejecutar

Guía completa: [`docs/GUIA_EJECUCION.md`](GUIA_EJECUCION.md). Resumen:

```powershell
Copy-Item datos\control_ejecucion.plantilla.xlsx datos\control_ejecucion.xlsx   # solo la primera vez; completar usuario QA
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Pixel_8           # terminal 1
appium                                                                          # terminal 2
mvn clean test "-Dcucumber.execution.dry-run=true"                              # valida Excel y steps sin abrir la app
mvn clean test                                                                  # ejecución real
mvn allure:serve                                                                # reporte
```

Salidas: `target/resultados/resultado_ejecucion_<fecha>.xlsx`, `target/evidencias/<id_ejecucion>.png|.xml`, `target/allure-results`.

---

## 8. Estado y pendientes (al 2026-12-22)

- [ ] **Cambios sin commit** (migración a v5.39.0: login con usuario recordado y 4 tipos de documento, perfil/salida segura con modal, "Error de visualización", intermitencia del canal, Bre-B; ejecución en BrowserStack con túnel; se eliminó `MenuLateralScreen`). Subirlos solo cuando el usuario lo apruebe.
- [x] LOGIN_01_002..004 (TI, PA, CE) aprobados en BrowserStack, 2026-12-22.
- [x] LOGOUT_01_001, SALDO_01_001 y BREB_01_001 (hasta el resumen "Verifica la información") aprobados en BrowserStack, 2026-12-22.
- [x] BREB 2026-12-23 en BrowserStack: control KUBO validado (con `cuenta_origen=8464` se detuvo sin enviar) y **transferencia real exitosa** de $1.000 desde Cuenta de Ahorro …6863 a la llave 8080813 (Ref 3570839095633411). Comprobante mapeado (`btn_transfer-breb-voucher-page_download`, "VALOR ENVIADO", "DESDE LA CUENTA", "Ref:").
- [x] BREB_01_001 **certificado completo** (PASSED) en BrowserStack el 2026-12-23: segunda transferencia de $1.000 desde …6863, Ref 3570845247415692, comprobante validado (mensaje, referencia, valor y cuenta origen).
- Lecciones BREB: zona neutra para cerrar el teclado = margen izquierdo a la altura del campo (tocar el contenedor "¿Desde qué cuenta…?" reseleccionaba la KUBO); "Enviar" por id (`btn_transfer-breb-confirmation-page_submit`; su texto lleva un espacio especial); XPath con `following::` requiere `enforceXPath1=true`.
- [x] LOGIN_01_001 aprobado en BrowserStack (Galaxy S25 / Android 15) con túnel, 2026-12-22. En el emulador el backend respondía "intermitencia en este canal".
- [ ] Grabar la cuenta origen, la confirmación y el comprobante de Bre-B cuando el usuario de QA tenga cuentas disponibles.
- [ ] Completar los usuarios TI, PA y CE en el Excel local y activar `LOGIN_01_002..004`.
- [ ] **El repositorio de GitHub era público** al publicarlo; se recomendó cambiarlo a privado (lo hace el usuario en Settings).
- [ ] Confirmación escrita de Desarrollo sobre el ambiente de la build RX-5330. Opcional: validar la versión instalada antes de ejecutar.
- [ ] Hallazgo de seguridad: llaves y licencias de terceros embebidas en el APK (reportado sin valores).
- [ ] Solicitar a Desarrollo los Test IDs faltantes (sección 5).
- [ ] Migrar a un AVD con Android 14/15 para estabilidad.
- [ ] Siguientes casos de negocio (por definir con el usuario, uno a la vez y con 🔒).
- [ ] Page Objects iOS cuando llegue el IPA.
- [ ] Pipeline CI/CD (Azure DevOps o GitHub Actions; Excel y credenciales como secretos/secure files).

---

## 9. Qué no hacer

- No pegar en el chat, código, commits ni reportes el documento, la contraseña, el nombre ni los saldos del usuario QA.
- No versionar `datos/control_ejecucion.xlsx`, `evidencia/`, `target/`, el APK ni el IPA.
- No tocar anuncios ni enlaces de campaña (abren el navegador); solo cerrarlos.
- No saltarse OTP, biometría ni pinning. Si aparecen, se reportan y se piden mecanismos aprobados.
- No ejecutar transacciones (transferencias, pagos) sin la confirmación explícita del usuario y del ambiente.
- No escribir selectores sin evidencia (dump, captura o código del APK) ni sin indicar su confianza.
