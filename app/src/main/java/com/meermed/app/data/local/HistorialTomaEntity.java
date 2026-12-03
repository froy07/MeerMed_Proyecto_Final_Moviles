package com.meermed.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "historial_tomas",
    foreignKeys = @ForeignKey(
        entity = MedicamentoEntity.class,
        parentColumns = "id",
        childColumns = "medicamento_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("medicamento_id")}
)
public class HistorialTomaEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "medicamento_id")
    private int medicamentoId;

    @ColumnInfo(name = "fecha_hora_programada")
    private long fechaHoraProgramada;

    @ColumnInfo(name = "fecha_hora_real")
    private Long fechaHoraReal;

    @NonNull
    @ColumnInfo(name = "estado")
    private String estado; // "TOMADA", "OMITIDA", "POSPUESTA"

    public HistorialTomaEntity(int medicamentoId, long fechaHoraProgramada, Long fechaHoraReal, @NonNull String estado) {
        this.medicamentoId = medicamentoId;
        this.fechaHoraProgramada = fechaHoraProgramada;
        this.fechaHoraReal = fechaHoraReal;
        this.estado = estado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicamentoId() { return medicamentoId; }
    public void setMedicamentoId(int medicamentoId) { this.medicamentoId = medicamentoId; }

    public long getFechaHoraProgramada() { return fechaHoraProgramada; }
    public void setFechaHoraProgramada(long fechaHoraProgramada) { this.fechaHoraProgramada = fechaHoraProgramada; }

    public Long getFechaHoraReal() { return fechaHoraReal; }
    public void setFechaHoraReal(Long fechaHoraReal) { this.fechaHoraReal = fechaHoraReal; }

    @NonNull
    public String getEstado() { return estado; }
    public void setEstado(@NonNull String estado) { this.estado = estado; }
}
