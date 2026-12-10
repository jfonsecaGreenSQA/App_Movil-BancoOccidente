package com.greensqa.bancooccidente.data;

/** Usuario de prueba de QA. toString() nunca expone la contraseña ni el documento completo. */
public record Usuario(String id, TipoDocumento tipoDocumento, String numeroDocumento, String contrasena) {

    public String documentoEnmascarado() {
        int visibles = Math.min(4, numeroDocumento.length());
        return "*".repeat(numeroDocumento.length() - visibles) + numeroDocumento.substring(numeroDocumento.length() - visibles);
    }

    @Override
    public String toString() {
        return "Usuario[" + id + ", " + tipoDocumento + " " + documentoEnmascarado() + "]";
    }
}
