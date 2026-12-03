package com.meermed.app.utils;

import com.meermed.app.data.local.HistorialConMedicamento;
import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.ui.hoy.TomaHoyItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DateTimeUtils {

    public static final long MILLIS_POR_HORA = 3600L * 1000L;
    public static final long MILLIS_POR_DIA = 24L * MILLIS_POR_HORA;

    public static long calcularInicioTratamiento(String horaInicioStr, long fechaBaseMillis) {
        if (horaInicioStr == null || !horaInicioStr.contains(":")) {
            return fechaBaseMillis > 0 ? fechaBaseMillis : System.currentTimeMillis();
        }
        String[] partes = horaInicioStr.split(":");
        int horaBase;
        int minutoBase;
        try {
            horaBase = Integer.parseInt(partes[0].trim());
            minutoBase = Integer.parseInt(partes[1].trim());
        } catch (NumberFormatException e) {
            return fechaBaseMillis > 0 ? fechaBaseMillis : System.currentTimeMillis();
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(fechaBaseMillis > 0 ? fechaBaseMillis : System.currentTimeMillis());
        cal.set(Calendar.HOUR_OF_DAY, Math.max(0, Math.min(23, horaBase)));
        cal.set(Calendar.MINUTE, Math.max(0, Math.min(59, minutoBase)));
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static List<TomaHoyItem> calcularTomasTratamiento(List<MedicamentoEntity> medicamentos) {
        return calcularTomasTratamiento(medicamentos, System.currentTimeMillis());
    }

    public static List<TomaHoyItem> calcularTomasTratamiento(List<MedicamentoEntity> medicamentos, long referenceNowMillis) {
        List<TomaHoyItem> tomas = new ArrayList<>();
        if (medicamentos == null || medicamentos.isEmpty()) {
            return tomas;
        }

        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        for (MedicamentoEntity med : medicamentos) {
            if (med == null || !med.isActivo()) continue;

            String horaInicioStr = med.getHoraInicio();
            if (horaInicioStr == null || !horaInicioStr.contains(":")) continue;

            String[] partes = horaInicioStr.split(":");
            try {
                Integer.parseInt(partes[0].trim());
                Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                continue;
            }

            int frecuencia = med.getFrecuenciaHoras();
            if (frecuencia <= 0) frecuencia = 24;

            int duracionDias = med.getDuracionDias();
            if (duracionDias <= 0) duracionDias = 7;

            long baseFecha = med.getFechaInicioTimestamp() > 0 ? med.getFechaInicioTimestamp() : referenceNowMillis;
            long inicioMillis = calcularInicioTratamiento(horaInicioStr, baseFecha);
            long finExclusivoMillis = inicioMillis + (duracionDias * MILLIS_POR_DIA);
            long pasoMillis = frecuencia * MILLIS_POR_HORA;

            for (long t = inicioMillis; t < finExclusivoMillis; t += pasoMillis) {
                int diaNumero = (int) ((t - inicioMillis) / MILLIS_POR_DIA) + 1;
                if (diaNumero < 1) diaNumero = 1;
                if (diaNumero > duracionDias) diaNumero = duracionDias;

                String horaFormat = timeFormat.format(new Date(t));
                String fechaFormateada = formatFechaToma(t, referenceNowMillis);

                tomas.add(new TomaHoyItem(
                        med.getId(),
                        med.getNombre(),
                        med.getDosis(),
                        horaFormat,
                        med.getRutaFoto(),
                        t,
                        diaNumero,
                        duracionDias,
                        fechaFormateada
                ));
            }
        }

        Collections.sort(tomas, Comparator.comparingLong(TomaHoyItem::getTimestampProgramado));
        return tomas;
    }

    public static List<TomaHoyItem> calcularTomasDelDia(List<MedicamentoEntity> medicamentos) {
        return calcularTomasDelDia(medicamentos, System.currentTimeMillis());
    }

    public static List<TomaHoyItem> calcularTomasDelDia(List<MedicamentoEntity> medicamentos, long referenceNowMillis) {
        List<TomaHoyItem> todas = calcularTomasTratamiento(medicamentos, referenceNowMillis);
        List<TomaHoyItem> hoy = new ArrayList<>();
        for (TomaHoyItem item : todas) {
            if (esHoy(item.getTimestampProgramado(), referenceNowMillis)) {
                hoy.add(item);
            }
        }
        return hoy;
    }

    public static int calcularCantidadTarjetasEsperadas(int frecuenciaHoras, int duracionDias) {
        if (frecuenciaHoras <= 0 || duracionDias <= 0) return 0;
        long totalHoras = duracionDias * 24L;
        return (int) ((totalHoras + frecuenciaHoras - 1) / frecuenciaHoras);
    }

    public static boolean esHoy(long timestamp) {
        return esHoy(timestamp, System.currentTimeMillis());
    }

    public static boolean esHoy(long timestamp, long referenceNowMillis) {
        Calendar calObj = Calendar.getInstance();
        calObj.setTimeInMillis(timestamp);
        Calendar calHoy = Calendar.getInstance();
        calHoy.setTimeInMillis(referenceNowMillis);
        return esMismoDia(calObj, calHoy);
    }

    public static String formatFechaToma(long timestamp, long referenceNowMillis) {
        if (timestamp <= 0) return "--:--";

        Calendar calObj = Calendar.getInstance();
        calObj.setTimeInMillis(timestamp);

        Calendar calHoy = Calendar.getInstance();
        calHoy.setTimeInMillis(referenceNowMillis);

        Calendar calManana = Calendar.getInstance();
        calManana.setTimeInMillis(referenceNowMillis);
        calManana.add(Calendar.DAY_OF_YEAR, 1);

        Calendar calAyer = Calendar.getInstance();
        calAyer.setTimeInMillis(referenceNowMillis);
        calAyer.add(Calendar.DAY_OF_YEAR, -1);

        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String hora = timeFormat.format(new Date(timestamp));

        if (esMismoDia(calObj, calHoy)) {
            return "Hoy, " + hora;
        } else if (esMismoDia(calObj, calManana)) {
            return "Mañana, " + hora;
        } else if (esMismoDia(calObj, calAyer)) {
            return "Ayer, " + hora;
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM, HH:mm", Locale.getDefault());
            return dateFormat.format(new Date(timestamp));
        }
    }

    public static String formatFechaHora(long timestamp) {
        if (timestamp <= 0) return "--:--";

        Calendar calObj = Calendar.getInstance();
        calObj.setTimeInMillis(timestamp);

        Calendar calHoy = Calendar.getInstance();
        Calendar calAyer = Calendar.getInstance();
        calAyer.add(Calendar.DAY_OF_YEAR, -1);

        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String hora = timeFormat.format(new Date(timestamp));

        if (esMismoDia(calObj, calHoy)) {
            return "Hoy, " + hora;
        } else if (esMismoDia(calObj, calAyer)) {
            return "Ayer, " + hora;
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            return dateFormat.format(new Date(timestamp));
        }
    }

    private static boolean esMismoDia(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    public static long getTimestampHaceSieteDias() {
        return getTimestampHaceSieteDias(System.currentTimeMillis());
    }

    public static long getTimestampHaceSieteDias(long referenceNowMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(referenceNowMillis);
        cal.add(Calendar.DAY_OF_YEAR, -7);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static int calcularPorcentajeCumplimiento(List<HistorialConMedicamento> lista, long desdeTimestamp) {
        if (lista == null || lista.isEmpty()) return 0;
        int tomadas = 0;
        int total = 0;
        for (HistorialConMedicamento item : lista) {
            if (item == null || item.historialToma == null) continue;
            if (item.historialToma.getFechaHoraProgramada() >= desdeTimestamp) {
                total++;
                if ("TOMADA".equals(item.historialToma.getEstado())) {
                    tomadas++;
                }
            }
        }
        return total > 0 ? (tomadas * 100) / total : 0;
    }
}
