package cl.francisco.campofresco;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import cl.francisco.campofresco.util.UbicacionUtils;

/**
 * Pruebas unitarias de validación GPS y cálculo de distancia Haversine.
 */
public class UbicacionUtilsTest {

    @Test
    public void validaCoordenadasGeograficas() {
        assertTrue(UbicacionUtils.esCoordenadaValida(-36.8270, -73.0503));
        assertFalse(UbicacionUtils.esCoordenadaValida(95.0, -73.0503));
        assertFalse(UbicacionUtils.esCoordenadaValida(-36.8270, -200.0));
        assertFalse(UbicacionUtils.esCoordenadaValida(Double.NaN, -73.0));
    }

    @Test
    public void calculaDistanciaHaversineYFormato() {
        double misma = UbicacionUtils.calcularDistanciaKm(-36.8270, -73.0503, -36.8270, -73.0503);
        assertEquals(0.0, misma, 0.0001);
        assertEquals("En el local (0 m)", UbicacionUtils.formatearDistancia(misma));

        // Concepción centro a Talcahuano (~12 a 15 km aprox.)
        double km = UbicacionUtils.calcularDistanciaKm(-36.8270, -73.0503, -36.7249, -73.1168);
        assertTrue(km > 10.0 && km < 16.0);
        assertTrue(UbicacionUtils.formatearDistancia(km).contains("km del local"));

        assertEquals("450 m del local", UbicacionUtils.formatearDistancia(0.45));
    }
}
