package cl.francisco.campofresco.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.model.Producto;

/**
 * Adaptador RecyclerView para mostrar los productos agrícolas en tarjetas con foto, oferta y stock.
 */
public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface OnProductoListener {
        void onVerDetalle(Producto producto);
        void onAgregarRapido(Producto producto);
    }

    private final List<Producto> productos = new ArrayList<>();
    private final OnProductoListener listener;

    public ProductoAdapter(OnProductoListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Producto> nuevosProductos) {
        productos.clear();
        if (nuevosProductos != null) {
            productos.addAll(nuevosProductos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto p = productos.get(position);
        holder.tvCategoria.setText(p.getCategoria());
        holder.tvStock.setText("Stock: " + p.getStock() + " " + p.getUnidad());
        holder.tvNombre.setText(p.getNombre());
        holder.tvDescripcion.setText(p.getDescripcion());

        int enCarrito = CarritoManager.obtenerInstancia().obtenerCantidadProducto(p.getId());
        if (enCarrito > 0) {
            holder.tvBadgeEnCarrito.setVisibility(View.VISIBLE);
            holder.tvBadgeEnCarrito.setText(enCarrito + " en pedido");
        } else {
            holder.tvBadgeEnCarrito.setVisibility(View.GONE);
        }

        int imgRes = FormatoUtils.resolverImagenProducto(holder.itemView.getContext(), p.getImagenRes());
        holder.ivImagen.setImageResource(imgRes);

        int descuento = p.getPorcentajeDescuento();
        if (p.isEnOferta() && descuento > 0) {
            holder.tvBadgeOferta.setVisibility(View.VISIBLE);
            holder.tvBadgeOferta.setText("-" + descuento + "%");
            holder.tvPrecioNormal.setVisibility(View.VISIBLE);
            holder.tvPrecioNormal.setText(FormatoUtils.formatearClp(p.getPrecioNormal()));
            holder.tvPrecioNormal.setPaintFlags(holder.tvPrecioNormal.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvBadgeOferta.setVisibility(View.GONE);
            holder.tvPrecioNormal.setVisibility(View.GONE);
        }

        holder.tvPrecioVigente.setText(FormatoUtils.formatearClp(p.getPrecioVigente()) + " / " + p.getUnidad());

        boolean hayStock = p.getStock() > 0;
        holder.btnAgregar.setEnabled(hayStock);
        holder.btnAgregar.setText(hayStock ? R.string.btn_agregar : R.string.sin_stock);

        holder.itemView.setOnClickListener(v -> listener.onVerDetalle(p));
        holder.btnAgregar.setOnClickListener(v -> listener.onAgregarRapido(p));
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImagen;
        final TextView tvBadgeOferta;
        final TextView tvBadgeEnCarrito;
        final TextView tvCategoria;
        final TextView tvStock;
        final TextView tvNombre;
        final TextView tvDescripcion;
        final TextView tvPrecioNormal;
        final TextView tvPrecioVigente;
        final MaterialButton btnAgregar;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivProductoImagen);
            tvBadgeOferta = itemView.findViewById(R.id.tvBadgeOferta);
            tvBadgeEnCarrito = itemView.findViewById(R.id.tvBadgeEnCarrito);
            tvCategoria = itemView.findViewById(R.id.tvProductoCategoria);
            tvStock = itemView.findViewById(R.id.tvProductoStock);
            tvNombre = itemView.findViewById(R.id.tvProductoNombre);
            tvDescripcion = itemView.findViewById(R.id.tvProductoDescripcion);
            tvPrecioNormal = itemView.findViewById(R.id.tvPrecioNormal);
            tvPrecioVigente = itemView.findViewById(R.id.tvPrecioVigente);
            btnAgregar = itemView.findViewById(R.id.btnAgregarRapido);
        }
    }
}
