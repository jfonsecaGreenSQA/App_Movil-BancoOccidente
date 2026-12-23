package com.greensqa.bancooccidente.screens.android;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.driver.DriverManager;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Utilidades comunes de los Page Objects Android.
 * La app es híbrida (Capacitor): los id del HTML llegan al árbol nativo como resource-id sin paquete,
 * por eso se buscan con UiSelector().resourceId(...) en contexto NATIVE_APP.
 */
abstract class BaseScreenAndroid {

    /** Coordenada x del margen izquierdo de la pantalla: los formularios de la app empiezan en x≈50. */
    private static final int MARGEN_NEUTRO_X = 8;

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

    /** Texto que coincide con una expresión regular de Java (p. ej. "(?i)error de visualizaci.n"). */
    protected static By porTextoRegex(String regex) {
        return AppiumBy.androidUIAutomator("new UiSelector().textMatches(\"" + regex + "\")");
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

    /** Espera a que se vea cualquiera de los elementos (pantallas con variantes). */
    protected boolean estaVisibleAlguno(Duration espera, By... localizadores) {
        ExpectedCondition<?>[] condiciones = Arrays.stream(localizadores)
                .map(ExpectedConditions::visibilityOfElementLocated)
                .toArray(ExpectedCondition[]::new);
        try {
            new WebDriverWait(driver, espera).until(ExpectedConditions.or(condiciones));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Consulta inmediata (sin espera) de si el elemento está en el árbol de UI. */
    protected boolean existe(By localizador) {
        return !driver.findElements(localizador).isEmpty();
    }

    protected void tocar(By localizador) {
        esperarVisible(localizador, esperaMedia()).click();
    }

    /** Desliza hacia arriba (contenido hacia abajo) hasta que el elemento esté visible. */
    protected WebElement desplazarHastaVer(By localizador) {
        for (int intento = 0; intento < 6; intento++) {
            List<WebElement> encontrados = driver.findElements(localizador);
            if (!encontrados.isEmpty() && encontrados.get(0).isDisplayed()) {
                return encontrados.get(0);
            }
            Dimension pantalla = driver.manage().window().getSize();
            int x = pantalla.getWidth() / 2;
            PointerInput dedo = new PointerInput(PointerInput.Kind.TOUCH, "dedo");
            Sequence deslizar = new Sequence(dedo, 0)
                    .addAction(dedo.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x,
                            (int) (pantalla.getHeight() * 0.70)))
                    .addAction(dedo.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                    .addAction(dedo.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), x,
                            (int) (pantalla.getHeight() * 0.40)))
                    .addAction(dedo.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            driver.perform(List.of(deslizar));
        }
        return esperarVisible(localizador, esperaCorta());
    }

    /** Toque real con el dedo (gesto W3C) en coordenadas de pantalla, para cuando el árbol de UI no es confiable. */
    protected void tocarEn(int x, int y) {
        PointerInput dedo = new PointerInput(PointerInput.Kind.TOUCH, "dedo");
        Sequence toque = new Sequence(dedo, 0)
                .addAction(dedo.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
                .addAction(dedo.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(dedo, Duration.ofMillis(80)))
                .addAction(dedo.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(toque));
    }

    /**
     * Espera a que el elemento exista y su posición no cambie entre dos lecturas: mientras el teclado se oculta,
     * los botones inferiores ya están en el árbol pero siguen debajo del teclado y el toque cae sobre él.
     */
    protected WebElement esperarEstable(By localizador, Duration espera) {
        Rectangle[] anterior = {null};
        return new WebDriverWait(driver, espera).pollingEvery(Duration.ofMillis(400)).until(d -> {
            List<WebElement> encontrados = driver.findElements(localizador);
            if (encontrados.isEmpty()) {
                anterior[0] = null;
                return null;
            }
            Rectangle actual = encontrados.get(0).getRect();
            boolean estable = actual.equals(anterior[0]);
            anterior[0] = actual;
            return estable ? encontrados.get(0) : null;
        });
    }

    /**
     * Para elementos que entran con animación (perfil del cliente, modales): Android puede no reportarlos
     * como visibles aunque estén en pantalla. Basta con que existan en el árbol para tocarlos.
     */
    protected void tocarPresente(By localizador) {
        esperarPresente(localizador, esperaMedia()).click();
    }

    /**
     * Toca el campo y escribe todo el texto con "mobile: type" (un solo comando por el teclado de Android).
     * No se usa sendKeys/clear porque en los inputs web numéricos UiAutomator2 aplica ACTION_SET_PROGRESS y
     * falla (InvalidElementStateException, 2026-10-06), ni Actions.sendKeys porque teclea una tecla por
     * comando y en el WebView tardaba varios segundos por dígito (2026-12-22).
     * No borra antes: cada escenario abre la app desde cero y los campos llegan vacíos.
     */
    protected void escribir(By localizador, String texto) {
        esperarVisible(localizador, esperaMedia()).click();
        driver.executeScript("mobile: type", Map.of("text", texto));
    }

    /**
     * Cierra el teclado con la acción "Listo" del IME. Nunca usar driver.hideKeyboard(): en este WebView
     * no logra cerrarlo y envía "Atrás", que saca a la app de la pantalla actual (2026-12-22).
     * Mientras el teclado está abierto tapa los botones inferiores (p. ej. "Continuar") y salen del árbol de UI.
     * No se consulta isKeyboardShown(): en el emulador devolvía false con el teclado abierto. Quien llama debe
     * esperar el elemento que necesita (el botón destapado o la pantalla siguiente).
     */
    protected void ocultarTeclado() {
        try {
            driver.executeScript("mobile: performEditorAction", Map.of("action", "done"));
        } catch (WebDriverException e) {
            // Sin campo enfocado no hay teclado que cerrar
        }
    }

    /**
     * "Listo" y además un toque en el margen izquierdo de la pantalla a la altura del campo: el teclado de Samsung
     * ignora "Listo" cuando su tecla es "Go" (Bre-B, Galaxy S25) y, al perder el foco, el WebView lo cierra.
     * El margen nunca es un control; tocar contenedores o títulos llegó a seleccionar otra tarjeta (2026-12-23).
     */
    protected void ocultarTeclado(By campo) {
        ocultarTeclado();
        Rectangle area = esperarPresente(campo, esperaMedia()).getRect();
        tocarEn(MARGEN_NEUTRO_X, area.getY() + area.getHeight() / 2);
    }
}
