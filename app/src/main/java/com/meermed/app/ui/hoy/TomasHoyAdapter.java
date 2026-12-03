package com.meermed.app.ui.hoy;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.meermed.app.R;
import com.meermed.app.databinding.ItemTomaHoyBinding;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TomasHoyAdapter extends RecyclerView.Adapter<TomasHoyAdapter.TomaViewHolder> {

    public interface OnTomaActionListener {
        void onTomada(TomaHoyItem item);
        void onPosponer(TomaHoyItem item);
        void onOmitida(TomaHoyItem item);
    }

    private List<TomaHoyItem> tomas = new ArrayList<>();
    private final OnTomaActionListener listener;

    public TomasHoyAdapter(OnTomaActionListener listener) {
        this.listener = listener;
    }

    public void setTomas(List<TomaHoyItem> nuevasTomas) {
        this.tomas = nuevasTomas != null ? nuevasTomas : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TomaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTomaHoyBinding binding = ItemTomaHoyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TomaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TomaViewHolder holder, int position) {
        holder.bind(tomas.get(position));
    }

    @Override
    public int getItemCount() {
        return tomas.size();
    }

    class TomaViewHolder extends RecyclerView.ViewHolder {

        private final ItemTomaHoyBinding binding;

        TomaViewHolder(ItemTomaHoyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(TomaHoyItem item) {
            binding.tvHoraProgramada.setText(item.getHoraProgramada());
            binding.tvNombreMedicamento.setText(item.getNombreMedicamento());
            binding.tvDosis.setText(item.getDosis());
            binding.tvDiaTratamiento.setText(
                    binding.getRoot().getContext().getString(
                            R.string.formato_dia_tratamiento,
                            item.getDiaNumero(),
                            item.getTotalDias(),
                            item.getFechaFormateada()
                    )
            );

            String estado = item.getUltimoEstado();
            if (estado != null && !estado.isEmpty()) {
                binding.tvEstadoHoy.setVisibility(View.VISIBLE);
                binding.tvEstadoHoy.setText("· " + estado);
                int colorRes;
                switch (estado) {
                    case "TOMADA":
                        colorRes = R.color.color_tomada;
                        break;
                    case "POSPUESTA":
                        colorRes = R.color.color_pospuesta;
                        break;
                    default:
                        colorRes = R.color.color_omitida;
                        break;
                }
                binding.tvEstadoHoy.setTextColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), colorRes));
            } else {
                binding.tvEstadoHoy.setVisibility(View.GONE);
            }

            if (item.getRutaFoto() != null && !item.getRutaFoto().isEmpty()
                    && new File(item.getRutaFoto()).exists()) {
                Glide.with(binding.ivMedicamentoFoto.getContext())
                        .load(new File(item.getRutaFoto()))
                        .placeholder(R.drawable.ic_medication_placeholder)
                        .error(R.drawable.ic_medication_placeholder)
                        .centerCrop()
                        .into(binding.ivMedicamentoFoto);
            } else {
                binding.ivMedicamentoFoto.setImageResource(R.drawable.ic_medication_placeholder);
            }

            binding.btnTomada.setOnClickListener(v -> {
                if (listener != null) listener.onTomada(item);
            });
            binding.btnPosponer.setOnClickListener(v -> {
                if (listener != null) listener.onPosponer(item);
            });
            binding.btnOmitida.setOnClickListener(v -> {
                if (listener != null) listener.onOmitida(item);
            });
        }
    }
}
