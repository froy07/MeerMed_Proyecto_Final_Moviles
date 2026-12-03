package com.meermed.app.ui.hoy;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.meermed.app.R;
import com.meermed.app.databinding.FragmentHoyBinding;
import com.meermed.app.notifications.AlarmScheduler;
import com.meermed.app.ui.formulario.FormularioMedicamentoActivity;

public class HoyFragment extends Fragment implements TomasHoyAdapter.OnTomaActionListener {

    private FragmentHoyBinding binding;
    private TomasHoyAdapter adapter;
    private HoyViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHoyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HoyViewModel.class);

        configurarRecyclerView();
        configurarFiltros();
        configurarBotonesAgregar();
        observarDatos();
    }

    private void configurarRecyclerView() {
        adapter = new TomasHoyAdapter(this);
        binding.recyclerViewTomas.setLayoutManager(
                new LinearLayoutManager(requireContext()));
        binding.recyclerViewTomas.setAdapter(adapter);
    }

    private void configurarFiltros() {
        if (viewModel.isSoloHoy()) {
            binding.chipFiltroSoloHoy.setChecked(true);
        } else {
            binding.chipFiltroTratamiento.setChecked(true);
        }

        binding.chipGroupFiltroTomas.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            viewModel.setSoloHoy(id == R.id.chipFiltroSoloHoy);
        });
    }

    private void configurarBotonesAgregar() {
        View.OnClickListener abrirFormulario = v -> {
            Intent intent = new Intent(requireContext(), FormularioMedicamentoActivity.class);
            startActivity(intent);
        };
        binding.fabAgregar.setOnClickListener(abrirFormulario);
        binding.btnAgregarVacio.setOnClickListener(abrirFormulario);
    }

    private void observarDatos() {
        viewModel.getTomasDelDia().observe(getViewLifecycleOwner(), tomas -> {
            int total = tomas != null ? tomas.size() : 0;
            if (total == 0) {
                binding.tvConteoTomasHoy.setText(
                        viewModel.isSoloHoy()
                                ? getString(R.string.subtitulo_sin_tomas_hoy)
                                : getString(R.string.subtitulo_sin_tomas_tratamiento));
                mostrarEstadoVacio(true);
            } else {
                String subtitulo = total == 1
                        ? getString(R.string.formato_conteo_tarjetas_singular, total)
                        : getString(R.string.formato_conteo_tarjetas_plural, total);
                binding.tvConteoTomasHoy.setText(subtitulo);
                mostrarEstadoVacio(false);
                adapter.setTomas(tomas);
            }
        });
    }

    private void mostrarEstadoVacio(boolean mostrar) {
        binding.layoutEmptyState.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        binding.recyclerViewTomas.setVisibility(mostrar ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onTomada(TomaHoyItem item) {
        viewModel.marcarTomada(item);
        Toast.makeText(requireContext(),
                "✔ " + item.getNombreMedicamento() + " marcada como Tomada",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onPosponer(TomaHoyItem item) {
        viewModel.marcarPospuesta(item);
        AlarmScheduler.programarAlarmaPospuesta(
                requireContext(),
                item.getId(),
                item.getNombreMedicamento(),
                item.getDosis(),
                15
        );
        Snackbar.make(binding.getRoot(),
                getString(R.string.suricata_pospuesta_snack),
                Snackbar.LENGTH_LONG).show();
    }

    @Override
    public void onOmitida(TomaHoyItem item) {
        viewModel.marcarOmitida(item);
        Toast.makeText(requireContext(),
                "✖ " + item.getNombreMedicamento() + " marcada como Omitida",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
