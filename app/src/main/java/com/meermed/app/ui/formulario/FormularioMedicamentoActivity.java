package com.meermed.app.ui.formulario;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.meermed.app.R;
import com.meermed.app.data.local.MedicamentoEntity;
import com.meermed.app.databinding.ActivityFormularioMedicamentoBinding;
import com.meermed.app.notifications.AlarmScheduler;
import com.meermed.app.utils.CameraFileHelper;
import com.meermed.app.utils.DateTimeUtils;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class FormularioMedicamentoActivity extends AppCompatActivity {

    public static final String EXTRA_MEDICAMENTO_ID = "extra_medicamento_id";

    private ActivityFormularioMedicamentoBinding binding;
    private FormularioViewModel viewModel;

    private int medicamentoId = 0;
    private int horaSeleccionada = 8;
    private int minutoSeleccionado = 0;
    private int frecuenciaHoras = 8;
    private int duracionDias = 7;
    private long fechaInicioExistente = 0L;
    private String rutaFotoActual = null;
    private String tempFotoPath = null;
    private boolean esEdicionCargada = false;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormularioMedicamentoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(FormularioViewModel.class);
        medicamentoId = getIntent().getIntExtra(EXTRA_MEDICAMENTO_ID, 0);

        configurarCameraLaunchers();
        configurarToolbar();
        configurarChipGroup();
        configurarChipGroupDuracion();
        configurarSelectorHora();
        configurarValidacionEnTiempoReal();
        configurarBotones();
        actualizarPreviewTarjetas();

        if (medicamentoId > 0) {
            cargarDatosMedicamento();
        }
    }

    private void configurarCameraLaunchers() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        lanzarCamara();
                    } else {
                        Toast.makeText(this,
                                "Se requiere permiso de cámara para tomar la foto del medicamento",
                                Toast.LENGTH_LONG).show();
                    }
                }
        );

        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                exito -> {
                    if (exito && tempFotoPath != null) {
                        rutaFotoActual = tempFotoPath;
                        cargarPreviewFoto(rutaFotoActual);
                        Toast.makeText(this, "Foto capturada correctamente", Toast.LENGTH_SHORT).show();
                    } else if (tempFotoPath != null) {
                        File orphaned = new File(tempFotoPath);
                        if (orphaned.exists()) {
                            //noinspection ResultOfMethodCallIgnored
                            orphaned.delete();
                        }
                        tempFotoPath = null;
                    }
                }
        );

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        try {
                            File copied = CameraFileHelper.copiarUriAArchivoPrivado(this, uri);
                            rutaFotoActual = copied.getAbsolutePath();
                            cargarPreviewFoto(rutaFotoActual);
                            Toast.makeText(this, "Foto cargada correctamente", Toast.LENGTH_SHORT).show();
                        } catch (IOException e) {
                            Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void solicitarPermisoOTomarFoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            lanzarCamara();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void lanzarCamara() {
        try {
            File photoFile = CameraFileHelper.crearArchivoFoto(this);
            tempFotoPath = photoFile.getAbsolutePath();
            Uri photoUri = CameraFileHelper.obtenerUriParaArchivo(this, photoFile);
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            Toast.makeText(this, "Error al crear archivo de imagen", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarPreviewFoto(String path) {
        if (path != null && !path.isEmpty() && new File(path).exists()) {
            Glide.with(this)
                    .load(new File(path))
                    .placeholder(R.drawable.ic_medication_placeholder)
                    .error(R.drawable.ic_medication_placeholder)
                    .centerCrop()
                    .into(binding.ivFotoPreview);
            binding.btnQuitarFoto.setVisibility(View.VISIBLE);
        } else {
            binding.ivFotoPreview.setImageResource(R.drawable.ic_medication_placeholder);
            binding.btnQuitarFoto.setVisibility(View.GONE);
        }
    }

    private void configurarToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(
                    medicamentoId == 0
                            ? getString(R.string.title_agregar_medicamento)
                            : getString(R.string.title_editar_medicamento));
        }
    }

    private void cargarDatosMedicamento() {
        viewModel.getMedicamentoPorId(medicamentoId).observe(this, med -> {
            if (med != null && !esEdicionCargada) {
                esEdicionCargada = true;
                binding.etNombre.setText(med.getNombre());
                binding.etDosis.setText(med.getDosis());
                binding.etNotas.setText(med.getNotas());
                rutaFotoActual = med.getRutaFoto();
                fechaInicioExistente = med.getFechaInicioTimestamp();
                cargarPreviewFoto(rutaFotoActual);

                if (med.getHoraInicio() != null && med.getHoraInicio().contains(":")) {
                    String[] partes = med.getHoraInicio().split(":");
                    try {
                        horaSeleccionada = Integer.parseInt(partes[0].trim());
                        minutoSeleccionado = Integer.parseInt(partes[1].trim());
                        actualizarCampoHora();
                    } catch (NumberFormatException ignored) {}
                }

                frecuenciaHoras = med.getFrecuenciaHoras();
                if (frecuenciaHoras == 6) {
                    binding.chip6h.setChecked(true);
                } else if (frecuenciaHoras == 8) {
                    binding.chip8h.setChecked(true);
                } else if (frecuenciaHoras == 12) {
                    binding.chip12h.setChecked(true);
                } else if (frecuenciaHoras == 24) {
                    binding.chip24h.setChecked(true);
                } else {
                    binding.chipGroupFrecuencia.clearCheck();
                    binding.etFrecuenciaCustom.setText(String.valueOf(frecuenciaHoras));
                }

                duracionDias = med.getDuracionDias() > 0 ? med.getDuracionDias() : 7;
                if (duracionDias == 3) {
                    binding.chip3d.setChecked(true);
                } else if (duracionDias == 5) {
                    binding.chip5d.setChecked(true);
                } else if (duracionDias == 7) {
                    binding.chip7d.setChecked(true);
                } else if (duracionDias == 14) {
                    binding.chip14d.setChecked(true);
                } else if (duracionDias == 30) {
                    binding.chip30d.setChecked(true);
                } else {
                    binding.chipGroupDuracion.clearCheck();
                    binding.etDuracionDias.setText(String.valueOf(duracionDias));
                }

                actualizarPreviewTarjetas();
            }
        });
    }

    private void configurarChipGroup() {
        binding.chip8h.setChecked(true);

        binding.chipGroupFrecuencia.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int chipId = checkedIds.get(0);
            if (chipId == R.id.chip6h) {
                frecuenciaHoras = 6;
            } else if (chipId == R.id.chip8h) {
                frecuenciaHoras = 8;
            } else if (chipId == R.id.chip12h) {
                frecuenciaHoras = 12;
            } else if (chipId == R.id.chip24h) {
                frecuenciaHoras = 24;
            }
            if (!TextUtils.isEmpty(binding.etFrecuenciaCustom.getText())) {
                binding.etFrecuenciaCustom.setText("");
            }
            binding.tilFrecuenciaCustom.setError(null);
            actualizarPreviewTarjetas();
        });
    }

    private void configurarChipGroupDuracion() {
        binding.chip7d.setChecked(true);

        binding.chipGroupDuracion.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int chipId = checkedIds.get(0);
            if (chipId == R.id.chip3d) {
                duracionDias = 3;
            } else if (chipId == R.id.chip5d) {
                duracionDias = 5;
            } else if (chipId == R.id.chip7d) {
                duracionDias = 7;
            } else if (chipId == R.id.chip14d) {
                duracionDias = 14;
            } else if (chipId == R.id.chip30d) {
                duracionDias = 30;
            }
            if (!TextUtils.isEmpty(binding.etDuracionDias.getText())) {
                binding.etDuracionDias.setText("");
            }
            binding.tilDuracionDias.setError(null);
            actualizarPreviewTarjetas();
        });
    }

    private void configurarValidacionEnTiempoReal() {
        binding.etNombre.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilNombre.setError(null);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.etDosis.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilDosis.setError(null);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.etFrecuenciaCustom.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilFrecuenciaCustom.setError(null);
                String val = s != null ? s.toString().trim() : "";
                if (!val.isEmpty()) {
                    binding.chipGroupFrecuencia.clearCheck();
                    try {
                        int parsed = Integer.parseInt(val);
                        if (parsed > 0) frecuenciaHoras = parsed;
                    } catch (NumberFormatException ignored) {}
                }
                actualizarPreviewTarjetas();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.etDuracionDias.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilDuracionDias.setError(null);
                String val = s != null ? s.toString().trim() : "";
                if (!val.isEmpty()) {
                    binding.chipGroupDuracion.clearCheck();
                    try {
                        int parsed = Integer.parseInt(val);
                        if (parsed > 0) duracionDias = parsed;
                    } catch (NumberFormatException ignored) {}
                }
                actualizarPreviewTarjetas();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void actualizarPreviewTarjetas() {
        int freq = obtenerFrecuenciaActual();
        int dias = obtenerDuracionActual();
        if (freq <= 0 || dias <= 0) {
            binding.tvPreviewTarjetas.setText(getString(R.string.error_duracion_invalida));
            return;
        }
        int tarjetas = DateTimeUtils.calcularCantidadTarjetasEsperadas(freq, dias);
        String palabraTarjeta = tarjetas == 1 ? "tarjeta" : "tarjetas";
        String palabraDia = dias == 1 ? "día" : "días";
        binding.tvPreviewTarjetas.setText(getString(
                R.string.formato_preview_tarjetas,
                tarjetas,
                palabraTarjeta,
                dias,
                palabraDia,
                freq
        ));
    }

    private int obtenerFrecuenciaActual() {
        String customFrecuencia = binding.etFrecuenciaCustom.getText() != null
                ? binding.etFrecuenciaCustom.getText().toString().trim() : "";
        if (!TextUtils.isEmpty(customFrecuencia)) {
            try {
                return Integer.parseInt(customFrecuencia);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return frecuenciaHoras;
    }

    private int obtenerDuracionActual() {
        String customDuracion = binding.etDuracionDias.getText() != null
                ? binding.etDuracionDias.getText().toString().trim() : "";
        if (!TextUtils.isEmpty(customDuracion)) {
            try {
                return Integer.parseInt(customDuracion);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return duracionDias;
    }

    private void configurarSelectorHora() {
        actualizarCampoHora();
        binding.tilHoraInicio.setEndIconOnClickListener(v -> mostrarTimePicker());
        binding.etHoraInicio.setOnClickListener(v -> mostrarTimePicker());
    }

    private void mostrarTimePicker() {
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    horaSeleccionada = hourOfDay;
                    minutoSeleccionado = minute;
                    actualizarCampoHora();
                },
                horaSeleccionada,
                minutoSeleccionado,
                true
        );
        dialog.show();
    }

    private void actualizarCampoHora() {
        binding.etHoraInicio.setText(
                String.format(Locale.getDefault(), "%02d:%02d",
                        horaSeleccionada, minutoSeleccionado));
        binding.tilHoraInicio.setError(null);
    }

    private void configurarBotones() {
        binding.btnTomarFoto.setOnClickListener(v -> solicitarPermisoOTomarFoto());
        binding.btnSubirImagen.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        binding.btnQuitarFoto.setOnClickListener(v -> {
            rutaFotoActual = null;
            cargarPreviewFoto(null);
        });

        binding.btnGuardar.setOnClickListener(v -> {
            if (validarFormulario()) {
                guardarMedicamento();
            }
        });
    }

    private boolean validarFormulario() {
        boolean valido = true;

        String nombre = binding.etNombre.getText() != null
                ? binding.etNombre.getText().toString().trim() : "";
        if (TextUtils.isEmpty(nombre)) {
            binding.tilNombre.setError(getString(R.string.error_campo_requerido));
            valido = false;
        } else {
            binding.tilNombre.setError(null);
        }

        String dosis = binding.etDosis.getText() != null
                ? binding.etDosis.getText().toString().trim() : "";
        if (TextUtils.isEmpty(dosis)) {
            binding.tilDosis.setError(getString(R.string.error_campo_requerido));
            valido = false;
        } else {
            binding.tilDosis.setError(null);
        }

        String customFrecuencia = binding.etFrecuenciaCustom.getText() != null
                ? binding.etFrecuenciaCustom.getText().toString().trim() : "";
        if (!TextUtils.isEmpty(customFrecuencia)) {
            try {
                int freq = Integer.parseInt(customFrecuencia);
                if (freq <= 0) {
                    binding.tilFrecuenciaCustom.setError(getString(R.string.error_frecuencia_invalida));
                    valido = false;
                } else {
                    frecuenciaHoras = freq;
                    binding.tilFrecuenciaCustom.setError(null);
                }
            } catch (NumberFormatException e) {
                binding.tilFrecuenciaCustom.setError(getString(R.string.error_frecuencia_invalida));
                valido = false;
            }
        } else {
            if (frecuenciaHoras <= 0) {
                binding.tilFrecuenciaCustom.setError(getString(R.string.error_frecuencia_invalida));
                valido = false;
            } else {
                binding.tilFrecuenciaCustom.setError(null);
            }
        }

        String customDuracion = binding.etDuracionDias.getText() != null
                ? binding.etDuracionDias.getText().toString().trim() : "";
        if (!TextUtils.isEmpty(customDuracion)) {
            try {
                int dias = Integer.parseInt(customDuracion);
                if (dias <= 0) {
                    binding.tilDuracionDias.setError(getString(R.string.error_duracion_invalida));
                    valido = false;
                } else {
                    duracionDias = dias;
                    binding.tilDuracionDias.setError(null);
                }
            } catch (NumberFormatException e) {
                binding.tilDuracionDias.setError(getString(R.string.error_duracion_invalida));
                valido = false;
            }
        } else {
            if (duracionDias <= 0) {
                binding.tilDuracionDias.setError(getString(R.string.error_duracion_invalida));
                valido = false;
            } else {
                binding.tilDuracionDias.setError(null);
            }
        }

        String hora = binding.etHoraInicio.getText() != null
                ? binding.etHoraInicio.getText().toString().trim() : "";
        if (TextUtils.isEmpty(hora)) {
            binding.tilHoraInicio.setError(getString(R.string.error_campo_requerido));
            valido = false;
        } else {
            binding.tilHoraInicio.setError(null);
        }

        return valido;
    }

    private void guardarMedicamento() {
        String nombre = binding.etNombre.getText().toString().trim();
        String dosis = binding.etDosis.getText().toString().trim();
        String horaInicio = binding.etHoraInicio.getText().toString().trim();
        String notas = binding.etNotas.getText() != null ? binding.etNotas.getText().toString().trim() : "";

        long fechaBase = (medicamentoId > 0 && fechaInicioExistente > 0)
                ? fechaInicioExistente
                : System.currentTimeMillis();
        long fechaInicioTimestamp = DateTimeUtils.calcularInicioTratamiento(horaInicio, fechaBase);

        viewModel.guardarMedicamento(
                medicamentoId,
                nombre,
                dosis,
                frecuenciaHoras,
                horaInicio,
                duracionDias,
                fechaInicioTimestamp,
                rutaFotoActual,
                true,
                notas,
                idGuardado -> runOnUiThread(() -> {
                    MedicamentoEntity med = new MedicamentoEntity(
                            nombre, dosis, frecuenciaHoras, horaInicio,
                            duracionDias, fechaInicioTimestamp, rutaFotoActual, true, notas);
                    med.setId(idGuardado);
                    AlarmScheduler.programarAlarmaMedicamento(FormularioMedicamentoActivity.this, med);

                    int totalTarjetas = DateTimeUtils.calcularCantidadTarjetasEsperadas(frecuenciaHoras, duracionDias);
                    Toast.makeText(FormularioMedicamentoActivity.this,
                            "✔ " + nombre + " guardado (" + totalTarjetas + " tomas en " + duracionDias + " días)",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
        );
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
