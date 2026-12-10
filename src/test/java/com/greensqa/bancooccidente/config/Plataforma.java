package com.greensqa.bancooccidente.config;

public enum Plataforma {
    ANDROID,
    IOS;

    public static Plataforma desde(String valor) {
        try {
            return valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Plataforma no soportada: '" + valor + "'. Use android o ios", e);
        }
    }
}
