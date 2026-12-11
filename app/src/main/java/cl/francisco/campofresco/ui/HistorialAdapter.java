package cl.francisco.campofresco.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.model.ItemPedido;
import cl.francisco.campofresco.model.Pedido;
import cl.francisco.campofresco.service.PedidoExecutor;

/**
 * Adaptador estilo boleta para historial de pedidos con barra visual de 3 etapas
 * y acción directa para repetir un pedido anterior.
 */
public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.PedidoViewHolder> {

    public interface OnRepetirPedidoListener {
        void onRepetirPedido(PedidoExecutor.PedidoConDetalle registro);
    }

    private final List<PedidoExecutor.PedidoConDetalle> pedidos = new ArrayList<>();
    private final OnRepetirPedidoListener repetirListener;

    public HistorialAdapter(OnRepetirPedidoListener repetirListener) {
        this.repetirListener = repetirListener;
    }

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

        holder.tvNumero.setText("Boleta #" + p.getId());
        holder.tvFecha.setText(p.getFecha() + " | Retiro: " + p.getHorarioRetiro());
        holder.tvEstado.setText(p.getEstado());

        boolean enPrep = "En preparación".equalsIgnoreCase(p.getEstado());
        boolean listo = "Listo para retiro".equalsIgnoreCase(p.getEstado());

        int verde = ContextCompat.getColor(holder.itemView.getContext(), R.color.cf_green_dark);
        int terracota = ContextCompat.getColor(holder.itemView.getContext(), R.color.cf_accent_orange);
        int gris = ContextCompat.getColor(holder.itemView.getContext(), R.color.cf_divider);

        holder.step1.setBackgroundColor(verde);
        holder.step2.setBackgroundColor(listo ? verde : (enPrep ? terracota : gris));
        holder.step3.setBackgroundColor(listo ? verde : gris);

        int bgRes = listo ? R.drawable.bg_badge_categoria : R.drawable.bg_badge_oferta;
        int txtColor = listo ? R.color.cf_green_dark : R.color.cf_surface;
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
            sb.append(d.getCantidad())
                    .append(" x ")
                    .append(d.getNombreProducto())
                    .append("  ")
                    .append(FormatoUtils.formatearClp(d.getSubtotal()));
        }
        if (!p.getNotas().isEmpty()) {
            sb.append("\nNota: ").append(p.getNotas());
        }
        holder.tvDetalleItems.setText(sb.toString());
        holder.tvTotal.setText("Total: " + FormatoUtils.formatearClp(p.getTotal()));

        holder.btnRepetir.setOnClickListener(v -> {
            if (repetirListener != null) {
                repetirListener.onRepetirPedido(registro);
            }
        });
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNumero;
        final TextView tvEstado;
        final View step1;
        final View step2;
        final View step3;
        final TextView tvFecha;
        final TextView tvUbicacion;
        final TextView tvDetalleItems;
        final TextView tvTotal;
        final MaterialButton btnRepetir;

        PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumero = itemView.findViewById(R.id.tvHistorialNumero);
            tvEstado = itemView.findViewById(R.id.tvHistorialEstado);
            step1 = itemView.findViewById(R.id.stepBarra1);
            step2 = itemView.findViewById(R.id.stepBarra2);
            step3 = itemView.findViewById(R.id.stepBarra3);
            tvFecha = itemView.findViewById(R.id.tvHistorialFecha);
            tvUbicacion = itemView.findViewById(R.id.tvHistorialUbicacion);
            tvDetalleItems = itemView.findViewById(R.id.tvHistorialItems);
            tvTotal = itemView.findViewById(R.id.tvHistorialTotal);
            btnRepetir = itemView.findViewById(R.id.btnRepetirPedido);
        }
    }
}
