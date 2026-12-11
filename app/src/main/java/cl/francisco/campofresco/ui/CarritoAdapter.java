package cl.francisco.campofresco.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.model.ItemPedido;

/**
 * Adaptador para listar y modificar cantidades de los productos en el pedido actual.
 */
public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ItemViewHolder> {

    public interface OnCarritoAccionListener {
        void onCambiarCantidad(ItemPedido item, int nuevaCantidad);
        void onEliminar(ItemPedido item);
    }

    private final List<ItemPedido> items = new ArrayList<>();
    private final OnCarritoAccionListener listener;

    public CarritoAdapter(OnCarritoAccionListener listener) {
        this.listener = listener;
    }

    public void actualizar(List<ItemPedido> nuevosItems) {
        items.clear();
        if (nuevosItems != null) {
            items.addAll(nuevosItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrito, parent, false);
        return new ItemViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        ItemPedido item = items.get(position);
        holder.tvNombre.setText(item.getNombreProducto());
        holder.tvPrecioUnitario.setText("Unitario: " + FormatoUtils.formatearClp(item.getPrecioUnitario()));
        holder.tvCantidad.setText(String.valueOf(item.getCantidad()));
        holder.tvSubtotal.setText(FormatoUtils.formatearClp(item.getSubtotal()));

        holder.btnMenos.setOnClickListener(v -> listener.onCambiarCantidad(item, item.getCantidad() - 1));
        holder.btnMas.setOnClickListener(v -> listener.onCambiarCantidad(item, item.getCantidad() + 1));
        holder.btnQuitar.setOnClickListener(v -> listener.onEliminar(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre;
        final TextView tvPrecioUnitario;
        final TextView tvCantidad;
        final TextView tvSubtotal;
        final MaterialButton btnMenos;
        final MaterialButton btnMas;
        final MaterialButton btnQuitar;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvItemNombre);
            tvPrecioUnitario = itemView.findViewById(R.id.tvItemPrecioUnitario);
            tvCantidad = itemView.findViewById(R.id.tvItemCantidad);
            tvSubtotal = itemView.findViewById(R.id.tvItemSubtotal);
            btnMenos = itemView.findViewById(R.id.btnItemMenos);
            btnMas = itemView.findViewById(R.id.btnItemMas);
            btnQuitar = itemView.findViewById(R.id.btnItemQuitar);
        }
    }
}
