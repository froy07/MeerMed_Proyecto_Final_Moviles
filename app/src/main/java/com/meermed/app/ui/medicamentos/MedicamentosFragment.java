package com.meermed.app.ui.medicamentos;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.meermed.app.R;
import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.databinding.FragmentMedicamentosBinding;
import com.meermed.app.notifications.AlarmScheduler;
import com.meermed.app.ui.formulario.FormularioMedicamentoActivity;

public class MedicamentosFragment extends Fragment
        implements MedicamentosAdapter.OnMedicamentoActionListener {

    private FragmentMedicamentosBinding binding;
    private MedicamentosAdapter adapter;
    private MedicamentosViewModel viewModel;
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMedicamentosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MedicamentosViewModel.class);

        configurarRecyclerView();
        configurarBotones();
        configurarBuscador();
        observarDatos();
    }

    private void configurarRecyclerView() {
        adapter = new MedicamentosAdapter(this);
        binding.recyclerViewMedicamentos.setLayoutManager(
                new LinearLayoutManager(requireContext()));
        binding.recyclerViewMedicamentos.setAdapter(adapter);
    }

    private void configurarBotones() {
        binding.btnAgregarMed.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), FormularioMedicamentoActivity.class);
            startActivity(intent);
        });
    }

    private void configurarBuscador() {
        binding.etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                currentQuery = s != null ? s.toString().trim() : "";
                viewModel.setQueryFiltro(currentQuery);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void observarDatos() {
        viewModel.getTodosMedicamentos().observe(getViewLifecycleOwner(), todos -> {
            int total = todos != null ? todos.size() : 0;
            String texto = total == 1
                    ? getString(R.string.formato_conteo_meds_singular, total)
                    : getString(R.string.formato_conteo_meds_plural, total);
            binding.tvConteoMedicamentos.setText(texto);
        });

        viewModel.getMedicamentos().observe(getViewLifecycleOwner(), lista -> {
            if (lista != null) {
                adapter.setMedicamentos(lista);
                if (lista.isEmpty()) {
                    binding.tvEmptyMedicamentos.setVisibility(View.VISIBLE);
                    binding.tvEmptyMedicamentos.setText(
                            currentQuery.isEmpty()
                                    ? R.string.empty_medicamentos
                                    : R.string.empty_medicamentos_busqueda);
                    binding.recyclerViewMedicamentos.setVisibility(View.GONE);
                } else {
                    binding.tvEmptyMedicamentos.setVisibility(View.GONE);
                    binding.recyclerViewMedicamentos.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    @Override
    public void onEditar(MedicamentoEntity item) {
        Intent intent = new Intent(requireContext(), FormularioMedicamentoActivity.class);
        intent.putExtra(FormularioMedicamentoActivity.EXTRA_MEDICAMENTO_ID, item.getId());
        startActivity(intent);
    }

    @Override
    public void onEliminar(MedicamentoEntity item) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_eliminar_titulo)
                .setMessage(R.string.dialog_eliminar_mensaje)
                .setNegativeButton(R.string.action_cancelar, null)
                .setPositiveButton(R.string.action_confirmar, (dialog, which) -> {
                    AlarmScheduler.cancelarAlarmaMedicamento(requireContext(), item.getId());
                    viewModel.eliminarMedicamento(item);
                    Toast.makeText(requireContext(),
                            item.getNombre() + " eliminado y alarmas canceladas", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    @Override
    public void onActivoChanged(MedicamentoEntity item, boolean activo) {
        viewModel.cambiarEstadoActivo(item, activo);
        if (activo) {
            AlarmScheduler.programarAlarmaMedicamento(requireContext(), item);
        } else {
            AlarmScheduler.cancelarAlarmaMedicamento(requireContext(), item.getId());
        }
        String msg = item.getNombre() + (activo ? " activado (alarma programada)" : " desactivado (alarma cancelada)");
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
