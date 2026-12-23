package com.greensqa.bancooccidente.screens;

/**
 * Avisos del sistema operativo ajenos a la app (p. ej. "System UI isn't responding" en el emulador).
 * No son defectos de la app: se descartan para que no tapen la pantalla.
 */
public interface AvisoSistemaScreen {

    /** Consulta inmediata, sin espera. */
    boolean hayAvisoNoResponde();

    /** Elige "Esperar" para no cerrar ningún proceso. */
    void esperar();
}
