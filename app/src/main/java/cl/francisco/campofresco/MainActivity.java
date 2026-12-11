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
import android.widget.LinearLayout;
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
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.data.FavoritoDao;
import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.model.Producto;
import cl.francisco.campofresco.security.SessionManager;
import cl.francisco.campofresco.sensor.AcelerometroHelper;
import cl.francisco.campofresco.ui.DetalleProductoActivity;
import cl.francisco.campofresco.ui.FormatoUtils;
import cl.francisco.campofresco.ui.HistorialPedidosActivity;
import cl.francisco.campofresco.ui.LoginActivity;
import cl.francisco.campofresco.ui.PedidoActivity;
import cl.francisco.campofresco.ui.PerfilActivity;
import cl.francisco.campofresco.ui.ProductoAdapter;
import cl.francisco.campofresco.ui.UiInsetsHelper;

/**
 * Pantalla principal del catálogo de Campo Fresco.
 * Integra banner rotativo Cosecha de Hoy, chips por categoría y favoritos, Spinner de ordenamiento,
 * buscador en vivo, sensor acelerómetro, TableLayout de ofertas y RecyclerView con control inline.
 */
public class MainActivity extends AppCompatActivity {

    private static final String[] CATEGORIAS_CHIPS = {
            "Todos", "Ofertas", "Favoritos", "Frutas", "Verduras", "Tubérculos"
    };

    private static final String[] OPCIONES_ORDEN = {
            "Ofertas primero",
            "Menor precio",
            "Mayor descuento",
            "Nombre A-Z"
    };

    private SessionManager sessionManager;
    private ProductoDao productoDao;
    private FavoritoDao favoritoDao;
    private CarritoManager carrito;
    private AcelerometroHelper acelerometroHelper;

    private ProductoAdapter productoAdapter;
    private LinearLayout llChipsCategorias;
    private LinearLayout bannerCosechaHoy;
    private TextView tvCosechaAhorro;
    private TextView tvCosechaNombre;
    private TextView tvCosechaDetalle;
    private Spinner spOrdenar;
    private EditText etBuscar;
    private TableLayout tablaOfertas;
    private TextView tvSensorEstado;
    private TextView tvContadorResultados;
    private TextView tvSinResultados;
    private TextView tvCarritoCantidad;
    private TextView tvCarritoTotal;
    private CardView cardResumenCarrito;

    private String categoriaActiva = "Todos";
    private int ordenActivo = ProductoDao.ORDEN_OFERTAS;
    private String textoBusqueda = "";
    private Set<Long> favoritosUsuario = new HashSet<>();
    private List<Producto> ofertasDestacadas = new ArrayList<>();
    private int indiceCosecha = 0;
    private Typeface tfBody;
    private Typeface tfMono;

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
        favoritoDao = new FavoritoDao(this);
        carrito = CarritoManager.obtenerInstancia();
        tfBody = ResourcesCompat.getFont(this, R.font.font_body);
        tfMono = ResourcesCompat.getFont(this, R.font.font_mono);

