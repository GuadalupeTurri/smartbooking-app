
package com.ispc.smartbooking;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ispc.smartbooking.api.ReservaResponse;

import java.util.List;

public class ReservaAdapter extends RecyclerView.Adapter<ReservaAdapter.ReservaViewHolder> {

    private final List<ReservaResponse> reservas;

    public ReservaAdapter(List<ReservaResponse> reservas) {
        this.reservas = reservas;
    }

    @NonNull
    @Override
    public ReservaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reserva, parent, false);

        return new ReservaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservaViewHolder holder, int position) {

        ReservaResponse reserva = reservas.get(position);

        holder.txtSala.setText("Sala #" + reserva.getSala());
        holder.txtFechaInicio.setText("Inicio: " + reserva.getFecha_inicio());
        holder.txtFechaFin.setText("Fin: " + reserva.getFecha_fin());
        holder.txtEstado.setText("Estado: " + reserva.getEstado());

        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    holder.itemView.getContext(),
                    ReservaDetalleActivity.class
            );

            intent.putExtra("id", reserva.getId());
            intent.putExtra("sala_id", reserva.getSala());
            intent.putExtra("sala", "Sala #" + reserva.getSala());
            intent.putExtra("fecha_inicio", reserva.getFecha_inicio());
            intent.putExtra("fecha_fin", reserva.getFecha_fin());
            intent.putExtra("estado", reserva.getEstado());
            intent.putExtra("motivo", reserva.getMotivo());

            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return reservas.size();
    }

    static class ReservaViewHolder extends RecyclerView.ViewHolder {

        TextView txtSala;
        TextView txtFechaInicio;
        TextView txtFechaFin;
        TextView txtEstado;

        public ReservaViewHolder(@NonNull View itemView) {
            super(itemView);

            txtSala = itemView.findViewById(R.id.txtSala);
            txtFechaInicio = itemView.findViewById(R.id.txtFechaInicio);
            txtFechaFin = itemView.findViewById(R.id.txtFechaFin);
            txtEstado = itemView.findViewById(R.id.txtEstado);
        }
    }
}

