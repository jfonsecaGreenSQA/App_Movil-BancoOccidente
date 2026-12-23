package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.data.TipoDocumento;
import com.greensqa.bancooccidente.screens.LoginScreen;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

/**
 * Selectores observados en la grabación manual del 2026-12-22 (app v5.39.0) · confianza Alta,
 * salvo las tarjetas de tipo de documento (sin id, por texto visible) · confianza Media.
 * Test ID solicitado para las tarjetas: opt_login_document-type_&lt;codigo&gt;.
 */
public class LoginScreenAndroid extends BaseScreenAndroid implements LoginScreen {

    private static final By NUMERO_DOCUMENTO = porId("txt_login-document_number");
    private static final By CONTINUAR = porId("btn_login-document_continue");
    private static final By CONTRASENA = porId("txt_login-password_password");
    private static final By INGRESAR = porId("btn_login-password_submit");
    // Pantalla de error del backend tras "Ingresar" (observada el 2026-12-22) · confianza Alta
    private static final By INTERMITENCIA_VOLVER = porId("btn_authentication-error-message_exit");

    private static final Map<TipoDocumento, String> TARJETAS_TIPO = Map.of(
            TipoDocumento.CC, "Cédula de Ciudadanía",
            TipoDocumento.TI, "Tarjeta de Identidad",
            TipoDocumento.CE, "Cédula de Extranjería",
            TipoDocumento.PA, "Pasaporte");

    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisible(NUMERO_DOCUMENTO, espera);
    }

    @Override
    public void seleccionarTipoDocumento(TipoDocumento tipo) {
        tocar(porTexto(TARJETAS_TIPO.get(tipo)));
    }

    @Override
    public void ingresarNumeroDocumento(String numero) {
        escribir(NUMERO_DOCUMENTO, numero);
        ocultarTeclado();
        tocarHabilitado(CONTINUAR, "El botón 'Continuar' sigue deshabilitado: la app no aceptó el número de "
                + "documento. Revise el usuario en la hoja Usuarios del Excel");
        if (!estaVisible(CONTRASENA, esperaMedia())) {
            throw new IllegalStateException("No apareció la pantalla de contraseña tras ingresar el documento");
        }
    }

    @Override
    public void ingresarContrasena(String contrasena) {
        escribir(CONTRASENA, contrasena);
    }

    @Override
    public void iniciarSesion() {
        ocultarTeclado();
        // "Listo" puede enviar el formulario por sí solo: basta con que se destape "Ingresar" o que la app avance
        try {
            new WebDriverWait(driver, esperaMedia()).until(d -> existe(INGRESAR) || !existe(CONTRASENA));
        } catch (TimeoutException e) {
            throw new IllegalStateException("El teclado sigue tapando el botón 'Ingresar'", e);
        }
        if (!existe(INGRESAR)) {
            return;
        }
        tocarHabilitado(INGRESAR, "El botón 'Ingresar' sigue deshabilitado: la app no aceptó la contraseña. "
                + "Revise el usuario en la hoja Usuarios del Excel");
    }

    @Override
    public boolean hayIntermitenciaDelCanal() {
        return existe(INTERMITENCIA_VOLVER);
    }

    private void tocarHabilitado(By boton, String motivo) {
        try {
            esperarEstable(boton, esperaMedia());
            new WebDriverWait(driver, esperaMedia()).until(ExpectedConditions.elementToBeClickable(boton)).click();
        } catch (TimeoutException e) {
            throw new IllegalStateException(motivo, e);
        }
    }
}
