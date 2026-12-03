-- =============================================================================
-- Proyecto: MeerMed - Control de Medicamentos y Tomas (Room / SQLite)
-- Materia: ISW211 - Programación de Dispositivos Móviles
-- Integrantes del equipo:
-- - [Nombre Completo Integrante 1]
-- - [Nombre Completo Integrante 2]
-- - [Nombre Completo Integrante 3]
-- =============================================================================

-- Tabla 1: medicamentos
CREATE TABLE IF NOT EXISTS `medicamentos` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `nombre` TEXT NOT NULL,
    `dosis` TEXT NOT NULL,
    `frecuencia_horas` INTEGER NOT NULL,
    `hora_inicio` TEXT NOT NULL,
    `duracion_dias` INTEGER NOT NULL DEFAULT 7,
    `fecha_inicio_timestamp` INTEGER NOT NULL DEFAULT 0,
    `ruta_foto` TEXT,
    `activo` INTEGER NOT NULL DEFAULT 1,
    `notas` TEXT
);

-- Tabla 2: historial_tomas
CREATE TABLE IF NOT EXISTS `historial_tomas` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `medicamento_id` INTEGER NOT NULL,
    `fecha_hora_programada` INTEGER NOT NULL,
    `fecha_hora_real` INTEGER,
    `estado` TEXT NOT NULL,
    FOREIGN KEY(`medicamento_id`) REFERENCES `medicamentos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
);

-- Índice para optimizar consultas de la clave foránea
CREATE INDEX IF NOT EXISTS `index_historial_tomas_medicamento_id` ON `historial_tomas` (`medicamento_id`);
