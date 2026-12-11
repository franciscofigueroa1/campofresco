package cl.francisco.campofresco.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.model.ItemPedido;
import cl.francisco.campofresco.model.Pedido;
import cl.francisco.campofresco.service.PedidoExecutor;

/**
 * Adaptador para mostrar el historial de pedidos guardados en SQLite junto a su estado y ubicación.
 */
public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.PedidoViewHolder> {

    private final List<PedidoExecutor.PedidoConDetalle> pedidos = new ArrayList<>();

    public void actualizar(List<PedidoExecutor.PedidoConDetalle> nuevos) {
        pedidos.clear();
        if (nuevos != null) {
            pedidos.addAll(nuevos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido_historial, parent, false);
        return new PedidoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        PedidoExecutor.PedidoConDetalle registro = pedidos.get(position);
        Pedido p = registro.pedido;

        holder.tvNumero.setText("Pedido #" + p.getId());
        holder.tvFecha.setText(p.getFecha() + " | Retiro: " + p.getHorarioRetiro());
        holder.tvEstado.setText(p.getEstado());

        int bgRes = "Listo para retiro".equalsIgnoreCase(p.getEstado())
                ? R.drawable.bg_badge_categoria
                : R.drawable.bg_badge_oferta;
        int txtColor = "Listo para retiro".equalsIgnoreCase(p.getEstado())
                ? R.color.cf_green_dark
                : R.color.cf_surface;
        holder.tvEstado.setBackgroundResource(bgRes);
        holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), txtColor));

        String coords = String.format(Locale.US, "GPS: %.5f, %.5f", p.getLatitud(), p.getLongitud());
        holder.tvUbicacion.setText(p.getDireccionRetiro() + " (" + coords + ")");

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < registro.detalles.size(); i++) {
            ItemPedido d = registro.detalles.get(i);
            if (i > 0) {
                sb.append("\n");
            }
            sb.append("- ")
                    .append(d.getCantidad())
                    .append(" x ")
                    .append(d.getNombreProducto())
                    .append(" (")
                    .append(FormatoUtils.formatearClp(d.getSubtotal()))
                    .append(")");
        }
        if (!p.getNotas().isEmpty()) {
            sb.append("\nNota: ").append(p.getNotas());
        }
        holder.tvDetalleItems.setText(sb.toString());
        holder.tvTotal.setText("Total pagado: " + FormatoUtils.formatearClp(p.getTotal()));
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNumero;
        final TextView tvEstado;
        final TextView tvFecha;
        final TextView tvUbicacion;
        final TextView tvDetalleItems;
        final TextView tvTotal;

        PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumero = itemView.findViewById(R.id.tvHistorialNumero);
            tvEstado = itemView.findViewById(R.id.tvHistorialEstado);
            tvFecha = itemView.findViewById(R.id.tvHistorialFecha);
            tvUbicacion = itemView.findViewById(R.id.tvHistorialUbicacion);
            tvDetalleItems = itemView.findViewById(R.id.tvHistorialItems);
            tvTotal = itemView.findViewById(R.id.tvHistorialTotal);
        }
    }
}
