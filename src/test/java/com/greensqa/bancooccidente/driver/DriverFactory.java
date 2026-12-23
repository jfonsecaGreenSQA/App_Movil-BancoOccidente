package com.greensqa.bancooccidente.driver;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.config.Ejecucion;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.Setting;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Único punto donde se decide la plataforma (Android / iOS), dónde corre (local / BrowserStack)
 * y se crean las capabilities.
 */
final class DriverFactory {

    /** Un build de BrowserStack por ejecución de Maven: agrupa todos los escenarios de la corrida. */
    private static final String SUFIJO_BUILD =
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

    private DriverFactory() {
    }

    static AppiumDriver crear(String nombreSesion) {
        Ejecucion ejecucion = Configuracion.ejecucion();
        return switch (Configuracion.plataforma()) {
            case ANDROID -> {
                UiAutomator2Options opciones = ejecucion == Ejecucion.BROWSERSTACK
                        ? opcionesAndroidBrowserStack(nombreSesion)
                        : opcionesAndroidLocal();
                AndroidDriver driver = new AndroidDriver(servidor(ejecucion), opciones);
                // La app (WebView con animaciones y skeletons) casi nunca queda "idle": sin esto cada búsqueda
                // o tecla espera hasta 10 s y UiAutomator2 llega a bloquearse (ejecución 2026-10-06 07:47).
                driver.setSetting(Setting.WAIT_FOR_IDLE_TIMEOUT, 0);
                // El motor XPath 2 de UiAutomator2 falla con el eje following:: (ClassCastException, 2026-12-22)
                driver.setSetting("enforceXPath1", true);
                yield driver;
            }
            case IOS -> new IOSDriver(servidor(ejecucion), opcionesIos());
        };
    }

    private static UiAutomator2Options opcionesAndroidLocal() {
        UiAutomator2Options opciones = base()
                .setUdid(Configuracion.valor("android.udid"))
                .setAppPackage(Configuracion.valor("android.appPackage"))
                .setAppActivity(Configuracion.valor("android.appActivity"))
                .setNoReset(Configuracion.booleano("android.noReset"));
        // Cada escenario arranca la app desde cero aunque se conserven sus datos (noReset)
        opciones.setCapability("appium:forceAppLaunch", true);
        opciones.setCapability("appium:shouldTerminateApp", true);

        String apk = Configuracion.valor("android.app", "");
        if (!apk.isBlank()) {
            opciones.setApp(Path.of(apk).toAbsolutePath().toString());
        }
        return opciones;
    }

    /**
     * Dispositivo real en BrowserStack. Cada sesión instala la app limpia (sin usuario recordado).
     * maskCommands oculta en los logs de BrowserStack el texto escrito (documento y contraseña).
     */
    private static UiAutomator2Options opcionesAndroidBrowserStack(String nombreSesion) {
        Map<String, Object> bstack = new LinkedHashMap<>();
        bstack.put("userName", Configuracion.secreto("browserstack.userName", "BROWSERSTACK_USERNAME"));
        bstack.put("accessKey", Configuracion.secreto("browserstack.accessKey", "BROWSERSTACK_ACCESS_KEY"));
        bstack.put("projectName", Configuracion.valor("browserstack.projectName"));
        bstack.put("buildName", Configuracion.valor("browserstack.buildName") + " " + SUFIJO_BUILD);
        bstack.put("sessionName", nombreSesion);
        bstack.put("deviceName", Configuracion.valor("browserstack.deviceName"));
        bstack.put("osVersion", Configuracion.valor("browserstack.osVersion"));
        bstack.put("maskCommands", "setValues, getValues, setCookies, getCookies");
        bstack.put("networkLogs", false);
        bstack.put("debug", true);
        if (Configuracion.booleano("browserstack.local")) {
            bstack.put("local", true);
            bstack.put("localIdentifier", Configuracion.valor("browserstack.localIdentifier"));
        }
        String versionAppium = Configuracion.valor("browserstack.appiumVersion", "");
        if (!versionAppium.isBlank()) {
            bstack.put("appiumVersion", versionAppium);
        }

        UiAutomator2Options opciones = base().setApp(Configuracion.valor("browserstack.app"));
        opciones.setCapability("bstack:options", bstack);
        return opciones;
    }

    private static UiAutomator2Options base() {
        return new UiAutomator2Options()
                .setAutoGrantPermissions(true)
                .setDisableWindowAnimation(true)
                .setNewCommandTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(90))
                .setAdbExecTimeout(Duration.ofSeconds(60));
    }

    private static XCUITestOptions opcionesIos() {
        return new XCUITestOptions()
                .setUdid(Configuracion.valor("ios.udid"))
                .setBundleId(Configuracion.valor("ios.bundleId"))
                .setNoReset(true)
                .setNewCommandTimeout(Duration.ofSeconds(120));
    }

    private static URL servidor(Ejecucion ejecucion) {
        String clave = ejecucion == Ejecucion.BROWSERSTACK ? "browserstack.url" : "appium.url";
        String url = Configuracion.valor(clave);
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException(clave + " inválida: " + url, e);
        }
    }
}
