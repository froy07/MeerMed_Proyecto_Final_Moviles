# Instrucciones para Antigravity — MeerMed (Android Studio)

Este documento contiene las instrucciones completas para preparar, corregir, extender y verificar la aplicación **MeerMed** (`com.meermed.app`) en **Android Studio** con pruebas en **dispositivo físico real**.

---

## 1. Contexto Actual del Proyecto

- **Stack:** Android nativo 100% Java (JDK 17), XML Layouts con ViewBinding, Material Components 3, Room (SQLite), LiveData / MediatorLiveData, Glide, FileProvider y AlarmManager.
- **Estructura principal (`app/src/main/java/com/meermed/app/`):**
  - `MainActivity.java`: Navegación inferior (`Hoy`, `Medicamentos`, `Historial`) y permiso `POST_NOTIFICATIONS`.
  - `data/local/`: `MedicamentoEntity`, `HistorialTomaEntity`, `HistorialConMedicamento`, `MedicamentoDao`, `HistorialTomaDao`, `MeerMedDatabase`.
  - `data/repository/MeerMedRepository.java`: Acceso asíncrono con `ExecutorService`.
  - `ui/hoy/`: `HoyFragment`, `HoyViewModel`, `TomasHoyAdapter`, `TomaHoyItem`.
  - `ui/medicamentos/`: `MedicamentosFragment`, `MedicamentosViewModel`, `MedicamentosAdapter`.
  - `ui/historial/`: `HistorialFragment`, `HistorialViewModel`, `HistorialAdapter`.
  - `ui/formulario/`: `FormularioMedicamentoActivity`, `FormularioViewModel`.
  - `notifications/`: `AlarmScheduler`, `MedicationAlarmReceiver`, `NotificationHelper`.
  - `utils/`: `CameraFileHelper`, `DateTimeUtils`.

---

## 2. Nuevo Feature Requerido: Duración del Tratamiento (Días) y Generación de Tarjetas

### Objetivo
En el formulario de registro/edición (`FormularioMedicamentoActivity`), preguntar **por cuántos días se tomará el medicamento** y, con base en la duración en días y la frecuencia en horas, **generar automáticamente el número exacto de tarjetas de tomas que deben aparecer en la interfaz**.

### 2.1 Modelo de Datos (Room)
1. **Actualizar `MedicamentoEntity.java`:**
   - Agregar campo `duracionDias` (`@ColumnInfo(name = "duracion_dias") private int duracionDias;` — por ejemplo `7` días por defecto; validar `> 0`).
   - Agregar campo `fechaInicioTimestamp` (`@ColumnInfo(name = "fecha_inicio_timestamp") private long fechaInicioTimestamp;` — timestamp en milisegundos del inicio del tratamiento).
   - Actualizar constructor, getters y setters.
2. **Actualizar `MeerMedDatabase.java`:**
   - Subir la versión de la base de datos a `version = 2` manteniendo `.fallbackToDestructiveMigration()` (o agregando `Migration(1, 2)` con `ALTER TABLE medicamentos ADD COLUMN duracion_dias INTEGER NOT NULL DEFAULT 7` y `fecha_inicio_timestamp INTEGER NOT NULL DEFAULT 0`) para evitar crashes en dispositivos donde ya exista la BD v1.
3. **Actualizar `docs/03_Modelo_Base_Datos/schema_meermed.sql`:**
   - Reflejar las nuevas columnas `duracion_dias` y `fecha_inicio_timestamp`.

### 2.2 Formulario (`activity_formulario_medicamento.xml` y `FormularioMedicamentoActivity.java`)
1. **Agregar UI para duración en días:**
   - Etiqueta `Duración del tratamiento (días)`.
   - `ChipGroup` (`singleSelection="true"`) con opciones rápidas: `3 días`, `5 días`, `7 días`, `14 días`, `30 días` (seleccionando `7 días` por defecto).
   - `TextInputLayout` + `TextInputEditText` (`etDuracionDias`, `inputType="number"`, sufijo `días`) para ingresar una cantidad personalizada de días.
   - Al escribir en `etDuracionDias`, limpiar la selección del `ChipGroup`; al seleccionar un chip, limpiar `etDuracionDias` y actualizar el valor.
