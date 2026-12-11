package cl.francisco.campofresco;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import cl.francisco.campofresco.security.SeguridadUtils;

/**
 * Pruebas unitarias del módulo de seguridad y validación de entradas.
 */
public class SeguridadUtilsTest {

    @Test
    public void hashConSaltVerificaCorrectamente() {
        String salt1 = SeguridadUtils.generarSalt();
        String salt2 = SeguridadUtils.generarSalt();
        assertNotEquals(salt1, salt2);

        String hash1 = SeguridadUtils.hashPassword("Campo2026", salt1);
        String hash2 = SeguridadUtils.hashPassword("Campo2026", salt2);
        assertNotEquals(hash1, hash2);

        assertTrue(SeguridadUtils.verificarPassword("Campo2026", salt1, hash1));
        assertFalse(SeguridadUtils.verificarPassword("otraClave1", salt1, hash1));
        assertFalse(SeguridadUtils.verificarPassword("Campo2026", salt2, hash1));
    }

    @Test
    public void validaCorreosYPasswords() {
        assertTrue(SeguridadUtils.esCorreoValido("cliente@campofresco.cl"));
        assertFalse(SeguridadUtils.esCorreoValido("correo_invalido"));
        assertFalse(SeguridadUtils.esCorreoValido(""));

        assertTrue(SeguridadUtils.esPasswordValida("Campo2026"));
        assertFalse(SeguridadUtils.esPasswordValida("123456"));
        assertFalse(SeguridadUtils.esPasswordValida("abcdef"));
        assertFalse(SeguridadUtils.esPasswordValida("ab1"));
    }

    @Test
    public void sanitizaTextoYRespetaLargoMaximo() {
        assertEquals("Hola Mundo", SeguridadUtils.sanitizarTexto("  Hola\u0000 Mundo  ", 20));
        assertEquals("12345", SeguridadUtils.sanitizarTexto("123456789", 5));
    }

    @Test
    public void evaluaFortalezaDePassword() {
        assertEquals(0, SeguridadUtils.evaluarFortalezaPassword(""));
        assertEquals(1, SeguridadUtils.evaluarFortalezaPassword("12345"));
        assertEquals(1, SeguridadUtils.evaluarFortalezaPassword("sololetas"));
        assertEquals(2, SeguridadUtils.evaluarFortalezaPassword("campo2026"));
        assertEquals(3, SeguridadUtils.evaluarFortalezaPassword("CampoFresco2026!"));
    }
}
