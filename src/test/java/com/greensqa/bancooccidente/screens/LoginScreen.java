package com.greensqa.bancooccidente.screens;

import com.greensqa.bancooccidente.data.TipoDocumento;

import java.time.Duration;

/**
 * Login en dos pasos (v5.39.0+), común a Android e iOS:
 * "¿Qué documento tienes?" (tipo + número → Continuar) y "Ingresa tu contraseña" (→ Ingresar).
 */
public interface LoginScreen {

    /** Pantalla de tipo y número de documento visible. */
    boolean estaVisible(Duration espera);

    void seleccionarTipoDocumento(TipoDocumento tipo);

    /** Escribe el número y continúa hasta la pantalla de contraseña. */
    void ingresarNumeroDocumento(String numero);

    void ingresarContrasena(String contrasena);

    void iniciarSesion();

    /** Consulta inmediata: tras "Ingresar" la app muestra "Algunos de nuestros clientes presentan intermitencia". */
    boolean hayIntermitenciaDelCanal();
}
