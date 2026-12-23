package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.PublicidadScreen;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * Observado en el árbol de UI del 2026-12-10 tras instalación limpia: diálogo {@code adl-prelogin-dual}
 * con botón {@code adl-prelogin-dual-close} ("Cerrar campaña") · confianza Alta para esa campaña.
 * Se usa el patrón {@code adl-*-close} para cubrir otras campañas con la misma convención · confianza Media.
 * Nunca se toca el anuncio: {@code adl-*-link} abre el navegador.
 */
public class PublicidadScreenAndroid extends BaseScreenAndroid implements PublicidadScreen {

    private static final By CERRAR =
            AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"^adl-.*-close$\")");

    @Override
    public boolean estaVisible() {
        return existe(CERRAR);
    }

    @Override
    public void cerrar() {
        tocarPresente(CERRAR);
    }
}
