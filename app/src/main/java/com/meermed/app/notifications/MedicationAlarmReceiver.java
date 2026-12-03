package com.meermed.app.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.data.local.MeerMedDatabase;

public class MedicationAlarmReceiver extends BroadcastReceiver {

    public static final String EXTRA_MEDICAMENTO_ID = "extra_medicamento_id";
    public static final String EXTRA_NOMBRE = "extra_nombre";
    public static final String EXTRA_DOSIS = "extra_dosis";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        int medicamentoId = intent.getIntExtra(EXTRA_MEDICAMENTO_ID, 0);
        String nombre = intent.getStringExtra(EXTRA_NOMBRE);
        String dosis = intent.getStringExtra(EXTRA_DOSIS);

        if (nombre == null || nombre.isEmpty()) {
            nombre = "Medicamento";
        }
        if (dosis == null) {
            dosis = "";
        }

        int notificationId = medicamentoId > 0 ? medicamentoId : (int) System.currentTimeMillis();
        NotificationHelper.mostrarNotificacionMedicamento(context, notificationId, nombre, dosis);

        if (medicamentoId > 0) {
            final PendingResult pendingResult = goAsync();
            final Context appContext = context.getApplicationContext();
            MeerMedDatabase.databaseWriteExecutor.execute(() -> {
                try {
                    MedicamentoEntity med = MeerMedDatabase.getInstance(appContext)
                            .medicamentoDao()
                            .getMedicamentoPorIdSync(medicamentoId);
                    if (med != null && med.isActivo()) {
                        AlarmScheduler.programarAlarmaMedicamento(appContext, med);
                    }
                } finally {
                    pendingResult.finish();
                }
            });
        }
    }
}
