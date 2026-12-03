package com.meermed.app.ui.historial;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.meermed.app.R;
import com.meermed.app.data.local.HistorialConMedicamento;
import com.meermed.app.databinding.ItemHistorialBinding;
import com.meermed.app.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.HistorialViewHolder> {

    private List<HistorialConMedicamento> items = new ArrayList<>();

    public void setItems(List<HistorialConMedicamento> nuevosItems) {
        this.items = nuevosItems != null ? nuevosItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistorialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHistorialBinding binding = ItemHistorialBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new HistorialViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistorialViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HistorialViewHolder extends RecyclerView.ViewHolder {

        private final ItemHistorialBinding binding;

        HistorialViewHolder(ItemHistorialBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HistorialConMedicamento item) {
            String nombreMed = item.medicamento != null ? item.medicamento.getNombre() : "Medicamento";
            binding.tvNombreMedHistorial.setText(nombreMed);

            long ts = item.historialToma.getFechaHoraReal() != null && item.historialToma.getFechaHoraReal() > 0
                    ? item.historialToma.getFechaHoraReal()
                    : item.historialToma.getFechaHoraProgramada();
            binding.tvHoraReal.setText(DateTimeUtils.formatFechaHora(ts));

            String estado = item.historialToma.getEstado();
            binding.tvEstado.setText(estado);

            int bgRes;
            int colorRes;
            switch (estado) {
                case "TOMADA":
                    bgRes = R.drawable.bg_estado_tomada;
                    colorRes = R.color.color_tomada;
                    break;
                case "POSPUESTA":
                    bgRes = R.drawable.bg_estado_pospuesta;
                    colorRes = R.color.color_pospuesta;
                    break;
                case "OMITIDA":
                default:
                    bgRes = R.drawable.bg_estado_omitida;
                    colorRes = R.color.color_omitida;
                    break;
            }

            Drawable bg = ContextCompat.getDrawable(binding.getRoot().getContext(), bgRes);
            binding.tvEstado.setBackground(bg);
            binding.tvEstado.setTextColor(
                    ContextCompat.getColor(binding.getRoot().getContext(), colorRes));
        }
    }
}
