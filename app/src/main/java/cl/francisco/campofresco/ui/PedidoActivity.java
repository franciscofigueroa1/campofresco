package cl.francisco.campofresco.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.model.ItemPedido;
import cl.francisco.campofresco.model.Pedido;
import cl.francisco.campofresco.model.Producto;
import cl.francisco.campofresco.security.SeguridadUtils;
import cl.francisco.campofresco.security.SessionManager;
import cl.francisco.campofresco.service.PedidoExecutor;
import cl.francisco.campofresco.service.PedidoProcesoService;
import cl.francisco.campofresco.util.CuponUtils;
import cl.francisco.campofresco.util.UbicacionUtils;

/**
 * Pantalla de confirmación de pedido con cupones promocionales, boleta desglosada,
 * horario de retiro, ubicación GPS interactiva y guardado asíncrono en SQLite.
 */
public class PedidoActivity extends AppCompatActivity {

    public static final double LAT_LOCAL_DEFAULT = -36.8270;
    public static final double LNG_LOCAL_DEFAULT = -73.0503;
    public static final String DIRECCION_LOCAL_DEFAULT = "Local Verdulería Campo Fresco, Centro Concepción";

    private static final String[] HORARIOS_RETIRO = {
            "Hoy 12:00 - 14:00",
            "Hoy 14:00 - 17:00",
            "Hoy 17:00 - 19:30",
            "Mañana 09:00 - 12:00"
    };

    private CarritoManager carrito;
    private ProductoDao productoDao;
    private SessionManager sessionManager;
    private CarritoAdapter adapter;

    private TextView tvPedidoVacio;
    private EditText etCodigoCupon;
    private TextView tvEstadoCupon;
    private TextView tvDireccionRetiro;
    private TextView tvCoordenadasRetiro;
    private TextView tvBoletaSubtotal;
    private LinearLayout llFilaDescuentoCupon;
    private TextView tvLabelDescuentoCupon;
    private TextView tvBoletaDescuento;
    private TextView tvTotalFinal;
    private Spinner spHorarioRetiro;
    private TextInputEditText etNotas;
    private ProgressBar pbProcesando;
    private MaterialButton btnConfirmar;

    private double latitudSeleccionada = LAT_LOCAL_DEFAULT;
    private double longitudSeleccionada = LNG_LOCAL_DEFAULT;
    private String direccionSeleccionada = DIRECCION_LOCAL_DEFAULT;
    private String cuponActivoCodigo = "";
    private int descuentoCuponActual = 0;

    private final ActivityResultLauncher<Intent> mapaRetiroLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    double lat = result.getData().getDoubleExtra(MapaRetiroActivity.EXTRA_LATITUD, LAT_LOCAL_DEFAULT);
                    double lng = result.getData().getDoubleExtra(MapaRetiroActivity.EXTRA_LONGITUD, LNG_LOCAL_DEFAULT);
                    String dir = result.getData().getStringExtra(MapaRetiroActivity.EXTRA_DIRECCION);
                    if (UbicacionUtils.esCoordenadaValida(lat, lng)) {
                        actualizarUbicacionRetiro(lat, lng, dir);
                        Toast.makeText(this, "Punto de retiro GPS actualizado", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedido);
        UiInsetsHelper.aplicarInsets(findViewById(android.R.id.content));

        carrito = CarritoManager.obtenerInstancia();
        productoDao = new ProductoDao(this);
        sessionManager = new SessionManager(this);

        TextView tvBarraTitulo = findViewById(R.id.tvBarraTitulo);
        TextView tvBarraSubtitulo = findViewById(R.id.tvBarraSubtitulo);
        MaterialButton btnBarraAccion = findViewById(R.id.btnBarraAccion);
        tvBarraTitulo.setText(R.string.titulo_tu_pedido);
        tvBarraSubtitulo.setText("Revisa tus productos, cupón y retiro");
        btnBarraAccion.setText(R.string.btn_volver);
        btnBarraAccion.setIconResource(R.drawable.ic_back);
        btnBarraAccion.setOnClickListener(v -> finish());

        tvPedidoVacio = findViewById(R.id.tvPedidoVacio);
        etCodigoCupon = findViewById(R.id.etCodigoCupon);
        tvEstadoCupon = findViewById(R.id.tvEstadoCupon);
        tvDireccionRetiro = findViewById(R.id.tvDireccionRetiro);
        tvCoordenadasRetiro = findViewById(R.id.tvCoordenadasRetiro);
        tvBoletaSubtotal = findViewById(R.id.tvBoletaSubtotal);
        llFilaDescuentoCupon = findViewById(R.id.llFilaDescuentoCupon);
        tvLabelDescuentoCupon = findViewById(R.id.tvLabelDescuentoCupon);
        tvBoletaDescuento = findViewById(R.id.tvBoletaDescuento);
        tvTotalFinal = findViewById(R.id.tvTotalFinalPedido);
        spHorarioRetiro = findViewById(R.id.spHorarioRetiro);
        etNotas = findViewById(R.id.etNotasPedido);
        pbProcesando = findViewById(R.id.pbProcesandoPedido);
        btnConfirmar = findViewById(R.id.btnConfirmarPedido);

        ArrayAdapter<String> horarioAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                HORARIOS_RETIRO
        );
        horarioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spHorarioRetiro.setAdapter(horarioAdapter);

