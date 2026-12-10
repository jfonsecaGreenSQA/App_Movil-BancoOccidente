package com.greensqa.bancooccidente.business;

import com.greensqa.bancooccidente.config.Configuracion;
import com.greensqa.bancooccidente.data.ProductoConsultado;
import com.greensqa.bancooccidente.screens.HomeScreen;
import com.greensqa.bancooccidente.screens.Pantallas;

/** Tareas de negocio sobre los productos del cliente. */
public class ProductosComponent {

    /** Los productos llegan después de la barra inferior (skeleton mientras carga el backend). */
    public boolean muestraProductos() {
        return Pantallas.home().muestraProductos(Configuracion.segundos("timeout.home"));
    }

    public ProductoConsultado consultar(String ultimosDigitos) {
        HomeScreen home = Pantallas.home();
        return new ProductoConsultado(ultimosDigitos,
                home.nombreDeProducto(ultimosDigitos),
                home.saldoDeProducto(ultimosDigitos));
    }
}
