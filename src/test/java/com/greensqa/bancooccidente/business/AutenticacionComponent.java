package com.greensqa.bancooccidente.business;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.data.Usuario;
import com.greensqa.bancooccidente.screens.AvisoSistemaScreen;
import com.greensqa.bancooccidente.screens.HomeScreen;
import com.greensqa.bancooccidente.screens.LoginHomeScreen;
import com.greensqa.bancooccidente.screens.LoginScreen;
import com.greensqa.bancooccidente.screens.OnboardingScreen;
import com.greensqa.bancooccidente.screens.Pantallas;
import com.greensqa.bancooccidente.screens.PublicidadScreen;

import java.time.Duration;
import java.time.Instant;

/** Tareas de negocio de ingreso y salida de la app. No conoce locators ni plataforma. */
public class AutenticacionComponent {

    /** Espera corta para alternar entre la entrada al login y las interrupciones al arrancar la app. */
    private static final Duration SONDEO = Duration.ofSeconds(2);

    /**
     * Espera la entrada al login (bienvenida o usuario recordado) tras abrir la app, despejando lo que
     * pueda taparla: aviso "no responde" del sistema, publicidad de campaña y carrusel de novedades.
     * La publicidad puede cargar unos segundos después, por eso se vigila un rato más (timeout.corto).
     */
    public boolean estaEnInicioSesion() {
        LoginHomeScreen loginHome = Pantallas.loginHome();
        Instant limite = Instant.now().plus(Configuracion.segundos("timeout.login"));
        while (Instant.now().isBefore(limite)) {
            despejarInterrupciones();
            if (loginHome.estaVisible(SONDEO)) {
                vigilarPublicidadTardia();
                return true;
            }
        }
        return false;
    }

    /** Cierra lo que haya encima de la app en este momento. Reutilizable desde cualquier flujo. */
    public void despejarInterrupciones() {
        AvisoSistemaScreen avisoSistema = Pantallas.avisoSistema();
        if (avisoSistema.hayAvisoNoResponde()) {
            avisoSistema.esperar();
        }
        PublicidadScreen publicidad = Pantallas.publicidad();
        if (publicidad.estaVisible()) {
            publicidad.cerrar();
        }
        OnboardingScreen onboarding = Pantallas.onboarding();
        if (onboarding.estaVisible(Duration.ZERO)) {
            onboarding.finalizar();
        }
    }

    private void vigilarPublicidadTardia() {
        Instant limite = Instant.now().plus(Configuracion.segundos("timeout.corto"));
        PublicidadScreen publicidad = Pantallas.publicidad();
        while (Instant.now().isBefore(limite)) {
            if (publicidad.estaVisible()) {
                publicidad.cerrar();
                return;
            }
        }
    }

    /**
     * Si la app recuerda un usuario, se olvida primero: así cada ejecución ingresa siempre con el
     * tipo y número de documento del Excel y no con el último usuario autenticado en el dispositivo.
     */
    public void iniciarSesion(Usuario usuario) {
        despejarInterrupciones();
        LoginHomeScreen loginHome = Pantallas.loginHome();
        if (loginHome.hayUsuarioRecordado()) {
            loginHome.olvidarUsuario();
        }
        loginHome.ingresarConContrasena();

        LoginScreen login = Pantallas.login();
        if (!login.estaVisible(Configuracion.segundos("timeout.medio"))) {
            throw new IllegalStateException("No apareció la pantalla '¿Qué documento tienes?'");
        }
        login.seleccionarTipoDocumento(usuario.tipoDocumento());
        login.ingresarNumeroDocumento(usuario.numeroDocumento());
        login.ingresarContrasena(usuario.contrasena());
        login.iniciarSesion();
    }

    /**
     * Espera el Home. Si el backend responde con la pantalla de intermitencia del canal, falla de inmediato:
     * es un problema del ambiente, no del caso.
     */
    public boolean estaEnPantallaPrincipal() {
        LoginScreen login = Pantallas.login();
        HomeScreen home = Pantallas.home();
        Instant limite = Instant.now().plus(Configuracion.segundos("timeout.home"));
        while (Instant.now().isBefore(limite)) {
            if (home.estaVisible(SONDEO)) {
                return true;
            }
            if (login.hayIntermitenciaDelCanal()) {
                throw new IllegalStateException("Ambiente: tras 'Ingresar' la app muestra 'Algunos de nuestros "
                        + "clientes presentan intermitencia en este canal' (caída del backend, no del caso)");
            }
        }
        return false;
    }

    /** Menú del encabezado → perfil del cliente → "Salida Segura" → "Aceptar" en el modal de confirmación. */
    public void salidaSegura() {
        Pantallas.home().abrirPerfil();
        Pantallas.perfilCliente().salidaSegura();
        Pantallas.confirmacion().aceptar();
    }

    /** Tras la salida la app vuelve a la entrada del login: usuario recordado (lo normal) o bienvenida. */
    public boolean sesionCerrada() {
        return Pantallas.loginHome().estaVisible(Configuracion.segundos("timeout.medio"));
    }
}
