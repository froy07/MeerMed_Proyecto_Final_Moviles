package com.meermed.app.ui.hoy;

public class TomaHoyItem {

    private final int id;
    private final String nombreMedicamento;
    private final String dosis;
    private final String horaProgramada;
    private final String rutaFoto;
    private final long timestampProgramado;
    private final int diaNumero;
    private final int totalDias;
    private final String fechaFormateada;
    private String ultimoEstado; // "TOMADA", "POSPUESTA", "OMITIDA" o null

    public TomaHoyItem(int id, String nombreMedicamento, String dosis,
                       String horaProgramada, String rutaFoto, long timestampProgramado,
                       int diaNumero, int totalDias, String fechaFormateada) {
        this.id = id;
        this.nombreMedicamento = nombreMedicamento;
        this.dosis = dosis;
        this.horaProgramada = horaProgramada;
        this.rutaFoto = rutaFoto;
        this.timestampProgramado = timestampProgramado;
        this.diaNumero = diaNumero;
        this.totalDias = totalDias;
        this.fechaFormateada = fechaFormateada;
    }

    public TomaHoyItem(int id, String nombreMedicamento, String dosis,
                       String horaProgramada, String rutaFoto, long timestampProgramado) {
        this(id, nombreMedicamento, dosis, horaProgramada, rutaFoto, timestampProgramado,
                1, 1, horaProgramada);
    }

    public int getId() { return id; }
    public String getNombreMedicamento() { return nombreMedicamento; }
    public String getDosis() { return dosis; }
    public String getHoraProgramada() { return horaProgramada; }
    public String getRutaFoto() { return rutaFoto; }
    public long getTimestampProgramado() { return timestampProgramado; }
    public int getDiaNumero() { return diaNumero; }
    public int getTotalDias() { return totalDias; }
    public String getFechaFormateada() { return fechaFormateada; }
    public String getUltimoEstado() { return ultimoEstado; }
    public void setUltimoEstado(String ultimoEstado) { this.ultimoEstado = ultimoEstado; }
}