        RecyclerView rvItems = findViewById(R.id.rvItemsPedido);
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CarritoAdapter(new CarritoAdapter.OnCarritoAccionListener() {
            @Override
            public void onCambiarCantidad(ItemPedido item, int nuevaCantidad) {
                if (nuevaCantidad > 0) {
                    Producto p = productoDao.obtenerPorId(item.getProductoId());
                    if (p != null && nuevaCantidad > p.getStock()) {
                        Toast.makeText(PedidoActivity.this, "Stock máximo: " + p.getStock(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                carrito.actualizarCantidad(item.getProductoId(), nuevaCantidad);
                refrescarVista();
            }

            @Override
            public void onEliminar(ItemPedido item) {
                carrito.eliminar(item.getProductoId());
                refrescarVista();
            }
        });
        rvItems.setAdapter(adapter);

        MaterialButton btnAplicarCupon = findViewById(R.id.btnAplicarCupon);
        btnAplicarCupon.setOnClickListener(v -> aplicarCupon());

        MaterialButton btnAbrirMapa = findViewById(R.id.btnAbrirMapaRetiro);
        btnAbrirMapa.setOnClickListener(v -> {
            Intent intentMapa = new Intent(this, MapaRetiroActivity.class);
            intentMapa.putExtra(MapaRetiroActivity.EXTRA_LATITUD, latitudSeleccionada);
            intentMapa.putExtra(MapaRetiroActivity.EXTRA_LONGITUD, longitudSeleccionada);
            intentMapa.putExtra(MapaRetiroActivity.EXTRA_DIRECCION, direccionSeleccionada);
            mapaRetiroLauncher.launch(intentMapa);
        });

        btnConfirmar.setOnClickListener(v -> confirmarPedido());

        actualizarTextoUbicacion();
        refrescarVista();
    }

    private void aplicarCupon() {
        String codigo = etCodigoCupon.getText() == null ? "" : etCodigoCupon.getText().toString();
        CuponUtils.ResultadoCupon res = CuponUtils.evaluarCupon(codigo, carrito.obtenerMontoTotal());
        tvEstadoCupon.setVisibility(View.VISIBLE);
        tvEstadoCupon.setText(res.mensaje);
        tvEstadoCupon.setTextColor(ContextCompat.getColor(
                this,
                res.valido ? R.color.cf_green_primary : R.color.cf_error
        ));
        if (res.valido) {
            cuponActivoCodigo = res.codigo;
            descuentoCuponActual = res.descuentoClp;
        } else {
            cuponActivoCodigo = "";
            descuentoCuponActual = 0;
        }
        actualizarTotalesBoleta();
    }

    protected void actualizarUbicacionRetiro(double lat, double lng, String direccion) {
        this.latitudSeleccionada = lat;
        this.longitudSeleccionada = lng;
        this.direccionSeleccionada = SeguridadUtils.sanitizarTexto(direccion, 140);
        if (this.direccionSeleccionada.isEmpty()) {
            this.direccionSeleccionada = DIRECCION_LOCAL_DEFAULT;
        }
        actualizarTextoUbicacion();
    }

    private void actualizarTextoUbicacion() {
        tvDireccionRetiro.setText(direccionSeleccionada);
        double distanciaKm = UbicacionUtils.calcularDistanciaKm(
                LAT_LOCAL_DEFAULT,
                LNG_LOCAL_DEFAULT,
                latitudSeleccionada,
                longitudSeleccionada
        );
        tvCoordenadasRetiro.setText(
                "GPS: " + UbicacionUtils.formatearCoordenadas(latitudSeleccionada, longitudSeleccionada)
                        + " | " + UbicacionUtils.formatearDistancia(distanciaKm)
        );
    }

    private void refrescarVista() {
        List<ItemPedido> items = carrito.obtenerItems();
        adapter.actualizar(items);
        boolean vacio = items.isEmpty();
        tvPedidoVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        btnConfirmar.setEnabled(!vacio);

        if (!cuponActivoCodigo.isEmpty()) {
            CuponUtils.ResultadoCupon reeval = CuponUtils.evaluarCupon(cuponActivoCodigo, carrito.obtenerMontoTotal());
            if (reeval.valido) {
                descuentoCuponActual = reeval.descuentoClp;
            } else {
                cuponActivoCodigo = "";
                descuentoCuponActual = 0;
                tvEstadoCupon.setVisibility(View.VISIBLE);
                tvEstadoCupon.setTextColor(ContextCompat.getColor(this, R.color.cf_error));
                tvEstadoCupon.setText(reeval.mensaje);
            }
        }
        actualizarTotalesBoleta();
    }

    private void actualizarTotalesBoleta() {
        int subtotal = carrito.obtenerMontoTotal();
        int totalFinal = Math.max(0, subtotal - descuentoCuponActual);
        tvBoletaSubtotal.setText(FormatoUtils.formatearClp(subtotal));
        if (descuentoCuponActual > 0) {
            llFilaDescuentoCupon.setVisibility(View.VISIBLE);
            tvLabelDescuentoCupon.setText("Cupón " + cuponActivoCodigo);
            tvBoletaDescuento.setText("-" + FormatoUtils.formatearClp(descuentoCuponActual));
        } else {
            llFilaDescuentoCupon.setVisibility(View.GONE);
        }
        tvTotalFinal.setText("Total a pagar: " + FormatoUtils.formatearClp(totalFinal));
    }

    private void confirmarPedido() {
        if (carrito.estaVacio()) {
            Toast.makeText(this, "Agrega al menos un producto", Toast.LENGTH_SHORT).show();
            return;
        }

        long usuarioId = sessionManager.obtenerUsuarioId();
        if (usuarioId <= 0L) {
            Toast.makeText(this, "Sesión expirada. Vuelve a iniciar sesión.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String horario = String.valueOf(spHorarioRetiro.getSelectedItem());
        String notasUsuario = etNotas.getText() == null ? "" : SeguridadUtils.sanitizarTexto(etNotas.getText().toString(), 150);
        String notasFinal = notasUsuario;
        if (!cuponActivoCodigo.isEmpty() && descuentoCuponActual > 0) {
            String etiquetaCupon = "Cupón " + cuponActivoCodigo + " (-" + FormatoUtils.formatearClp(descuentoCuponActual) + ")";
            notasFinal = notasUsuario.isEmpty() ? etiquetaCupon : etiquetaCupon + " | " + notasUsuario;
        }

        int totalFinal = Math.max(0, carrito.obtenerMontoTotal() - descuentoCuponActual);
        String fecha = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());

        Pedido nuevoPedido = new Pedido(
                0L,
                usuarioId,
                fecha,
                horario,
                totalFinal,
                "Recibido",
                latitudSeleccionada,
                longitudSeleccionada,
                direccionSeleccionada,
                notasFinal
        );

        btnConfirmar.setEnabled(false);
        pbProcesando.setVisibility(View.VISIBLE);

        PedidoExecutor.guardarPedido(this, nuevoPedido, carrito.obtenerItems(), pedidoId -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            pbProcesando.setVisibility(View.GONE);

            if (pedidoId == -2L) {
                btnConfirmar.setEnabled(true);
                Toast.makeText(this, "Uno de los productos no tiene stock suficiente.", Toast.LENGTH_LONG).show();
                return;
            }
            if (pedidoId <= 0L) {
                btnConfirmar.setEnabled(true);
                Toast.makeText(this, "Error al guardar el pedido en SQLite.", Toast.LENGTH_LONG).show();
                return;
            }

            carrito.vaciar();

            Intent serviceIntent = new Intent(this, PedidoProcesoService.class);
            serviceIntent.putExtra(PedidoProcesoService.EXTRA_PEDIDO_ID, pedidoId);
            startService(serviceIntent);

            Toast.makeText(this, "Pedido #" + pedidoId + " registrado correctamente", Toast.LENGTH_SHORT).show();

            Intent historial = new Intent(this, HistorialPedidosActivity.class);
            historial.putExtra(HistorialPedidosActivity.EXTRA_PEDIDO_RECIENTE, pedidoId);
            startActivity(historial);
            finish();
        });
    }
}
