package com.meermed.app.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.meermed.app.data.local.HistorialConMedicamento;
import com.meermed.app.data.local.HistorialTomaDao;
import com.meermed.app.data.local.HistorialTomaEntity;
import com.meermed.app.data.local.MedicamentoDao;
import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.data.local.MeerMedDatabase;

import java.util.List;
import java.util.concurrent.Future;

public class MeerMedRepository {

    private final MedicamentoDao medicamentoDao;
    private final HistorialTomaDao historialTomaDao;
    private final LiveData<List<MedicamentoEntity>> todosMedicamentos;
    private final LiveData<List<MedicamentoEntity>> medicamentosActivos;
    private final LiveData<List<HistorialConMedicamento>> historialCompleto;

    public MeerMedRepository(Application application) {
        MeerMedDatabase db = MeerMedDatabase.getInstance(application);
        medicamentoDao = db.medicamentoDao();
        historialTomaDao = db.historialTomaDao();
        todosMedicamentos = medicamentoDao.getTodosMedicamentos();
        medicamentosActivos = medicamentoDao.getMedicamentosActivos();
        historialCompleto = historialTomaDao.getHistorialCompleto();
    }

    public LiveData<List<MedicamentoEntity>> getTodosMedicamentos() {
        return todosMedicamentos;
    }

    public LiveData<List<MedicamentoEntity>> getMedicamentosActivos() {
        return medicamentosActivos;
    }

    public LiveData<MedicamentoEntity> getMedicamentoPorId(int id) {
        return medicamentoDao.getMedicamentoPorId(id);
    }

    public LiveData<List<MedicamentoEntity>> buscarMedicamentos(String query) {
        return medicamentoDao.buscarMedicamentos(query);
    }

    public void insertarMedicamento(MedicamentoEntity medicamento, OnInsertListener listener) {
        MeerMedDatabase.databaseWriteExecutor.execute(() -> {
            long id = medicamentoDao.insert(medicamento);
            if (listener != null) {
                listener.onInserted((int) id);
            }
        });
    }

    public void actualizarMedicamento(MedicamentoEntity medicamento) {
        MeerMedDatabase.databaseWriteExecutor.execute(() ->
                medicamentoDao.update(medicamento));
    }

    public void eliminarMedicamento(MedicamentoEntity medicamento) {
        MeerMedDatabase.databaseWriteExecutor.execute(() ->
                medicamentoDao.delete(medicamento));
    }

    public List<MedicamentoEntity> getMedicamentosActivosSync() {
        try {
            Future<List<MedicamentoEntity>> future = MeerMedDatabase.databaseWriteExecutor.submit(
                    medicamentoDao::getMedicamentosActivosSync);
            return future.get();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public LiveData<List<HistorialConMedicamento>> getHistorialCompleto() {
        return historialCompleto;
    }

    public LiveData<List<HistorialConMedicamento>> getHistorialUltimos7Dias(long desdeTimestamp) {
        return historialTomaDao.getHistorialUltimos7Dias(desdeTimestamp);
    }

    public void registrarToma(HistorialTomaEntity toma) {
        MeerMedDatabase.databaseWriteExecutor.execute(() ->
                historialTomaDao.insert(toma));
    }

    public interface OnInsertListener {
        void onInserted(int idGenerated);
    }
}