2. **Validación en tiempo real:**
   - Validar que `duracionDias > 0` (si es `<= 0` o inválido, mostrar error `"La duración debe ser mayor a 0 días"`).
3. **Vista previa dinámica del número de tarjetas:**
   - Mostrar un `TextView` resumen debajo del campo de duración/hora que se actualice en tiempo real al cambiar frecuencia o días, por ejemplo:
     - *"Se generarán 21 tarjetas de toma en 7 días (cada 8h)"*.
4. **Persistencia:**
   - Si es alta nueva (`medicamentoId == 0`), guardar `fechaInicioTimestamp` usando el día actual combinado con `horaInicio`.
   - Si es edición (`medicamentoId > 0`), cargar `duracionDias` existente y conservar `fechaInicioTimestamp` (o recalcular si cambió la hora base).

### 2.3 Cálculo de Tarjetas (`DateTimeUtils.java` y `TomaHoyItem.java`)
1. **Actualizar `TomaHoyItem.java`:**
   - Agregar campos útiles para mostrar cada tarjeta generada: `diaNumero` (ej. `1` de `7`), `totalDias` (`7`), y `fechaFormateada` (ej. `"Hoy, 08:00"`, `"Mañana, 16:00"`, `"05/12, 00:00"`).
2. **Lógica en `DateTimeUtils.java`:**
   - Implementar un método `calcularTomasTratamiento(List<MedicamentoEntity> medicamentos)` que, para cada medicamento activo:
     - Tome su `fechaInicioTimestamp` (o el día actual si es `0`), su `horaInicio` (`HH:mm`), su `frecuenciaHoras` (`f`) y su `duracionDias` (`d`).
     - Calcule el rango exacto del tratamiento: desde el instante inicial (`inicioMillis`) hasta `inicioMillis + (duracionDias * 24L * 3600L * 1000L)` (exclusivo).
     - Genere iterativamente todas las tomas sumando `frecuenciaHoras * 3600L * 1000L` en cada paso hasta cubrir todos los días del tratamiento.
     - Ejemplo: `frecuenciaHoras = 8`, `duracionDias = 5` -> genera exactamente `15` tarjetas (`5 días * 3 tomas/día`).
     - Ejemplo: `frecuenciaHoras = 12`, `duracionDias = 7` -> genera exactamente `14` tarjetas.
     - Ejemplo: `frecuenciaHoras = 24`, `duracionDias = 10` -> genera exactamente `10` tarjetas.
   - Ordenar todas las tarjetas cronológicamente por `timestampProgramado`.
   - Mantener también un filtro para distinguir las de hoy (`esHoy(timestamp)`) vs todas las tarjetas generadas del tratamiento.

### 2.4 Interfaz de Tomas (`fragment_hoy.xml`, `item_toma_hoy.xml`, `HoyFragment.java`, `HoyViewModel.java`, `TomasHoyAdapter.java`)
1. **Mostrar el número de tarjetas generadas por la duración:**
   - Agregar en `fragment_hoy.xml` un `ChipGroup` / selector compacto debajo del título para alternar entre:
     - **Tratamiento (Todas):** muestra todas las tarjetas generadas según los días indicados en el formulario (ej. 21 tarjetas si son 7 días cada 8h).
     - **Solo Hoy:** filtra únicamente las tarjetas correspondientes al día actual.
   - Mostrar en `tvConteoTomasHoy` el conteo exacto de tarjetas visibles y activas.
2. **Actualizar `item_toma_hoy.xml` y `TomasHoyAdapter.java`:**
   - Mostrar en la tarjeta la fecha/hora de la toma y el indicador de progreso del tratamiento (ej. `Día 2 de 7 · Mañana, 08:00`), además del último estado registrado (`TOMADA`, `POSPUESTA`, `OMITIDA`) correspondiente a ese `timestampProgramado` específico.
3. **Actualizar `MedicamentosAdapter.java`:**
   - Mostrar también la duración en el subtítulo de cada medicamento (ej. `500 mg · cada 8h · 7 días`).

