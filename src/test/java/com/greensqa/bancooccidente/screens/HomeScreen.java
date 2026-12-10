package com.greensqa.bancooccidente.screens;

import java.time.Duration;

/** Contrato de la pantalla principal (productos), común a Android e iOS. */
public interface HomeScreen {

    boolean estaVisible(Duration espera);

    boolean muestraProductos(Duration espera);

    void abrirMenu();

    String nombreDeProducto(String ultimosDigitos);

    String saldoDeProducto(String ultimosDigitos);
}
