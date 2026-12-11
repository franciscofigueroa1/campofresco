package cl.francisco.campofresco.util;

import java.util.Locale;

/**
 * Validación y cálculo de cupones promocionales de Campo Fresco.
 */
public final class CuponUtils {

    public static class ResultadoCupon {
        public final boolean valido;
        public final String codigo;
        public final int descuentoClp;
        public final String mensaje;

        private ResultadoCupon(boolean valido, String codigo, int descuentoClp, String mensaje) {
            this.valido = valido;
            this.codigo = codigo;
            this.descuentoClp = descuentoClp;
            this.mensaje = mensaje;
        }
    }

    private CuponUtils() {
    }

    public static ResultadoCupon evaluarCupon(String codigoEntrada, int subtotalClp) {
        if (subtotalClp <= 0) {
            return new ResultadoCupon(false, "", 0, "Agrega productos antes de aplicar un cupón.");
        }
        String code = codigoEntrada == null ? "" : codigoEntrada.trim().toUpperCase(Locale.ROOT);
        if (code.isEmpty()) {
            return new ResultadoCupon(false, "", 0, "Ingresa un código de cupón.");
        }

        switch (code) {
            case "CAMPO10": {
                int desc = Math.min(subtotalClp, Math.round(subtotalClp * 0.10f));
                return new ResultadoCupon(true, code, desc, "Cupón CAMPO10 aplicado (10% de descuento).");
            }
            case "FRESCO15": {
                if (subtotalClp < 5000) {
                    return new ResultadoCupon(false, code, 0, "FRESCO15 requiere una compra mínima de $5.000.");
                }
                int desc = Math.min(subtotalClp, Math.round(subtotalClp * 0.15f));
                return new ResultadoCupon(true, code, desc, "Cupón FRESCO15 aplicado (15% de descuento).");
            }
            case "COSECHA500": {
                if (subtotalClp < 2500) {
                    return new ResultadoCupon(false, code, 0, "COSECHA500 requiere una compra mínima de $2.500.");
                }
                int desc = Math.min(subtotalClp, 500);
                return new ResultadoCupon(true, code, desc, "Cupón COSECHA500 aplicado ($500 de descuento).");
            }
            default:
                return new ResultadoCupon(false, code, 0, "Código no reconocido. Prueba CAMPO10 o FRESCO15.");
        }
    }
}
