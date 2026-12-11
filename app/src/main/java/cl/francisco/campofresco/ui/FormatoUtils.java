package cl.francisco.campofresco.ui;

import android.content.Context;

import java.text.NumberFormat;
import java.util.Locale;

import cl.francisco.campofresco.R;

/**
 * Utilidades de formato de moneda chilena y resolución segura de imágenes de productos.
 */
public final class FormatoUtils {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private FormatoUtils() {
    }

    public static String formatearClp(int monto) {
        NumberFormat nf = NumberFormat.getIntegerInstance(LOCALE_CL);
        return "$" + nf.format(monto);
    }

    public static int resolverImagenProducto(Context context, String nombreRecurso) {
        if (nombreRecurso == null || nombreRecurso.trim().isEmpty()) {
            return R.drawable.ic_launcher_foreground;
        }
        int id = context.getResources().getIdentifier(
                nombreRecurso.trim(),
                "drawable",
                context.getPackageName()
        );
        return id != 0 ? id : R.drawable.ic_launcher_foreground;
    }
}
