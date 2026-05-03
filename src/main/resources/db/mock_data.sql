USE piltimer_db;

-- -----------------------------------------------------------
-- Datos de prueba para medicamentos
-- -----------------------------------------------------------

-- 1. Losartán
INSERT INTO medications (name, presentation, dose_amount, frequency_type) 
VALUES ('Losartán 50mg', 'Pastilla', 1, 'Cada día');

-- 2. Insulina
INSERT INTO medications (name, presentation, dose_amount, frequency_type) 
VALUES ('Insulina 50mg', 'Inyección', 1, 'Cada día');

-- 3. Metformina
INSERT INTO medications (name, presentation, dose_amount, frequency_type) 
VALUES ('Metformina 850mg', 'Pastilla', 1, 'Cada día');

-- 4. Vitamina D
INSERT INTO medications (name, presentation, dose_amount, frequency_type) 
VALUES ('Vitamina D 1000 UI', 'Cápsula', 1, 'Días específicos');


-- -----------------------------------------------------------
-- Datos de prueba para horarios
-- -----------------------------------------------------------

-- Losartán tiene una toma a las 20:00 PM
INSERT INTO medication_schedules (medication_id, schedule_time) VALUES (1, '08:00 PM');

-- Insulina tiene una toma a las 20:00 PM
INSERT INTO medication_schedules (medication_id, schedule_time) VALUES (2, '08:00 PM');

-- Metformina tiene tomas en desayuno y comida
INSERT INTO medication_schedules (medication_id, schedule_time) VALUES (3, '08:30 AM');
INSERT INTO medication_schedules (medication_id, schedule_time) VALUES (3, '02:30 PM');

-- Vitamina D
INSERT INTO medication_schedules (medication_id, schedule_time) VALUES (4, '10:00 AM');
