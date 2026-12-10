package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.ConfirmacionScreen;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Componente "bocc-modal-confirmation". Ids tomados del código web del APK
 * (assets/public/781.*.js) y del diálogo de salida segura visto en la ejecución del 2026-10-06 08:20.
 * Confianza Media hasta confirmarlos en un UI dump en ejecución.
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
