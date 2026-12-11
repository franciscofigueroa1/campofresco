package cl.francisco.campofresco.util;

import java.util.Locale;

/**
 * Validación de coordenadas GPS y cálculo de distancia geográfica (fórmula de Haversine).
 */
public final class UbicacionUtils {

    private static final double RADIO_TIERRA_KM = 6371.0;

    private UbicacionUtils() {
    }

    public static boolean esCoordenadaValida(double lat, double lng) {
        if (!Double.isFinite(lat) || !Double.isFinite(lng)) {
            return false;
        }
        return lat >= -90.0 && lat <= 90.0 && lng >= -180.0 && lng <= 180.0;
    }

    public static double calcularDistanciaKm(double lat1, double lng1, double lat2, double lng2) {
        if (!esCoordenadaValida(lat1, lng1) || !esCoordenadaValida(lat2, lng2)) {
            return 0.0;
        }
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2.0) * Math.sin(dLng / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return RADIO_TIERRA_KM * c;
    }

    public static String formatearDistancia(double km) {
        if (km < 0.05) {
            return "En el local (0 m)";
        }
        if (km < 1.0) {
            int metros = (int) Math.round(km * 1000.0);
            return metros + " m del local";
        }
        return String.format(Locale.US, "%.2f km del local", km);
    }

    public static String formatearCoordenadas(double lat, double lng) {
        return String.format(Locale.US, "%.5f, %.5f", lat, lng);
    }

    public static String estimarTiempoTraslado(double km) {
        if (km < 0.05) {
            return "Retiro directo en mostrador";
        }
        int minPie = Math.max(1, (int) Math.round((km / 4.8) * 60.0));
        int minAuto = Math.max(1, (int) Math.round((km / 25.0) * 60.0));
        return "~" + minPie + " min a pie | ~" + minAuto + " min en auto";
    }
}
