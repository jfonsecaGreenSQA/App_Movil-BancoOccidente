package com.greensqa.bancooccidente.config;

/** Dónde corre la sesión Appium: local (emulador o celular por USB) o en la nube de BrowserStack. */
public enum Ejecucion {
    LOCAL,
    BROWSERSTACK;

    public static Ejecucion desde(String valor) {
        try {
            return valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Ejecución no soportada: '" + valor + "'. Use local o browserstack", e);
        }
    }
}
