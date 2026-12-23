package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.PerfilClienteScreen;
import org.openqa.selenium.By;

/**
 * Selector observado en la grabación manual del 2026-12-22 (app v5.39.0) · confianza Alta.
 * La salida segura pide confirmación en el modal "SALIDA SEGURA" (ConfirmacionScreen).
 */
public class PerfilClienteScreenAndroid extends BaseScreenAndroid implements PerfilClienteScreen {

    private static final By SALIDA_SEGURA = porId("btn_customer-profile_logout");

    // El perfil entra con animación: basta con que la opción exista.
    @Override
    public void salidaSegura() {
        tocarPresente(SALIDA_SEGURA);
    }
}
