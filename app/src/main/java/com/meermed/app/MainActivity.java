package com.meermed.app;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.meermed.app.databinding.ActivityMainBinding;
import com.meermed.app.notifications.NotificationHelper;
import com.meermed.app.ui.historial.HistorialFragment;
import com.meermed.app.ui.hoy.HoyFragment;
import com.meermed.app.ui.medicamentos.MedicamentosFragment;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "meermed_prefs";
    private static final String KEY_EXACT_ALARM_PROMPTED = "exact_alarm_prompted";

    private ActivityMainBinding binding;

    private final HoyFragment hoyFragment = new HoyFragment();
    private final MedicamentosFragment medicamentosFragment = new MedicamentosFragment();
    private final HistorialFragment historialFragment = new HistorialFragment();

    private final ActivityResultLauncher<String> requestNotificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NotificationHelper.crearCanalNotificaciones(this);
        solicitarPermisoNotificaciones();
        verificarPermisoAlarmasExactas();

        if (savedInstanceState == null) {
            cargarFragmento(hoyFragment);
        }

        configurarNavegacion();
    }

    private void solicitarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void verificarPermisoAlarmasExactas() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            if (alarmManager != null
                    && !alarmManager.canScheduleExactAlarms()
                    && !prefs.getBoolean(KEY_EXACT_ALARM_PROMPTED, false)) {
                prefs.edit().putBoolean(KEY_EXACT_ALARM_PROMPTED, true).apply();
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.permiso_alarma_exacta_titulo)
                        .setMessage(R.string.permiso_alarma_exacta_mensaje)
                        .setNegativeButton(R.string.action_cancelar, null)
                        .setPositiveButton(R.string.action_configurar, (dialog, which) -> {
                            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                            intent.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        })
                        .show();
            }
        }
    }

    private void configurarNavegacion() {
        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_hoy) {
                cargarFragmento(hoyFragment);
                return true;
            } else if (id == R.id.nav_medicamentos) {
                cargarFragmento(medicamentosFragment);
                return true;
            } else if (id == R.id.nav_historial) {
                cargarFragmento(historialFragment);
                return true;
            }
            return false;
        });

        binding.bottomNavigationView.setSelectedItemId(R.id.nav_hoy);
    }

    private void cargarFragmento(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainerView, fragment)
                .commit();
    }
}
