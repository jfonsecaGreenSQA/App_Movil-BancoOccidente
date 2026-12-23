package com.greensqa.bancooccidente.screens;

/**
 * Publicidad de campaña a pantalla completa que la app muestra sobre el login (p. ej. "Crédito de Libre
 * Inversión"). Su contenido cambia con cada campaña; solo interesa cerrarla sin tocar el anuncio.
 */
public interface PublicidadScreen {

    /** Consulta inmediata, sin espera. */
    boolean estaVisible();

    void cerrar();
}
