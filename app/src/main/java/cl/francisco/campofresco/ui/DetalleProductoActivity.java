package cl.francisco.campofresco.ui;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.model.Producto;

/**
 * Pantalla de detalle de un producto.
 * Recibe el ID por Intent, valida el stock real restante descontando el carrito
 * y devuelve la cantidad seleccionada a la pantalla principal.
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
        tvBarraSubtitulo.setText("Detalle del producto");
        btnBarraAccion.setText(R.string.btn_volver);
        btnBarraAccion.setIconResource(R.drawable.ic_back);
        btnBarraAccion.setOnClickListener(v -> finish());

        ImageView ivImagen = findViewById(R.id.ivDetalleImagen);
        TextView tvCategoria = findViewById(R.id.tvDetalleCategoria);
        TextView tvOferta = findViewById(R.id.tvDetalleOferta);
        TextView tvNombre = findViewById(R.id.tvDetalleNombre);
        TextView tvDescripcion = findViewById(R.id.tvDetalleDescripcion);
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
        tvNombre.setText(producto.getNombre());
        tvDescripcion.setText(producto.getDescripcion());
        tvUnidad.setText(producto.getUnidad());
        tvPrecioNormal.setText(FormatoUtils.formatearClp(producto.getPrecioNormal()));
        tvPrecioVigente.setText(FormatoUtils.formatearClp(producto.getPrecioVigente()));

        String textoStock = producto.getStock() + " " + producto.getUnidad();
        if (yaEnCarrito > 0) {
            textoStock += " (" + yaEnCarrito + " en tu pedido)";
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
            btnConfirmar.setText(producto.getStock() <= 0 ? R.string.sin_stock : R.string.btn_agregar_al_pedido);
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
