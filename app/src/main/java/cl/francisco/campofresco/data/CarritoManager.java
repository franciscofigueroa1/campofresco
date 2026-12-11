package cl.francisco.campofresco.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import cl.francisco.campofresco.model.ItemPedido;
import cl.francisco.campofresco.model.Producto;

/**
 * Carrito de compras en memoria compartido entre las distintas pantallas de la aplicación.
 */
public final class CarritoManager {

    private static CarritoManager instancia;
    private final Map<Long, ItemPedido> items = new LinkedHashMap<>();

    private CarritoManager() {
    }

    public static synchronized CarritoManager obtenerInstancia() {
        if (instancia == null) {
            instancia = new CarritoManager();
        }
        return instancia;
    }

    /**
     * Agrega unidades respetando el stock disponible y devuelve cuántas unidades se sumaron realmente.
     */
    public synchronized int agregar(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0 || producto.getStock() <= 0) {
            return 0;
        }
        ItemPedido existente = items.get(producto.getId());
        if (existente != null) {
            int antes = existente.getCantidad();
            int nuevaCantidad = Math.min(producto.getStock(), antes + cantidad);
            existente.setCantidad(Math.max(1, nuevaCantidad));
            return Math.max(0, nuevaCantidad - antes);
        } else {
            int inicial = Math.min(producto.getStock(), cantidad);
            items.put(
                    producto.getId(),
                    new ItemPedido(
                            producto.getId(),
                            producto.getNombre(),
                            inicial,
                            producto.getPrecioVigente()
                    )
            );
            return inicial;
        }
    }

    public synchronized int obtenerCantidadProducto(long productoId) {
        ItemPedido item = items.get(productoId);
        return item != null ? item.getCantidad() : 0;
    }

    public synchronized void actualizarCantidad(long productoId, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            items.remove(productoId);
            return;
        }
        ItemPedido item = items.get(productoId);
        if (item != null) {
            item.setCantidad(nuevaCantidad);
        }
    }

    public synchronized void eliminar(long productoId) {
        items.remove(productoId);
    }

    public synchronized void vaciar() {
        items.clear();
    }

    public synchronized List<ItemPedido> obtenerItems() {
        return new ArrayList<>(items.values());
    }

    public synchronized int obtenerCantidadTotal() {
        int total = 0;
        for (ItemPedido item : items.values()) {
            total += item.getCantidad();
        }
        return total;
    }

    public synchronized int obtenerMontoTotal() {
        int total = 0;
        for (ItemPedido item : items.values()) {
            total += item.getSubtotal();
        }
        return total;
    }

    public synchronized boolean estaVacio() {
        return items.isEmpty();
    }
}
