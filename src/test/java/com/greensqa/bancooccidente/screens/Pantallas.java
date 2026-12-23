package com.greensqa.bancooccidente.screens;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.screens.android.AvisoSistemaScreenAndroid;
import com.greensqa.bancooccidente.screens.android.ConfirmacionScreenAndroid;
import com.greensqa.bancooccidente.screens.android.HomeScreenAndroid;
import com.greensqa.bancooccidente.screens.android.LoginHomeScreenAndroid;
import com.greensqa.bancooccidente.screens.android.LoginScreenAndroid;
import com.greensqa.bancooccidente.screens.android.OnboardingScreenAndroid;
import com.greensqa.bancooccidente.screens.android.PerfilClienteScreenAndroid;
import com.greensqa.bancooccidente.screens.android.PublicidadScreenAndroid;
import com.greensqa.bancooccidente.screens.android.TransferenciaBreBScreenAndroid;
import com.greensqa.bancooccidente.screens.android.TransferirScreenAndroid;

/**
 * Entrega la implementación de cada contrato según la plataforma configurada.
 * Es el único lugar que conoce las clases concretas de Android / iOS.
 */
public final class Pantallas {

    private Pantallas() {
    }

    public static LoginScreen login() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new LoginScreenAndroid();
            case IOS -> throw pendienteIos("LoginScreen");
        };
    }

    public static LoginHomeScreen loginHome() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new LoginHomeScreenAndroid();
            case IOS -> throw pendienteIos("LoginHomeScreen");
        };
    }

    public static OnboardingScreen onboarding() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new OnboardingScreenAndroid();
            case IOS -> throw pendienteIos("OnboardingScreen");
        };
    }

    public static HomeScreen home() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new HomeScreenAndroid();
            case IOS -> throw pendienteIos("HomeScreen");
        };
    }

    public static PerfilClienteScreen perfilCliente() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new PerfilClienteScreenAndroid();
            case IOS -> throw pendienteIos("PerfilClienteScreen");
        };
    }

    public static ConfirmacionScreen confirmacion() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new ConfirmacionScreenAndroid();
            case IOS -> throw pendienteIos("ConfirmacionScreen");
        };
    }

    public static TransferirScreen transferir() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new TransferirScreenAndroid();
            case IOS -> throw pendienteIos("TransferirScreen");
        };
    }

    public static TransferenciaBreBScreen transferenciaBreB() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new TransferenciaBreBScreenAndroid();
            case IOS -> throw pendienteIos("TransferenciaBreBScreen");
        };
    }

    public static PublicidadScreen publicidad() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new PublicidadScreenAndroid();
            case IOS -> throw pendienteIos("PublicidadScreen");
        };
    }

    public static AvisoSistemaScreen avisoSistema() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new AvisoSistemaScreenAndroid();
            case IOS -> throw pendienteIos("AvisoSistemaScreen");
        };
    }

    private static UnsupportedOperationException pendienteIos(String pantalla) {
        return new UnsupportedOperationException("Page Object iOS de " + pantalla
                + " pendiente: se implementa en screens/ios cuando se reciba el IPA");
    }
}
