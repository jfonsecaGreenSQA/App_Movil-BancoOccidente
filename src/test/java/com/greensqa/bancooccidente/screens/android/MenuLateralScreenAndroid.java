package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.MenuLateralScreen;
import org.openqa.selenium.By;

/**
 * Selectores observados en UI dump (evidencia/recorrido_01, dump 018) · confianza Alta.
 */
public class MenuLateralScreenAndroid extends BaseScreenAndroid implements MenuLateralScreen {

    private static final By SALIDA_SEGURA = porId("btn_app-sidenav_logout");

    /** En la ejecución del 2026-10-06 09:14 el botón estaba en pantalla pero no se reportó visible en 15 s. */
    @Override
    public void salidaSegura() {
        tocarPresente(SALIDA_SEGURA);
    }
}
