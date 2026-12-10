package com.greensqa.bancooccidente.hooks;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriverException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Hooks {

    @Before
    public void abrirSesionAppium() {
        DriverManager.iniciar();
    }

    /**
     * Evidencia final de cada ejecución (pase o falle), en Allure y en evidencias.dir/<id_ejecucion>.png.
     * Si falla, también el árbol de UI (<id_ejecucion>.xml) para diagnosticar selectores.
     */
    @After
    public void cerrarSesionAppium(Scenario escenario) {
        if (!DriverManager.activo()) {
            return;
        }
        try {
            byte[] captura = DriverManager.driver().getScreenshotAs(OutputType.BYTES);
            escenario.attach(captura, "image/png", "Pantalla final");
            guardarEvidencia(escenario, captura, ".png");
            if (escenario.isFailed()) {
                byte[] arbol = DriverManager.driver().getPageSource().getBytes(StandardCharsets.UTF_8);
                escenario.attach(arbol, "text/xml", "Árbol de UI al fallar");
                guardarEvidencia(escenario, arbol, ".xml");
            }
        } catch (WebDriverException | IOException e) {
            escenario.log("No se pudo capturar la evidencia final: " + e.getMessage());
        } finally {
            DriverManager.finalizar();
        }
    }

    private static void guardarEvidencia(Scenario escenario, byte[] contenido, String extension) throws IOException {
        String id = IdEjecucion.desde(escenario.getName());
        if (id == null) {
            return;
        }
        Path directorio = Configuracion.ruta("evidencias.dir");
        Files.createDirectories(directorio);
        Files.write(directorio.resolve(id + extension), contenido);
    }
}
