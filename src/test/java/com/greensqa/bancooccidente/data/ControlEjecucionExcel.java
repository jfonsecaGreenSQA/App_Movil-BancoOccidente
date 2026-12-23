package com.greensqa.bancooccidente.data;

import com.greensqa.bancooccidente.config.Configuracion;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Excel de control: decide qué casos corren, cuántas veces y con qué datos.
 * <ul>
 *   <li>Hoja "Casos": id_caso, nombre, modulo, ejecutar, prioridad (llave maestra por caso).</li>
 *   <li>Hoja "Usuarios": id_usuario, tipo_doc, numero_doc, contrasena, descripcion.</li>
 *   <li>Una hoja por caso (nombre = id_caso): id_ejecucion, ejecutar y las columnas que use su escenario.</li>
 * </ul>
 * Todo error de digitación se reporta junto, antes de abrir la app.
 */
public final class ControlEjecucionExcel implements ProveedorDatos {

    public static final String HOJA_CASOS = "Casos";
    public static final String HOJA_USUARIOS = "Usuarios";
    public static final String COL_ID_CASO = "id_caso";
    public static final String COL_ID_EJECUCION = "id_ejecucion";
    public static final String COL_EJECUTAR = "ejecutar";
    public static final String COL_ID_USUARIO = "id_usuario";
    public static final String COL_CONTRASENA = "contrasena";

    private static final String PENDIENTE = "COMPLETAR";
    private static ControlEjecucionExcel instancia;

    private final Path archivo;
    private final Set<String> casosActivos = new HashSet<>();
    private final Set<String> casosDefinidos = new HashSet<>();
    private final Map<String, List<Map<String, String>>> ejecuciones = new LinkedHashMap<>();
    private final Map<String, Map<String, String>> usuarios = new LinkedHashMap<>();
    private final Set<String> usuariosValidados = new HashSet<>();

    public static synchronized ControlEjecucionExcel instancia() {
        if (instancia == null) {
            instancia = new ControlEjecucionExcel(Configuracion.ruta("datos.excel"));
        }
        return instancia;
    }

    public ControlEjecucionExcel(Path archivo) {
        this.archivo = archivo;
        if (!Files.exists(archivo)) {
            throw new IllegalStateException("No existe el Excel de control: " + archivo.toAbsolutePath());
        }
        // Se lee en memoria para no chocar con el bloqueo de Excel si el archivo está abierto
        try (Workbook libro = WorkbookFactory.create(new ByteArrayInputStream(Files.readAllBytes(archivo)))) {
            cargar(libro);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el Excel de control: " + archivo, e);
        }
    }

    public boolean casoDefinido(String idCaso) {
        return casosDefinidos.contains(idCaso);
    }

    public boolean casoActivo(String idCaso) {
        return casosActivos.contains(idCaso);
    }

    public Set<String> casosActivos() {
        return Collections.unmodifiableSet(casosActivos);
    }

    /** Filas con ejecutar = SI de un caso activo; vacío si el caso está apagado. */
    public List<Map<String, String>> ejecuciones(String idCaso) {
        return ejecuciones.getOrDefault(idCaso, List.of());
    }

    @Override
    public Usuario usuario(String idUsuario) {
        Map<String, String> fila = usuarios.get(idUsuario);
        if (fila == null) {
            throw new IllegalArgumentException("El usuario '" + idUsuario + "' no existe en la hoja " + HOJA_USUARIOS);
        }
        return new Usuario(idUsuario, TipoDocumento.desde(fila.get("tipo_doc")),
                fila.get("numero_doc"), fila.get(COL_CONTRASENA));
    }

    private void cargar(Workbook libro) {
        List<String> errores = new ArrayList<>();

        for (Map<String, String> fila : leerHoja(libro, HOJA_USUARIOS, errores)) {
            String id = fila.getOrDefault(COL_ID_USUARIO, "");
            if (usuarios.putIfAbsent(id, fila) != null) {
                errores.add(HOJA_USUARIOS + ": id_usuario duplicado '" + id + "'");
            }
        }

        Set<String> idsEjecucion = new HashSet<>();
        for (Map<String, String> caso : leerHoja(libro, HOJA_CASOS, errores)) {
            String idCaso = caso.getOrDefault(COL_ID_CASO, "");
            if (!casosDefinidos.add(idCaso)) {
                errores.add(HOJA_CASOS + ": id_caso duplicado '" + idCaso + "'");
                continue;
            }
            if (!esSi(caso.get(COL_EJECUTAR), HOJA_CASOS + " / " + idCaso, errores)) {
                continue;
            }
            casosActivos.add(idCaso);

            List<Map<String, String>> activas = new ArrayList<>();
            for (Map<String, String> fila : leerHoja(libro, idCaso, errores)) {
                String idEjecucion = fila.getOrDefault(COL_ID_EJECUCION, "");
                String origen = idCaso + " / " + idEjecucion;
                if (idEjecucion.isEmpty()) {
                    errores.add(idCaso + ": hay una fila sin id_ejecucion");
                    continue;
                }
                if (!idsEjecucion.add(idEjecucion)) {
                    errores.add(origen + ": id_ejecucion duplicado en el libro");
                }
                if (esSi(fila.get(COL_EJECUTAR), origen, errores)) {
                    validarUsuario(fila.get(COL_ID_USUARIO), origen, errores);
                    validarDatosObligatorios(idCaso, fila, origen, errores);
                    activas.add(fila);
                }
            }
            ejecuciones.put(idCaso, activas);
        }

        if (!errores.isEmpty()) {
            throw new IllegalStateException("El Excel de control " + archivo + " tiene errores:\n - "
                    + String.join("\n - ", errores));
        }
    }

