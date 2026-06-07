# Reglas de Desarrollo - Proyecto Ciberseguridad (Fase Vulnerable)

## Contexto del Proyecto
Estamos construyendo un portal corporativo interno (Backend) que sirve como entorno de simulación de ataques. La aplicación DEBE contener vulnerabilidades específicas. **Bajo ninguna circunstancia debes aplicar parches de seguridad a los endpoints especificados a continuación.**

## Stack Tecnológico
* [cite_start]**Backend:** Java 17+ con Spring Boot[cite: 31, 44].
* [cite_start]**Base de Datos:** PostgreSQL[cite: 38].
* [cite_start]**Arquitectura:** Estructura de Controladores (REST API) y Repositorios[cite: 45]. [cite_start]El uso del patrón Repository para interactuar directamente con la base de datos es fundamental[cite: 46]. [cite_start]No utilices capas `@Service` para ocultar la lógica en esta fase[cite: 46].

## Esquema de Base de Datos (PostgreSQL)
Crea una tabla `empleados` con la siguiente estructura:
* `id` (Serial, Primary Key)
* `username` (Varchar)
* [cite_start]`password` (Varchar) - DEBE almacenarse en texto claro[cite: 48].
* `nombre_completo` (Varchar)
* `rol` (Varchar) - ej: 'ESTANDAR', 'ADMIN'
* [cite_start]`salario` (Decimal) - Dato confidencial objetivo de exfiltración[cite: 48].

## [cite_start]Vulnerabilidad 1: Inyección SQL (Riesgo ID 2) [cite: 83]
* [cite_start]**Endpoint:** `POST /api/auth/login`[cite: 67].
* [cite_start]**Requisito Vulnerable:** El inicio de sesión debe concatenar las credenciales directamente en la cadena SQL[cite: 84]. 
* **Implementación estricta:** En el repositorio, NO utilices JPA, Hibernate ni `PreparedStatement`. [cite_start]Debes utilizar la conexión JDBC cruda (`java.sql.Statement` y `java.sql.ResultSet`)[cite: 90, 91].
* [cite_start]**Ejemplo de consulta requerida:** `String query = "SELECT * FROM empleados WHERE username = '" + user + "' AND password = '" + pass + "'";`[cite: 89].

## [cite_start]Vulnerabilidad 2: Broken Access Control / IDOR (Riesgo ID 1) [cite: 73]
* [cite_start]**Endpoint:** `GET /api/employees/view?emp_id=XYZ`[cite: 69].
* [cite_start]**Requisito Vulnerable:** Cualquier usuario debe poder consultar los registros financieros de otros modificando el parámetro `emp_id` en la URL[cite: 74].
* [cite_start]**Implementación estricta:** El controlador debe procesar la solicitud asumiendo confianza total[cite: 75]. No verifiques roles ni el token/cookie de sesión contra el ID solicitado.s