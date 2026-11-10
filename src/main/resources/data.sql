-- =========================================================================
-- 1. USERS
-- =========================================================================
INSERT INTO users (work_email, password) VALUES
('aldi.danis@trabea.co.id',		'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry'),
('anna.danis@trabea.co.id',		'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry'),
('muh.danis@trabea.co.id',		'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry'),
('peter.johnson@trabea.co.id',	'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry'),
('patra.tobias@trabea.co.id',	'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry'),
('alan.conway@trabea.co.id',	'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry'),
('ali.jonathan@trabea.co.id',	'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry'),
('robert.tan@trabea.co.id',		'$2a$10$iydMZWqi.67hPJnRI6uor.4BspRkdLIrzIdVxSI.cZ/kv.HrPYLry');

-- =========================================================================
-- 2. ROLES
-- =========================================================================
INSERT INTO roles (id, name) VALUES
                                 (1, 'Administrator'),
                                 (2, 'Manager'),
                                 (3, 'PartTimer');

-- =========================================================================
-- 3. USER_ROLES
-- =========================================================================
INSERT INTO user_roles (user_id, role_id) VALUES
                                              ('aldi.danis@trabea.co.id',		1),
                                              ('anna.danis@trabea.co.id',		1),
                                              ('aldi.danis@trabea.co.id',		2),
                                              ('muh.danis@trabea.co.id',		2),
                                              ('peter.johnson@trabea.co.id',	3),
                                              ('patra.tobias@trabea.co.id',	3),
                                              ('alan.conway@trabea.co.id',	3),
                                              ('ali.jonathan@trabea.co.id',	3),
                                              ('robert.tan@trabea.co.id',		3);

-- =========================================================================
-- 4. EMPLOYEES
-- =========================================================================
INSERT INTO employees (id, first_name, last_name, work_email) VALUES
(1, 'Aldi', 'Danis', 'aldi.danis@trabea.co.id'),
(2, 'Anna', 'Danis', 'anna.danis@trabea.co.id'),
(3, 'Muh',  'Danis', 'muh.danis@trabea.co.id');

-- =========================================================================
-- 5. PART_TIME_EMPLOYEES
-- =========================================================================
INSERT INTO part_time_employees (id, first_name, last_name, personal_email, personal_phone_number, last_education, on_going_education, join_date, work_email) VALUES
(1, 'Peter',  'Johnson',  'peter.johnson@gmail.com',  '1234567821',    'Master',     'Doctorate', CURRENT_TIMESTAMP - INTERVAL '1 year',  'peter.johnson@trabea.co.id'),
(2, 'Patra',  'Tobias',   'patra.tobias@hotmail.com', '8761231677',    'HighSchool', 'Bachelor',  CURRENT_TIMESTAMP - INTERVAL '2 year',  'patra.tobias@trabea.co.id'),
(3, 'Alan',   'Conway',   'alan.conway@gmail.com',    '44117123151',   'Bachelor',   NULL,        CURRENT_TIMESTAMP - INTERVAL '5 month', 'alan.conway@trabea.co.id'),
(4, 'Ali',    'Jonathan', 'ali.jonathan@yahoo.com',   '92132561725',   'Bachelor',   'Master',    CURRENT_TIMESTAMP - INTERVAL '2 month', 'ali.jonathan@trabea.co.id'),
(5, 'Robert', 'Tan',      'robert.tan@gmail.co.id',   '6281249812525', 'Bachelor',   NULL,        CURRENT_TIMESTAMP - INTERVAL '2 month', 'robert.tan@trabea.co.id');

-- =========================================================================
-- 6. WORK_SHIFTS
-- =========================================================================
INSERT INTO work_shifts (id, start_time, end_time) VALUES
                                                       (1, '08:00:00', '12:00:00'),
                                                       (2, '12:00:00', '16:00:00'),
                                                       (3, '16:00:00', '20:00:00'),
                                                       (4, '20:00:00', '00:00:00');

-- =========================================================================
-- WORK_SCHEDULES (Data Dummy untuk Pengetesan Matriks Jadwal Mingguan)
-- =========================================================================

