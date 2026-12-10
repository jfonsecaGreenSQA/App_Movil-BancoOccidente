package com.greensqa.bancooccidente.screens;

import java.time.Duration;

/**
 * Diálogo genérico de confirmación de la app (Aceptar / Cancelar).
 * Lo usan la salida segura y otros flujos (transferencias, pagos, bloqueos).
 */
public interface ConfirmacionScreen {

    boolean estaVisible(Duration espera);

    void aceptar();

    void cancelar();
}
