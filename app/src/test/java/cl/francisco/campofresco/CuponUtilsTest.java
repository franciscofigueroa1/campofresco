package cl.francisco.campofresco;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import cl.francisco.campofresco.util.CuponUtils;
import cl.francisco.campofresco.util.UbicacionUtils;

/**
 * Pruebas unitarias de cupones promocionales y tiempos de traslado GPS.
 */
public class CuponUtilsTest {

    @Test
    public void aplicaCuponesYValidaMinimos() {
        CuponUtils.ResultadoCupon r1 = CuponUtils.evaluarCupon("campo10", 4000);
        assertTrue(r1.valido);
        assertEquals(400, r1.descuentoClp);

        CuponUtils.ResultadoCupon r2 = CuponUtils.evaluarCupon("FRESCO15", 4000);
        assertFalse(r2.valido);
        assertEquals(0, r2.descuentoClp);

        CuponUtils.ResultadoCupon r3 = CuponUtils.evaluarCupon("FRESCO15", 10000);
        assertTrue(r3.valido);
        assertEquals(1500, r3.descuentoClp);

        CuponUtils.ResultadoCupon r4 = CuponUtils.evaluarCupon("COSECHA500", 3000);
        assertTrue(r4.valido);
        assertEquals(500, r4.descuentoClp);

        CuponUtils.ResultadoCupon invalido = CuponUtils.evaluarCupon("NOEXISTE", 8000);
        assertFalse(invalido.valido);
    }

    @Test
    public void estimaTiempoTrasladoCorrectamente() {
        assertEquals("Retiro directo en mostrador", UbicacionUtils.estimarTiempoTraslado(0.01));
        String texto = UbicacionUtils.estimarTiempoTraslado(1.2);
        assertTrue(texto.contains("min a pie"));
        assertTrue(texto.contains("min en auto"));
    }
}
