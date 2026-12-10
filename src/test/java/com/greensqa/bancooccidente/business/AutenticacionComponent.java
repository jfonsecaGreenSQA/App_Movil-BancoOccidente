package com.greensqa.bancooccidente.business;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.data.Usuario;
import com.greensqa.bancooccidente.screens.LoginScreen;
import com.greensqa.bancooccidente.screens.OnboardingScreen;
import com.greensqa.bancooccidente.screens.Pantallas;

import java.time.Duration;
import java.time.Instant;

/** Tareas de negocio de ingreso y salida de la app. No conoce locators ni plataforma. */
public class AutenticacionComponent {

    /** Espera corta para alternar entre pantallas posibles al arrancar la app. */
    private static final Duration SONDEO = Duration.ofSeconds(2);

    /**
     * Espera el login tras abrir la app. Si antes aparece el carrusel de novedades (primer arranque o
     * versión nueva), lo cierra con "Entendido" y sigue esperando el login.
     */
    public boolean estaEnInicioSesion() {
        LoginScreen login = Pantallas.login();
        OnboardingScreen onboarding = Pantallas.onboarding();
        Instant limite = Instant.now().plus(Configuracion.segundos("timeout.login"));
        while (Instant.now().isBefore(limite)) {
            if (login.estaVisible(SONDEO)) {
                return true;
            }
            if (onboarding.estaVisible(SONDEO)) {
                onboarding.finalizar();
            }
        }
        return false;
    }

    public void iniciarSesion(Usuario usuario) {
        LoginScreen login = Pantallas.login();
        login.seleccionarTipoDocumento(usuario.tipoDocumento());
        login.ingresarNumeroDocumento(usuario.numeroDocumento());
        login.ingresarContrasena(usuario.contrasena());
        login.iniciarSesion();
    }

    public boolean estaEnPantallaPrincipal() {
        return Pantallas.home().estaVisible(Configuracion.segundos("timeout.home"));
    }

    /** Menú ☰ → "Salida segura" → confirma el diálogo "¿Estás seguro que deseas cerrar sesión…?". */
    public void salidaSegura() {
        Pantallas.home().abrirMenu();
        Pantallas.menuLateral().salidaSegura();
        Pantallas.confirmacion().aceptar();
    }

    /** Tras la salida: login visible y sin contraseña precargada. */
    public boolean sesionCerrada() {
        LoginScreen login = Pantallas.login();
        return login.estaVisible(Configuracion.segundos("timeout.medio")) && login.contrasenaVacia();
    }
}
