package com.meermed.app.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.meermed.app.data.local.MeerMedDatabase;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action)
                && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            return;
        }

        final PendingResult pendingResult = goAsync();
        final Context appContext = context.getApplicationContext();
        MeerMedDatabase.databaseWriteExecutor.execute(() -> {
            try {
                AlarmScheduler.reprogramarTodasLasAlarmas(appContext);
            } finally {
                pendingResult.finish();
            }
        });
    }
}
