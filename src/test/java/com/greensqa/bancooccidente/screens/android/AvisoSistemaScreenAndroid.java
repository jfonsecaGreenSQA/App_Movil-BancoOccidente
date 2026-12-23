package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.AvisoSistemaScreen;
import org.openqa.selenium.By;

/**
 * Diálogo estándar de Android "X isn't responding" (ANR) · ids del sistema, confianza Alta.
 * Observado el 2026-12-10 en el emulador (System UI bloqueada tras un arranque en frío).
 */
public class AvisoSistemaScreenAndroid extends BaseScreenAndroid implements AvisoSistemaScreen {

    private static final By ESPERAR = porId("android:id/aerr_wait");

    @Override
    public boolean hayAvisoNoResponde() {
        return existe(ESPERAR);
    }

    @Override
    public void esperar() {
        tocarPresente(ESPERAR);
    }
}
