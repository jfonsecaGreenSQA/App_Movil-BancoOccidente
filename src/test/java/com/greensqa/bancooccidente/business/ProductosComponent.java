package com.greensqa.bancooccidente.business;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.data.ProductoConsultado;
import com.greensqa.bancooccidente.screens.HomeScreen;
import com.greensqa.bancooccidente.screens.Pantallas;

/** Tareas de negocio sobre los productos del cliente. */
public class ProductosComponent {

    public static final String OBSERVACION_ERROR_VISUALIZACION =
            "La pantalla principal muestra 'Error de visualización' en el saldo de los productos";

    /** Los productos llegan después de la barra inferior (skeleton mientras carga el backend). */
    public boolean muestraProductos() {
        return Pantallas.home().muestraProductos(Configuracion.segundos("timeout.home"));
    }

    /**
     * Algún producto muestra "Error de visualización" en lugar del saldo. Con este error la app no permite
     * transferir. Se da un margen corto porque el saldo llega después de la etiqueta "Saldo actual".
     */
    public boolean hayErrorDeVisualizacion() {
        return Pantallas.home().hayErrorDeVisualizacion(Configuracion.segundos("timeout.corto"));
    }

    public ProductoConsultado consultar(String ultimosDigitos) {
        HomeScreen home = Pantallas.home();
        return new ProductoConsultado(ultimosDigitos,
                home.nombreDeProducto(ultimosDigitos),
                home.saldoDeProducto(ultimosDigitos));
    }
}
