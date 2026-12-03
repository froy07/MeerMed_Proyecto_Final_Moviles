package com.meermed.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "medicamentos")
public class MedicamentoEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @NonNull
    @ColumnInfo(name = "nombre")
    private String nombre;

    @NonNull
    @ColumnInfo(name = "dosis")
    private String dosis;

    @ColumnInfo(name = "frecuencia_horas")
    private int frecuenciaHoras;

    @NonNull
    @ColumnInfo(name = "hora_inicio")
    private String horaInicio;

    @ColumnInfo(name = "duracion_dias")
    private int duracionDias = 7;

    @ColumnInfo(name = "fecha_inicio_timestamp")
    private long fechaInicioTimestamp;

    @ColumnInfo(name = "ruta_foto")
    private String rutaFoto;

    @ColumnInfo(name = "activo")
    private boolean activo = true;

    @ColumnInfo(name = "notas")
    private String notas;

    public MedicamentoEntity(@NonNull String nombre, @NonNull String dosis, int frecuenciaHoras,
                             @NonNull String horaInicio, int duracionDias, long fechaInicioTimestamp,
                             String rutaFoto, boolean activo, String notas) {
        this.nombre = nombre;
        this.dosis = dosis;
        this.frecuenciaHoras = frecuenciaHoras;
        this.horaInicio = horaInicio;
        this.duracionDias = duracionDias > 0 ? duracionDias : 7;
        this.fechaInicioTimestamp = fechaInicioTimestamp;
        this.rutaFoto = rutaFoto;
        this.activo = activo;
        this.notas = notas;
    }

    @Ignore
    public MedicamentoEntity(@NonNull String nombre, @NonNull String dosis, int frecuenciaHoras,
                             @NonNull String horaInicio, String rutaFoto, boolean activo, String notas) {
        this(nombre, dosis, frecuenciaHoras, horaInicio, 7, 0L, rutaFoto, activo, notas);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getNombre() { return nombre; }
    public void setNombre(@NonNull String nombre) { this.nombre = nombre; }

    @NonNull
    public String getDosis() { return dosis; }
    public void setDosis(@NonNull String dosis) { this.dosis = dosis; }

    public int getFrecuenciaHoras() { return frecuenciaHoras; }
    public void setFrecuenciaHoras(int frecuenciaHoras) { this.frecuenciaHoras = frecuenciaHoras; }

    @NonNull
    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(@NonNull String horaInicio) { this.horaInicio = horaInicio; }

    public int getDuracionDias() { return duracionDias; }
    public void setDuracionDias(int duracionDias) { this.duracionDias = duracionDias; }

    public long getFechaInicioTimestamp() { return fechaInicioTimestamp; }
    public void setFechaInicioTimestamp(long fechaInicioTimestamp) { this.fechaInicioTimestamp = fechaInicioTimestamp; }

    public String getRutaFoto() { return rutaFoto; }
    public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
