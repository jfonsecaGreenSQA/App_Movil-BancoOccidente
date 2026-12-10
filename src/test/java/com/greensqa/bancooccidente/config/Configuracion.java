package com.greensqa.bancooccidente.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Lee config/atm.properties. Una propiedad de sistema (-Dclave=valor) tiene prioridad sobre el archivo.
 */
public final class Configuracion {

    private static final String ARCHIVO = "/config/atm.properties";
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
        return propiedades;
    }
}
