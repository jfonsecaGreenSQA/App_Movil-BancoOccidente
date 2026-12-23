package com.greensqa.bancooccidente.steps;

import com.greensqa.bancooccidente.business.ProductosComponent;
import com.greensqa.bancooccidente.business.TransferenciasComponent;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;

import static org.assertj.core.api.Assertions.assertThat;

public class TransferenciasSteps {

    /** La app enmascara el titular de la llave, p. ej. "Nic•••• Neo•••• Nuñ••••". */
    private static final String CARACTER_MASCARA = "•";

    private final ProductosComponent productos;
    private final TransferenciasComponent transferencias;
    private final ContextoEscenario contexto;

    public TransferenciasSteps(ProductosComponent productos, TransferenciasComponent transferencias,
                               ContextoEscenario contexto) {
        this.productos = productos;
        this.transferencias = transferencias;
        this.contexto = contexto;
    }

    @Y("los saldos de sus productos se visualizan sin error")
    public void losSaldosDeSusProductosSeVisualizanSinError() {
        assertThat(productos.hayErrorDeVisualizacion())
                .as("Punto de control: %s; con este error la app no permite transferir",
                        ProductosComponent.OBSERVACION_ERROR_VISUALIZACION)
                .isFalse();
    }

    @Cuando("inicia una transferencia Bre-B a la llave {string}")
    public void iniciaUnaTransferenciaBreBALaLlave(String llave) {
        assertThat(transferencias.iniciarBreB(llave))
                .as("La app debe aceptar la llave de destino y mostrar la pantalla de monto "
                        + "(revise la columna llave_destino del Excel)")
                .isTrue();
    }

    @Entonces("ve el titular de la llave enmascarado")
    public void veElTitularDeLaLlaveEnmascarado() {
        assertThat(transferencias.titularDestino())
                .as("El titular de la llave debe mostrarse enmascarado")
                .isNotBlank()
                .contains(CARACTER_MASCARA);
    }

    @Cuando("ingresa el monto {string} desde la cuenta terminada en {string} con el mensaje {string}")
    public void ingresaElMontoDesdeLaCuentaConElMensaje(String monto, String cuentaOrigen, String mensaje) {
        transferencias.ingresarMontoCuentaYMensaje(monto, cuentaOrigen, mensaje);
    }

    @Entonces("continúa la transferencia desde una cuenta disponible")
    public void continuaLaTransferenciaDesdeUnaCuentaDisponible() {
        assertThat(transferencias.sinCuentasOrigen())
                .as("Punto de control: la app indica que no hay cuentas disponibles para realizar transacciones")
                .isFalse();
        assertThat(transferencias.continuarDesdeMonto())
                .as("La app debe avanzar desde la pantalla de monto a la confirmación de la transferencia")
                .isTrue();
    }

    @Entonces("el resumen muestra el monto {string} y el destinatario enmascarado")
    public void elResumenMuestraElMontoYElDestinatarioEnmascarado(String monto) {
        assertThat(transferencias.resumenVisible())
                .as("Debe mostrarse el resumen 'Verifica la información'")
                .isTrue();
        // "$ 1.000,00" → "1000": se compara la parte entera sin separadores de miles
        String montoResumen = transferencias.montoResumen();
        assertThat(montoResumen.replaceAll(",\\d+$", "").replaceAll("\\D", ""))
                .as("El monto del resumen (%s) debe ser el ingresado", montoResumen)
                .isEqualTo(monto.replaceAll("\\D", ""));
        assertThat(transferencias.destinatarioResumen())
                .as("El destinatario del resumen debe mostrarse enmascarado")
                .contains(CARACTER_MASCARA);
    }

    @Cuando("confirma el envío de la transferencia desde la cuenta terminada en {string}")
    public void confirmaElEnvioDeLaTransferencia(String cuentaOrigen) {
        assertThat(transferencias.enviarYVerComprobante(cuentaOrigen))
                .as("Tras 'Enviar' la app debe mostrar el comprobante de la transferencia")
                .isTrue();
    }

    @Entonces("ve el comprobante con el monto {string} desde la cuenta terminada en {string}")
    public void veElComprobante(String monto, String cuentaOrigen) {
        assertThat(transferencias.mensajeComprobante())
                .as("El comprobante debe confirmar que el destinatario recibió el dinero")
                .isNotBlank();
        String referencia = transferencias.referenciaComprobante();
        assertThat(referencia)
                .as("El comprobante debe mostrar la referencia de la transacción")
                .matches("\\d+");
        // La referencia identifica la transacción en QA: queda en el reporte para conciliar
        contexto.observar("Transferencia Bre-B realizada. Ref: " + referencia);
        String valor = transferencias.valorComprobante();
        assertThat(valor.replaceAll(",\\d+$", "").replaceAll("\\D", ""))
                .as("El valor enviado del comprobante (%s) debe ser el ingresado", valor)
                .isEqualTo(monto.replaceAll("\\D", ""));
        String cuenta = transferencias.cuentaOrigenComprobante();
        assertThat(cuenta)
                .as("La cuenta origen del comprobante debe terminar en %s y no ser la KUBO", cuentaOrigen)
                .endsWith(cuentaOrigen)
                .doesNotContainIgnoringCase("KUBO");
    }
}
