package com.greensqa.bancooccidente.hooks;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.data.ControlEjecucionExcel;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.Result;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestRunFinished;
import io.cucumber.plugin.event.WriteEvent;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Plugin de Cucumber que escribe resultado_ejecucion_<fecha>.xlsx: copia del Excel de control con
 * estado, duración, error y evidencia por id_ejecucion, más una hoja Resumen.
 * El Excel original nunca se modifica y las contraseñas se enmascaran en la copia.
 */
public class ResultadosExcelPlugin implements ConcurrentEventListener {

    private static final List<String> COLUMNAS =
            List.of("estado", "duracion_s", "error", "observaciones", "evidencia", "fecha_ejecucion");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter SUFIJO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final Map<String, Resultado> resultados = new ConcurrentHashMap<>();
    private final Map<UUID, List<String>> observaciones = new ConcurrentHashMap<>();

    private record Resultado(String caso, String escenario, String estado, double segundos, String error,
                             String observaciones, String fecha) {
    }

    @Override
    public void setEventPublisher(EventPublisher publicador) {
        publicador.registerHandlerFor(WriteEvent.class, this::registrarObservacion);
        publicador.registerHandlerFor(TestCaseFinished.class, this::registrar);
        publicador.registerHandlerFor(TestRunFinished.class, evento -> escribir());
    }

    private void registrarObservacion(WriteEvent evento) {
        String texto = evento.getText();
        if (texto != null && texto.startsWith(Hooks.PREFIJO_OBSERVACION)) {
            observaciones.computeIfAbsent(evento.getTestCase().getId(), k -> new CopyOnWriteArrayList<>())
                    .add(texto.substring(Hooks.PREFIJO_OBSERVACION.length()));
        }
    }

    private void registrar(TestCaseFinished evento) {
        String id = IdEjecucion.desde(evento.getTestCase().getName());
        if (id == null) {
            return;
        }
        Result resultado = evento.getResult();
        String caso = evento.getTestCase().getTags().stream()
                .filter(t -> t.startsWith("@CP_")).map(t -> t.substring(1)).findFirst().orElse("");
        String error = resultado.getError() == null ? "" : primeraLinea(resultado.getError().getMessage());
        String notas = String.join(" | ", observaciones.getOrDefault(evento.getTestCase().getId(), List.of()));
        resultados.put(id, new Resultado(caso, evento.getTestCase().getName(), resultado.getStatus().name(),
                resultado.getDuration().toMillis() / 1000.0, error, notas, LocalDateTime.now().format(FECHA)));
    }

    private void escribir() {
        if (resultados.isEmpty()) {
            return;
        }
        try {
            Path origen = Configuracion.ruta("datos.excel");
            Path directorio = Configuracion.ruta("resultados.dir");
            Path evidencias = Configuracion.ruta("evidencias.dir");
            Files.createDirectories(directorio);
            Path destino = directorio.resolve("resultado_ejecucion_" + LocalDateTime.now().format(SUFIJO) + ".xlsx");

            try (Workbook libro = WorkbookFactory.create(new ByteArrayInputStream(Files.readAllBytes(origen)))) {
                CellStyle encabezado = estiloEncabezado(libro);
                for (Sheet hoja : libro) {
                    List<String> columnas = ControlEjecucionExcel.encabezados(hoja);
                    if (hoja.getSheetName().equals(ControlEjecucionExcel.HOJA_USUARIOS)) {
                        enmascarar(hoja, columnas.indexOf(ControlEjecucionExcel.COL_CONTRASENA));
                    } else if (columnas.contains(ControlEjecucionExcel.COL_ID_EJECUCION)) {
                        completarHojaCaso(hoja, columnas, evidencias, encabezado);
                    }
                }
                crearResumen(libro, encabezado);
                try (OutputStream salida = Files.newOutputStream(destino)) {
                    libro.write(salida);
                }
            }
            System.out.println("[ATM] Resultados por ejecución: " + destino.toAbsolutePath());
        } catch (Exception e) {
            // El reporte Excel no debe ocultar el resultado real de la ejecución
            System.err.println("[ATM] No se pudo escribir el Excel de resultados: " + e);
        }
    }

