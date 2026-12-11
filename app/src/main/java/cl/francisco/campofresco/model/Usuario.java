package cl.francisco.campofresco.model;

/**
 * Representa a un cliente autenticado de la verdulería.
 * No expone hash ni salt de contraseña fuera de la capa de datos.
 */
public class Usuario {
    private final long id;
    private final String nombre;
    private final String correo;
    private final String creadoEn;

    public Usuario(long id, String nombre, String correo, String creadoEn) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.creadoEn = creadoEn;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getCreadoEn() {
        return creadoEn;
    }
}
