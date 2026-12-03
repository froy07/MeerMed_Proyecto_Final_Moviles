package com.meermed.app.ui.medicamentos;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.data.repository.MeerMedRepository;

import java.util.List;

public class MedicamentosViewModel extends AndroidViewModel {

    private final MeerMedRepository repository;
    private final MutableLiveData<String> queryFiltro = new MutableLiveData<>("");
    private final LiveData<List<MedicamentoEntity>> medicamentos;

    public MedicamentosViewModel(@NonNull Application application) {
        super(application);
        repository = new MeerMedRepository(application);

        medicamentos = Transformations.switchMap(queryFiltro, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getTodosMedicamentos();
            } else {
                return repository.buscarMedicamentos(query.trim());
            }
        });
    }

    public LiveData<List<MedicamentoEntity>> getMedicamentos() {
        return medicamentos;
    }

    public LiveData<List<MedicamentoEntity>> getTodosMedicamentos() {
        return repository.getTodosMedicamentos();
    }

    public void setQueryFiltro(String query) {
        queryFiltro.setValue(query);
    }

    public void cambiarEstadoActivo(MedicamentoEntity medicamento, boolean activo) {
        medicamento.setActivo(activo);
        repository.actualizarMedicamento(medicamento);
    }

    public void eliminarMedicamento(MedicamentoEntity medicamento) {
        repository.eliminarMedicamento(medicamento);
    }
}
