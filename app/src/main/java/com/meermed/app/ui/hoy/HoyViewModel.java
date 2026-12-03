package com.meermed.app.ui.hoy;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.meermed.app.data.local.HistorialConMedicamento;
import com.meermed.app.data.local.HistorialTomaEntity;
import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.data.repository.MeerMedRepository;
import com.meermed.app.utils.DateTimeUtils;

import java.util.List;

public class HoyViewModel extends AndroidViewModel {

    private final MeerMedRepository repository;
    private final MediatorLiveData<List<TomaHoyItem>> tomasVisibles = new MediatorLiveData<>();

    private List<MedicamentoEntity> ultimosMeds;
    private List<HistorialConMedicamento> ultimoHistorial;
    private boolean soloHoy = false;

    public HoyViewModel(@NonNull Application application) {
        super(application);
        repository = new MeerMedRepository(application);

        tomasVisibles.addSource(repository.getMedicamentosActivos(), meds -> {
            ultimosMeds = meds;
            recalcularTomas();
        });

        tomasVisibles.addSource(repository.getHistorialCompleto(), hist -> {
            ultimoHistorial = hist;
            recalcularTomas();
        });
    }

    public void setSoloHoy(boolean soloHoy) {
        if (this.soloHoy != soloHoy) {
            this.soloHoy = soloHoy;
            recalcularTomas();
        }
    }

    public boolean isSoloHoy() {
        return soloHoy;
    }

    private void recalcularTomas() {
        List<TomaHoyItem> items = soloHoy
                ? DateTimeUtils.calcularTomasDelDia(ultimosMeds)
                : DateTimeUtils.calcularTomasTratamiento(ultimosMeds);

        if (ultimoHistorial != null) {
            for (TomaHoyItem item : items) {
                for (HistorialConMedicamento h : ultimoHistorial) {
                    if (h.historialToma != null
                            && h.historialToma.getMedicamentoId() == item.getId()
                            && h.historialToma.getFechaHoraProgramada() == item.getTimestampProgramado()) {
                        item.setUltimoEstado(h.historialToma.getEstado());
                        break; // El historial está ordenado descendente, tomamos el más reciente
                    }
                }
            }
        }
        tomasVisibles.setValue(items);
    }

    public LiveData<List<TomaHoyItem>> getTomasDelDia() {
        return tomasVisibles;
    }

    public void marcarTomada(TomaHoyItem item) {
        HistorialTomaEntity toma = new HistorialTomaEntity(
                item.getId(),
                item.getTimestampProgramado(),
                System.currentTimeMillis(),
                "TOMADA"
        );
        repository.registrarToma(toma);
    }

    public void marcarPospuesta(TomaHoyItem item) {
        HistorialTomaEntity toma = new HistorialTomaEntity(
                item.getId(),
                item.getTimestampProgramado(),
                System.currentTimeMillis(),
                "POSPUESTA"
        );
        repository.registrarToma(toma);
    }

    public void marcarOmitida(TomaHoyItem item) {
        HistorialTomaEntity toma = new HistorialTomaEntity(
                item.getId(),
                item.getTimestampProgramado(),
                System.currentTimeMillis(),
                "OMITIDA"
        );
        repository.registrarToma(toma);
    }
}
