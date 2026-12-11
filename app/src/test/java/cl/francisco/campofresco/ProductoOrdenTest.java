package cl.francisco.campofresco;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.model.Producto;

/**
 * Pruebas unitarias de ordenamiento del catálogo y metadatos de origen.
 */
public class ProductoOrdenTest {

    @Test
    public void ordenaPorPrecioDescuentoYNombre() {
        Producto a = new Producto(1, "Tomate", "Verduras", "Fresco", 2000, 1400, true, "kg", "img_tomate", 10, "Limache");
        Producto b = new Producto(2, "Manzana", "Frutas", "Roja", 1900, 1900, false, "kg", "img_manzana", 10, "Curicó");
        Producto c = new Producto(3, "Lechuga", "Verduras", "Verde", 1200, 900, true, "unid", "img_lechuga", 10, "Maule");

        List<Producto> base = Arrays.asList(a, b, c);

        List<Producto> porPrecio = ProductoDao.ordenarLista(base, ProductoDao.ORDEN_MENOR_PRECIO);
        assertEquals("Lechuga", porPrecio.get(0).getNombre());
        assertEquals("Tomate", porPrecio.get(1).getNombre());
        assertEquals("Manzana", porPrecio.get(2).getNombre());

        List<Producto> porDescuento = ProductoDao.ordenarLista(base, ProductoDao.ORDEN_MAYOR_DESCUENTO);
        assertEquals("Tomate", porDescuento.get(0).getNombre());
        assertEquals("Lechuga", porDescuento.get(1).getNombre());

        List<Producto> alfabetico = ProductoDao.ordenarLista(base, ProductoDao.ORDEN_NOMBRE_AZ);
        assertEquals("Lechuga", alfabetico.get(0).getNombre());
        assertEquals("Manzana", alfabetico.get(1).getNombre());
        assertEquals("Tomate", alfabetico.get(2).getNombre());
    }
}
