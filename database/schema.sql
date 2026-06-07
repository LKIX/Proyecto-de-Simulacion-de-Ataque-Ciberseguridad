-- Esquema de la base de datos (PostgreSQL) - Fase Vulnerable
-- Se recrea en cada arranque para garantizar un estado de laboratorio limpio.

DROP TABLE IF EXISTS empleados;

CREATE TABLE empleados (
    id              SERIAL PRIMARY KEY,
    username        VARCHAR(100) NOT NULL,
    password        VARCHAR(255) NOT NULL,   -- TEXTO CLARO (intencional)
    nombre_completo VARCHAR(255),
    rol             VARCHAR(50),             -- 'ADMIN' | 'ESTANDAR'
    salario         DECIMAL(12, 2)           -- Dato confidencial objetivo
);