    /**
     * Datos de entrada que cada caso exige en su hoja. Bre-B: llave de destino, monto y cuenta origen
     * (últimos dígitos de una cuenta distinta de la KUBO; eso se controla en la app al ver el nombre de la cuenta).
     */
    private static final Map<String, List<String>> DATOS_OBLIGATORIOS = Map.of(
            "CP_TRANSF_BREB_01", List.of("llave_destino", "monto", "cuenta_origen"),
            "CP_SALDO_01", List.of("ultimos_digitos"));

    private static void validarDatosObligatorios(String idCaso, Map<String, String> fila, String origen,
                                                 List<String> errores) {
        for (String columna : DATOS_OBLIGATORIOS.getOrDefault(idCaso, List.of())) {
            String valor = fila.getOrDefault(columna, "");
            if (valor.isEmpty() || valor.equalsIgnoreCase(PENDIENTE)) {
                errores.add(origen + ": falta el dato de entrada '" + columna + "'");
            }
        }
        String monto = fila.get("monto");
        if (monto != null && !monto.isEmpty() && !monto.equalsIgnoreCase(PENDIENTE) && !monto.matches("\\d+")) {
            errores.add(origen + ": 'monto' debe ser un entero sin separadores (valor: '" + monto + "')");
        }
        String cuenta = fila.get("cuenta_origen");
        if (cuenta != null && !cuenta.isEmpty() && !cuenta.equalsIgnoreCase(PENDIENTE) && !cuenta.matches("\\d{4,}")) {
            errores.add(origen + ": 'cuenta_origen' debe ser los últimos dígitos (mínimo 4) de la cuenta (valor: '"
                    + cuenta + "')");
        }
    }

    private void validarUsuario(String idUsuario, String origen, List<String> errores) {
        if (idUsuario == null || !usuariosValidados.add(idUsuario)) {
            return; // El caso no usa usuario, o ya se validó
        }
        Map<String, String> usuario = usuarios.get(idUsuario);
        if (usuario == null) {
            errores.add(origen + ": el usuario '" + idUsuario + "' no existe en la hoja " + HOJA_USUARIOS);
            return;
        }
        for (String columna : List.of("tipo_doc", "numero_doc", COL_CONTRASENA)) {
            String valor = usuario.getOrDefault(columna, "");
            if (valor.isEmpty() || valor.equalsIgnoreCase(PENDIENTE)) {
                errores.add(HOJA_USUARIOS + " / " + idUsuario + ": falta '" + columna + "' (usado en " + origen + ")");
            }
        }
        try {
            TipoDocumento.desde(usuario.getOrDefault("tipo_doc", ""));
        } catch (IllegalArgumentException e) {
            errores.add(HOJA_USUARIOS + " / " + idUsuario + ": " + e.getMessage());
        }
    }

    private static boolean esSi(String valor, String origen, List<String> errores) {
        String normalizado = valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
        switch (normalizado) {
            case "SI", "SÍ":
                return true;
            case "NO", "":
                return false;
            default:
                errores.add(origen + ": 'ejecutar' debe ser SI o NO (valor: '" + valor + "')");
                return false;
        }
    }

    private static List<Map<String, String>> leerHoja(Workbook libro, String nombre, List<String> errores) {
        Sheet hoja = libro.getSheet(nombre);
        if (hoja == null) {
            errores.add("No existe la hoja '" + nombre + "'");
            return List.of();
        }
        return filas(hoja);
    }

    /** Filas no vacías de una hoja, con claves = encabezados de la fila 1 en minúscula. */
    public static List<Map<String, String>> filas(Sheet hoja) {
        List<String> encabezados = encabezados(hoja);
        DataFormatter formato = new DataFormatter();
        List<Map<String, String>> filas = new ArrayList<>();
        for (int i = 1; i <= hoja.getLastRowNum(); i++) {
            Row fila = hoja.getRow(i);
            if (fila == null) {
                continue;
            }
            Map<String, String> valores = new LinkedHashMap<>();
            boolean vacia = true;
            for (int c = 0; c < encabezados.size(); c++) {
                Cell celda = fila.getCell(c);
                String valor = celda == null ? "" : formato.formatCellValue(celda).trim();
                vacia &= valor.isEmpty();
                valores.put(encabezados.get(c), valor);
            }
            if (!vacia) {
                filas.add(valores);
            }
        }
        return filas;
    }

    public static List<String> encabezados(Sheet hoja) {
        List<String> encabezados = new ArrayList<>();
        Row fila = hoja.getRow(0);
        if (fila == null) {
            return encabezados;
        }
        DataFormatter formato = new DataFormatter();
        for (int c = 0; c < fila.getLastCellNum(); c++) {
            Cell celda = fila.getCell(c);
            encabezados.add(celda == null ? "" : formato.formatCellValue(celda).trim().toLowerCase(Locale.ROOT));
        }
        return encabezados;
    }
}
