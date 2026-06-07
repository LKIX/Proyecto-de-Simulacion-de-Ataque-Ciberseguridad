-- Datos de prueba - Fase Vulnerable
-- Contrasenas en TEXTO CLARO de forma intencional para el laboratorio.
-- 1 administrador y 2 empleados estandar.

INSERT INTO empleados (username, password, nombre_completo, rol, salario) VALUES
    ('admin',   'Admin123!',   'Gabriel Canino',     'ADMIN',    9500.00),
    ('jfung',   'password1',   'Jimmy Fung',         'ESTANDAR', 1800.50),
    ('eros',    'qwerty2025',  'Eros Dos Ramos',     'ESTANDAR', 2100.75);
