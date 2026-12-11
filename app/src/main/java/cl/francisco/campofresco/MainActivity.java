package cl.francisco.campofresco;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.model.Producto;
import cl.francisco.campofresco.security.SessionManager;
import cl.francisco.campofresco.sensor.AcelerometroHelper;
import cl.francisco.campofresco.ui.DetalleProductoActivity;
import cl.francisco.campofresco.ui.FormatoUtils;
import cl.francisco.campofresco.ui.HistorialPedidosActivity;
import cl.francisco.campofresco.ui.LoginActivity;
import cl.francisco.campofresco.ui.PedidoActivity;
import cl.francisco.campofresco.ui.ProductoAdapter;
import cl.francisco.campofresco.ui.UiInsetsHelper;

/**
 * Pantalla principal del catálogo de Campo Fresco.
 * Integra buscador, Spinner por categoría, TableLayout de ofertas, RecyclerView con CardView
 * y módulos UI reutilizables de encabezado y resumen del pedido.
 */
public class MainActivity extends AppCompatActivity {

    private static final String[] CATEGORIAS = {
            "Todos", "Ofertas", "Frutas", "Verduras", "Tubérculos"
    };

    private SessionManager sessionManager;
    private ProductoDao productoDao;
    private CarritoManager carrito;
    private AcelerometroHelper acelerometroHelper;

    private ProductoAdapter productoAdapter;
    private Spinner spCategoria;
    private EditText etBuscar;
    private TableLayout tablaOfertas;
    private TextView tvSensorEstado;
    private TextView tvContadorResultados;
    private TextView tvSinResultados;
    private TextView tvCarritoCantidad;
    private TextView tvCarritoTotal;
    private CardView cardResumenCarrito;

    private String categoriaActiva = "Todos";
    private String textoBusqueda = "";

