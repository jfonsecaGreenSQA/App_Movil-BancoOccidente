package com.greensqa.bancooccidente.screens;

import java.time.Duration;

/** Menú "Transferir → ¿Qué deseas hacer hoy?", común a Android e iOS. */
public interface TransferirScreen {

    boolean estaVisible(Duration espera);

    void seleccionarBreB();
}
