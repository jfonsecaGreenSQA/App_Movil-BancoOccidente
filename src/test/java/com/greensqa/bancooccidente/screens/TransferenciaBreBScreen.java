package com.greensqa.bancooccidente.screens;

import java.time.Duration;

/**
 * Transferencia Bre-B, común a Android e iOS:
 * destino (llave o Tag Aval) → titular, monto, cuenta origen y mensaje → (confirmación y comprobante).
 */
public interface TransferenciaBreBScreen {

    boolean destinoVisible(Duration espera);

    /** Escribe la llave y continúa hasta la pantalla de monto. */
    void ingresarLlaveDestino(String llave);

    boolean montoVisible(Duration espera);

    /** Titular de la llave tal como lo muestra la app (debe venir enmascarado). */
    String titularDestino();

    void ingresarMonto(String monto);

    void ingresarMensaje(String mensaje);

    /** Selecciona la cuenta origen por los últimos dígitos de su número. */
    void seleccionarCuentaOrigen(String ultimosDigitos);

    /** Nombre del producto de la tarjeta de cuenta origen con esos últimos dígitos (p. ej. "Cuenta de Ahorro"). */
    String nombreCuentaOrigen(String ultimosDigitos);

    /** La app indica que no hay cuentas origen disponibles para transaccionar. */
    boolean sinCuentasOrigen();

    /** "Continuar" en la pantalla de monto; true si la app avanzó al siguiente paso. */
    boolean continuarDesdeMonto();

    /** Resumen "Verifica la información" visible. */
    boolean resumenVisible(Duration espera);

    /** Monto del resumen tal como lo muestra la app, p. ej. "$ 1.000,00". */
    String montoResumen();

    /** Destinatario del resumen tal como lo muestra la app (debe venir enmascarado). */
    String destinatarioResumen();

    /** Cuenta origen del resumen: "nombre | banco | número". */
    String cuentaOrigenResumen();

    /** "Enviar" en el resumen: ejecuta la transferencia. Se toca una sola vez (nunca se reintenta). */
    void enviar();

    /** Pantalla posterior a "Enviar" (comprobante) visible. */
    boolean comprobanteVisible(Duration espera);

    /** Mensaje principal del comprobante, p. ej. "&lt;Nombre&gt; ya recibio tu dinero". */
    String mensajeComprobante();

    /** Número de referencia de la transacción (sin el prefijo "Ref:"). */
    String referenciaComprobante();

    /** Valor enviado, p. ej. "$ 1.000,00". */
    String valorComprobante();

    /** Cuenta origen del comprobante: "nombre | número enmascarado". */
    String cuentaOrigenComprobante();
}
