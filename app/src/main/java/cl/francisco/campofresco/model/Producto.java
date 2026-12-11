package cl.francisco.campofresco.model;

/**
 * Producto agrícola disponible en el catálogo de Campo Fresco.
 */
public class Producto {
    private final long id;
    private final String nombre;
    private final String categoria;
    private final String descripcion;
    private final int precioNormal;
    private final int precioOferta;
    private final boolean enOferta;
    private final String unidad;
    private final String imagenRes;
    private final int stock;
    private final String origen;

    public Producto(
            long id,
            String nombre,
            String categoria,
            String descripcion,
            int precioNormal,
            int precioOferta,
            boolean enOferta,
            String unidad,
            String imagenRes,
            int stock
    ) {
        this(id, nombre, categoria, descripcion, precioNormal, precioOferta, enOferta, unidad, imagenRes, stock, "Producción local");
    }

    public Producto(
            long id,
            String nombre,
            String categoria,
            String descripcion,
            int precioNormal,
            int precioOferta,
            boolean enOferta,
            String unidad,
            String imagenRes,
            int stock,
            String origen
    ) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.precioNormal = precioNormal;
        this.precioOferta = precioOferta;
        this.enOferta = enOferta;
        this.unidad = unidad;
        this.imagenRes = imagenRes;
        this.stock = stock;
        this.origen = (origen == null || origen.trim().isEmpty()) ? "Producción local" : origen.trim();
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getPrecioNormal() {
        return precioNormal;
    }

    public int getPrecioOferta() {
        return precioOferta;
    }

    public boolean isEnOferta() {
        return enOferta;
    }

    public String getUnidad() {
        return unidad;
    }

    public String getImagenRes() {
        return imagenRes;
    }

    public int getStock() {
        return stock;
    }

    public String getOrigen() {
        return origen;
    }

    public int getPrecioVigente() {
        return (enOferta && precioOferta > 0 && precioOferta < precioNormal) ? precioOferta : precioNormal;
    }

    public int getPorcentajeDescuento() {
        if (!enOferta || precioNormal <= 0 || precioOferta >= precioNormal) {
            return 0;
        }
        return Math.round(((precioNormal - precioOferta) * 100f) / precioNormal);
    }
}
