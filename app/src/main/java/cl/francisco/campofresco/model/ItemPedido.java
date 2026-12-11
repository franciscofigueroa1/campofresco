package cl.francisco.campofresco.model;

/**
 * Línea individual dentro de un pedido de cliente.
 */
public class ItemPedido {
    private final long productoId;
    private final String nombreProducto;
    private int cantidad;
    private final int precioUnitario;

    public ItemPedido(long productoId, String nombreProducto, int cantidad, int precioUnitario) {
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.cantidad = Math.max(1, cantidad);
        this.precioUnitario = Math.max(0, precioUnitario);
    }

    public long getProductoId() {
        return productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = Math.max(1, cantidad);
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public int getSubtotal() {
        return cantidad * precioUnitario;
    }
}
