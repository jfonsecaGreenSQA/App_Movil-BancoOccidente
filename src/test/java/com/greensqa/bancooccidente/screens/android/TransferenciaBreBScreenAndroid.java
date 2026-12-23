package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.TransferenciaBreBScreen;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Selectores observados en la grabación manual del 2026-12-22 (app v5.39.0).
 * Los campos de texto llegan con resource-id "undefined": se ubican por su contenedor o etiqueta · confianza Media.
 * Test IDs solicitados: txt_transfer-breb-source_amount, txt_transfer-breb-source_message,
 * lbl_transfer-breb-source_holder.
 * Pendiente de mapear: botón "Enviar" del resumen y comprobante (requiere ejecutar una transferencia real en QA).
 */
public class TransferenciaBreBScreenAndroid extends BaseScreenAndroid implements TransferenciaBreBScreen {

    // Paso 1: destino · confianza Alta (contenedor y botón)
    private static final By LLAVE_DESTINO = AppiumBy.xpath(
            "//*[@resource-id='txt_transfer-breb-destination_key']//android.widget.EditText");
    private static final By CONTINUAR_DESTINO = porId("btn_transfer-breb-destination-page_submit");

    // Paso 2: monto, cuenta origen y mensaje
    private static final By TITULO_MONTO = porTexto("Envía dinero a un Tag Aval o llave");
    // La tarjeta del destinatario aparece vacía mientras la app consulta el titular: se espera el nombre enmascarado
    private static final By TITULAR = AppiumBy.xpath(
            "//android.widget.TextView[@text='LLAVE']/following::android.widget.TextView[contains(@text,'•')][1]");
    private static final By MONTO = AppiumBy.xpath(
            "//*[@text='¿Cuánto dinero vas a enviar?']/following::android.widget.EditText[1]");
    private static final By MENSAJE = AppiumBy.xpath(
            "//*[@text='Mensaje']/following::android.widget.EditText[1]");
    private static final By SIN_CUENTAS = porTextoRegex("(?i).*no hay cuentas disponibles?.*");
    private static final By CONTINUAR_MONTO = porId("btn_transfer-breb-source-page_submit");

    // Paso 3: resumen "Verifica la información" (BrowserStack, Galaxy S25, 2026-12-22) · confianza Alta
    private static final By TITULO_RESUMEN = porTexto("Verifica la información");
    private static final By MONTO_RESUMEN = AppiumBy.xpath(
            "//*[@text='VAS A ENVIAR']/following::android.widget.TextView[1]");
    private static final By DESTINATARIO_RESUMEN = AppiumBy.xpath(
            "//*[@text='ENVIARAS A']/following::android.widget.TextView[1]");
    // Tras "DESDE LA CUENTA": nombre del producto, "Banco de Occidente" y número de cuenta
    private static final By CUENTA_ORIGEN_RESUMEN = AppiumBy.xpath(
            "//*[@text='DESDE LA CUENTA']/following::android.widget.TextView[position() <= 3]");
    // El texto del botón es " Enviar" con un espacio especial: se ubica por id · confianza Alta
    private static final By ENVIAR = porId("btn_transfer-breb-confirmation-page_submit");

    // Paso 4: comprobante (observado en la transferencia real del 2026-12-23) · confianza Alta
    private static final By COMPROBANTE = porId("btn_transfer-breb-voucher-page_download");
    private static final By MENSAJE_COMPROBANTE = porTextoRegex("(?i).*recibi.? tu dinero.*");
    private static final By REFERENCIA_COMPROBANTE = porTextoRegex("(?i)ref:.*");
    private static final By VALOR_COMPROBANTE = AppiumBy.xpath(
            "//*[@text='VALOR ENVIADO']/following::android.widget.TextView[1]");
    // Nombre del producto y número enmascarado ("*****6863")
    private static final By CUENTA_COMPROBANTE = AppiumBy.xpath(
            "//*[@text='DESDE LA CUENTA']/following::android.widget.TextView[position() <= 2]");

    @Override
    public boolean destinoVisible(Duration espera) {
        return estaVisible(CONTINUAR_DESTINO, espera);
    }

    @Override
    public void ingresarLlaveDestino(String llave) {
        escribir(LLAVE_DESTINO, llave);
        ocultarTeclado(LLAVE_DESTINO);
        esperarEstable(CONTINUAR_DESTINO, esperaMedia()).click();
    }

    @Override
    public boolean montoVisible(Duration espera) {
        return estaVisible(TITULO_MONTO, espera);
    }

