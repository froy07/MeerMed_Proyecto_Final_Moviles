# MeerMed  — Control Móvil de Medicamentos y Tomas

> **Materia:** ISW211 - Programación de Dispositivos Móviles  
> **Institución:** Universidad Popular Autónoma del Estado de Puebla (UPAEP)  
> **Repositorio en GitHub:** [https://github.com/froy07/ProyectoFinalDispositivosMoviles](https://github.com/froy07/ProyectoFinalDispositivosMoviles)  
> **Integrantes del Equipo:**  
> - Leonel Baruch Bautista Jiménez
> - Froylán Méndez García 

---

## Descripción General y Problema que Atiende

El olvido de las dosis de medicamentos y la confusión visual entre cajas o comprimidos constituyen uno de los mayores riesgos para la salud en tratamientos personales y en el cuidado de familiares.

**MeerMed** se inspira en la temática de los suricatas (*meerkats*), animales conocidos por su comportamiento vigilante y protector hacia su manada. La aplicación actúa como un "vigía" amigable y 100% offline que:
1. Recuerda los horarios exactos de cada toma mediante notificaciones locales y microcopy temático.
2. Permite fotografiar la caja o pastilla real (con cámara o desde galería) para una rápida identificación visual.
3. Reprograma alertas automáticas (+15 min) cuando la toma es pospuesta y muestra el estado más reciente de cada toma del día.
4. Mantiene un cálculo automático del porcentaje de cumplimiento semanal sin requerir conexión a internet.

---

## Stack Tecnológico

- **Lenguaje:** Java 100% (JDK 17)
- **Interfaz de Usuario:** Android Views (XML Layouts con ViewBinding) + Material Components 3
- **Arquitectura:** LiveData / MediatorLiveData + ViewModel + Repository + ExecutorService (4 hilos)
- **Base de Datos Local:** Room (SQLite) con `annotationProcessor`
- **Cámara y Archivos Privados:** `ActivityResultContracts.TakePicture` + `ActivityResultContracts.GetContent` + `FileProvider` en `getFilesDir()/med_photos/`
- **Carga de Imágenes:** Glide
- **Notificaciones y Alarmas:** `NotificationCompat` + `NotificationChannel` (Alta Importancia) + `AlarmManager` exacto + `BroadcastReceiver`

---

## Funcionalidades Principales

1. **Pantalla 1 — Tomas de Hoy:** Encabezado con conteo de dosis, lista cronológica calculada para el día actual con indicador del último estado registrado (`TOMADA`, `POSPUESTA`, `OMITIDA`), miniatura de la foto, nombre, dosis, hora y 3 botones directos (**Tomada**, **Posponer** [+15 min], **Omitida**).
2. **Pantalla 2 — Formulario de Agregar / Editar:** Validaciones en tiempo real (`TextInputLayout.setError`), cámara integrada y selección desde galería con vista previa y opción para quitar foto, selector de frecuencia (Chips 6h/8h/12h/24h o custom) y selector de hora base (`TimePickerDialog`).
3. **Pantalla 3 — Mis Medicamentos:** Catálogo completo con conteo, botón directo para agregar, buscador en tiempo real con botón de limpieza, notas visibles, `MaterialSwitch` con etiqueta de estado (**Activo/Inactivo**) y opciones para editar o eliminar con diálogo de confirmación.
4. **Pantalla 4 — Historial y Cumplimiento Semanal:** Registro cronológico de todos los eventos marcados, estado vacío informativo y tarjeta destacada con el cálculo dinámico del porcentaje de cumplimiento semanal (últimos 7 días).

Link Git: https://github.com/froy07/MeerMed_Proyecto_Final_Moviles
