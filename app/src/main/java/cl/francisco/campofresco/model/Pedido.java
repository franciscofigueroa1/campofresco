package cl.francisco.campofresco.model;

/**
 * Encabezado de un pedido con coordenadas de retiro GPS y estado de proceso.
 */
public class Pedido {
    private long id;
    private final long usuarioId;
    private final String fecha;
    private final String horarioRetiro;
    private final int total;
    private final String estado;
    private final double latitud;
    private final double longitud;
    private final String direccionRetiro;
    private final String notas;

    public Pedido(
            long id,
            long usuarioId,
            String fecha,
            String horarioRetiro,
            int total,
            String estado,
            double latitud,
            double longitud,
            String direccionRetiro,
            String notas
    ) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.fecha = fecha;
        this.horarioRetiro = horarioRetiro;
        this.total = total;
        this.estado = estado;
        this.latitud = latitud;
        this.longitud = longitud;
        this.direccionRetiro = direccionRetiro;
        this.notas = notas != null ? notas : "";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHorarioRetiro() {
        return horarioRetiro;
    }

    public int getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public String getDireccionRetiro() {
        return direccionRetiro;
    }

    public String getNotas() {
        return notas;
    }
}
