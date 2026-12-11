package cl.francisco.campofresco.sensor;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Controlador del acelerómetro del dispositivo.
 * Calcula la fuerza G en tiempo real, detecta agitación para refrescar ofertas
 * y maneja de forma segura equipos que no cuenten con el sensor.
 */
public class AcelerometroHelper implements SensorEventListener {

    public interface OnAcelerometroListener {
        void onLectura(float x, float y, float z, float fuerzaG);
        void onAgitacionDetectada();
    }

    public static final float UMBRAL_AGITACION_G = 2.15f;
    private static final long COOLDOWN_AGITACION_MS = 1500L;
    private static final long INTERVALO_UI_MS = 250L;

    private final SensorManager sensorManager;
    private final Sensor acelerometro;
    private final OnAcelerometroListener listener;

    private boolean activo = false;
    private long ultimaAgitacionMs = 0L;
    private long ultimaLecturaUiMs = 0L;

    public AcelerometroHelper(Context context, OnAcelerometroListener listener) {
        this.sensorManager = (SensorManager) context.getApplicationContext().getSystemService(Context.SENSOR_SERVICE);
        this.acelerometro = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
        this.listener = listener;
    }

    public boolean estaDisponible() {
        return acelerometro != null;
    }

    public void iniciar() {
        if (!estaDisponible() || activo) {
            return;
        }
        sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        activo = true;
    }

    public void detener() {
        if (!activo || sensorManager == null) {
            return;
        }
        sensorManager.unregisterListener(this);
        activo = false;
    }

    public static float calcularFuerzaG(float x, float y, float z) {
        float gX = x / SensorManager.GRAVITY_EARTH;
        float gY = y / SensorManager.GRAVITY_EARTH;
        float gZ = z / SensorManager.GRAVITY_EARTH;
        return (float) Math.sqrt(gX * gX + gY * gY + gZ * gZ);
    }

    public static boolean esAgitacion(float fuerzaG) {
        return fuerzaG >= UMBRAL_AGITACION_G;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null || event.sensor == null || event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        float fuerzaG = calcularFuerzaG(x, y, z);
        long ahora = System.currentTimeMillis();

        if (listener != null && (ahora - ultimaLecturaUiMs) >= INTERVALO_UI_MS) {
            ultimaLecturaUiMs = ahora;
            listener.onLectura(x, y, z, fuerzaG);
        }

        if (esAgitacion(fuerzaG) && (ahora - ultimaAgitacionMs) >= COOLDOWN_AGITACION_MS) {
            ultimaAgitacionMs = ahora;
            if (listener != null) {
                listener.onAgitacionDetectada();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No requiere acción adicional para lectura de aceleración general.
    }
}
