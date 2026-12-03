# Explicación del Modelo de Base de Datos (Room / SQLite) — MeerMed

> **Materia:** ISW211 - Programación de Dispositivos Móviles  
> **Proyecto:** MeerMed (Java + XML)  
> **Integrantes del equipo:**  
> - [Nombre Completo Integrante 1]  
> - [Nombre Completo Integrante 2]  
> - [Nombre Completo Integrante 3]  

---

## 1. Descripción Arquitectónica de Persistencia

La persistencia de datos en **MeerMed** utiliza **Room (SQLite)** como abstracción relacional en Java. Toda la información se almacena localmente en la base de datos `meermed_database` dentro del almacenamiento privado de la aplicación.

### Diagrama Entidad-Relación (ER)

> *(Insertar aquí el archivo de imagen del Diagrama ER `.png` o `.jpg`)*

```text
+-----------------------+           1 : N           +-----------------------+
|     medicamentos      | ------------------------> |    historial_tomas    |
+-----------------------+                           +-----------------------+
| PK id                 |                           | PK id                 |
|    nombre             |                           | FK medicamento_id     |
|    dosis              |                           |    fecha_hora_program.|
|    frecuencia_horas   |                           |    fecha_hora_real    |
|    hora_inicio        |                           |    estado             |
|    ruta_foto          |                           +-----------------------+
|    activo             |
|    notas              |
+-----------------------+
```

---

## 2. Descripción de Tablas y Entidades

### 1. Tabla `medicamentos` (`MedicamentoEntity.java`)
Almacena el catálogo de tratamientos registrados por el usuario.

- **`id` (INTEGER, PK):** Identificador único autogenerado (`@PrimaryKey(autoGenerate = true)`).
- **`nombre` (TEXT, NOT NULL):** Nombre del medicamento (ej. "Paracetamol", "Ibuprofeno").
- **`dosis` (TEXT, NOT NULL):** Cantidad o presentación por toma (ej. "500 mg", "1 tableta").
- **`frecuencia_horas` (INTEGER, NOT NULL):** Intervalo en horas entre tomas (ej. 6, 8, 12, 24).
- **`hora_inicio` (TEXT, NOT NULL):** Hora base del día en formato "HH:mm" (ej. "08:00").
- **`ruta_foto` (TEXT, Nullable):** Ruta absoluta en almacenamiento privado (`getFilesDir()/med_photos/MED_xxx.jpg`).
- **`activo` (INTEGER, NOT NULL):** Estado del tratamiento (`1` = Activo, `0` = Inactivo).
- **`notas` (TEXT, Nullable):** Instrucciones adicionales (ej. "Tomar con alimentos").

### 2. Tabla `historial_tomas` (`HistorialTomaEntity.java`)
Almacena el registro histórico de las acciones realizadas sobre cada toma programada.

- **`id` (INTEGER, PK):** Identificador único autogenerado.
- **`medicamento_id` (INTEGER, FK, NOT NULL):** Clave foránea que referencia a `medicamentos(id)` con eliminación en cascada (`ON DELETE CASCADE`) e índice `@Index("medicamento_id")`.
- **`fecha_hora_programada` (INTEGER, NOT NULL):** Timestamp en milisegundos de la hora esperada de la toma.
- **`fecha_hora_real` (INTEGER, Nullable):** Timestamp en milisegundos de la hora real en que el usuario confirmó la acción.
- **`estado` (TEXT, NOT NULL):** Estado estricto de la toma: `"TOMADA"`, `"POSPUESTA"` u `"OMITIDA"`.

---

## 3. Relación y Objeto POJO (`HistorialConMedicamento.java`)

Para consultar el historial junto con la información detallada del medicamento sin perder integridad relacional ni realizar consultas complejas manuales, se utiliza la clase POJO `@Embedded` / `@Relation`:

```java
public class HistorialConMedicamento {
    @Embedded
    public HistorialTomaEntity historialToma;

    @Relation(
        parentColumn = "medicamento_id",
        entityColumn = "id"
    )
    public MedicamentoEntity medicamento;
}
```

---

## 4. Cálculo Dinámico del Porcentaje de Cumplimiento Semanal

El porcentaje de cumplimiento semanal se calcula filtrando las tomas cuyo timestamp `fecha_hora_programada` pertenezca a los últimos 7 días exactos:

$$\text{Cumplimiento (\%)} = \frac{\text{Tomas marcadas como TOMADA (últimos 7 días)}}{\text{Total de tomas registradas (últimos 7 días)}} \times 100$$

Todas las consultas de inserción, actualización y eliminación son ejecutadas fuera del hilo principal a través de `ExecutorService` (`databaseWriteExecutor`) en `MeerMedRepository.java`.
