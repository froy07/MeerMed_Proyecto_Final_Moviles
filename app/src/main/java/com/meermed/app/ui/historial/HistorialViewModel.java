package com.meermed.app.ui.historial;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.meermed.app.data.local.HistorialConMedicamento;
import com.meermed.app.data.repository.MeerMedRepository;

import java.util.List;

public class HistorialViewModel extends AndroidViewModel {

    private final MeerMedRepository repository;
    private final LiveData<List<HistorialConMedicamento>> historial;

    public HistorialViewModel(@NonNull Application application) {
        super(application);
        repository = new MeerMedRepository(application);
        historial = repository.getHistorialCompleto();
    }

    public LiveData<List<HistorialConMedicamento>> getHistorial() {
        return historial;
    }
}
