package com.greensqa.bancooccidente.steps;

import com.greensqa.bancooccidente.data.ProductoConsultado;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Estado compartido entre Steps y Hooks dentro de un mismo escenario (inyectado por PicoContainer). */
public class ContextoEscenario {

    private ProductoConsultado producto;
    private final List<String> observaciones = new ArrayList<>();

    public ProductoConsultado producto() {
        if (producto == null) {
            throw new IllegalStateException("Ningún paso previo consultó un producto");
        }
        return producto;
    }

    public void producto(ProductoConsultado producto) {
        this.producto = producto;
    }

    /** Hallazgo que no hace fallar el caso pero debe quedar en el reporte. Nunca incluir datos sensibles. */
    public void observar(String observacion) {
        observaciones.add(observacion);
    }

    public List<String> observaciones() {
        return Collections.unmodifiableList(observaciones);
    }
}
