package com.greensqa.bancooccidente.business;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.screens.Pantallas;
import com.greensqa.bancooccidente.screens.TransferenciaBreBScreen;

import java.util.Arrays;
import java.util.Locale;

/** Tareas de negocio de transferencias. No conoce locators ni plataforma. */
public class TransferenciasComponent {

    /** La cuenta KUBO es un bolsillo: no puede ser origen de una transferencia Bre-B. */
    private static final String CUENTA_NO_PERMITIDA = "KUBO";

    /** Home → Transferir → Bre-B → llave de destino → pantalla de monto. */
    public boolean iniciarBreB(String llaveDestino) {
        Pantallas.home().irATransferir();
        if (!Pantallas.transferir().estaVisible(Configuracion.segundos("timeout.medio"))) {
            throw new IllegalStateException("No se abrió 'Transferir' desde la barra inferior del Home");
        }
        Pantallas.transferir().seleccionarBreB();
        TransferenciaBreBScreen breB = Pantallas.transferenciaBreB();
        if (!breB.destinoVisible(Configuracion.segundos("timeout.medio"))) {
            throw new IllegalStateException("No apareció la pantalla de destino de Bre-B");
        }
        breB.ingresarLlaveDestino(llaveDestino);
        return breB.montoVisible(Configuracion.segundos("timeout.medio"));
    }

    public String titularDestino() {
        return Pantallas.transferenciaBreB().titularDestino();
    }

    /**
     * Orden de la pantalla: monto → cuenta origen → mensaje (opcional).
     * Punto de control: Bre-B no se permite desde la cuenta KUBO (es un bolsillo); si el Excel la indica, se detiene
     * antes de seleccionarla, de modo que nunca se llega a "Enviar".
     */
    public void ingresarMontoCuentaYMensaje(String monto, String cuentaOrigen, String mensaje) {
        TransferenciaBreBScreen breB = Pantallas.transferenciaBreB();
        breB.ingresarMonto(monto);
        if (breB.sinCuentasOrigen()) {
            return;
        }
        String nombreCuenta = breB.nombreCuentaOrigen(cuentaOrigen);
        if (nombreCuenta.toUpperCase(Locale.ROOT).contains(CUENTA_NO_PERMITIDA)) {
            throw new IllegalStateException("Punto de control: la cuenta origen terminada en " + cuentaOrigen
                    + " es '" + nombreCuenta + "'. Bre-B no se permite desde la cuenta KUBO (bolsillo); "
                    + "indique otra cuenta en la columna cuenta_origen del Excel");
        }
        breB.seleccionarCuentaOrigen(cuentaOrigen);
        if (!mensaje.isBlank()) {
            breB.ingresarMensaje(mensaje);
        }
    }

    public boolean sinCuentasOrigen() {
        return Pantallas.transferenciaBreB().sinCuentasOrigen();
    }

    public boolean continuarDesdeMonto() {
        return Pantallas.transferenciaBreB().continuarDesdeMonto();
    }

    public boolean resumenVisible() {
        return Pantallas.transferenciaBreB().resumenVisible(Configuracion.segundos("timeout.medio"));
    }

    public String montoResumen() {
        return Pantallas.transferenciaBreB().montoResumen();
    }

    public String destinatarioResumen() {
        return Pantallas.transferenciaBreB().destinatarioResumen();
    }

    /**
     * Punto de control antes de mover dinero: la cuenta origen del resumen debe ser la del Excel y no la KUBO.
     * Solo si pasa se toca "Enviar" (una sola vez) y se espera el comprobante.
     */
    public boolean enviarYVerComprobante(String cuentaOrigen) {
        TransferenciaBreBScreen breB = Pantallas.transferenciaBreB();
        String cuentaResumen = breB.cuentaOrigenResumen();
        String numeros = cuentaResumen.replaceAll("[^0-9|]", "");
        boolean esLaEsperada = Arrays.stream(numeros.split("\\|")).anyMatch(n -> n.endsWith(cuentaOrigen));
        if (!esLaEsperada || cuentaResumen.toUpperCase(Locale.ROOT).contains(CUENTA_NO_PERMITIDA)) {
            throw new IllegalStateException("Punto de control: el resumen muestra como cuenta origen '"
                    + cuentaResumen.split("\\|")[0].trim() + "' y se esperaba la terminada en " + cuentaOrigen
                    + " (nunca KUBO). No se envió la transferencia");
        }
        breB.enviar();
        return breB.comprobanteVisible(Configuracion.segundos("timeout.home"));
    }

    public String mensajeComprobante() {
        return Pantallas.transferenciaBreB().mensajeComprobante();
    }

    public String referenciaComprobante() {
        return Pantallas.transferenciaBreB().referenciaComprobante();
    }

    public String valorComprobante() {
        return Pantallas.transferenciaBreB().valorComprobante();
    }

    public String cuentaOrigenComprobante() {
        return Pantallas.transferenciaBreB().cuentaOrigenComprobante();
    }
}
