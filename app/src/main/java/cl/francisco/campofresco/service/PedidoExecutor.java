package cl.francisco.campofresco.service;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cl.francisco.campofresco.data.PedidoDao;
import cl.francisco.campofresco.model.ItemPedido;
import cl.francisco.campofresco.model.Pedido;

/**
 * Ejecutor de procesos en segundo plano para operaciones de pedidos sobre SQLite.
 * Evita bloquear el hilo principal de interfaz y devuelve los resultados en el Main Looper.
 */
public final class PedidoExecutor {

    public interface CallbackGuardar {
        void onResultado(long pedidoId);
    }

    public interface CallbackHistorial {
        void onHistorialCargado(List<PedidoConDetalle> pedidos);
    }

    public static class PedidoConDetalle {
        public final Pedido pedido;
        public final List<ItemPedido> detalles;

        public PedidoConDetalle(Pedido pedido, List<ItemPedido> detalles) {
            this.pedido = pedido;
            this.detalles = detalles;
        }
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private PedidoExecutor() {
    }

    public static void guardarPedido(
            Context context,
            Pedido pedido,
            List<ItemPedido> items,
            CallbackGuardar callback
    ) {
        final Context appCtx = context.getApplicationContext();
        final List<ItemPedido> copiaItems = new ArrayList<>(items);
        EXECUTOR.execute(() -> {
            PedidoDao dao = new PedidoDao(appCtx);
            long resultado = dao.crearPedidoConDetalle(pedido, copiaItems);
            MAIN_HANDLER.post(() -> {
                if (callback != null) {
                    callback.onResultado(resultado);
                }
            });
        });
    }

    public static void cargarHistorial(
            Context context,
            long usuarioId,
            CallbackHistorial callback
    ) {
        final Context appCtx = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            PedidoDao dao = new PedidoDao(appCtx);
            List<Pedido> pedidos = dao.listarPorUsuario(usuarioId);
            List<PedidoConDetalle> salida = new ArrayList<>(pedidos.size());
            for (Pedido p : pedidos) {
                salida.add(new PedidoConDetalle(p, dao.obtenerDetalles(p.getId())));
            }
            MAIN_HANDLER.post(() -> {
                if (callback != null) {
                    callback.onHistorialCargado(salida);
                }
            });
        });
    }
}
