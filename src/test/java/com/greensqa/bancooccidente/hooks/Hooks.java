package com.greensqa.bancooccidente.hooks;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.config.Ejecucion;
import com.greensqa.bancooccidente.driver.DriverManager;
import com.greensqa.bancooccidente.steps.ContextoEscenario;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.json.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Hooks {

    /** Prefijo con el que ResultadosExcelPlugin reconoce las observaciones en el log del escenario. */
    public static final String PREFIJO_OBSERVACION = "Observación: ";

    private final ContextoEscenario contexto;

    public Hooks(ContextoEscenario contexto) {
        this.contexto = contexto;
    }

    @Before
    public void abrirSesionAppium(Scenario escenario) {
        DriverManager.iniciar(escenario.getName());
    }

    /**
     * Evidencia final de cada ejecución (pase o falle), en Allure y en evidencias.dir/<id_ejecucion>.png, más el
     * árbol de UI (<id_ejecucion>.xml) para diagnosticar y mapear selectores. evidencias.dir está en target/ (no se versiona).
     */
    @After
    public void cerrarSesionAppium(Scenario escenario) {
        contexto.observaciones().forEach(o -> escenario.log(PREFIJO_OBSERVACION + o));
        if (!DriverManager.activo()) {
            return;
        }
        try {
            byte[] captura = DriverManager.driver().getScreenshotAs(OutputType.BYTES);
            escenario.attach(captura, "image/png", "Pantalla final");
            guardarEvidencia(escenario, captura, ".png");
            byte[] arbol = DriverManager.driver().getPageSource().getBytes(StandardCharsets.UTF_8);
            guardarEvidencia(escenario, arbol, ".xml");
            if (escenario.isFailed()) {
                escenario.attach(arbol, "text/xml", "Árbol de UI al fallar");
            }
        } catch (WebDriverException | IOException e) {
            escenario.log("No se pudo capturar la evidencia final: " + e.getMessage());
        } finally {
            marcarEstadoBrowserStack(escenario);
            DriverManager.finalizar();
        }
    }

    /** Marca la sesión como passed/failed en el dashboard de BrowserStack (sin datos sensibles en el motivo). */
    private static void marcarEstadoBrowserStack(Scenario escenario) {
        if (Configuracion.ejecucion() != Ejecucion.BROWSERSTACK) {
            return;
        }
        Map<String, Object> argumentos = Map.of(
                "status", escenario.isFailed() ? "failed" : "passed",
                "reason", escenario.isFailed() ? "Falló: " + escenario.getName() : "Aprobado");
        String comando = new Json().toJson(Map.of("action", "setSessionStatus", "arguments", argumentos));
        try {
            DriverManager.driver().executeScript("browserstack_executor: " + comando);
        } catch (WebDriverException e) {
            escenario.log("No se pudo marcar el estado en BrowserStack: " + e.getMessage());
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
