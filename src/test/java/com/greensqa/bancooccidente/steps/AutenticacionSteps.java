package com.greensqa.bancooccidente.steps;

import com.greensqa.bancooccidente.business.AutenticacionComponent;
import com.greensqa.bancooccidente.business.ProductosComponent;
import com.greensqa.bancooccidente.data.ControlEjecucionExcel;
import com.greensqa.bancooccidente.data.ProveedorDatos;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import static org.assertj.core.api.Assertions.assertThat;

public class AutenticacionSteps {

    private final AutenticacionComponent autenticacion;
    private final ProductosComponent productos;
    private final ContextoEscenario contexto;
    private final ProveedorDatos datos = ControlEjecucionExcel.instancia();

    public AutenticacionSteps(AutenticacionComponent autenticacion, ProductosComponent productos,
                              ContextoEscenario contexto) {
        this.autenticacion = autenticacion;
        this.productos = productos;
        this.contexto = contexto;
    }

    @Dado("que el cliente está en la pantalla de inicio de sesión")
    public void queElClienteEstaEnLaPantallaDeInicioDeSesion() {
        assertThat(autenticacion.estaEnInicioSesion())
                .as("La pantalla de inicio de sesión debe mostrarse al abrir la app")
                .isTrue();
    }

    @Cuando("inicia sesión con el usuario {string}")
    public void iniciaSesionConElUsuario(String idUsuario) {
        autenticacion.iniciarSesion(datos.usuario(idUsuario));
    }

    @Entonces("ve la pantalla principal con sus productos")
    public void veLaPantallaPrincipalConSusProductos() {
        assertThat(autenticacion.estaEnPantallaPrincipal())
                .as("Debe mostrarse la pantalla principal tras iniciar sesión")
                .isTrue();
        assertThat(productos.muestraProductos())
                .as("La pantalla principal debe mostrar al menos un producto con su saldo")
                .isTrue();
        // En login/logout el saldo no es punto de control: solo se deja la observación en el reporte
        if (productos.hayErrorDeVisualizacion()) {
            contexto.observar(ProductosComponent.OBSERVACION_ERROR_VISUALIZACION);
        }
    }

    @Dado("que el cliente inició sesión con el usuario {string}")
    public void queElClienteInicioSesionConElUsuario(String idUsuario) {
        queElClienteEstaEnLaPantallaDeInicioDeSesion();
        iniciaSesionConElUsuario(idUsuario);
        veLaPantallaPrincipalConSusProductos();
    }

    @Cuando("realiza la salida segura")
    public void realizaLaSalidaSegura() {
        autenticacion.salidaSegura();
    }

    @Entonces("regresa a la pantalla de inicio de sesión")
    public void regresaALaPantallaDeInicioDeSesion() {
        assertThat(autenticacion.sesionCerrada())
                .as("Tras la salida segura debe volver a la entrada del login (usuario recordado o bienvenida)")
                .isTrue();
    }
}
