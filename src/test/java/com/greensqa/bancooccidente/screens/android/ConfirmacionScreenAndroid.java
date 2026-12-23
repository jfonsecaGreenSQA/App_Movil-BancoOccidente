package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.ConfirmacionScreen;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Componente "bocc-modal-confirmation" (p. ej. "SALIDA SEGURA · ¿Estas seguro que deseas cerrar sesión…?").
 * Confirmado en el árbol de UI de BrowserStack (Galaxy S25, app v5.39.0, 2026-12-22) · confianza Alta.
 */
public class ConfirmacionScreenAndroid extends BaseScreenAndroid implements ConfirmacionScreen {

    private static final By ACEPTAR = porId("btn_modal-confirmation_accept");
    private static final By CANCELAR = porId("btn_modal-confirmation_decline");

    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisible(ACEPTAR, espera);
    }

    // El diálogo entra con animación, igual que el menú lateral: basta con que el botón exista.
    @Override
    public void aceptar() {
        tocarPresente(ACEPTAR);
    }

    @Override
    public void cancelar() {
        tocarPresente(CANCELAR);
    }
}
