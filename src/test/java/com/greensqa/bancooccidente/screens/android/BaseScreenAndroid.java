package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.driver.DriverManager;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Utilidades comunes de los Page Objects Android.
 * La app es híbrida (Capacitor): los id del HTML llegan al árbol nativo como resource-id sin paquete,
 * por eso se buscan con UiSelector().resourceId(...) en contexto NATIVE_APP.
 */
abstract class BaseScreenAndroid {

    protected final AndroidDriver driver;

    protected BaseScreenAndroid() {
        this.driver = (AndroidDriver) DriverManager.driver();
    }

    protected static By porId(String id) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
    }

    protected static By porTexto(String texto) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + texto + "\")");
    }

    protected static Duration esperaCorta() {
        return Configuracion.segundos("timeout.corto");
    }

    protected static Duration esperaMedia() {
        return Configuracion.segundos("timeout.medio");
    }

    protected WebElement esperarVisible(By localizador, Duration espera) {
        return new WebDriverWait(driver, espera).until(ExpectedConditions.visibilityOfElementLocated(localizador));
    }

    protected WebElement esperarPresente(By localizador, Duration espera) {
        return new WebDriverWait(driver, espera).until(ExpectedConditions.presenceOfElementLocated(localizador));
    }

    protected boolean estaVisible(By localizador, Duration espera) {
        try {
            esperarVisible(localizador, espera);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void tocar(By localizador) {
        esperarVisible(localizador, esperaMedia()).click();
    }

    /**
     * Para elementos que entran con animación (menú lateral): Android puede no reportarlos como visibles
     * aunque estén en pantalla. Basta con que existan en el árbol para tocarlos.
     */
    protected void tocarPresente(By localizador) {
        esperarPresente(localizador, esperaMedia()).click();
    }

    /**
     * Escribe tecla por tecla sobre el campo enfocado. No se usa sendKeys/clear porque en los inputs web
     * numéricos UiAutomator2 aplica ACTION_SET_PROGRESS y falla (InvalidElementStateException, 2026-10-06).
     * No borra antes: cada escenario abre la app desde cero y la ATM no marca "Recordar mis datos",
     * así que los campos llegan vacíos (borrar con teclas multiplicaba los eventos y bloqueaba UiAutomator2).
     */
    protected void escribir(By localizador, String texto) {
        esperarVisible(localizador, esperaMedia()).click();
        new Actions(driver).sendKeys(texto).perform();
    }

    protected void ocultarTeclado() {
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }
}
