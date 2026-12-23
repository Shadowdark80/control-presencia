-- Fictitious demo data with fixed ids, linked to the demo employees and teams of employee-service.
-- Every insert is skipped when the row already exists, so this script can run on every start.

INSERT INTO schedules (id, name, name_lower, type, definition)
SELECT CAST('00000000-0000-0000-0003-000000000001' AS UUID), 'Oficina 08:00-15:00', 'oficina 08:00-15:00', 'OFFICE', '{"id":"00000000-0000-0000-0003-000000000001","type":"OFFICE","name":"Oficina 08:00-15:00","toleranceMinutes":5,"workDays":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"],"slots":[{"start":"08:00","end":"15:00"}]}'
WHERE NOT EXISTS (SELECT 1 FROM schedules WHERE id = '00000000-0000-0000-0003-000000000001');

INSERT INTO schedules (id, name, name_lower, type, definition)
SELECT CAST('00000000-0000-0000-0003-000000000002' AS UUID), 'Restaurante partido', 'restaurante partido', 'SPLIT', '{"id":"00000000-0000-0000-0003-000000000002","type":"SPLIT","name":"Restaurante partido","toleranceMinutes":5,"workDays":["TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"],"slots":[{"start":"12:00","end":"16:00"},{"start":"19:30","end":"23:30"}]}'
WHERE NOT EXISTS (SELECT 1 FROM schedules WHERE id = '00000000-0000-0000-0003-000000000002');

INSERT INTO schedules (id, name, name_lower, type, definition)
SELECT CAST('00000000-0000-0000-0003-000000000003' AS UUID), 'Enfermería rotativo', 'enfermería rotativo', 'ROTATING', '{"id":"00000000-0000-0000-0003-000000000003","type":"ROTATING","name":"Enfermería rotativo","toleranceMinutes":10,"cycleStart":"2026-01-05","cycle":[{"label":"Mañana","start":"07:00","end":"15:00"},{"label":"Mañana","start":"07:00","end":"15:00"},{"label":"Tarde","start":"15:00","end":"23:00"},{"label":"Tarde","start":"15:00","end":"23:00"},{"label":"Noche","start":"23:00","end":"07:00"},{"label":"Noche","start":"23:00","end":"07:00"},{"label":"Libre"},{"label":"Libre"}]}'
WHERE NOT EXISTS (SELECT 1 FROM schedules WHERE id = '00000000-0000-0000-0003-000000000003');

INSERT INTO schedules (id, name, name_lower, type, definition)
SELECT CAST('00000000-0000-0000-0003-000000000004' AS UUID), 'Guardias 24 h', 'guardias 24 h', 'ON_CALL', '{"id":"00000000-0000-0000-0003-000000000004","type":"ON_CALL","name":"Guardias 24 h","toleranceMinutes":15,"firstDuty":"2026-01-01","startTime":"08:00","durationMinutes":1440,"everyDays":4}'
WHERE NOT EXISTS (SELECT 1 FROM schedules WHERE id = '00000000-0000-0000-0003-000000000004');

INSERT INTO calendars (id, name, name_lower)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), 'Canarias 2026', 'canarias 2026'
WHERE NOT EXISTS (SELECT 1 FROM calendars WHERE id = '00000000-0000-0000-0004-000000000001');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-01-01', 'Año Nuevo'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-01-01');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-01-06', 'Epifanía del Señor'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-01-06');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-04-02', 'Jueves Santo'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-04-02');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-04-03', 'Viernes Santo'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-04-03');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-05-01', 'Fiesta del Trabajo'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-05-01');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-05-30', 'Día de Canarias'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-05-30');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-08-15', 'Asunción de la Virgen'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-08-15');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-10-12', 'Fiesta Nacional de España'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-10-12');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-12-08', 'Inmaculada Concepción'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-12-08');

INSERT INTO holidays (calendar_id, holiday_date, description)
SELECT CAST('00000000-0000-0000-0004-000000000001' AS UUID), DATE '2026-12-25', 'Navidad'
WHERE NOT EXISTS (SELECT 1 FROM holidays WHERE calendar_id = '00000000-0000-0000-0004-000000000001' AND holiday_date = DATE '2026-12-25');

INSERT INTO assignments (id, assignee_type, assignee_id, schedule_id, valid_from, valid_to, calendar_id)
SELECT CAST('00000000-0000-0000-0005-000000000001' AS UUID), 'TEAM', CAST('00000000-0000-0000-0002-000000000001' AS UUID), CAST('00000000-0000-0000-0003-000000000001' AS UUID), DATE '2026-01-01', NULL, CAST('00000000-0000-0000-0004-000000000001' AS UUID)
WHERE NOT EXISTS (SELECT 1 FROM assignments WHERE id = '00000000-0000-0000-0005-000000000001');

INSERT INTO assignments (id, assignee_type, assignee_id, schedule_id, valid_from, valid_to, calendar_id)
SELECT CAST('00000000-0000-0000-0005-000000000002' AS UUID), 'TEAM', CAST('00000000-0000-0000-0002-000000000002' AS UUID), CAST('00000000-0000-0000-0003-000000000002' AS UUID), DATE '2026-01-01', NULL, CAST('00000000-0000-0000-0004-000000000001' AS UUID)
WHERE NOT EXISTS (SELECT 1 FROM assignments WHERE id = '00000000-0000-0000-0005-000000000002');

INSERT INTO assignments (id, assignee_type, assignee_id, schedule_id, valid_from, valid_to, calendar_id)
SELECT CAST('00000000-0000-0000-0005-000000000003' AS UUID), 'EMPLOYEE', CAST('00000000-0000-0000-0001-000000000005' AS UUID), CAST('00000000-0000-0000-0003-000000000003' AS UUID), DATE '2026-01-01', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM assignments WHERE id = '00000000-0000-0000-0005-000000000003');

INSERT INTO assignments (id, assignee_type, assignee_id, schedule_id, valid_from, valid_to, calendar_id)
SELECT CAST('00000000-0000-0000-0005-000000000004' AS UUID), 'EMPLOYEE', CAST('00000000-0000-0000-0001-000000000006' AS UUID), CAST('00000000-0000-0000-0003-000000000004' AS UUID), DATE '2026-01-01', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM assignments WHERE id = '00000000-0000-0000-0005-000000000004')
