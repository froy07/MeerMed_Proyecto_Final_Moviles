package com.meermed.app.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.data.local.MeerMedDatabase;
import com.meermed.app.utils.DateTimeUtils;

import java.util.List;

public class AlarmScheduler {

    public static void programarAlarmaMedicamento(Context context, MedicamentoEntity medicamento) {
        if (context == null || medicamento == null || !medicamento.isActivo()) {
            return;
        }

        long proximaTomaMillis = calcularProximaTomaMedicamento(medicamento, System.currentTimeMillis());
        if (proximaTomaMillis <= 0) {
            cancelarAlarmaMedicamento(context, medicamento.getId());
            return;
        }

        Intent intent = new Intent(context, MedicationAlarmReceiver.class);
        intent.putExtra(MedicationAlarmReceiver.EXTRA_MEDICAMENTO_ID, medicamento.getId());
        intent.putExtra(MedicationAlarmReceiver.EXTRA_NOMBRE, medicamento.getNombre());
        intent.putExtra(MedicationAlarmReceiver.EXTRA_DOSIS, medicamento.getDosis());

        int requestCode = medicamento.getId();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        programarAlarmManager(context, proximaTomaMillis, pendingIntent);
    }

    public static void reprogramarTodasLasAlarmas(Context context) {
        if (context == null) return;
        List<MedicamentoEntity> activos = MeerMedDatabase.getInstance(context)
                .medicamentoDao()
                .getMedicamentosActivosSync();
        if (activos == null) return;
        for (MedicamentoEntity med : activos) {
            programarAlarmaMedicamento(context, med);
        }
    }

    public static void programarAlarmaPospuesta(Context context, int medicamentoId, String nombre, String dosis, int minutos) {
        if (context == null || minutos <= 0) return;

        long triggerTimeMillis = System.currentTimeMillis() + (minutos * 60 * 1000L);

        Intent intent = new Intent(context, MedicationAlarmReceiver.class);
        intent.putExtra(MedicationAlarmReceiver.EXTRA_MEDICAMENTO_ID, medicamentoId);
        intent.putExtra(MedicationAlarmReceiver.EXTRA_NOMBRE, nombre);
        intent.putExtra(MedicationAlarmReceiver.EXTRA_DOSIS, dosis);

        int requestCode = medicamentoId + 100000;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        programarAlarmManager(context, triggerTimeMillis, pendingIntent);
    }

    public static void cancelarAlarmaMedicamento(Context context, int medicamentoId) {
        if (context == null || medicamentoId <= 0) return;

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, MedicationAlarmReceiver.class);

        PendingIntent piNormal = PendingIntent.getBroadcast(
                context,
                medicamentoId,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (piNormal != null) {
            alarmManager.cancel(piNormal);
            piNormal.cancel();
        }

        PendingIntent piPospuesto = PendingIntent.getBroadcast(
                context,
                medicamentoId + 100000,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (piPospuesto != null) {
            alarmManager.cancel(piPospuesto);
            piPospuesto.cancel();
        }
    }

    private static void programarAlarmManager(Context context, long triggerTimeMillis, PendingIntent pendingIntent) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent);
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent);
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent);
            }
        } catch (SecurityException e) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent);
        }
    }

    public static long calcularProximaTomaMedicamento(MedicamentoEntity medicamento, long ahoraMillis) {
        if (medicamento == null || medicamento.getHoraInicio() == null || !medicamento.getHoraInicio().contains(":")) {
            return 0;
        }

        int frecuencia = medicamento.getFrecuenciaHoras();
        if (frecuencia <= 0) frecuencia = 24;

        int duracionDias = medicamento.getDuracionDias();
        if (duracionDias <= 0) duracionDias = 7;

        long baseFecha = medicamento.getFechaInicioTimestamp() > 0
                ? medicamento.getFechaInicioTimestamp()
                : ahoraMillis;
        long inicioMillis = DateTimeUtils.calcularInicioTratamiento(medicamento.getHoraInicio(), baseFecha);
        long finExclusivoMillis = inicioMillis + (duracionDias * DateTimeUtils.MILLIS_POR_DIA);
        long pasoMillis = frecuencia * DateTimeUtils.MILLIS_POR_HORA;

        long t = inicioMillis;
        while (t <= ahoraMillis && t < finExclusivoMillis) {
            t += pasoMillis;
        }

        return t < finExclusivoMillis ? t : 0L;
    }
}
