package com.meermed.app;

import com.meermed.app.data.local.HistorialConMedicamento;
import com.meermed.app.data.local.HistorialTomaEntity;
import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.notifications.AlarmScheduler;
import com.meermed.app.ui.hoy.TomaHoyItem;
import com.meermed.app.utils.DateTimeUtils;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DateTimeUtilsTest {

    private long getInicioDiaHoy(int hora, int minuto) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hora);
        cal.set(Calendar.MINUTE, minuto);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    @Test
    public void calcularTomasTratamiento_generaExactoPara3DiasCada8h() {
        long base = getInicioDiaHoy(8, 0);
        MedicamentoEntity med = new MedicamentoEntity(
                "Amoxicilina", "500 mg", 8, "08:00", 3, base, null, true, "");
        med.setId(1);

        List<TomaHoyItem> items = DateTimeUtils.calcularTomasTratamiento(
                Collections.singletonList(med), base);

        assertEquals(9, items.size());
        assertEquals(1, items.get(0).getDiaNumero());
        assertEquals(3, items.get(0).getTotalDias());
        assertEquals(3, items.get(items.size() - 1).getDiaNumero());
    }

    @Test
    public void calcularTomasTratamiento_generaExactoParaVariasDuracionesYFrecuencias() {
        long base = getInicioDiaHoy(8, 0);

        MedicamentoEntity m5d8h = new MedicamentoEntity("Med1", "10 mg", 8, "08:00", 5, base, null, true, "");
        assertEquals(15, DateTimeUtils.calcularTomasTratamiento(Collections.singletonList(m5d8h), base).size());

        MedicamentoEntity m7d12h = new MedicamentoEntity("Med2", "10 mg", 12, "08:00", 7, base, null, true, "");
        assertEquals(14, DateTimeUtils.calcularTomasTratamiento(Collections.singletonList(m7d12h), base).size());

        MedicamentoEntity m10d24h = new MedicamentoEntity("Med3", "10 mg", 24, "08:00", 10, base, null, true, "");
        assertEquals(10, DateTimeUtils.calcularTomasTratamiento(Collections.singletonList(m10d24h), base).size());

        MedicamentoEntity m1d6h = new MedicamentoEntity("Med4", "10 mg", 6, "00:00", 1, getInicioDiaHoy(0, 0), null, true, "");
        assertEquals(4, DateTimeUtils.calcularTomasTratamiento(Collections.singletonList(m1d6h), getInicioDiaHoy(0, 0)).size());
    }

    @Test
    public void calcularTomasTratamiento_ignoraMedicamentoInactivo() {
        long base = getInicioDiaHoy(8, 0);
        MedicamentoEntity inactivo = new MedicamentoEntity(
                "Ibuprofeno", "400 mg", 8, "08:00", 3, base, null, false, "");

        List<TomaHoyItem> items = DateTimeUtils.calcularTomasTratamiento(
                Collections.singletonList(inactivo), base);

        assertTrue(items.isEmpty());
    }

    @Test
    public void calcularTomasDelDia_filtraSoloTomasDeHoy() {
        long base = getInicioDiaHoy(8, 0);
        MedicamentoEntity med = new MedicamentoEntity(
                "Paracetamol", "500 mg", 8, "08:00", 5, base, null, true, "");

        List<TomaHoyItem> todas = DateTimeUtils.calcularTomasTratamiento(
                Collections.singletonList(med), base);
        List<TomaHoyItem> soloHoy = DateTimeUtils.calcularTomasDelDia(
                Collections.singletonList(med), base);

        assertEquals(15, todas.size());
        // 08:00 y 16:00 son hoy; 00:00 siguiente ya pertenece a mañana
        assertEquals(2, soloHoy.size());
    }

    @Test
    public void alarmScheduler_retornaCeroCuandoTerminaTratamiento() {
        long base = getInicioDiaHoy(8, 0);
        MedicamentoEntity med = new MedicamentoEntity(
                "Antibiótico", "500 mg", 12, "08:00", 2, base, null, true, "");

        long dentroDeRango = AlarmScheduler.calcularProximaTomaMedicamento(med, base + 3600L * 1000L);
        assertEquals(base + 12L * 3600L * 1000L, dentroDeRango);

        long fueraDeRango = AlarmScheduler.calcularProximaTomaMedicamento(
                med, base + 48L * 3600L * 1000L);
        assertEquals(0L, fueraDeRango);
    }

    @Test
    public void calcularPorcentajeCumplimiento_calculaUltimos7Dias() {
        long ahora = getInicioDiaHoy(12, 0);
        long desde7 = DateTimeUtils.getTimestampHaceSieteDias(ahora);

        List<HistorialConMedicamento> lista = new ArrayList<>();
        HistorialConMedicamento h1 = new HistorialConMedicamento();
        h1.historialToma = new HistorialTomaEntity(1, ahora - 10000L, ahora, "TOMADA");

        HistorialConMedicamento h2 = new HistorialConMedicamento();
        h2.historialToma = new HistorialTomaEntity(1, ahora - 20000L, ahora, "OMITIDA");

        HistorialConMedicamento h3 = new HistorialConMedicamento();
        h3.historialToma = new HistorialTomaEntity(1, ahora - 30000L, ahora, "TOMADA");

        // Toma antigua (>7 días) no debe contar
        HistorialConMedicamento hAntigua = new HistorialConMedicamento();
        hAntigua.historialToma = new HistorialTomaEntity(1, desde7 - 86400000L, desde7, "OMITIDA");

        lista.addAll(Arrays.asList(h1, h2, h3, hAntigua));

        int porcentaje = DateTimeUtils.calcularPorcentajeCumplimiento(lista, desde7);
        assertEquals(66, porcentaje);
    }
}
