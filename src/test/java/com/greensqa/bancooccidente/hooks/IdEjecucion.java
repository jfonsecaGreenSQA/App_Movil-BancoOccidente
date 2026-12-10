package com.greensqa.bancooccidente.hooks;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extrae el id_ejecucion del nombre del escenario: "Inicio de sesión exitoso [LOGIN_01_001]". */
public final class IdEjecucion {

    private static final Pattern PATRON = Pattern.compile("\\[([^\\]]+)]\\s*$");

    private IdEjecucion() {
    }

    public static String desde(String nombreEscenario) {
        Matcher m = PATRON.matcher(nombreEscenario);
        return m.find() ? m.group(1).trim() : null;
    }
}
