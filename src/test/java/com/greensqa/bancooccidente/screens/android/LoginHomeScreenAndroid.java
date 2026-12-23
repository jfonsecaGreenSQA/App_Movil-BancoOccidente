package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.LoginHomeScreen;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Selectores observados en la grabación manual del 2026-12-22 (app v5.39.0) · confianza Alta.
 */
public class LoginHomeScreenAndroid extends BaseScreenAndroid implements LoginHomeScreen {

    private static final By INGRESAR_BIENVENIDA = porId("btn_login-home_password");
    private static final By INGRESAR_RECORDADO = porId("btn_login-home_password-recalled");
    private static final By OLVIDAR_USUARIO = porId("btn_login-home_remove");
    private static final By CONFIRMAR_OLVIDAR = porId("btn_remove-user_confirm");

    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisibleAlguno(espera, INGRESAR_BIENVENIDA, INGRESAR_RECORDADO);
    }

    @Override
    public boolean hayUsuarioRecordado() {
        return existe(INGRESAR_RECORDADO);
    }

    // El modal "Remover usuario" sube con animación: basta con que el botón exista.
    @Override
    public void olvidarUsuario() {
        tocar(OLVIDAR_USUARIO);
        tocarPresente(CONFIRMAR_OLVIDAR);
        esperarVisible(INGRESAR_BIENVENIDA, esperaMedia());
    }

    @Override
    public void ingresarConContrasena() {
        tocar(INGRESAR_BIENVENIDA);
    }
}
