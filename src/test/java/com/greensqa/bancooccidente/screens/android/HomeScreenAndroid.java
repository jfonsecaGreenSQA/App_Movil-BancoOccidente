package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.screens.HomeScreen;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.List;

/**
 * Selectores observados en la grabación manual del 2026-12-22 (app v5.39.0).
 */
public class HomeScreenAndroid extends BaseScreenAndroid implements HomeScreen {

    private static final int MAXIMO_DESLIZAMIENTOS = 5;

    // Confianza Alta
    private static final By NAVEGACION_PRODUCTOS = porId("btn_bottom-navigation_products");
    private static final By MENU_PERFIL = porId("btn_home_profile-menu");
    private static final By ETIQUETA_SALDO = porTexto("Saldo actual");
    private static final By ERROR_VISUALIZACION = porTextoRegex("(?i)error de visualizaci.n");
    private static final By WEBVIEW = By.className("android.webkit.WebView");
    /** Alto de la barra inferior respecto al ancho del WebView: 201 px de 1080 en el Galaxy S25 y el Pixel 8. */
    private static final double PROPORCION_ALTURA_BARRA = 0.186;

    // En el Galaxy S25 la barra inferior a veces no está en el árbol de accesibilidad: también vale el encabezado
    @Override
    public boolean estaVisible(Duration espera) {
        return estaVisibleAlguno(espera, MENU_PERFIL, NAVEGACION_PRODUCTOS);
    }

    @Override
    public boolean muestraProductos(Duration espera) {
        return estaVisible(ETIQUETA_SALDO, espera);
    }

    @Override
    public boolean hayErrorDeVisualizacion(Duration espera) {
        return estaVisible(ERROR_VISUALIZACION, espera);
    }

    @Override
    public void abrirPerfil() {
        tocar(MENU_PERFIL);
    }

    /**
     * En el Galaxy S25 el árbol de accesibilidad del WebView no es confiable para la barra inferior: a veces no la
     * incluye y otras la reporta desplazada ~294 px a la derecha ("Transferir" en x=534, QR en x=723), y el toque
     * abría el lector QR. Se toca por geometría sobre el WebView nativo: la barra ocupa su franja inferior
     * (sobre la barra del sistema) y "Transferir" es la 2.ª de 5 pestañas iguales.
     */
    @Override
    public void irATransferir() {
        esperarVisible(MENU_PERFIL, esperaMedia());
        Rectangle web = esperarVisible(WEBVIEW, esperaMedia()).getRect();
        // Android 15 es edge-to-edge: el WebView llega al borde y la app deja un margen para la barra del sistema
        int limiteInferior = Math.min(web.getY() + web.getHeight(),
                driver.manage().window().getSize().getHeight() - alturaBarraSistema());
        int alturaBarra = (int) (web.getWidth() * PROPORCION_ALTURA_BARRA);
        tocarEn(web.getX() + web.getWidth() * 3 / 10, limiteInferior - alturaBarra / 2);
    }

    private int alturaBarraSistema() {
        try {
            Object altura = driver.getSystemBars().get("navigationBar").get("height");
            return altura instanceof Number numero ? numero.intValue() : 0;
        } catch (RuntimeException e) {
            return 0;
        }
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
