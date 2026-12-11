package cl.francisco.campofresco;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import cl.francisco.campofresco.sensor.AcelerometroHelper;

/**
 * Pruebas unitarias de cálculo de fuerza G y umbral de agitación del acelerómetro.
 */
public class SensorProcesoTest {

    @Test
    public void reposoNoDisparaAgitacion() {
        float gReposo = AcelerometroHelper.calcularFuerzaG(0f, 0f, 9.81f);
        assertTrue(gReposo > 0.9f && gReposo < 1.1f);
        assertFalse(AcelerometroHelper.esAgitacion(gReposo));
    }

    @Test
    public void sacudidaFuerteDisparaAgitacion() {
        float gFuerte = AcelerometroHelper.calcularFuerzaG(18f, 15f, 10f);
        assertTrue(gFuerte >= AcelerometroHelper.UMBRAL_AGITACION_G);
        assertTrue(AcelerometroHelper.esAgitacion(gFuerte));
    }
}
