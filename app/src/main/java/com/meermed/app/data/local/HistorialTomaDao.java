package com.meermed.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface HistorialTomaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(HistorialTomaEntity toma);

    @Transaction
    @Query("SELECT * FROM historial_tomas ORDER BY fecha_hora_programada DESC, id DESC")
    LiveData<List<HistorialConMedicamento>> getHistorialCompleto();

    @Transaction
    @Query("SELECT * FROM historial_tomas WHERE fecha_hora_programada >= :desdeTimestamp ORDER BY fecha_hora_programada DESC")
    LiveData<List<HistorialConMedicamento>> getHistorialUltimos7Dias(long desdeTimestamp);

    @Query("SELECT COUNT(*) FROM historial_tomas WHERE fecha_hora_programada >= :desdeTimestamp AND estado = 'TOMADA'")
    LiveData<Integer> getConteoTomadasUltimos7Dias(long desdeTimestamp);

    @Query("SELECT COUNT(*) FROM historial_tomas WHERE fecha_hora_programada >= :desdeTimestamp")
    LiveData<Integer> getConteoTotalUltimos7Dias(long desdeTimestamp);
}
