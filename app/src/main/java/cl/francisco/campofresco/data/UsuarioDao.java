package cl.francisco.campofresco.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import cl.francisco.campofresco.model.Usuario;
import cl.francisco.campofresco.security.SeguridadUtils;

/**
 * Operaciones parametrizadas sobre la tabla usuarios en SQLite.
 */
public class UsuarioDao {

    public static class ResultadoAuth {
        public final boolean ok;
        public final Usuario usuario;
        public final String mensajeError;

        private ResultadoAuth(boolean ok, Usuario usuario, String mensajeError) {
            this.ok = ok;
            this.usuario = usuario;
            this.mensajeError = mensajeError;
        }

        public static ResultadoAuth exito(Usuario usuario) {
            return new ResultadoAuth(true, usuario, null);
        }

        public static ResultadoAuth error(String mensaje) {
            return new ResultadoAuth(false, null, mensaje);
        }
    }

    private final CampoFrescoDbHelper dbHelper;

    public UsuarioDao(Context context) {
        this.dbHelper = CampoFrescoDbHelper.obtenerInstancia(context);
    }

    public ResultadoAuth registrar(String nombre, String correo, String password) {
        String nombreLimpio = SeguridadUtils.sanitizarTexto(nombre, 80);
        String correoNorm = SeguridadUtils.normalizarCorreo(correo);

        if (nombreLimpio.length() < 2) {
            return ResultadoAuth.error("Ingresa un nombre válido (mínimo 2 caracteres).");
        }
        if (!SeguridadUtils.esCorreoValido(correoNorm)) {
            return ResultadoAuth.error("Ingresa un correo electrónico válido.");
        }
        if (!SeguridadUtils.esPasswordValida(password)) {
            return ResultadoAuth.error("La contraseña debe tener al menos 6 caracteres, letras y números.");
        }

        if (existeCorreo(correoNorm)) {
            return ResultadoAuth.error("Ya existe una cuenta registrada con ese correo.");
        }

        String salt = SeguridadUtils.generarSalt();
        String hash = SeguridadUtils.hashPassword(password, salt);
        String fecha = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());

        ContentValues cv = new ContentValues();
        cv.put("nombre", nombreLimpio);
        cv.put("correo", correoNorm);
        cv.put("password_hash", hash);
        cv.put("password_salt", salt);
        cv.put("creado_en", fecha);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long nuevoId = db.insert(CampoFrescoDbHelper.TABLA_USUARIOS, null, cv);
        if (nuevoId <= 0) {
            return ResultadoAuth.error("No se pudo registrar la cuenta en la base de datos.");
        }
        return ResultadoAuth.exito(new Usuario(nuevoId, nombreLimpio, correoNorm, fecha));
    }

    public ResultadoAuth autenticar(String correo, String password) {
        String correoNorm = SeguridadUtils.normalizarCorreo(correo);
        if (!SeguridadUtils.esCorreoValido(correoNorm) || password == null || password.isEmpty()) {
            return ResultadoAuth.error("Correo o contraseña inválidos.");
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columnas = {"id", "nombre", "correo", "password_hash", "password_salt", "creado_en"};
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_USUARIOS,
                columnas,
                "correo = ?",
                new String[]{correoNorm},
                null,
                null,
                null
        )) {
            if (!c.moveToFirst()) {
                return ResultadoAuth.error("Correo o contraseña incorrectos.");
            }
            long id = c.getLong(0);
            String nombre = c.getString(1);
            String email = c.getString(2);
            String hash = c.getString(3);
            String salt = c.getString(4);
            String creadoEn = c.getString(5);

            if (!SeguridadUtils.verificarPassword(password, salt, hash)) {
                return ResultadoAuth.error("Correo o contraseña incorrectos.");
            }
            return ResultadoAuth.exito(new Usuario(id, nombre, email, creadoEn));
        }
    }

    public Usuario obtenerPorId(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columnas = {"id", "nombre", "correo", "creado_en"};
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_USUARIOS,
                columnas,
                "id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (!c.moveToFirst()) {
                return null;
            }
            return new Usuario(c.getLong(0), c.getString(1), c.getString(2), c.getString(3));
        }
    }

    public ResultadoAuth cambiarPassword(long usuarioId, String passwordActual, String passwordNueva) {
        if (usuarioId <= 0L) {
            return ResultadoAuth.error("Sesión inválida.");
        }
        if (!SeguridadUtils.esPasswordValida(passwordNueva)) {
            return ResultadoAuth.error("La nueva clave debe tener mínimo 6 caracteres, letras y números.");
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String hashActual;
        String saltActual;
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_USUARIOS,
                new String[]{"password_hash", "password_salt"},
                "id = ?",
                new String[]{String.valueOf(usuarioId)},
                null,
                null,
                null
        )) {
            if (!c.moveToFirst()) {
                return ResultadoAuth.error("Usuario no encontrado.");
            }
            hashActual = c.getString(0);
            saltActual = c.getString(1);
        }

        if (!SeguridadUtils.verificarPassword(passwordActual, saltActual, hashActual)) {
            return ResultadoAuth.error("La contraseña actual es incorrecta.");
        }

        String nuevoSalt = SeguridadUtils.generarSalt();
        String nuevoHash = SeguridadUtils.hashPassword(passwordNueva, nuevoSalt);
        ContentValues cv = new ContentValues();
        cv.put("password_hash", nuevoHash);
        cv.put("password_salt", nuevoSalt);
        int filas = db.update(
                CampoFrescoDbHelper.TABLA_USUARIOS,
                cv,
                "id = ?",
                new String[]{String.valueOf(usuarioId)}
        );
        if (filas <= 0) {
            return ResultadoAuth.error("No se pudo actualizar la contraseña.");
        }
        return ResultadoAuth.exito(obtenerPorId(usuarioId));
    }

    private boolean existeCorreo(String correoNorm) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_USUARIOS,
                new String[]{"id"},
                "correo = ?",
                new String[]{correoNorm},
                null,
                null,
                null
        )) {
            return c.moveToFirst();
        }
    }
}