    private void completarHojaCaso(Sheet hoja, List<String> columnas, Path evidencias, CellStyle encabezado) {
        int colId = columnas.indexOf(ControlEjecucionExcel.COL_ID_EJECUCION);
        int inicio = columnas.size();
        Row filaEncabezado = hoja.getRow(0);
        for (int i = 0; i < COLUMNAS.size(); i++) {
            Cell celda = filaEncabezado.createCell(inicio + i);
            celda.setCellValue(COLUMNAS.get(i));
            celda.setCellStyle(encabezado);
        }
        for (int r = 1; r <= hoja.getLastRowNum(); r++) {
            Row fila = hoja.getRow(r);
            Cell celdaId = fila == null ? null : fila.getCell(colId);
            Resultado resultado = celdaId == null ? null : resultados.get(celdaId.toString().trim());
            if (resultado == null) {
                continue;
            }
            Path evidencia = evidencias.resolve(celdaId.toString().trim() + ".png");
            fila.createCell(inicio).setCellValue(resultado.estado());
            fila.createCell(inicio + 1).setCellValue(resultado.segundos());
            fila.createCell(inicio + 2).setCellValue(resultado.error());
            fila.createCell(inicio + 3).setCellValue(resultado.observaciones());
            fila.createCell(inicio + 4).setCellValue(Files.exists(evidencia) ? evidencia.toAbsolutePath().toString() : "");
            fila.createCell(inicio + 5).setCellValue(resultado.fecha());
        }
        for (int i = 0; i < COLUMNAS.size(); i++) {
            hoja.autoSizeColumn(inicio + i);
        }
    }

    private void crearResumen(Workbook libro, CellStyle encabezado) {
        int existente = libro.getSheetIndex("Resumen");
        if (existente >= 0) {
            libro.removeSheetAt(existente);
        }
        Sheet resumen = libro.createSheet("Resumen");
        libro.setSheetOrder("Resumen", 0);
        libro.setActiveSheet(0);
        libro.setSelectedTab(0);

        List<String> columnas = List.of("id_caso", "id_ejecucion", "escenario", "estado", "duracion_s", "error",
                "observaciones");
        Row titulo = resumen.createRow(0);
        for (int i = 0; i < columnas.size(); i++) {
            Cell celda = titulo.createCell(i);
            celda.setCellValue(columnas.get(i));
            celda.setCellStyle(encabezado);
        }
        int r = 1;
        for (Map.Entry<String, Resultado> entrada : resultados.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()).toList()) {
            Resultado res = entrada.getValue();
            Row fila = resumen.createRow(r++);
            fila.createCell(0).setCellValue(res.caso());
            fila.createCell(1).setCellValue(entrada.getKey());
            fila.createCell(2).setCellValue(res.escenario());
            fila.createCell(3).setCellValue(res.estado());
            fila.createCell(4).setCellValue(res.segundos());
            fila.createCell(5).setCellValue(res.error());
            fila.createCell(6).setCellValue(res.observaciones());
        }
        long aprobadas = resultados.values().stream().filter(x -> x.estado().equals("PASSED")).count();
        Row total = resumen.createRow(r + 1);
        total.createCell(0).setCellValue("Total: " + resultados.size() + " · Aprobadas: " + aprobadas
                + " · Fallidas/otras: " + (resultados.size() - aprobadas));
        for (int i = 0; i < columnas.size(); i++) {
            resumen.autoSizeColumn(i);
        }
    }

    private static void enmascarar(Sheet hoja, int columna) {
        if (columna < 0) {
            return;
        }
        for (int r = 1; r <= hoja.getLastRowNum(); r++) {
            Row fila = hoja.getRow(r);
            Cell celda = fila == null ? null : fila.getCell(columna);
            if (celda != null && !celda.toString().isBlank()) {
                // Se recrea la celda: en celdas "inlineStr" POI no reemplaza el valor con setCellValue
                CellStyle estilo = celda.getCellStyle();
                fila.removeCell(celda);
                Cell enmascarada = fila.createCell(columna);
                enmascarada.setCellStyle(estilo);
                enmascarada.setCellValue("******");
            }
        }
    }

    private static CellStyle estiloEncabezado(Workbook libro) {
        CellStyle estilo = libro.createCellStyle();
        Font fuente = libro.createFont();
        fuente.setBold(true);
        estilo.setFont(fuente);
        return estilo;
    }

    private static String primeraLinea(String mensaje) {
        if (mensaje == null) {
            return "";
        }
        String linea = mensaje.strip().lines().findFirst().orElse("");
        return linea.length() > 500 ? linea.substring(0, 500) : linea;
    }
}