    private final ActivityResultLauncher<Intent> detalleLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    long productoId = result.getData().getLongExtra(DetalleProductoActivity.EXTRA_PRODUCTO_ID, -1L);
                    int cantidad = result.getData().getIntExtra(DetalleProductoActivity.EXTRA_CANTIDAD, 1);
                    Producto p = productoDao.obtenerPorId(productoId);
                    if (p != null) {
                        int agregados = carrito.agregar(p, cantidad);
                        actualizarResumenCarrito();
                        productoAdapter.notifyDataSetChanged();
                        if (agregados > 0) {
                            Toast.makeText(
                                    this,
                                    "Agregado: " + agregados + " x " + p.getNombre(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Stock máximo alcanzado para " + p.getNombre(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.estaLogueado()) {
            volverALogin();
            return;
        }

        setContentView(R.layout.activity_main);
        UiInsetsHelper.aplicarInsets(findViewById(android.R.id.content));
        productoDao = new ProductoDao(this);
        carrito = CarritoManager.obtenerInstancia();

        configurarBarraSuperior();
        inicializarControles();
        inicializarSensor();
        cargarTablaOfertas();
        recargarCatalogo();
        actualizarResumenCarrito();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometroHelper != null) {
            acelerometroHelper.iniciar();
        }
        if (productoDao != null) {
            cargarTablaOfertas();
            recargarCatalogo();
            actualizarResumenCarrito();
        }
    }

    @Override
    protected void onPause() {
        if (acelerometroHelper != null) {
            acelerometroHelper.detener();
        }
        super.onPause();
    }

    private void configurarBarraSuperior() {
        String nombreUsuario = getIntent().getStringExtra(LoginActivity.EXTRA_USUARIO_NOMBRE);
        if (nombreUsuario == null || nombreUsuario.isEmpty()) {
            nombreUsuario = sessionManager.obtenerNombre();
        }

        TextView tvBarraTitulo = findViewById(R.id.tvBarraTitulo);
        TextView tvBarraSubtitulo = findViewById(R.id.tvBarraSubtitulo);
        MaterialButton btnBarraAccion = findViewById(R.id.btnBarraAccion);

        tvBarraTitulo.setText(R.string.app_name);
        tvBarraSubtitulo.setText("Cliente: " + nombreUsuario);
        btnBarraAccion.setText(R.string.btn_salir);
        btnBarraAccion.setOnClickListener(v -> {
            carrito.vaciar();
            sessionManager.cerrarSesion();
            volverALogin();
        });
    }

    private void inicializarControles() {
        etBuscar = findViewById(R.id.etBuscarProducto);
        spCategoria = findViewById(R.id.spCategoria);
        tablaOfertas = findViewById(R.id.tablaOfertas);
        tvSensorEstado = findViewById(R.id.tvSensorEstado);
        tvContadorResultados = findViewById(R.id.tvContadorResultados);
        tvSinResultados = findViewById(R.id.tvSinResultados);
        tvCarritoCantidad = findViewById(R.id.tvCarritoResumenCantidad);
        tvCarritoTotal = findViewById(R.id.tvCarritoResumenTotal);
        cardResumenCarrito = findViewById(R.id.cardResumenCarrito);

        RecyclerView rvProductos = findViewById(R.id.rvProductos);
        rvProductos.setLayoutManager(new LinearLayoutManager(this));
        productoAdapter = new ProductoAdapter(new ProductoAdapter.OnProductoListener() {
            @Override
            public void onVerDetalle(Producto producto) {
                Intent intent = new Intent(MainActivity.this, DetalleProductoActivity.class);
                intent.putExtra(DetalleProductoActivity.EXTRA_PRODUCTO_ID, producto.getId());
                detalleLauncher.launch(intent);
            }

            @Override
            public void onAgregarRapido(Producto producto) {
                int agregados = carrito.agregar(producto, 1);
                actualizarResumenCarrito();
                productoAdapter.notifyDataSetChanged();
                if (agregados > 0) {
                    Toast.makeText(
                            MainActivity.this,
                            "+1 " + producto.getNombre() + " agregado al pedido",
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            MainActivity.this,
                            "Stock máximo alcanzado para " + producto.getNombre(),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });
        rvProductos.setAdapter(productoAdapter);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                CATEGORIAS
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(spinnerAdapter);
        spCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                categoriaActiva = CATEGORIAS[position];
                recargarCatalogo();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBusqueda = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                recargarCatalogo();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        MaterialButton btnSoloOfertas = findViewById(R.id.btnSoloOfertas);
        btnSoloOfertas.setOnClickListener(v -> spCategoria.setSelection(1));

        MaterialButton btnHistorial = findViewById(R.id.btnHistorialPedidos);
        btnHistorial.setOnClickListener(v ->
                startActivity(new Intent(this, HistorialPedidosActivity.class))
        );

        MaterialButton btnVerPedido = findViewById(R.id.btnVerPedido);
        btnVerPedido.setOnClickListener(v -> {
            if (carrito.estaVacio()) {
                Toast.makeText(this, "Agrega al menos un producto para armar tu pedido", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, PedidoActivity.class));
            }
        });
    }

    private void inicializarSensor() {
        acelerometroHelper = new AcelerometroHelper(this, new AcelerometroHelper.OnAcelerometroListener() {
            @Override
            public void onLectura(float x, float y, float z, float fuerzaG) {
                tvSensorEstado.setText(String.format(
                        Locale.US,
                        "Activo | X: %.1f  Y: %.1f  Z: %.1f  (%.2f G) | Agita para ver ofertas",
                        x, y, z, fuerzaG
                ));
            }

            @Override
            public void onAgitacionDetectada() {
                spCategoria.setSelection(1);
                cargarTablaOfertas();
                recargarCatalogo();
                Toast.makeText(
                        MainActivity.this,
                        "Agitación detectada: ofertas de Campo Fresco actualizadas",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        if (!acelerometroHelper.estaDisponible()) {
            tvSensorEstado.setText(R.string.sensor_no_disponible);
        }
    }

    private void cargarTablaOfertas() {
        tablaOfertas.removeAllViews();

        TableRow header = new TableRow(this);
        header.setBackgroundColor(ContextCompat.getColor(this, R.color.cf_green_light));
        header.setPadding(8, 8, 8, 8);
        header.addView(crearCelda("Producto", true, Gravity.START, R.color.cf_green_dark));
        header.addView(crearCelda("Normal", true, Gravity.END, R.color.cf_green_dark));
        header.addView(crearCelda("Oferta", true, Gravity.END, R.color.cf_green_dark));
        header.addView(crearCelda("Dcto", true, Gravity.END, R.color.cf_green_dark));
        tablaOfertas.addView(header);

        List<Producto> ofertas = productoDao.listarOfertas();
        int limite = Math.min(4, ofertas.size());
        for (int i = 0; i < limite; i++) {
            Producto p = ofertas.get(i);
            TableRow fila = new TableRow(this);
            fila.setPadding(8, 7, 8, 7);
            if (i % 2 == 1) {
                fila.setBackgroundColor(ContextCompat.getColor(this, R.color.cf_green_row_alt));
            }
            fila.setOnClickListener(v -> {
                Intent intent = new Intent(this, DetalleProductoActivity.class);
                intent.putExtra(DetalleProductoActivity.EXTRA_PRODUCTO_ID, p.getId());
                detalleLauncher.launch(intent);
            });
            fila.addView(crearCelda(p.getNombre(), false, Gravity.START, R.color.cf_text_primary));
            fila.addView(crearCelda(FormatoUtils.formatearClp(p.getPrecioNormal()), false, Gravity.END, R.color.cf_text_secondary));
            fila.addView(crearCelda(FormatoUtils.formatearClp(p.getPrecioVigente()), true, Gravity.END, R.color.cf_green_dark));
            fila.addView(crearCelda("-" + p.getPorcentajeDescuento() + "%", true, Gravity.END, R.color.cf_accent_orange));
            tablaOfertas.addView(fila);
        }
    }

    private TextView crearCelda(String texto, boolean negrita, int gravity, int colorRes) {
        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setGravity(gravity);
        tv.setTextSize(12f);
        tv.setPadding(6, 2, 6, 2);
        tv.setTextColor(ContextCompat.getColor(this, colorRes));
        if (negrita) {
            tv.setTypeface(null, Typeface.BOLD);
        }
        return tv;
    }

    private void recargarCatalogo() {
        List<Producto> base = productoDao.listarPorCategoria(categoriaActiva);
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : base) {
            if (textoBusqueda.isEmpty()
                    || p.getNombre().toLowerCase(Locale.ROOT).contains(textoBusqueda)
                    || p.getDescripcion().toLowerCase(Locale.ROOT).contains(textoBusqueda)
                    || p.getCategoria().toLowerCase(Locale.ROOT).contains(textoBusqueda)) {
                filtrados.add(p);
            }
        }
        productoAdapter.actualizarLista(filtrados);
        tvContadorResultados.setText(filtrados.size() + " productos");
        tvSinResultados.setVisibility(filtrados.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void actualizarResumenCarrito() {
        int cantidad = carrito.obtenerCantidadTotal();
        int total = carrito.obtenerMontoTotal();
        String etiqueta = cantidad == 1 ? "1 producto en tu pedido" : cantidad + " productos en tu pedido";
        tvCarritoCantidad.setText(etiqueta);
        tvCarritoTotal.setText("Total: " + FormatoUtils.formatearClp(total));
        int bgColor = cantidad > 0 ? R.color.cf_green_dark : R.color.cf_cart_empty;
        cardResumenCarrito.setCardBackgroundColor(ContextCompat.getColor(this, bgColor));
    }

    private void volverALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