-- 1. Jadwal Minggu Ini (Senin - Jumat)
INSERT INTO work_schedules (work_date, work_shift_id, manager_id, part_time_employee_id, is_approved) VALUES
-- Senin Minggu Ini
(date_trunc('week', CURRENT_DATE)::date + 0, 1, 1, 1, true),  -- Shift 1 (08:00 - 12:00): Peter Johnson
(date_trunc('week', CURRENT_DATE)::date + 0, 2, 1, 1, true),  -- Shift 2 (12:00 - 16:00): Peter Johnson
(date_trunc('week', CURRENT_DATE)::date + 0, 3, 1, 2, true),  -- Shift 3 (16:00 - 20:00): Patra Tobias
(date_trunc('week', CURRENT_DATE)::date + 0, 4, 1, 2, true),  -- Shift 4 (20:00 - 00:00): Patra Tobias

-- Kamis Minggu Ini
(date_trunc('week', CURRENT_DATE)::date + 3, 1, 3, 3, true),  -- Shift 1 (08:00 - 12:00): Alan Conway
(date_trunc('week', CURRENT_DATE)::date + 3, 1, 3, 4, true),  -- Shift 1 (08:00 - 12:00): Ali Jonathan
(date_trunc('week', CURRENT_DATE)::date + 3, 2, 3, 4, true),  -- Shift 2 (12:00 - 16:00): Ali Jonathan
(date_trunc('week', CURRENT_DATE)::date + 3, 2, 3, 5, false), -- Shift 2 (Disapproved)
(date_trunc('week', CURRENT_DATE)::date + 3, 3, 3, 5, true),  -- Shift 3 (16:00 - 20:00): Robert Tan
(date_trunc('week', CURRENT_DATE)::date + 3, 4, 3, 5, true),  -- Shift 4 (20:00 - 00:00): Robert Tan

-- Jumat Minggu Ini
(date_trunc('week', CURRENT_DATE)::date + 4, 1, 1, 1, true),  -- Shift 1 (08:00 - 12:00): Peter Johnson
(date_trunc('week', CURRENT_DATE)::date + 4, 3, 2, 3, true);  -- Shift 3 (16:00 - 20:00): Alan Conway


-- 2. Jadwal Minggu Depan (Senin - Jumat) - Menunggu Persetujuan Manager (is_approved / manager_id NULL)
INSERT INTO work_schedules (work_date, work_shift_id, part_time_employee_id, is_approved) VALUES
-- Senin Minggu Depan (+7 hari dari Senin ini)
(date_trunc('week', CURRENT_DATE)::date + 7, 1, 1, null),
(date_trunc('week', CURRENT_DATE)::date + 7, 2, 1, null),
(date_trunc('week', CURRENT_DATE)::date + 7, 3, 2, null),
(date_trunc('week', CURRENT_DATE)::date + 7, 4, 2, null),
(date_trunc('week', CURRENT_DATE)::date + 7, 3, 3, null),

-- Rabu Minggu Depan (+9 hari dari Senin ini)
(date_trunc('week', CURRENT_DATE)::date + 9, 1, 3,true),
(date_trunc('week', CURRENT_DATE)::date + 9, 2, 4,true),
(date_trunc('week', CURRENT_DATE)::date + 9, 3, 5,true),

-- Jumat Minggu Depan (+11 hari dari Senin ini)
(date_trunc('week', CURRENT_DATE)::date + 11, 1, 1,true),
(date_trunc('week', CURRENT_DATE)::date + 11, 4, 2,true),
(date_trunc('week', CURRENT_DATE)::date + 11, 4, 3,true);

-- Resynchronize PostgreSQL sequence counters to match the highest existing IDs

SELECT setval(pg_get_serial_sequence('roles', 'id'), COALESCE((SELECT MAX(id) FROM roles), 1));
SELECT setval(pg_get_serial_sequence('work_shifts', 'id'), COALESCE((SELECT MAX(id) FROM work_shifts), 1));
SELECT setval(pg_get_serial_sequence('part_time_employees', 'id'), COALESCE((SELECT MAX(id) FROM part_time_employees), 1));
SELECT setval(pg_get_serial_sequence('work_schedules', 'id'), COALESCE((SELECT MAX(id) FROM work_schedules), 1));