package cl.francisco.campofresco.ui;

import android.content.Context;

import java.text.NumberFormat;
import java.util.Locale;

import cl.francisco.campofresco.R;

/**
 * Utilidades de formato de moneda chilena y resolución segura en tiempo de compilación
 * de las imágenes de productos (evita reflexión getIdentifier y protege ante shrinkResources).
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
        if (nombreRecurso == null) {
            return R.drawable.ic_launcher_foreground;
        }
        switch (nombreRecurso.trim()) {
            case "img_palta":
                return R.drawable.img_palta;
            case "img_tomate":
                return R.drawable.img_tomate;
            case "img_lechuga":
                return R.drawable.img_lechuga;
            case "img_frutilla":
                return R.drawable.img_frutilla;
            case "img_manzana":
                return R.drawable.img_manzana;
            case "img_papa":
                return R.drawable.img_papa;
            case "img_zanahoria":
                return R.drawable.img_zanahoria;
            case "img_limon":
                return R.drawable.img_limon;
            case "img_zapallo":
                return R.drawable.img_zapallo;
            case "img_cebolla":
                return R.drawable.img_cebolla;
            default:
                return R.drawable.ic_launcher_foreground;
        }
    }
}
