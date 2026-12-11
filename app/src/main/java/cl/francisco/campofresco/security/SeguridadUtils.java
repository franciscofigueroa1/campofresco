package cl.francisco.campofresco.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilidades de seguridad: cifrado de contraseñas con PBKDF2-HMAC-SHA256 y salt aleatorio,
 * comparación en tiempo constante y validación/sanitización de entradas de usuario.
 */
public final class SeguridadUtils {

    private static final int SALT_BYTES = 16;
    private static final int PBKDF2_ITERACIONES = 10000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final String ALGORITMO_PBKDF2 = "PBKDF2WithHmacSHA256";

    private static final Pattern PATRON_CORREO = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private SeguridadUtils() {
    }

    public static String generarSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String password, String saltBase64) {
        if (password == null || saltBase64 == null || saltBase64.isEmpty()) {
            throw new IllegalArgumentException("Password y salt son obligatorios");
        }
        byte[] salt = Base64.getDecoder().decode(saltBase64);
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                PBKDF2_ITERACIONES,
                KEY_LENGTH_BITS
        );
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO_PBKDF2);
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Error al cifrar contraseña con PBKDF2", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verificarPassword(String password, String saltBase64, String hashEsperado) {
        if (password == null || saltBase64 == null || hashEsperado == null) {
            return false;
        }
        try {
            String hashCalculado = hashPassword(password, saltBase64);
            byte[] esperadoBytes = hashEsperado.getBytes(StandardCharsets.UTF_8);
            byte[] calculadoBytes = hashCalculado.getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(esperadoBytes, calculadoBytes);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return false;
        }
    }

    public static String normalizarCorreo(String correo) {
        if (correo == null) {
            return "";
        }
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean esCorreoValido(String correo) {
        String normalizado = normalizarCorreo(correo);
        return !normalizado.isEmpty() && normalizado.length() <= 120 && PATRON_CORREO.matcher(normalizado).matches();
    }

    /**
     * Exige mínimo 6 caracteres con al menos una letra y un dígito.
     */
    public static boolean esPasswordValida(String password) {
        if (password == null || password.length() < 6 || password.length() > 72) {
            return false;
        }
        boolean tieneLetra = false;
        boolean tieneDigito = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                tieneLetra = true;
            } else if (Character.isDigit(c)) {
                tieneDigito = true;
            }
        }
        return tieneLetra && tieneDigito;
    }

    /**
     * Evalúa fortaleza de contraseña para retroalimentación visual al registrarse:
     * 0 = vacía, 1 = débil, 2 = media, 3 = fuerte.
     */
    public static int evaluarFortalezaPassword(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        boolean tieneMinus = false;
        boolean tieneMayus = false;
        boolean tieneDigito = false;
        boolean tieneSimbolo = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLowerCase(c)) {
                tieneMinus = true;
            } else if (Character.isUpperCase(c)) {
                tieneMayus = true;
            } else if (Character.isDigit(c)) {
                tieneDigito = true;
            } else {
                tieneSimbolo = true;
            }
        }
        int tipos = (tieneMinus ? 1 : 0) + (tieneMayus ? 1 : 0) + (tieneDigito ? 1 : 0) + (tieneSimbolo ? 1 : 0);
        if (password.length() < 6 || tipos < 2) {
            return 1;
        }
        if (password.length() >= 10 && tipos >= 3) {
            return 3;
        }
        return 2;
    }

    public static String sanitizarTexto(String entrada, int largoMaximo) {
        if (entrada == null) {
            return "";
        }
        String limpio = entrada.replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "").trim();
        if (limpio.length() > largoMaximo) {
            return limpio.substring(0, largoMaximo);
        }
        return limpio;
    }
}
