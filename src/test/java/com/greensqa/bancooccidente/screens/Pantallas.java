package com.greensqa.bancooccidente.screens;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.screens.android.ConfirmacionScreenAndroid;
import com.greensqa.bancooccidente.screens.android.HomeScreenAndroid;
import com.greensqa.bancooccidente.screens.android.LoginScreenAndroid;
import com.greensqa.bancooccidente.screens.android.MenuLateralScreenAndroid;
import com.greensqa.bancooccidente.screens.android.OnboardingScreenAndroid;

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

    public static MenuLateralScreen menuLateral() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new MenuLateralScreenAndroid();
            case IOS -> throw pendienteIos("MenuLateralScreen");
        };
    }

    public static ConfirmacionScreen confirmacion() {
        return switch (Configuracion.plataforma()) {
            case ANDROID -> new ConfirmacionScreenAndroid();
            case IOS -> throw pendienteIos("ConfirmacionScreen");
        };
    }

    private static UnsupportedOperationException pendienteIos(String pantalla) {
        return new UnsupportedOperationException("Page Object iOS de " + pantalla
                + " pendiente: se implementa en screens/ios cuando se reciba el IPA");
    }
}