---

## 3. Verificaciones y Correcciones para Android Studio y Dispositivo Físico

Revisa y corrige todo lo necesario para que el proyecto compile, abra sin advertencias bloqueantes en Android Studio y funcione de forma confiable en un dispositivo físico Android (API 26–36):

1. **Compatibilidad Gradle y Android Studio:**
   - Verifica `gradle/wrapper/gradle-wrapper.properties`, `gradle/libs.versions.toml` y `app/build.gradle.kts` (`compileSdk`, `targetSdk`, `minSdk = 26`). Si el Android Studio local del entorno reporta incompatibilidad de AGP/compileSdk, ajusta a versiones estables compatibles sin romper ViewBinding ni Material 3.
   - Asegura que `./gradlew assembleDebug` y `./gradlew lint` ejecuten sin errores.

2. **Reprogramación de Alarmas y Reinicio del Dispositivo:**
   - En `MedicationAlarmReceiver.java`: al recibir una alarma normal, verificar en hilo secundario (`MeerMedDatabase.databaseWriteExecutor`) si el medicamento sigue activo y dentro de su fecha fin (`fechaInicioTimestamp + duracionDias * 24h`); si quedan tomas pendientes, reprogramar automáticamente la siguiente alarma con `AlarmScheduler`.
   - Agregar `BootReceiver.java` registrado en `AndroidManifest.xml` con permiso `android.permission.RECEIVE_BOOT_COMPLETED` para reprogramar todas las alarmas de medicamentos activos si el dispositivo físico se reinicia.
   - En `AlarmScheduler.java`: al verificar `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S` (`canScheduleExactAlarms()`), asegurar que no ocurra `SecurityException` y que en `MainActivity` (o al guardar en el formulario) si falta el permiso de alarmas exactas en Android 12+, se ofrezca un aviso claro con acceso opcional a `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM`.

3. **Permisos y Cámara/Galería en Dispositivo Real:**
   - Verificar que `FormularioMedicamentoActivity` solicite `Manifest.permission.CAMERA` correctamente y que `FileProvider` (`${applicationId}.fileprovider` y `res/xml/file_paths.xml`) funcione sin `FileUriExposedException`.
   - Verificar que al cancelar la cámara o volver atrás no queden archivos temporales huérfanos ni rutas rotas en `rutaFotoActual`.
   - Verificar que `pickImageLauncher` (`ActivityResultContracts.GetContent`) copie correctamente la imagen al almacenamiento interno privado `filesDir/med_photos/` para que no se pierda el permiso URI temporal tras reiniciar la app.

4. **Estado de Tomas y Pruebas Unitarias:**
   - Verificar que `HoyViewModel` empareje correctamente cada tarjeta por `(medicamentoId, timestampProgramado)` para que marcar **Tomada** en el Día 1 a las `08:00` no marque también el Día 2 a las `08:00`.
   - Crear/actualizar pruebas unitarias en `app/src/test/java/com/meermed/app/` para validar:
     - `DateTimeUtils.calcularTomasTratamiento(...)` con `duracionDias` = 1, 3, 7 y frecuencias = 6, 8, 12, 24 horas (verificando el número exacto de tarjetas generadas).
     - Cálculo de porcentaje de cumplimiento semanal en los últimos 7 días.

---

## 4. Checklist Final de Validación (Ejecutar antes de terminar)

1. `./gradlew test` pasa todas las pruebas unitarias.
2. `./gradlew assembleDebug` genera el APK sin errores en `app/build/outputs/apk/debug/app-debug.apk`.
3. `./gradlew lint` pasa sin errores críticos.
4. Si hay un dispositivo físico o emulador conectado por ADB (`adb devices`):
   - Instalar con `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
   - Probar alta de medicamento con `duracionDias = 3` y `frecuenciaHoras = 8` -> verificar que aparezcan exactamente `9` tarjetas generadas.
   - Probar captura de foto con cámara, selección desde galería, botones **Tomada / Posponer / Omitida**, buscador, switch **Activo/Inactivo**, edición, eliminación y cálculo en **Historial**.
