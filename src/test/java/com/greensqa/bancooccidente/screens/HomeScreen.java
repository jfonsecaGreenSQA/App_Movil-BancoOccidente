package com.greensqa.bancooccidente.screens;

import java.time.Duration;

/** Contrato de la pantalla principal (productos), común a Android e iOS. */
public interface HomeScreen {

    boolean estaVisible(Duration espera);

    boolean muestraProductos(Duration espera);

    /** Algún producto muestra "Error de visualización" en lugar del saldo. */
    boolean hayErrorDeVisualizacion(Duration espera);

    /** Menú del encabezado → perfil del cliente. */
    void abrirPerfil();

    void irATransferir();

    String nombreDeProducto(String ultimosDigitos);

    String saldoDeProducto(String ultimosDigitos);
}
