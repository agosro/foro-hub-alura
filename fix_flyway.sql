-- Ejecutar este script en MySQL Workbench para limpiar el estado fallido de Flyway
-- 1. Eliminar el registro fallido del historial de Flyway
DELETE FROM foro_hub.flyway_schema_history WHERE version = '1' AND success = 0;

-- 2. Eliminar la tabla topicos si quedó creada a medias (sin el índice UNIQUE)
DROP TABLE IF EXISTS foro_hub.topicos;

