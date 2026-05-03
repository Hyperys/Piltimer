CREATE DATABASE IF NOT EXISTS piltimer_db;

USE piltimer_db;

-- -----------------------------------------------------------
-- Tabla principal: medicamentos registrados por el usuario
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS medications (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(150)    NOT NULL COMMENT 'Nombre del medicamento (ej. Metformina 850mg)',
    presentation    VARCHAR(50)     NOT NULL COMMENT 'Pastilla, Cápsula, Gotas, Inyección, Inhalador, Otro',
    dose_amount     INT             NOT NULL DEFAULT 1 COMMENT 'Cuántas unidades por toma',
    frequency_type  VARCHAR(50)     NOT NULL COMMENT 'Cada día, Días específicos, Según sea necesario',
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    active          TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '1 = activo, 0 = desactivado'
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- Tabla hija: horarios de cada medicamento (relación 1:N)
-- Un medicamento puede tener varios horarios (ej. 08:00 AM, 02:00 PM)
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS medication_schedules (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    medication_id   INT             NOT NULL,
    schedule_time   VARCHAR(20)     NOT NULL COMMENT 'Hora formateada, ej. 08:30 AM',
    FOREIGN KEY (medication_id) REFERENCES medications(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- Tabla para registrar el historial de tomas (medication_logs)
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS medication_logs (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    medication_id   INT             NOT NULL,
    schedule_time   VARCHAR(20)     NOT NULL COMMENT 'Hora de la toma programada, ej. 08:30 AM',
    taken_date      DATE            NOT NULL,
    taken_time      TIME            NOT NULL,
    status          VARCHAR(20)     DEFAULT 'TAKEN' COMMENT 'TAKEN, SKIPPED',
    FOREIGN KEY (medication_id) REFERENCES medications(id) ON DELETE CASCADE,
    UNIQUE KEY unique_log (medication_id, schedule_time, taken_date)
) ENGINE=InnoDB;