    @Override
    public String titularDestino() {
        return esperarVisible(TITULAR, esperaMedia()).getText().trim();
    }

    @Override
    public void ingresarMonto(String monto) {
        escribir(MONTO, monto);
        ocultarTeclado(MONTO);
    }

    @Override
    public void ingresarMensaje(String mensaje) {
        desplazarHastaVer(MENSAJE);
        escribir(MENSAJE, mensaje);
        ocultarTeclado(MENSAJE);
    }

    @Override
    public void seleccionarCuentaOrigen(String ultimosDigitos) {
        desplazarHastaVer(numeroCuenta(ultimosDigitos));
        // Tocar mientras la pantalla aún se desplaza no selecciona la tarjeta (quedaba la KUBO por defecto, 2026-12-23)
        Rectangle numero = esperarEstable(numeroCuenta(ultimosDigitos), esperaMedia()).getRect();
        tocarEn(numero.getX() + numero.getWidth() / 2, numero.getY() + numero.getHeight() / 2);
    }

    // En la tarjeta el nombre del producto es el TextView anterior al número (observado en el Galaxy S25)
    @Override
    public String nombreCuentaOrigen(String ultimosDigitos) {
        desplazarHastaVer(numeroCuenta(ultimosDigitos));
        By nombre = AppiumBy.xpath(xpathNumeroCuenta(ultimosDigitos)
                + "/preceding::android.widget.TextView[string-length(normalize-space(@text)) > 3][1]");
        return esperarPresente(nombre, esperaMedia()).getText().trim();
    }

    private static By numeroCuenta(String ultimosDigitos) {
        return AppiumBy.xpath(xpathNumeroCuenta(ultimosDigitos));
    }

    // XPath 1 no tiene ends-with: se compara el final del número de cuenta
    private static String xpathNumeroCuenta(String ultimosDigitos) {
        return "//*[string-length(@text) > " + ultimosDigitos.length()
                + " and substring(@text, string-length(@text) - " + (ultimosDigitos.length() - 1) + ") = '"
                + ultimosDigitos + "']";
    }

    @Override
    public boolean sinCuentasOrigen() {
        return existe(SIN_CUENTAS);
    }

    @Override
    public boolean continuarDesdeMonto() {
        desplazarHastaVer(CONTINUAR_MONTO);
        esperarEstable(CONTINUAR_MONTO, esperaMedia()).click();
        try {
            new WebDriverWait(driver, esperaMedia()).until(ExpectedConditions.invisibilityOfElementLocated(TITULO_MONTO));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Override
    public boolean resumenVisible(Duration espera) {
        return estaVisible(TITULO_RESUMEN, espera);
    }

    @Override
    public String montoResumen() {
        return esperarVisible(MONTO_RESUMEN, esperaMedia()).getText().trim();
    }

    @Override
    public String destinatarioResumen() {
        return esperarVisible(DESTINATARIO_RESUMEN, esperaMedia()).getText().trim();
    }

    @Override
    public String cuentaOrigenResumen() {
        desplazarHastaVer(CUENTA_ORIGEN_RESUMEN);
        return String.join(" | ", driver.findElements(CUENTA_ORIGEN_RESUMEN).stream()
                .map(e -> e.getText().trim()).toList());
    }

    @Override
    public void enviar() {
        desplazarHastaVer(ENVIAR);
        esperarEstable(ENVIAR, esperaMedia()).click();
    }

    @Override
    public boolean comprobanteVisible(Duration espera) {
        return estaVisible(COMPROBANTE, espera);
    }

    @Override
    public String mensajeComprobante() {
        return textoSiExiste(MENSAJE_COMPROBANTE);
    }

    @Override
    public String referenciaComprobante() {
        return textoSiExiste(REFERENCIA_COMPROBANTE).replaceFirst("(?i)ref:\\s*", "");
    }

    @Override
    public String valorComprobante() {
        return textoSiExiste(VALOR_COMPROBANTE);
    }

    @Override
    public String cuentaOrigenComprobante() {
        desplazarHastaVer(CUENTA_COMPROBANTE);
        return String.join(" | ", driver.findElements(CUENTA_COMPROBANTE).stream()
                .map(e -> e.getText().trim()).toList());
    }

    private String textoSiExiste(By localizador) {
        List<WebElement> encontrados = driver.findElements(localizador);
        return encontrados.isEmpty() ? "" : encontrados.get(0).getText().trim();
    }
}
