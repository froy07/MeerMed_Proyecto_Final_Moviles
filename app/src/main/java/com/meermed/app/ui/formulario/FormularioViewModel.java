package com.meermed.app.ui.formulario;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.data.repository.MeerMedRepository;

public class FormularioViewModel extends AndroidViewModel {

    private final MeerMedRepository repository;

    public FormularioViewModel(@NonNull Application application) {
        super(application);
        repository = new MeerMedRepository(application);
    }

    public LiveData<MedicamentoEntity> getMedicamentoPorId(int id) {
        return repository.getMedicamentoPorId(id);
    }

    public void guardarMedicamento(int id, String nombre, String dosis, int frecuenciaHoras,
                                   String horaInicio, int duracionDias, long fechaInicioTimestamp,
                                   String rutaFoto, boolean activo, String notas,
                                   OnGuardarListener listener) {
        MedicamentoEntity med = new MedicamentoEntity(
                nombre, dosis, frecuenciaHoras, horaInicio, duracionDias, fechaInicioTimestamp,
                rutaFoto, activo, notas);

        if (id == 0) {
            repository.insertarMedicamento(med, listener::onGuardado);
        } else {
            med.setId(id);
            repository.actualizarMedicamento(med);
            if (listener != null) {
                listener.onGuardado(id);
            }
        }
    }

    public interface OnGuardarListener {
        void onGuardado(int idMedicamento);
    }
}
