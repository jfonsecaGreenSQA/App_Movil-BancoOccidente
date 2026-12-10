package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.data.TipoDocumento;
import com.greensqa.bancooccidente.screens.LoginScreen;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

/**
 * Selectores observados en UI dump (evidencia/recorrido_01, dumps 004, 011, 014) · confianza Alta.
 */
public class LoginScreenAndroid extends BaseScreenAndroid implements LoginScreen {

    private static final By TIPO_DOCUMENTO = porId("lst_login_document-type");
    private static final By TIPO_DOCUMENTO_VALOR = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"lst_login_document-type\")"
                    + ".childSelector(new UiSelector().className(\"android.widget.EditText\"))");
    private static final By NUMERO_DOCUMENTO = porId("txt_login_document-number");
    private static final By CONTRASENA = porId("pwd_login_password");
    private static final By INICIAR_SESION = porId("btn_login_submit-authenticate");

    // Las opciones no tienen id: se usa el texto visible (Test ID solicitado: opt_login_document-type_<codigo>).
    // "Cedula" va sin tilde tal como lo muestra la app.
    private static final Map<TipoDocumento, String> OPCIONES_TIPO = Map.of(
            TipoDocumento.CC, "Cedula de ciudadanía",
            TipoDocumento.CE, "Cedula de extranjería",
            TipoDocumento.PA, "Pasaporte",
            TipoDocumento.TI, "Tarjeta de identidad");

    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisible(INICIAR_SESION, espera);
    }

    @Override
    public void seleccionarTipoDocumento(TipoDocumento tipo) {
        String actual = esperarVisible(TIPO_DOCUMENTO_VALOR, esperaMedia()).getText().trim();
        if (tipo.name().equalsIgnoreCase(actual)) {
            return;
        }
        tocar(TIPO_DOCUMENTO);
        tocar(porTexto(OPCIONES_TIPO.get(tipo)));
    }

    @Override
    public void ingresarNumeroDocumento(String numero) {
        escribir(NUMERO_DOCUMENTO, numero);
    }

    @Override
    public void ingresarContrasena(String contrasena) {
        escribir(CONTRASENA, contrasena);
    }

    /** El botón se habilita solo cuando la app valida tipo, número y contraseña. */
    @Override
    public void iniciarSesion() {
        ocultarTeclado();
        try {
            new WebDriverWait(driver, esperaMedia()).until(ExpectedConditions.elementToBeClickable(INICIAR_SESION)).click();
        } catch (TimeoutException e) {
            throw new IllegalStateException("El botón 'Iniciar sesión' sigue deshabilitado: la app no aceptó el "
                    + "tipo/número de documento o la contraseña. Revise el usuario en la hoja Usuarios del Excel", e);
        }
    }

    @Override
    public boolean contrasenaVacia() {
        return esperarVisible(CONTRASENA, esperaMedia()).getText().isEmpty();
    }
}
