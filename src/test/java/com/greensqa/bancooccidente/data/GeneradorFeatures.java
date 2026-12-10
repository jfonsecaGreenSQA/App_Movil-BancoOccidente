package com.greensqa.bancooccidente.data;

import com.greensqa.bancooccidente.config.Configuracion;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Genera los .feature de ejecución: toma cada plantilla de src/test/resources/features y llena la tabla
 * "Ejemplos" de cada Esquema etiquetado @CP_xxx con las filas activas de la hoja xxx del Excel de control.
 * Se ejecuta en la fase process-test-classes de Maven (ver pom.xml).
 */
public final class GeneradorFeatures {

    private static final Pattern ETIQUETA_CASO = Pattern.compile("@(CP_\\w+)");

    private final ControlEjecucionExcel control;
    private final Set<String> casosEnPlantillas = new HashSet<>();
    private final Map<String, Integer> resumen = new LinkedHashMap<>();

    private GeneradorFeatures(ControlEjecucionExcel control) {
        this.control = control;
    }

    public static void main(String[] args) throws IOException {
        Path plantillas = Configuracion.ruta("features.plantillas");
        Path destino = Configuracion.ruta("features.generadas");

        GeneradorFeatures generador = new GeneradorFeatures(ControlEjecucionExcel.instancia());
        limpiar(destino);
        Files.createDirectories(destino);
        try (Stream<Path> archivos = Files.walk(plantillas)) {
            for (Path plantilla : archivos.filter(p -> p.toString().endsWith(".feature")).sorted().toList()) {
                Path salida = destino.resolve(plantillas.relativize(plantilla));
                Files.createDirectories(salida.getParent());
                Files.write(salida, generador.procesar(plantilla), StandardCharsets.UTF_8);
            }
        }
        generador.verificarYResumir();
    }

    private List<String> procesar(Path plantilla) throws IOException {
        List<String> salida = new ArrayList<>();
        List<String> etiquetasPendientes = new ArrayList<>();
        String casoActual = null;
        boolean esperandoEncabezado = false;
        boolean omitiendoFilas = false;

        for (String linea : Files.readAllLines(plantilla, StandardCharsets.UTF_8)) {
            String texto = linea.trim();

            if (omitiendoFilas && texto.startsWith("|")) {
                continue; // Las filas de la plantilla se reemplazan por las del Excel
            }
            omitiendoFilas = false;

            if (texto.startsWith("@")) {
                etiquetasPendientes.add(texto);
            } else if (texto.startsWith("Esquema del escenario:") || texto.startsWith("Escenario:")) {
                casoActual = idCaso(etiquetasPendientes);
                etiquetasPendientes.clear();
                if (casoActual != null && texto.startsWith("Escenario:")) {
                    throw new IllegalStateException(plantilla + ": el caso @" + casoActual
                            + " debe ser 'Esquema del escenario' para recibir datos del Excel");
                }
            } else if (texto.startsWith("Ejemplos:")) {
                esperandoEncabezado = casoActual != null;
            } else if (esperandoEncabezado && texto.startsWith("|")) {
                salida.add(linea);
                agregarFilas(salida, linea, casoActual, plantilla);
                esperandoEncabezado = false;
                omitiendoFilas = true;
                continue;
            }
            salida.add(linea);
        }
        return salida;
    }

    private void agregarFilas(List<String> salida, String lineaEncabezado, String idCaso, Path plantilla) {
        casosEnPlantillas.add(idCaso);
        List<String> columnas = celdas(lineaEncabezado);
        String sangria = lineaEncabezado.substring(0, lineaEncabezado.indexOf('|'));
        List<Map<String, String>> filas = control.ejecuciones(idCaso);

        for (Map<String, String> fila : filas) {
            StringBuilder linea = new StringBuilder(sangria).append('|');
            for (String columna : columnas) {
                String valor = fila.get(columna.toLowerCase(Locale.ROOT));
                if (valor == null) {
                    throw new IllegalStateException(plantilla + ": la columna '" + columna
                            + "' del Esquema @" + idCaso + " no existe en la hoja " + idCaso + " del Excel");
                }
                linea.append(' ').append(valor.replace("|", "\\|")).append(" |");
            }
            salida.add(linea.toString());
        }
        resumen.merge(idCaso, filas.size(), Integer::sum);
    }

    private void verificarYResumir() {
        for (String idCaso : control.casosActivos()) {
            if (!casosEnPlantillas.contains(idCaso)) {
                throw new IllegalStateException("El caso " + idCaso + " está activo en el Excel pero no existe un "
                        + "Esquema etiquetado @" + idCaso + " en las plantillas .feature");
            }
        }
        for (String idCaso : casosEnPlantillas) {
            if (!control.casoDefinido(idCaso)) {
                System.out.println("[ATM] Aviso: @" + idCaso + " no está en la hoja Casos; no se ejecutará");
            }
        }

        int total = resumen.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("[ATM] Ejecuciones generadas desde el Excel de control:");
        resumen.forEach((caso, cantidad) -> System.out.println("[ATM]   " + caso + ": " + cantidad));
        if (total == 0) {
            throw new IllegalStateException("El Excel de control no tiene ninguna ejecución con ejecutar = SI");
        }
    }

    private static String idCaso(List<String> etiquetas) {
        for (String linea : etiquetas) {
            Matcher m = ETIQUETA_CASO.matcher(linea);
            if (m.find()) {
                return m.group(1);
            }
        }
        return null;
    }

    private static List<String> celdas(String filaTabla) {
        String contenido = filaTabla.trim();
        contenido = contenido.substring(1, contenido.length() - 1);
        return Arrays.stream(contenido.split("\\|")).map(String::trim).toList();
    }

    private static void limpiar(Path directorio) {
        if (!Files.exists(directorio)) {
            return;
        }
        try (Stream<Path> rutas = Files.walk(directorio)) {
            rutas.sorted(Comparator.reverseOrder()).forEach(ruta -> {
                try {
                    Files.delete(ruta);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
