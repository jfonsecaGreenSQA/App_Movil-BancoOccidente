package com.greensqa.bancooccidente.steps;

import com.greensqa.bancooccidente.data.ProductoConsultado;

/** Estado compartido entre Steps dentro de un mismo escenario (inyectado por PicoContainer). */
public class ContextoEscenario {

    private ProductoConsultado producto;

    public ProductoConsultado producto() {
        if (producto == null) {
            throw new IllegalStateException("Ningún paso previo consultó un producto");
        }
        return producto;
    }

    public void producto(ProductoConsultado producto) {
        this.producto = producto;
    }
}
