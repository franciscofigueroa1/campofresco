package cl.francisco.campofresco.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.HashSet;
import java.util.Set;

/**
 * Persistencia de productos favoritos por usuario en SQLite.
 */
public class FavoritoDao {

    private final CampoFrescoDbHelper dbHelper;

    public FavoritoDao(Context context) {
        this.dbHelper = CampoFrescoDbHelper.obtenerInstancia(context);
    }

    public boolean esFavorito(long usuarioId, long productoId) {
        if (usuarioId <= 0L || productoId <= 0L) {
            return false;
        }
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_FAVORITOS,
                new String[]{"producto_id"},
                "usuario_id = ? AND producto_id = ?",
                new String[]{String.valueOf(usuarioId), String.valueOf(productoId)},
                null,
                null,
                null
        )) {
            return c.moveToFirst();
        }
    }

    /**
     * Alterna el estado de favorito y devuelve true si quedó guardado o false si se quitó.
     */
    public boolean alternarFavorito(long usuarioId, long productoId) {
        if (usuarioId <= 0L || productoId <= 0L) {
            return false;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (esFavorito(usuarioId, productoId)) {
            db.delete(
                    CampoFrescoDbHelper.TABLA_FAVORITOS,
                    "usuario_id = ? AND producto_id = ?",
                    new String[]{String.valueOf(usuarioId), String.valueOf(productoId)}
            );
            return false;
        }
        ContentValues cv = new ContentValues();
        cv.put("usuario_id", usuarioId);
        cv.put("producto_id", productoId);
        db.insertWithOnConflict(CampoFrescoDbHelper.TABLA_FAVORITOS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        return true;
    }

    public Set<Long> obtenerIdsFavoritos(long usuarioId) {
        Set<Long> ids = new HashSet<>();
        if (usuarioId <= 0L) {
            return ids;
        }
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_FAVORITOS,
                new String[]{"producto_id"},
                "usuario_id = ?",
                new String[]{String.valueOf(usuarioId)},
                null,
                null,
                null
        )) {
            while (c.moveToNext()) {
                ids.add(c.getLong(0));
            }
        }
        return ids;
    }

    public int contarFavoritos(long usuarioId) {
        return obtenerIdsFavoritos(usuarioId).size();
    }
}
