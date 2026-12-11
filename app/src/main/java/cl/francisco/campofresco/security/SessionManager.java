package cl.francisco.campofresco.security;

import android.content.Context;
import android.content.SharedPreferences;

import cl.francisco.campofresco.model.Usuario;

/**
 * Administra la sesión local del cliente y el bloqueo temporal contra intentos fallidos repetidos.
 */
public class SessionManager {

    private static final String PREFS_NAME = "cf_sesion_segura";
    private static final String KEY_LOGUEADO = "sesion_activa";
    private static final String KEY_USER_ID = "usuario_id";
    private static final String KEY_USER_NOMBRE = "usuario_nombre";
    private static final String KEY_USER_CORREO = "usuario_correo";
    private static final String KEY_LOGIN_AT = "login_timestamp";

    private static final String KEY_INTENTOS_FALLIDOS = "intentos_fallidos";
    private static final String KEY_BLOQUEADO_HASTA = "bloqueado_hasta_ms";

    public static final int MAX_INTENTOS_FALLIDOS = 5;
    private static final long DURACION_BLOQUEO_MS = 30_000L;

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void iniciarSesion(Usuario usuario) {
        prefs.edit()
                .putBoolean(KEY_LOGUEADO, true)
                .putLong(KEY_USER_ID, usuario.getId())
                .putString(KEY_USER_NOMBRE, usuario.getNombre())
                .putString(KEY_USER_CORREO, usuario.getCorreo())
                .putLong(KEY_LOGIN_AT, System.currentTimeMillis())
                .putInt(KEY_INTENTOS_FALLIDOS, 0)
                .putLong(KEY_BLOQUEADO_HASTA, 0L)
                .apply();
    }

    public void cerrarSesion() {
        prefs.edit()
                .putBoolean(KEY_LOGUEADO, false)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_NOMBRE)
                .remove(KEY_USER_CORREO)
                .remove(KEY_LOGIN_AT)
                .apply();
    }

    public boolean estaLogueado() {
        return prefs.getBoolean(KEY_LOGUEADO, false) && prefs.getLong(KEY_USER_ID, -1L) > 0L;
    }

    public long obtenerUsuarioId() {
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    public String obtenerNombre() {
        return prefs.getString(KEY_USER_NOMBRE, "");
    }

    public String obtenerCorreo() {
        return prefs.getString(KEY_USER_CORREO, "");
    }

    public int registrarIntentoFallido() {
        int intentos = prefs.getInt(KEY_INTENTOS_FALLIDOS, 0) + 1;
        SharedPreferences.Editor editor = prefs.edit().putInt(KEY_INTENTOS_FALLIDOS, intentos);
        if (intentos >= MAX_INTENTOS_FALLIDOS) {
            editor.putLong(KEY_BLOQUEADO_HASTA, System.currentTimeMillis() + DURACION_BLOQUEO_MS);
            editor.putInt(KEY_INTENTOS_FALLIDOS, 0);
        }
        editor.apply();
        return intentos;
    }

    public void reiniciarIntentosFallidos() {
        prefs.edit()
                .putInt(KEY_INTENTOS_FALLIDOS, 0)
                .putLong(KEY_BLOQUEADO_HASTA, 0L)
                .apply();
    }

    public long segundosBloqueoRestantes() {
        long bloqueadoHasta = prefs.getLong(KEY_BLOQUEADO_HASTA, 0L);
        long restanteMs = bloqueadoHasta - System.currentTimeMillis();
        if (restanteMs <= 0L) {
            return 0L;
        }
        return (restanteMs + 999L) / 1000L;
    }
}
