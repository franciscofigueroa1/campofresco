package cl.francisco.campofresco.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import cl.francisco.campofresco.model.Producto;

/**
 * Consultas y utilidades de ordenamiento sobre la tabla productos en SQLite.
 */
public class ProductoDao {

    public static final int ORDEN_OFERTAS = 0;
    public static final int ORDEN_MENOR_PRECIO = 1;
    public static final int ORDEN_MAYOR_DESCUENTO = 2;
    public static final int ORDEN_NOMBRE_AZ = 3;

    private static final String[] COLUMNAS = {
            "id", "nombre", "categoria", "descripcion",
            "precio_normal", "precio_oferta", "en_oferta",
            "unidad", "imagen_res", "stock", "origen"
    };

    private final CampoFrescoDbHelper dbHelper;

    public ProductoDao(Context context) {
        this.dbHelper = CampoFrescoDbHelper.obtenerInstancia(context);
    }

    public List<Producto> listarTodos() {
        return consultar(null, null, "en_oferta DESC, nombre ASC");
    }

    public List<Producto> listarOfertas() {
        return consultar("en_oferta = ?", new String[]{"1"}, "nombre ASC");
    }

    public List<Producto> listarPorCategoria(String categoria) {
        if (categoria == null || categoria.equalsIgnoreCase("Todos")) {
            return listarTodos();
        }
        if (categoria.equalsIgnoreCase("Ofertas")) {
            return listarOfertas();
        }
        return consultar("categoria = ?", new String[]{categoria}, "en_oferta DESC, nombre ASC");
    }

    public Producto obtenerPorId(long id) {
        List<Producto> lista = consultar("id = ?", new String[]{String.valueOf(id)}, null);
        return lista.isEmpty() ? null : lista.get(0);
    }

    public int contarTodos() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + CampoFrescoDbHelper.TABLA_PRODUCTOS, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public int contarOfertas() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + CampoFrescoDbHelper.TABLA_PRODUCTOS + " WHERE en_oferta = 1",
                null
        )) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public static List<Producto> ordenarLista(List<Producto> entrada, int criterio) {
        List<Producto> copia = new ArrayList<>(entrada);
        copia.sort((a, b) -> {
            switch (criterio) {
                case ORDEN_MENOR_PRECIO:
                    return Integer.compare(a.getPrecioVigente(), b.getPrecioVigente());
                case ORDEN_MAYOR_DESCUENTO:
                    int cmpDesc = Integer.compare(b.getPorcentajeDescuento(), a.getPorcentajeDescuento());
                    return cmpDesc != 0 ? cmpDesc : a.getNombre().compareToIgnoreCase(b.getNombre());
                case ORDEN_NOMBRE_AZ:
                    return a.getNombre().compareToIgnoreCase(b.getNombre());
                case ORDEN_OFERTAS:
                default:
                    int cmpOf = Boolean.compare(b.isEnOferta(), a.isEnOferta());
                    return cmpOf != 0 ? cmpOf : a.getNombre().compareToIgnoreCase(b.getNombre());
            }
        });
        return copia;
    }

    private List<Producto> consultar(String where, String[] args, String orderBy) {
        List<Producto> resultado = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_PRODUCTOS,
                COLUMNAS,
                where,
                args,
                null,
                null,
                orderBy
        )) {
            while (c.moveToNext()) {
                resultado.add(new Producto(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getInt(4),
                        c.getInt(5),
                        c.getInt(6) == 1,
                        c.getString(7),
                        c.getString(8),
                        c.getInt(9),
                        c.getString(10)
                ));
            }
        }
        return resultado;
    }
}
