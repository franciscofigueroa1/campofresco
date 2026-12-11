package cl.francisco.campofresco.ui;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.data.FavoritoDao;
import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.model.Producto;
import cl.francisco.campofresco.security.SessionManager;

/**
 * Pantalla de detalle de producto con origen agrícola, favorito persistente en SQLite
 * y validación del stock disponible restante.
 */
public class DetalleProductoActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCTO_ID = "extra_producto_id";
    public static final String EXTRA_CANTIDAD = "extra_cantidad";

    private Producto producto;
    private int maxAgregable = 0;
    private int cantidad = 1;

    private TextView tvCantidad;
    private TextView tvSubtotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto);
        UiInsetsHelper.aplicarInsets(findViewById(android.R.id.content));

        long productoId = getIntent().getLongExtra(EXTRA_PRODUCTO_ID, -1L);
        ProductoDao productoDao = new ProductoDao(this);
        FavoritoDao favoritoDao = new FavoritoDao(this);
        SessionManager sessionManager = new SessionManager(this);
        producto = productoDao.obtenerPorId(productoId);

        if (producto == null) {
            Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int yaEnCarrito = CarritoManager.obtenerInstancia().obtenerCantidadProducto(producto.getId());
        maxAgregable = Math.max(0, producto.getStock() - yaEnCarrito);

        TextView tvBarraTitulo = findViewById(R.id.tvBarraTitulo);
        TextView tvBarraSubtitulo = findViewById(R.id.tvBarraSubtitulo);
        MaterialButton btnBarraAccion = findViewById(R.id.btnBarraAccion);
        tvBarraTitulo.setText(producto.getNombre());
        tvBarraSubtitulo.setText(producto.getOrigen());
        btnBarraAccion.setText(R.string.btn_volver);
        btnBarraAccion.setIconResource(R.drawable.ic_back);
        btnBarraAccion.setOnClickListener(v -> finish());

        ImageView ivImagen = findViewById(R.id.ivDetalleImagen);
        ImageButton btnFavorito = findViewById(R.id.btnDetalleFavorito);
        TextView tvCategoria = findViewById(R.id.tvDetalleCategoria);
        TextView tvOrigenChip = findViewById(R.id.tvDetalleOrigenChip);
        TextView tvOferta = findViewById(R.id.tvDetalleOferta);
        TextView tvNombre = findViewById(R.id.tvDetalleNombre);
        TextView tvDescripcion = findViewById(R.id.tvDetalleDescripcion);
        TextView tvOrigen = findViewById(R.id.tvDetalleOrigen);
        TextView tvUnidad = findViewById(R.id.tvDetalleUnidad);
        TextView tvPrecioNormal = findViewById(R.id.tvDetallePrecioNormal);
        TextView tvPrecioVigente = findViewById(R.id.tvDetallePrecioVigente);
        TextView tvStock = findViewById(R.id.tvDetalleStock);
        tvCantidad = findViewById(R.id.tvCantidadSeleccionada);
        tvSubtotal = findViewById(R.id.tvDetalleSubtotal);

        MaterialButton btnMenos = findViewById(R.id.btnMenos);
        MaterialButton btnMas = findViewById(R.id.btnMas);
        MaterialButton btnConfirmar = findViewById(R.id.btnConfirmarAgregar);

        ivImagen.setImageResource(FormatoUtils.resolverImagenProducto(this, producto.getImagenRes()));
        tvCategoria.setText(producto.getCategoria());
        tvOrigenChip.setText(producto.getOrigen());
        tvNombre.setText(producto.getNombre());
        tvDescripcion.setText(producto.getDescripcion());
        tvOrigen.setText(producto.getOrigen());
        tvUnidad.setText(producto.getUnidad());
        tvPrecioNormal.setText(FormatoUtils.formatearClp(producto.getPrecioNormal()));
        tvPrecioVigente.setText(FormatoUtils.formatearClp(producto.getPrecioVigente()));

        long usuarioId = sessionManager.obtenerUsuarioId();
        boolean esFavInicial = favoritoDao.esFavorito(usuarioId, producto.getId());
        btnFavorito.setImageResource(esFavInicial ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        btnFavorito.setOnClickListener(v -> {
            boolean ahoraFav = favoritoDao.alternarFavorito(usuarioId, producto.getId());
            btnFavorito.setImageResource(ahoraFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            Toast.makeText(
                    this,
                    ahoraFav ? "Guardado en favoritos" : "Quitado de favoritos",
                    Toast.LENGTH_SHORT
            ).show();
        });

        String textoStock = producto.getStock() + " " + producto.getUnidad();
        if (yaEnCarrito > 0) {
            textoStock += " (" + yaEnCarrito + " en pedido)";
        }
        tvStock.setText(textoStock);

        if (producto.isEnOferta() && producto.getPorcentajeDescuento() > 0) {
            tvOferta.setVisibility(View.VISIBLE);
            tvOferta.setText("OFERTA -" + producto.getPorcentajeDescuento() + "%");
            tvPrecioNormal.setPaintFlags(tvPrecioNormal.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        if (maxAgregable <= 0) {
            cantidad = 0;
            btnMenos.setEnabled(false);
            btnMas.setEnabled(false);
            btnConfirmar.setEnabled(false);
            btnConfirmar.setText(producto.getStock() <= 0 ? R.string.sin_stock : R.string.stock_completo_en_pedido);
        }

        actualizarSubtotal();

        btnMenos.setOnClickListener(v -> {
            if (cantidad > 1) {
                cantidad--;
                actualizarSubtotal();
            }
        });

        btnMas.setOnClickListener(v -> {
            if (cantidad < maxAgregable) {
                cantidad++;
                actualizarSubtotal();
            } else {
                Toast.makeText(this, "Stock disponible alcanzado", Toast.LENGTH_SHORT).show();
            }
        });

        btnConfirmar.setOnClickListener(v -> {
            if (cantidad <= 0) {
                return;
            }
            Intent resultado = new Intent();
            resultado.putExtra(EXTRA_PRODUCTO_ID, producto.getId());
            resultado.putExtra(EXTRA_CANTIDAD, cantidad);
            setResult(RESULT_OK, resultado);
            finish();
        });
    }

    private void actualizarSubtotal() {
        tvCantidad.setText(String.valueOf(cantidad));
        int subtotal = producto.getPrecioVigente() * cantidad;
        tvSubtotal.setText("Subtotal: " + FormatoUtils.formatearClp(subtotal));
    }
}
