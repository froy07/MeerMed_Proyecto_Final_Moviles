package com.meermed.app.ui.medicamentos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.meermed.app.R;
import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.databinding.ItemMedicamentoBinding;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MedicamentosAdapter extends RecyclerView.Adapter<MedicamentosAdapter.MedViewHolder> {

    public interface OnMedicamentoActionListener {
        void onEditar(MedicamentoEntity medicamento);
        void onEliminar(MedicamentoEntity medicamento);
        void onActivoChanged(MedicamentoEntity medicamento, boolean activo);
    }

    private List<MedicamentoEntity> medicamentos = new ArrayList<>();
    private final OnMedicamentoActionListener listener;

    public MedicamentosAdapter(OnMedicamentoActionListener listener) {
        this.listener = listener;
    }

    public void setMedicamentos(List<MedicamentoEntity> lista) {
        this.medicamentos = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMedicamentoBinding binding = ItemMedicamentoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MedViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MedViewHolder holder, int position) {
        holder.bind(medicamentos.get(position));
    }

    @Override
    public int getItemCount() {
        return medicamentos.size();
    }

    class MedViewHolder extends RecyclerView.ViewHolder {

        private final ItemMedicamentoBinding binding;

        MedViewHolder(ItemMedicamentoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(MedicamentoEntity item) {
            binding.tvNombre.setText(item.getNombre());
            int dias = item.getDuracionDias() > 0 ? item.getDuracionDias() : 7;
            String palabraDia = dias == 1 ? "día" : "días";
            binding.tvDosisFrecuencia.setText(
                    binding.getRoot().getContext().getString(
                            R.string.formato_frecuencia_duracion,
                            item.getDosis(),
                            item.getFrecuenciaHoras(),
                            dias,
                            palabraDia));
            binding.tvHoraInicio.setText(
                    String.format("Desde las %s", item.getHoraInicio()));

            if (item.getNotas() != null && !item.getNotas().trim().isEmpty()) {
                binding.tvNotas.setVisibility(View.VISIBLE);
                binding.tvNotas.setText(item.getNotas().trim());
            } else {
                binding.tvNotas.setVisibility(View.GONE);
            }

            binding.switchActivo.setOnCheckedChangeListener(null);
            binding.switchActivo.setChecked(item.isActivo());
            binding.tvEstadoSwitch.setText(
                    item.isActivo()
                            ? R.string.estado_switch_activo
                            : R.string.estado_switch_inactivo);

            binding.switchActivo.setOnCheckedChangeListener((btn, isChecked) -> {
                binding.tvEstadoSwitch.setText(
                        isChecked
                                ? R.string.estado_switch_activo
                                : R.string.estado_switch_inactivo);
                if (listener != null) listener.onActivoChanged(item, isChecked);
            });

            if (item.getRutaFoto() != null && !item.getRutaFoto().isEmpty()
                    && new File(item.getRutaFoto()).exists()) {
                Glide.with(binding.ivFotoMed.getContext())
                        .load(new File(item.getRutaFoto()))
                        .placeholder(R.drawable.ic_medication_placeholder)
                        .error(R.drawable.ic_medication_placeholder)
                        .centerCrop()
                        .into(binding.ivFotoMed);
            } else {
                binding.ivFotoMed.setImageResource(R.drawable.ic_medication_placeholder);
            }

            binding.btnEditar.setOnClickListener(v -> {
                if (listener != null) listener.onEditar(item);
            });
            binding.btnEliminar.setOnClickListener(v -> {
                if (listener != null) listener.onEliminar(item);
            });
        }
    }
}
