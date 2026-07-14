# Inventario de Endpoints — Portal Corporativo Vulnerable

Listado completo de rutas expuestas por la API REST, sus vectores de ataque  
y el estado en cada rama del repositorio.

| Método | Endpoint | Vulnerabilidad | OWASP | CWE | Estado en `version-sanitizada` |
|--------|----------|---------------|-------|-----|-------------------------------|
| `POST` | `/api/auth/login` | Inyección SQL | A05:2025 | CWE-89 | Parcheado — PreparedStatement |
| `GET` | `/api/employees/view?emp_id=N` | Broken Access Control / IDOR | A01:2025 | CWE-639, CWE-284 | Parcheado — validación por sesión |
| `GET` | `/` | — | — | — | Sin cambios |
| `GET` | `/index.html` | — | — | — | Sin cambios |
| `GET` | `/dashboard.html` | Vector IDOR (cliente) | A01:2025 | CWE-639 | Buscador por `emp_id` eliminado |

---

## Detalle por endpoint

### POST /api/auth/login

**Descripción:** Recibe credenciales JSON y devuelve los datos del empleado autenticado.

**Cuerpo de la petición:**
```json
{ "username": "string", "password": "string" }
```

**Respuesta exitosa (200):**
```json
{
  "mensaje": "Inicio de sesion exitoso",
  "id": 1,
  "username": "admin",
  "nombreCompleto": "Gabriel Canino",
  "rol": "ADMIN"
}
```

**Respuesta fallida (401):**
```json
{ "mensaje": "Credenciales invalidas" }
```

**Vector de ataque — Inyección SQL (CWE-89):**  
El campo `username` se concatena directamente en la consulta SQL. Payload de ejemplo:

```
username: admin' OR 1=1 -- 
password: cualquier_cosa
```

**Archivo responsable (versión vulnerable):**  
`backend/src/main/java/com/ucab/portal/repository/AuthRepository.java` — método `login()`

---

### GET /api/employees/view?emp_id=N

**Descripción:** Devuelve el perfil financiero completo del empleado con el `emp_id` dado.

**Parámetro de URL:** `emp_id` (Long) — identificador numérico del empleado.

**Respuesta exitosa (200):**
```json
{
  "id": 1,
  "username": "admin",
  "nombreCompleto": "Gabriel Canino",
  "rol": "ADMIN",
  "salario": 9500.00
}
```

**Respuesta no encontrado (404):**
```json
{ "mensaje": "Empleado no encontrado" }
```

**Vector de ataque — IDOR (CWE-639):**  
No hay validación de sesión ni de rol. Cualquier cliente puede leer el perfil de  
cualquier empleado cambiando el valor de `emp_id` en la URL:

```
GET /api/employees/view?emp_id=1   → datos del ADMIN
GET /api/employees/view?emp_id=2   → datos de jfung
GET /api/employees/view?emp_id=3   → datos de eros
```

**Archivo responsable (versión vulnerable):**  
`backend/src/main/java/com/ucab/portal/controller/EmployeeController.java` — método `view()`

---

## Credenciales de prueba

| emp_id | username | password | rol | salario |
|--------|----------|----------|-----|---------|
| 1 | admin | Admin123! | ADMIN | 9500.00 |
| 2 | jfung | password1 | ESTANDAR | 1800.50 |
| 3 | eros | qwerty2025 | ESTANDAR | 2100.75 |
