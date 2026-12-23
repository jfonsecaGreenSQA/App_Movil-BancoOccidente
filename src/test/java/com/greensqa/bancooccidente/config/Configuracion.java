package com.greensqa.bancooccidente.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Lee config/atm.properties y, si existe, el archivo local de secretos config/browserstack.local.properties
 * (fuera del repositorio). Prioridad: propiedad de sistema (-Dclave=valor) &gt; archivo local &gt; atm.properties.
 * Los secretos también se pueden dar por variable de entorno (ver {@link #secreto}).
 */
public final class Configuracion {

    private static final String ARCHIVO = "/config/atm.properties";
    private static final Path ARCHIVO_LOCAL = Path.of("config", "browserstack.local.properties");
    private static final Properties PROPIEDADES = cargar();

    private Configuracion() {
    }

    public static String valor(String clave) {
        String valor = valor(clave, null);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la propiedad '" + clave + "' en " + ARCHIVO);
        }
        return valor;
    }

    public static String valor(String clave, String porDefecto) {
        String valor = System.getProperty(clave, PROPIEDADES.getProperty(clave, porDefecto));
        return valor == null ? null : valor.trim();
    }

    public static boolean booleano(String clave) {
        return Boolean.parseBoolean(valor(clave));
    }

    public static Duration segundos(String clave) {
        return Duration.ofSeconds(Long.parseLong(valor(clave)));
    }

    public static Path ruta(String clave) {
        return Path.of(valor(clave));
    }

    public static Plataforma plataforma() {
        return Plataforma.desde(valor("plataforma"));
    }

    public static Ejecucion ejecucion() {
        return Ejecucion.desde(valor("ejecucion", "local"));
    }

    /**
     * Secreto obligatorio: propiedad de sistema, variable de entorno (para CI) o archivo local.
     * El mensaje de error nunca incluye el valor.
     */
    public static String secreto(String clave, String variableEntorno) {
        String valor = System.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variableEntorno);
        }
        if (valor == null || valor.isBlank()) {
            valor = PROPIEDADES.getProperty(clave);
        }
        if (valor == null || valor.isBlank() || valor.trim().equalsIgnoreCase("COMPLETAR")) {
            throw new IllegalStateException("Falta '" + clave + "': complételo en " + ARCHIVO_LOCAL
                    + " (copia de config/browserstack.plantilla.properties) o en la variable " + variableEntorno);
        }
        return valor.trim();
    }

    private static Properties cargar() {
        Properties propiedades = new Properties();
        try (InputStream entrada = Configuracion.class.getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró " + ARCHIVO + " en el classpath");
            }
            propiedades.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO, e);
        }
        if (Files.exists(ARCHIVO_LOCAL)) {
            try (Reader entrada = Files.newBufferedReader(ARCHIVO_LOCAL, StandardCharsets.UTF_8)) {
                propiedades.load(entrada);
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer " + ARCHIVO_LOCAL, e);
            }
        }
        return propiedades;
    }
}
