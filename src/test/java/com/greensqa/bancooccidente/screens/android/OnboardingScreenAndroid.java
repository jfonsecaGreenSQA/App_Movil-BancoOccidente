package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.OnboardingScreen;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Selector observado en UI dump del 2026-10-06 (carrusel "Postales personalizadas") · confianza Alta.
 */
public class OnboardingScreenAndroid extends BaseScreenAndroid implements OnboardingScreen {

    private static final By ENTENDIDO = porId("btn_onboarding_finish");

    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisible(ENTENDIDO, espera);
    }

    @Override
    public void finalizar() {
        tocar(ENTENDIDO);
    }
}
