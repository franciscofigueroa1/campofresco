package cl.francisco.campofresco.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import cl.francisco.campofresco.data.PedidoDao;

/**
 * Servicio local en segundo plano que programa el avance de estados de los pedidos confirmados
 * sin bloquear hilos y soporta múltiples pedidos simultáneos mediante ScheduledExecutorService.
 */
public class PedidoProcesoService extends Service {

    public static final String ACTION_ESTADO_PEDIDO = "cl.francisco.campofresco.ACTION_ESTADO_PEDIDO";
    public static final String EXTRA_PEDIDO_ID = "extra_pedido_id";
    public static final String EXTRA_NUEVO_ESTADO = "extra_nuevo_estado";

    private ScheduledExecutorService scheduler;
    private final AtomicInteger tareasPendientes = new AtomicInteger(0);

    @Override
    public void onCreate() {
        super.onCreate();
        scheduler = Executors.newScheduledThreadPool(2);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            intentarDetenerServicio();
            return START_NOT_STICKY;
        }

        final long pedidoId = intent.getLongExtra(EXTRA_PEDIDO_ID, -1L);
        if (pedidoId <= 0L) {
            intentarDetenerServicio();
            return START_NOT_STICKY;
        }

        tareasPendientes.incrementAndGet();

        scheduler.schedule(() -> {
            PedidoDao pedidoDao = new PedidoDao(getApplicationContext());
            pedidoDao.actualizarEstado(pedidoId, "En preparación");
            emitirBroadcastEstado(pedidoId, "En preparación");
        }, 2, TimeUnit.SECONDS);

        scheduler.schedule(() -> {
            try {
                PedidoDao pedidoDao = new PedidoDao(getApplicationContext());
                pedidoDao.actualizarEstado(pedidoId, "Listo para retiro");
                emitirBroadcastEstado(pedidoId, "Listo para retiro");
            } finally {
                if (tareasPendientes.decrementAndGet() <= 0) {
                    stopSelf();
                }
            }
        }, 5500, TimeUnit.MILLISECONDS);

        return START_NOT_STICKY;
    }

    private void intentarDetenerServicio() {
        if (tareasPendientes.get() <= 0) {
            stopSelf();
        }
    }

    private void emitirBroadcastEstado(long pedidoId, String estado) {
        Intent aviso = new Intent(ACTION_ESTADO_PEDIDO);
        aviso.setPackage(getPackageName());
        aviso.putExtra(EXTRA_PEDIDO_ID, pedidoId);
        aviso.putExtra(EXTRA_NUEVO_ESTADO, estado);
        sendBroadcast(aviso);
    }

    @Override
    public void onDestroy() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
