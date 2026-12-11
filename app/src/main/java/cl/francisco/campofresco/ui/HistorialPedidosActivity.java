package cl.francisco.campofresco.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.model.ItemPedido;
import cl.francisco.campofresco.model.Producto;
import cl.francisco.campofresco.security.SessionManager;
import cl.francisco.campofresco.service.PedidoExecutor;
import cl.francisco.campofresco.service.PedidoProcesoService;

/**
 * Pantalla de historial de pedidos almacenados en SQLite.
 * Escucha actualizaciones internas de PedidoProcesoService para refrescar el estado en vivo.
 */
public class HistorialPedidosActivity extends AppCompatActivity {

    public static final String EXTRA_PEDIDO_RECIENTE = "extra_pedido_reciente";

    private SessionManager sessionManager;
    private HistorialAdapter adapter;
    private TextView tvBannerProceso;
    private TextView tvVacio;

    private final BroadcastReceiver estadoReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !PedidoProcesoService.ACTION_ESTADO_PEDIDO.equals(intent.getAction())) {
                return;
            }
            long pedidoId = intent.getLongExtra(PedidoProcesoService.EXTRA_PEDIDO_ID, -1L);
            String estado = intent.getStringExtra(PedidoProcesoService.EXTRA_NUEVO_ESTADO);
            if (pedidoId > 0L && estado != null) {
                tvBannerProceso.setVisibility(View.VISIBLE);
                tvBannerProceso.setText("Proceso en segundo plano: Pedido #" + pedidoId + " pasó a '" + estado + "'");
                cargarHistorial();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_pedidos);
        UiInsetsHelper.aplicarInsets(findViewById(android.R.id.content));

        sessionManager = new SessionManager(this);

        TextView tvBarraTitulo = findViewById(R.id.tvBarraTitulo);
        TextView tvBarraSubtitulo = findViewById(R.id.tvBarraSubtitulo);
        MaterialButton btnBarraAccion = findViewById(R.id.btnBarraAccion);
        tvBarraTitulo.setText(R.string.titulo_mis_pedidos);
        tvBarraSubtitulo.setText("Historial guardado en base de datos local");
        btnBarraAccion.setText(R.string.btn_volver);
        btnBarraAccion.setIconResource(R.drawable.ic_back);
        btnBarraAccion.setOnClickListener(v -> finish());

        tvBannerProceso = findViewById(R.id.tvBannerProceso);
        tvVacio = findViewById(R.id.tvHistorialVacio);

        RecyclerView rvHistorial = findViewById(R.id.rvHistorialPedidos);
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistorialAdapter(this::repetirPedidoEnCarrito);
        rvHistorial.setAdapter(adapter);

        long reciente = getIntent().getLongExtra(EXTRA_PEDIDO_RECIENTE, -1L);
        if (reciente > 0L) {
            tvBannerProceso.setVisibility(View.VISIBLE);
            tvBannerProceso.setText("Pedido #" + reciente + " enviado al proceso de preparación...");
        }

        cargarHistorial();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarHistorial();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(PedidoProcesoService.ACTION_ESTADO_PEDIDO);
        ContextCompat.registerReceiver(this, estadoReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        try {
            unregisterReceiver(estadoReceiver);
        } catch (IllegalArgumentException ignored) {
            // Ya fue desregistrado.
        }
        super.onStop();
    }

    private void cargarHistorial() {
        long usuarioId = sessionManager.obtenerUsuarioId();
        if (usuarioId <= 0L) {
            tvVacio.setVisibility(View.VISIBLE);
            return;
        }
        PedidoExecutor.cargarHistorial(this, usuarioId, lista -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            adapter.actualizar(lista);
            tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void repetirPedidoEnCarrito(PedidoExecutor.PedidoConDetalle registro) {
        ProductoDao productoDao = new ProductoDao(this);
        CarritoManager carrito = CarritoManager.obtenerInstancia();
        int unidadesAgregadas = 0;
        for (ItemPedido item : registro.detalles) {
            Producto p = productoDao.obtenerPorId(item.getProductoId());
            if (p != null && p.getStock() > 0) {
                unidadesAgregadas += carrito.agregar(p, item.getCantidad());
            }
        }
        if (unidadesAgregadas <= 0) {
            Toast.makeText(this, "No hay stock disponible para repetir este pedido", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Pedido cargado al carrito (" + unidadesAgregadas + " unidades)", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, PedidoActivity.class));
    }
}
