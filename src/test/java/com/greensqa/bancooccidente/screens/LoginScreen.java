package com.greensqa.bancooccidente.screens;

import com.greensqa.bancooccidente.data.TipoDocumento;

import java.time.Duration;

/** Contrato de la pantalla de inicio de sesión, común a Android e iOS. */
public interface LoginScreen {

    boolean estaVisible(Duration espera);

    void seleccionarTipoDocumento(TipoDocumento tipo);

    void ingresarNumeroDocumento(String numero);

    void ingresarContrasena(String contrasena);

    void iniciarSesion();

    boolean contrasenaVacia();
}
