-- 1. Insertar los 4 ambientes requeridos (SALA, LABORATORIO, AUDITORIO)
INSERT INTO ambientes (id, nombre, tipo, capacidad, activo) VALUES (1, 'Sala de Sistemas A', 'SALA', 25, true);
INSERT INTO ambientes (id, nombre, tipo, capacidad, activo) VALUES (2, 'Laboratorio de Electrónica', 'LABORATORIO', 20, true);
INSERT INTO ambientes (id, nombre, tipo, capacidad, activo) VALUES (3, 'Auditorio Principal', 'AUDITORIO', 100, true);
INSERT INTO ambientes (id, nombre, tipo, capacidad, activo) VALUES (4, 'Sala de Reuniones B (Mantenimiento)', 'SALA', 10, false);

-- 2. Insertar reservas de prueba iniciales con IDs manuales fijos
INSERT INTO reservas (id, ambiente_id, nombre_instructor, inicio, fin, numero_aprendices, estado)
VALUES (1, 1, 'Alejandro Giraldo', '2026-06-25T08:00:00', '2026-06-25T10:00:00', 22, 'ACTIVA');

INSERT INTO reservas (id, ambiente_id, nombre_instructor, inicio, fin, numero_aprendices, estado)
VALUES (2, 2, 'Germán Angarita', '2026-06-25T15:00:00', '2026-06-25T17:00:00', 15, 'ACTIVA');

INSERT INTO reservas (id, ambiente_id, nombre_instructor, inicio, fin, numero_aprendices, estado)
VALUES (3, 3, 'Edwin Rozo', '2026-06-20T09:00:00', '2026-06-20T12:00:00', 80, 'FINALIZADA');

-- 3. TRUCO MAESTRO: Alterar las secuencias automáticas de H2
-- Esto le dice a la base de datos que empiece a contar desde el 5 para ambientes y desde el 4 para reservas.
ALTER TABLE ambientes ALTER COLUMN id RESTART WITH 5;
ALTER TABLE reservas ALTER COLUMN id RESTART WITH 4;