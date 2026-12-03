package com.meermed.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MedicamentoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MedicamentoEntity medicamento);

    @Update
    void update(MedicamentoEntity medicamento);

    @Delete
    void delete(MedicamentoEntity medicamento);

    @Query("SELECT * FROM medicamentos ORDER BY nombre ASC")
    LiveData<List<MedicamentoEntity>> getTodosMedicamentos();

    @Query("SELECT * FROM medicamentos WHERE activo = 1 ORDER BY nombre ASC")
    LiveData<List<MedicamentoEntity>> getMedicamentosActivos();

    @Query("SELECT * FROM medicamentos WHERE activo = 1 ORDER BY nombre ASC")
    List<MedicamentoEntity> getMedicamentosActivosSync();

    @Query("SELECT * FROM medicamentos WHERE id = :id LIMIT 1")
    LiveData<MedicamentoEntity> getMedicamentoPorId(int id);

    @Query("SELECT * FROM medicamentos WHERE id = :id LIMIT 1")
    MedicamentoEntity getMedicamentoPorIdSync(int id);

    @Query("SELECT * FROM medicamentos WHERE nombre LIKE '%' || :query || '%' ORDER BY nombre ASC")
    LiveData<List<MedicamentoEntity>> buscarMedicamentos(String query);
}
