package cl.francisco.campofresco;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.model.Producto;

/**
 * Pruebas unitarias del cálculo de ofertas y del carrito de compras.
 */
public class CarritoProductoTest {

    private CarritoManager carrito;

    @Before
    public void setUp() {
        carrito = CarritoManager.obtenerInstancia();
        carrito.vaciar();
    }

    @Test
    public void calculaPrecioVigenteYDescuento() {
        Producto palta = new Producto(1, "Palta Hass", "Frutas", "Fresca", 4000, 3000, true, "kg", "img_palta", 10);
        assertEquals(3000, palta.getPrecioVigente());
        assertEquals(25, palta.getPorcentajeDescuento());

        Producto manzana = new Producto(2, "Manzana", "Frutas", "Roja", 2000, 2000, false, "kg", "img_manzana", 15);
        assertEquals(2000, manzana.getPrecioVigente());
        assertEquals(0, manzana.getPorcentajeDescuento());
    }

    @Test
    public void agregaActualizaYRespetaStockEnCarrito() {
        Producto tomate = new Producto(10, "Tomate", "Verduras", "Fresco", 2000, 1500, true, "kg", "img_tomate", 3);
        int agregado1 = carrito.agregar(tomate, 2);
        assertEquals(2, agregado1);
        assertFalse(carrito.estaVacio());
        assertEquals(2, carrito.obtenerCantidadTotal());
        assertEquals(3000, carrito.obtenerMontoTotal());

        // Superar stock debe quedar acotado al stock disponible (3) y reportar solo 1 unidad agregada
        int agregado2 = carrito.agregar(tomate, 5);
        assertEquals(1, agregado2);
        assertEquals(3, carrito.obtenerCantidadTotal());
        assertEquals(4500, carrito.obtenerMontoTotal());

        // Ya al tope de stock, agregar más devuelve 0
        assertEquals(0, carrito.agregar(tomate, 1));

        carrito.actualizarCantidad(10, 0);
        assertTrue(carrito.estaVacio());
    }
}
