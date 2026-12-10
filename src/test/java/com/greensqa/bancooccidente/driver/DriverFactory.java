package com.greensqa.bancooccidente.driver;

import com.greensqa.bancooccidente.config.Configuracion;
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

/**
 * Único punto donde se decide la plataforma (Android / iOS) y se crean las capabilities.
 */
final class DriverFactory {

    private DriverFactory() {
    }

    static AppiumDriver crear() {
        URL servidor = servidorAppium();
        return switch (Configuracion.plataforma()) {
            case ANDROID -> {
                AndroidDriver driver = new AndroidDriver(servidor, opcionesAndroid());
                // La app (WebView con animaciones y skeletons) casi nunca queda "idle": sin esto cada búsqueda
                // o tecla espera hasta 10 s y UiAutomator2 llega a bloquearse (ejecución 2026-10-06 07:47).
                driver.setSetting(Setting.WAIT_FOR_IDLE_TIMEOUT, 0);
                yield driver;
            }
            case IOS -> new IOSDriver(servidor, opcionesIos());
        };
    }

    private static UiAutomator2Options opcionesAndroid() {
        UiAutomator2Options opciones = new UiAutomator2Options()
                .setUdid(Configuracion.valor("android.udid"))
                .setAppPackage(Configuracion.valor("android.appPackage"))
                .setAppActivity(Configuracion.valor("android.appActivity"))
                .setNoReset(Configuracion.booleano("android.noReset"))
                .setAutoGrantPermissions(true)
                .setDisableWindowAnimation(true)
                .setNewCommandTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(90))
                .setAdbExecTimeout(Duration.ofSeconds(60));
        // Cada escenario arranca la app desde cero aunque se conserven sus datos (noReset)
        opciones.setCapability("appium:forceAppLaunch", true);
        opciones.setCapability("appium:shouldTerminateApp", true);

        String apk = Configuracion.valor("android.app", "");
        if (!apk.isBlank()) {
            opciones.setApp(Path.of(apk).toAbsolutePath().toString());
        }
        return opciones;
    }

    private static XCUITestOptions opcionesIos() {
        return new XCUITestOptions()
                .setUdid(Configuracion.valor("ios.udid"))
                .setBundleId(Configuracion.valor("ios.bundleId"))
                .setNoReset(true)
                .setNewCommandTimeout(Duration.ofSeconds(120));
    }

    private static URL servidorAppium() {
        String url = Configuracion.valor("appium.url");
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("appium.url inválida: " + url, e);
        }
    }
}
