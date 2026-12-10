package com.greensqa.bancooccidente.data;

import java.util.Arrays;

/** Códigos de identificación usados en la hoja Usuarios del Excel de control. */
public enum TipoDocumento {
    CC,
    CE,
    PA,
    TI;

    public static TipoDocumento desde(String codigo) {
        try {
            return valueOf(codigo.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("tipo_doc inválido: '" + codigo + "'. Valores permitidos: "
                    + Arrays.toString(values()));
        }
    }
}
