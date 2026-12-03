package com.meermed.app.ui.historial;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.meermed.app.data.local.HistorialConMedicamento;
import com.meermed.app.databinding.FragmentHistorialBinding;
import com.meermed.app.utils.DateTimeUtils;

import java.util.List;

public class HistorialFragment extends Fragment {

    private FragmentHistorialBinding binding;
    private HistorialAdapter adapter;
    private HistorialViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHistorialBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HistorialViewModel.class);

        configurarRecyclerView();
        observarDatos();
    }

    private void configurarRecyclerView() {
        adapter = new HistorialAdapter();
        binding.recyclerViewHistorial.setLayoutManager(
                new LinearLayoutManager(requireContext()));
        binding.recyclerViewHistorial.setAdapter(adapter);
    }

    private void observarDatos() {
        viewModel.getHistorial().observe(getViewLifecycleOwner(), lista -> {
            if (lista != null) {
                adapter.setItems(lista);
                calcularYMostrarCumplimientoSemanal(lista);
                boolean vacio = lista.isEmpty();
                binding.tvEmptyHistorial.setVisibility(vacio ? View.VISIBLE : View.GONE);
                binding.recyclerViewHistorial.setVisibility(vacio ? View.GONE : View.VISIBLE);
            }
        });
    }

    private void calcularYMostrarCumplimientoSemanal(List<HistorialConMedicamento> listaCompleta) {
        long desde7Dias = DateTimeUtils.getTimestampHaceSieteDias();
        int tomadas7Dias = 0;
        int total7Dias = 0;

        for (HistorialConMedicamento item : listaCompleta) {
            long ts = item.historialToma.getFechaHoraProgramada();
            if (ts >= desde7Dias) {
                total7Dias++;
                if ("TOMADA".equals(item.historialToma.getEstado())) {
                    tomadas7Dias++;
                }
            }
        }

        int porcentaje = total7Dias > 0 ? (tomadas7Dias * 100) / total7Dias : 0;

        binding.tvPorcentaje.setText(porcentaje + "%");
        binding.tvConteoTomas.setText(tomadas7Dias + " de " + total7Dias + " tomas");
        binding.progressCumplimiento.setProgress(porcentaje, true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
