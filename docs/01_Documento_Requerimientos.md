# Documento de Requerimientos del Sistema — Proyecto MeerMed

> **Materia:** ISW211 - Programación de Dispositivos Móviles  
> **Proyecto:** MeerMed — Control Móvil de Medicamentos y Tomas (Java + XML)  
> **Integrantes del equipo:**  
> - [Nombre Completo Integrante 1]  
> - [Nombre Completo Integrante 2]  
> - [Nombre Completo Integrante 3]  

---

## 1. Introducción y Problema a Resolver

El olvido de las horas de medicación y la confusión entre dosis o cajas de pastillas representan una de las principales causas de falla en los tratamientos médicos personales y en el cuidado de familiares a cargo. La falta de adherencia al tratamiento puede derivar en complicaciones severas de salud, duplicación accidental de tomas o interrupciones en esquemas de antibióticos y fármacos crónicos.

**MeerMed** aborda este problema inspirándose en la temática de los suricatas (*meerkats*), animales reconocidos por mantenerse siempre en alerta y vigilar a su manada. La aplicación móvil actúa como un "vigía" amigable y 100% offline que recuerda los horarios exactos de cada dosis, permite asociar una fotografía real del medicamento para evitar confusiones visuales y registra el porcentaje de cumplimiento semanal.

---

## 2. Objetivo SMART

Diseñar, desarrollar, documentar y entregar una aplicación móvil nativa para Android desarrollada **100% en Java** con vistas **XML (ViewBinding)** y **Material Components 3**, instalada y ejecutándose sin errores en un dispositivo físico real, que permita registrar medicamentos con fotografía, programar alertas puntuales mediante `AlarmManager` y llevar un historial de cumplimiento semanal 100% offline al finalizar el periodo académico ISW211.

---

## 3. Usuarios Objetivo

- **Pacientes con tratamientos temporales o crónicos:** Personas que requieren tomar medicamentos a intervalos regulares (ej. cada 6, 8, 12 o 24 horas) y desean un registro confiable sin depender de conexión a internet.
- **Cuidadores familiares:** Personas encargadas de la administración de medicamentos de adultos mayores o hijos, que necesitan verificar de forma visual (con foto) la pastilla o jarabe correcto.

---

## 4. Requerimientos Funcionales (RF)

- **RF-01 (Registro de Medicamento):** El sistema debe permitir registrar un medicamento indicando nombre comercial/genérico, dosis (ej. `500 mg`, `1 tableta`), frecuencia en horas (ej. `6`, `8`, `12`, `24` o personalizada), hora de inicio base (`HH:mm`) y notas opcionales.
- **RF-02 (Captura de Fotografía):** El sistema debe permitir capturar una fotografía real de la caja o pastilla usando la cámara del dispositivo mediante `ActivityResultContracts.TakePicture` y `FileProvider`, guardando la imagen en el almacenamiento interno privado de la app (`getFilesDir()/med_photos/`).
- **RF-03 (Tomas del Día actual):** El sistema debe mostrar en la pantalla principal (**Hoy**) la lista cronológica de las tomas programadas para el día actual, incluyendo miniatura de la foto cargada con **Glide**, nombre, dosis y hora de cada toma.
- **RF-04 (Registro de Acciones):** El sistema debe permitir marcar cada toma programada como **Tomada**, **Pospuesta** o **Omitida**, registrando la fecha y hora exacta de confirmación en la base de datos Room. Al marcar **Pospuesta**, el sistema debe reprogramar automáticamente una alarma puntual a los 15 minutos.
- **RF-05 (Notificaciones y Alarmas Exactas):** El sistema debe programar y disparar notificaciones locales en el horario exacto de cada dosis usando `AlarmManager` y `NotificationCompat`. Al tocar la notificación, la app debe abrir la actividad principal (`MainActivity`).
- **RF-06 (Catálogo y Gestión de Medicamentos):** El sistema debe permitir listar el catálogo completo de medicamentos, filtrar por nombre en tiempo real mediante un buscador, activar/desactivar el tratamiento (`MaterialSwitch`), editar sus datos o eliminar el registro cancelando sus alarmas asociadas.
- **RF-07 (Historial y Cumplimiento Semanal):** El sistema debe mostrar el historial cronológico de todas las tomas registradas y calcular automáticamente el porcentaje de cumplimiento semanal en los últimos 7 días:
  $$\text{Porcentaje de Cumplimiento (\%)} = \frac{\text{Tomas marcadas como TOMADA en los últimos 7 días}}{\text{Total de tomas registradas en los últimos 7 días}} \times 100$$

---

## 5. Requerimientos No Funcionales (RNF)

- **RNF-01 (Persistencia Offline):** Todos los datos de la base de datos (Room / SQLite) y las fotografías capturadas residen localmente en el almacenamiento privado del dispositivo móvil sin requerir conectividad a internet ni servidores externos (Android Developers, 2024a).
- **RNF-02 (Usabilidad y Accesibilidad):** La interfaz debe aplicar la paleta de colores de la suricata basada en **Material Components 3** (`#1D3557` Azul Marino Profundo, `#87B37A` Verde Salvia, `#E86A42` Naranja Coral, `#F8F4E9` Crema Cálido), priorizando alto contraste, tipografía clara y acceso a flujos principales en un máximo de dos toques (Google Material Design, 2024).
- **RNF-03 (Compatibilidad y Estabilidad):** La aplicación debe ejecutarse de forma estable en dispositivos Android (`minSdk` 26, `targetSdk` 35, `compileSdk` 36), solicitando permisos en tiempo de ejecución (`CAMERA`, `POST_NOTIFICATIONS`) y gestionando rechazos de permisos o restricciones de alarmas exactas sin cierres inesperados (*crashes*) (Android Developers, 2024b).

---

## 6. Referencias Bibliográficas (Formato APA)

- Android Developers. (2024a). *Save data in a local database using Room*. Google Developers. Recuperado de https://developer.android.com/training/data-storage/room
- Android Developers. (2024b). *Schedule alarms with AlarmManager*. Google Developers. Recuperado de https://developer.android.com/training/scheduling/alarms
- Android Developers. (2024c). *Share files using FileProvider*. Google Developers. Recuperado de https://developer.android.com/training/secure-file-sharing/share-file
- Google Material Design. (2024). *Material Design 3 Specifications*. Google. Recuperado de https://m3.material.io/
