package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.TransferirScreen;
import org.openqa.selenium.By;

import java.time.Duration;

/** Selectores observados en la grabación manual del 2026-12-22 (app v5.39.0) · confianza Alta. */
public class TransferirScreenAndroid extends BaseScreenAndroid implements TransferirScreen {

    private static final By OPCION_BREB = porId("btn_transfer-main_breb");

    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisible(OPCION_BREB, espera);
    }

    @Override
    public void seleccionarBreB() {
        tocar(OPCION_BREB);
    }
}
