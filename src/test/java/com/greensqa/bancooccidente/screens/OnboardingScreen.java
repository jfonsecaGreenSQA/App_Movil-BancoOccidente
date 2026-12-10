package com.greensqa.bancooccidente.screens;

import java.time.Duration;

/** Carrusel de novedades que la app muestra en el primer arranque (o tras instalar una versión nueva). */
public interface OnboardingScreen {

    boolean estaVisible(Duration espera);

    void finalizar();
}
