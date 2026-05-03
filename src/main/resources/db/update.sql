USE piltimer_db;

CREATE TABLE IF NOT EXISTS medication_logs (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    medication_id   INT             NOT NULL,
    schedule_time   VARCHAR(20)     NOT NULL,
    taken_date      DATE            NOT NULL,
    taken_time      TIME            NOT NULL,
    status          VARCHAR(20)     DEFAULT 'TAKEN' COMMENT 'TAKEN, SKIPPED',
    FOREIGN KEY (medication_id) REFERENCES medications(id) ON DELETE CASCADE,
    UNIQUE KEY unique_log (medication_id, schedule_time, taken_date)
) ENGINE=InnoDB;
