package com.greensqa.bancooccidente.steps;

import com.greensqa.bancooccidente.business.ProductosComponent;
import com.greensqa.bancooccidente.data.ProductoConsultado;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductosSteps {

    /** Formato observado en la app: "$ 21.374.670,78" (miles con punto, decimales con coma). */
    private static final String FORMATO_PESOS = "^-?\\$\\s?\\d{1,3}(\\.\\d{3})*(,\\d{2})?$";

    private final ProductosComponent productos;
    private final ContextoEscenario contexto;

    public ProductosSteps(ProductosComponent productos, ContextoEscenario contexto) {
        this.productos = productos;
        this.contexto = contexto;
    }

    @Cuando("consulta el producto terminado en {string}")
    public void consultaElProductoTerminadoEn(String ultimosDigitos) {
        contexto.producto(productos.consultar(ultimosDigitos));
    }

    @Entonces("ve el saldo actual del producto en pesos")
    public void veElSaldoActualDelProductoEnPesos() {
        ProductoConsultado producto = contexto.producto();
        assertThat(producto.nombre())
                .as("El producto terminado en %s debe mostrar su nombre", producto.ultimosDigitos())
                .isNotBlank();
        assertThat(producto.saldo())
                .as("Punto de control: el producto %s terminado en %s muestra 'Error de visualización' "
                        + "en lugar del saldo", producto.nombre(), producto.ultimosDigitos())
                .doesNotContainIgnoringCase("error de visualiz");
        assertThat(producto.saldo())
                .as("El saldo del producto %s terminado en %s debe estar visible y en pesos "
                        + "(si 'Ocultar saldos' está activo, el saldo no se muestra)",
                        producto.nombre(), producto.ultimosDigitos())
                .matches(FORMATO_PESOS);
    }
}
