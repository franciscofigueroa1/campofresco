package cl.francisco.campofresco.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.CarritoManager;
import cl.francisco.campofresco.model.Producto;

/**
 * Adaptador RecyclerView del catálogo con origen agrícola, favoritos persistentes
 * y control inline de cantidad en la tarjeta del producto.
 */
public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface OnProductoListener {
        void onVerDetalle(Producto producto);
        void onAgregarRapido(Producto producto);
        void onCambiarCantidadInline(Producto producto, int nuevaCantidad);
        void onAlternarFavorito(Producto producto);
    }

    private final List<Producto> productos = new ArrayList<>();
    private final Set<Long> favoritosIds = new HashSet<>();
    private final OnProductoListener listener;

    public ProductoAdapter(OnProductoListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Producto> nuevosProductos, Set<Long> nuevosFavoritos) {
        productos.clear();
        if (nuevosProductos != null) {
            productos.addAll(nuevosProductos);
        }
        favoritosIds.clear();
        if (nuevosFavoritos != null) {
            favoritosIds.addAll(nuevosFavoritos);
        }
        notifyDataSetChanged();
    }

    public void actualizarFavoritos(Set<Long> nuevosFavoritos) {
        favoritosIds.clear();
        if (nuevosFavoritos != null) {
            favoritosIds.addAll(nuevosFavoritos);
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
        holder.tvOrigen.setText(p.getOrigen());
        holder.tvNombre.setText(p.getNombre());
        holder.tvStock.setText("Stock: " + p.getStock() + " " + p.getUnidad());

        int imgRes = FormatoUtils.resolverImagenProducto(holder.itemView.getContext(), p.getImagenRes());
        holder.ivImagen.setImageResource(imgRes);

        boolean esFav = favoritosIds.contains(p.getId());
        holder.btnFavorito.setImageResource(esFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        holder.btnFavorito.setOnClickListener(v -> listener.onAlternarFavorito(p));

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

        int enCarrito = CarritoManager.obtenerInstancia().obtenerCantidadProducto(p.getId());
        boolean hayStock = p.getStock() > 0;

        if (enCarrito > 0) {
            holder.btnAgregar.setVisibility(View.GONE);
            holder.llStepperInline.setVisibility(View.VISIBLE);
            holder.tvInlineCantidad.setText(String.valueOf(enCarrito));
            holder.btnInlineMenos.setOnClickListener(v -> listener.onCambiarCantidadInline(p, enCarrito - 1));
            holder.btnInlineMas.setOnClickListener(v -> listener.onCambiarCantidadInline(p, enCarrito + 1));
        } else {
            holder.llStepperInline.setVisibility(View.GONE);
            holder.btnAgregar.setVisibility(View.VISIBLE);
            holder.btnAgregar.setEnabled(hayStock);
            holder.btnAgregar.setText(hayStock ? R.string.btn_agregar : R.string.sin_stock);
            holder.btnAgregar.setOnClickListener(v -> listener.onAgregarRapido(p));
        }

        holder.itemView.setOnClickListener(v -> listener.onVerDetalle(p));
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImagen;
        final TextView tvBadgeOferta;
        final TextView tvCategoria;
        final TextView tvOrigen;
        final ImageButton btnFavorito;
        final TextView tvNombre;
        final TextView tvStock;
        final TextView tvPrecioNormal;
        final TextView tvPrecioVigente;
        final MaterialButton btnAgregar;
        final LinearLayout llStepperInline;
        final MaterialButton btnInlineMenos;
        final TextView tvInlineCantidad;
        final MaterialButton btnInlineMas;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivProductoImagen);
            tvBadgeOferta = itemView.findViewById(R.id.tvBadgeOferta);
            tvCategoria = itemView.findViewById(R.id.tvProductoCategoria);
            tvOrigen = itemView.findViewById(R.id.tvProductoOrigen);
            btnFavorito = itemView.findViewById(R.id.btnFavoritoItem);
            tvNombre = itemView.findViewById(R.id.tvProductoNombre);
            tvStock = itemView.findViewById(R.id.tvProductoStock);
            tvPrecioNormal = itemView.findViewById(R.id.tvPrecioNormal);
            tvPrecioVigente = itemView.findViewById(R.id.tvPrecioVigente);
            btnAgregar = itemView.findViewById(R.id.btnAgregarRapido);
            llStepperInline = itemView.findViewById(R.id.llStepperInline);
            btnInlineMenos = itemView.findViewById(R.id.btnInlineMenos);
            tvInlineCantidad = itemView.findViewById(R.id.tvInlineCantidad);
            btnInlineMas = itemView.findViewById(R.id.btnInlineMas);
        }
    }
}
