package com.meermed.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {MedicamentoEntity.class, HistorialTomaEntity.class},
    version = 2,
    exportSchema = false
)
public abstract class MeerMedDatabase extends RoomDatabase {

    public abstract MedicamentoDao medicamentoDao();
    public abstract HistorialTomaDao historialTomaDao();

    private static volatile MeerMedDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE medicamentos ADD COLUMN duracion_dias INTEGER NOT NULL DEFAULT 7");
            db.execSQL("ALTER TABLE medicamentos ADD COLUMN fecha_inicio_timestamp INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static MeerMedDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (MeerMedDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MeerMedDatabase.class,
                            "meermed_database"
                    )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
