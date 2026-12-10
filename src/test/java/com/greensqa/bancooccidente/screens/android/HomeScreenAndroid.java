package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.HomeScreen;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.List;

/**
 * Selectores observados en UI dump (evidencia/recorrido_01, dump 016).
 */
public class HomeScreenAndroid extends BaseScreenAndroid implements HomeScreen {

    private static final int MAXIMO_DESLIZAMIENTOS = 5;

    // Confianza Alta
    private static final By NAVEGACION_PRODUCTOS = porId("btn_bottom-navigation_products");
    private static final By ETIQUETA_SALDO = porTexto("Saldo actual");

    // Confianza Media: el ícono ☰ no tiene id ni texto legible; se ancla al logo del encabezado.
    // Test ID solicitado: btn_app-header_menu
    private static final By MENU = AppiumBy.xpath(
            "//android.widget.Image[@content-desc='mbo-application-header-bank-img']"
                    + "/../../preceding-sibling::android.view.View[1]");

    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisible(NAVEGACION_PRODUCTOS, espera);
    }

    @Override
    public boolean muestraProductos(Duration espera) {
        return estaVisible(ETIQUETA_SALDO, espera);
    }

    @Override
    public void abrirMenu() {
        tocar(MENU);
    }

    // Confianza Media: la tarjeta no tiene id; se ubica por los últimos dígitos del producto.
    // Test IDs solicitados: lbl_product-card_name, lbl_product-card_balance
    @Override
    public String nombreDeProducto(String ultimosDigitos) {
        return buscarEnCarrusel(AppiumBy.xpath(digitos(ultimosDigitos)
                + "/../../preceding-sibling::android.view.View[1]//android.widget.TextView")).getText().trim();
    }

    @Override
    public String saldoDeProducto(String ultimosDigitos) {
        return buscarEnCarrusel(AppiumBy.xpath(digitos(ultimosDigitos)
                + "/following-sibling::android.view.View[1]//android.widget.TextView")).getText().trim();
    }

    private static String digitos(String ultimosDigitos) {
        return "//android.view.View[@text='" + ultimosDigitos + "']";
    }

    /** Las tarjetas están en un carrusel horizontal: desliza hasta encontrar el elemento. */
    private WebElement buscarEnCarrusel(By localizador) {
        for (int intento = 0; intento <= MAXIMO_DESLIZAMIENTOS; intento++) {
            try {
                return esperarPresente(localizador, esperaCorta());
            } catch (TimeoutException e) {
                deslizarCarrusel();
            }
        }
        throw new NoSuchElementException("No se encontró en el carrusel de productos: " + localizador);
    }

    private void deslizarCarrusel() {
        WebElement referencia = esperarVisible(ETIQUETA_SALDO, esperaMedia());
        int y = referencia.getLocation().getY() + referencia.getSize().getHeight() / 2;
        Dimension pantalla = driver.manage().window().getSize();

        PointerInput dedo = new PointerInput(PointerInput.Kind.TOUCH, "dedo");
        Sequence deslizar = new Sequence(dedo, 0)
                .addAction(dedo.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(),
                        (int) (pantalla.getWidth() * 0.85), y))
                .addAction(dedo.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(dedo.createPointerMove(Duration.ofMillis(400), PointerInput.Origin.viewport(),
                        (int) (pantalla.getWidth() * 0.15), y))
                .addAction(dedo.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(deslizar));
    }
}
