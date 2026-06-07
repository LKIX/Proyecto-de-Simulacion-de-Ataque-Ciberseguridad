-- ==========================================================================
-- Creacion de la base de datos del laboratorio (ejecutar UNA sola vez).
--
-- Este script crea unicamente la base de datos vacia 'portal_db'. La tabla y
-- los datos de prueba los genera la aplicacion Spring Boot al arrancar
-- (schema.sql + data.sql).
--
-- Uso (conectado al servidor PostgreSQL como superusuario 'postgres'):
--     psql -U postgres -f database/create_db.sql
-- ==========================================================================

-- Si ya existia de una corrida anterior, se elimina para partir de cero.
DROP DATABASE IF EXISTS portal_db;

CREATE DATABASE portal_db;