        configurarBarraSuperior();
        inicializarControles();
        construirChipsCategorias();
        inicializarSensor();
        recargarTodo();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometroHelper != null) {
            acelerometroHelper.iniciar();
        }
        if (productoDao != null) {
            recargarTodo();
        }
    }

    @Override
    protected void onPause() {
        if (acelerometroHelper != null) {
            acelerometroHelper.detener();
        }
        super.onPause();
    }

    private void recargarTodo() {
        favoritosUsuario = favoritoDao.obtenerIdsFavoritos(sessionManager.obtenerUsuarioId());
        ofertasDestacadas = productoDao.listarOfertas();
        actualizarBannerCosecha();
        cargarTablaOfertas();
        recargarCatalogo();
        actualizarResumenCarrito();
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
        bannerCosechaHoy = findViewById(R.id.bannerCosechaHoy);
        tvCosechaAhorro = findViewById(R.id.tvCosechaAhorro);
        tvCosechaNombre = findViewById(R.id.tvCosechaNombre);
        tvCosechaDetalle = findViewById(R.id.tvCosechaDetalle);
        llChipsCategorias = findViewById(R.id.llChipsCategorias);
        etBuscar = findViewById(R.id.etBuscarProducto);
        spOrdenar = findViewById(R.id.spOrdenar);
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
                abrirDetalleProducto(producto.getId());
            }

            @Override
            public void onAgregarRapido(Producto producto) {
                int agregados = carrito.agregar(producto, 1);
                actualizarResumenCarrito();
                productoAdapter.notifyDataSetChanged();
                if (agregados > 0) {
                    Toast.makeText(MainActivity.this, "+1 " + producto.getNombre(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Stock máximo alcanzado", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCambiarCantidadInline(Producto producto, int nuevaCantidad) {
                if (nuevaCantidad > producto.getStock()) {
                    Toast.makeText(MainActivity.this, "Stock máximo: " + producto.getStock(), Toast.LENGTH_SHORT).show();
                    return;
                }
                carrito.actualizarCantidad(producto.getId(), nuevaCantidad);
                actualizarResumenCarrito();
                productoAdapter.notifyDataSetChanged();
            }

            @Override
            public void onAlternarFavorito(Producto producto) {
                boolean guardado = favoritoDao.alternarFavorito(sessionManager.obtenerUsuarioId(), producto.getId());
                favoritosUsuario = favoritoDao.obtenerIdsFavoritos(sessionManager.obtenerUsuarioId());
                if ("Favoritos".equals(categoriaActiva)) {
                    recargarCatalogo();
                } else {
                    productoAdapter.actualizarFavoritos(favoritosUsuario);
                }
                Toast.makeText(
                        MainActivity.this,
                        guardado ? producto.getNombre() + " guardado en favoritos" : producto.getNombre() + " quitado de favoritos",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        rvProductos.setAdapter(productoAdapter);

        ArrayAdapter<String> ordenAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                OPCIONES_ORDEN
        );
        ordenAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spOrdenar.setAdapter(ordenAdapter);
        spOrdenar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                ordenActivo = position;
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
        btnSoloOfertas.setOnClickListener(v -> seleccionarCategoria("Ofertas"));

        MaterialButton btnHistorial = findViewById(R.id.btnHistorialPedidos);
        btnHistorial.setOnClickListener(v ->
                startActivity(new Intent(this, HistorialPedidosActivity.class))
        );

        MaterialButton btnPerfil = findViewById(R.id.btnPerfilCliente);
        btnPerfil.setOnClickListener(v ->
                startActivity(new Intent(this, PerfilActivity.class))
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

    private void construirChipsCategorias() {
        llChipsCategorias.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int padH = Math.round(14 * density);
        int padV = Math.round(8 * density);
        int marginEnd = Math.round(8 * density);

        for (String cat : CATEGORIAS_CHIPS) {
            TextView chip = new TextView(this);
            chip.setText(cat);
            chip.setTag(cat);
            chip.setTextSize(12f);
            chip.setPadding(padH, padV, padH, padV);
            chip.setTypeface(ResourcesCompat.getFont(this, R.font.font_body), Typeface.BOLD);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMarginEnd(marginEnd);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> seleccionarCategoria(cat));
            llChipsCategorias.addView(chip);
        }
        actualizarEstiloChips();
    }

    private void seleccionarCategoria(String categoria) {
        categoriaActiva = categoria;
        actualizarEstiloChips();
        recargarCatalogo();
    }

    private void actualizarEstiloChips() {
        for (int i = 0; i < llChipsCategorias.getChildCount(); i++) {
            View child = llChipsCategorias.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                boolean activo = categoriaActiva.equals(tv.getTag());
                tv.setBackgroundResource(activo ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
                tv.setTextColor(ContextCompat.getColor(
                        this,
                        activo ? R.color.cf_surface : R.color.cf_green_dark
                ));
            }
        }
    }

    private void actualizarBannerCosecha() {
        if (ofertasDestacadas.isEmpty()) {
            bannerCosechaHoy.setVisibility(View.GONE);
            return;
        }
        bannerCosechaHoy.setVisibility(View.VISIBLE);
        int idx = Math.abs(indiceCosecha) % ofertasDestacadas.size();
        Producto destacado = ofertasDestacadas.get(idx);

        tvCosechaAhorro.setText("-" + destacado.getPorcentajeDescuento() + "%");
        tvCosechaNombre.setText(destacado.getNombre() + " (" + FormatoUtils.formatearClp(destacado.getPrecioVigente()) + ")");
        tvCosechaDetalle.setText(destacado.getOrigen() + " | " + destacado.getDescripcion());
        bannerCosechaHoy.setOnClickListener(v -> abrirDetalleProducto(destacado.getId()));
    }

    private void inicializarSensor() {
        acelerometroHelper = new AcelerometroHelper(this, new AcelerometroHelper.OnAcelerometroListener() {
            @Override
            public void onLectura(float x, float y, float z, float fuerzaG) {
                tvSensorEstado.setText(String.format(
                        Locale.US,
                        "X:%5.1f  Y:%5.1f  Z:%5.1f  (%.2f G)",
                        x, y, z, fuerzaG
                ));
            }

            @Override
            public void onAgitacionDetectada() {
                indiceCosecha++;
                actualizarBannerCosecha();
                seleccionarCategoria("Ofertas");
                Toast.makeText(
                        MainActivity.this,
                        "Agitación detectada: nueva oferta destacada de cosecha",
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
        header.setBackgroundColor(ContextCompat.getColor(this, R.color.cf_kraft));
        header.setPadding(8, 8, 8, 8);
        header.addView(crearCelda("Producto", true, false, Gravity.START, R.color.cf_green_dark));
        header.addView(crearCelda("Normal", true, true, Gravity.END, R.color.cf_green_dark));
        header.addView(crearCelda("Oferta", true, true, Gravity.END, R.color.cf_green_dark));
        header.addView(crearCelda("Dcto", true, true, Gravity.END, R.color.cf_green_dark));
        tablaOfertas.addView(header);

        int limite = Math.min(4, ofertasDestacadas.size());
        for (int i = 0; i < limite; i++) {
            Producto p = ofertasDestacadas.get(i);
            TableRow fila = new TableRow(this);
            fila.setPadding(8, 7, 8, 7);
            if (i % 2 == 1) {
                fila.setBackgroundColor(ContextCompat.getColor(this, R.color.cf_green_row_alt));
            }
            fila.setOnClickListener(v -> abrirDetalleProducto(p.getId()));
            fila.addView(crearCelda(p.getNombre(), false, false, Gravity.START, R.color.cf_text_primary));
            fila.addView(crearCelda(FormatoUtils.formatearClp(p.getPrecioNormal()), false, true, Gravity.END, R.color.cf_text_secondary));
            fila.addView(crearCelda(FormatoUtils.formatearClp(p.getPrecioVigente()), true, true, Gravity.END, R.color.cf_green_dark));
            fila.addView(crearCelda("-" + p.getPorcentajeDescuento() + "%", true, true, Gravity.END, R.color.cf_accent_orange));
            tablaOfertas.addView(fila);
        }
    }

    private TextView crearCelda(String texto, boolean negrita, boolean mono, int gravity, int colorRes) {
        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setGravity(gravity);
        tv.setTextSize(12f);
        tv.setPadding(6, 2, 6, 2);
        tv.setTextColor(ContextCompat.getColor(this, colorRes));
        Typeface tf = mono ? tfMono : tfBody;
        tv.setTypeface(tf, negrita ? Typeface.BOLD : Typeface.NORMAL);
        return tv;
    }

    private void recargarCatalogo() {
        List<Producto> base;
        if ("Favoritos".equals(categoriaActiva)) {
            base = new ArrayList<>();
            for (Producto p : productoDao.listarTodos()) {
                if (favoritosUsuario.contains(p.getId())) {
                    base.add(p);
                }
            }
        } else {
            base = productoDao.listarPorCategoria(categoriaActiva);
        }

        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : base) {
            if (textoBusqueda.isEmpty()
                    || p.getNombre().toLowerCase(Locale.ROOT).contains(textoBusqueda)
                    || p.getDescripcion().toLowerCase(Locale.ROOT).contains(textoBusqueda)
                    || p.getCategoria().toLowerCase(Locale.ROOT).contains(textoBusqueda)
                    || p.getOrigen().toLowerCase(Locale.ROOT).contains(textoBusqueda)) {
                filtrados.add(p);
            }
        }

        List<Producto> ordenados = ProductoDao.ordenarLista(filtrados, ordenActivo);
        productoAdapter.actualizarLista(ordenados, favoritosUsuario);
        tvContadorResultados.setText(ordenados.size() + " ítems");
        if (ordenados.isEmpty()) {
            tvSinResultados.setText(
                    "Favoritos".equals(categoriaActiva) && textoBusqueda.isEmpty()
                            ? R.string.sin_favoritos_msg
                            : R.string.sin_productos_filtro
            );
            tvSinResultados.setVisibility(View.VISIBLE);
        } else {
            tvSinResultados.setVisibility(View.GONE);
        }
    }

    private void abrirDetalleProducto(long productoId) {
        Intent intent = new Intent(MainActivity.this, DetalleProductoActivity.class);
        intent.putExtra(DetalleProductoActivity.EXTRA_PRODUCTO_ID, productoId);
        detalleLauncher.launch(intent);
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
