package com.greensqa.bancooccidente.driver;

import io.appium.java_client.AppiumDriver;

/**
 * Ciclo de vida de la sesión Appium por hilo (preparado para ejecución en paralelo).
 */
public final class DriverManager {

    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void iniciar(String nombreSesion) {
        DRIVER.set(DriverFactory.crear(nombreSesion));
    }

    public static AppiumDriver driver() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No hay una sesión Appium activa en este hilo");
        }
        return driver;
    }

    public static boolean activo() {
        return DRIVER.get() != null;
    }

    public static void finalizar() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } finally {
            DRIVER.remove();
        }
    }
}
