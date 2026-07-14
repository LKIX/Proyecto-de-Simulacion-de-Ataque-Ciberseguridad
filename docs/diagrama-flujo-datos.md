# Diagrama de Flujo de Datos — Portal Corporativo Vulnerable

Los puntos marcados con `[VULN]` indican dónde se rompe la seguridad.

---

## Flujo 1 — Autenticación (POST /api/auth/login)

```
┌─────────────────────────────────────────────────────────────────────┐
│  VM ATACANTE (Kali Linux — 192.168.10.101)                          │
│                                                                     │
│  Navegador / curl / Burp Suite / SQLmap                             │
│                                                                     │
│  Entrada del usuario:                                               │
│  { "username": "admin' OR 1=1 -- ", "password": "x" }              │
└──────────────────────────────┬──────────────────────────────────────┘
                               │ HTTP POST — sin cifrar (sin TLS)
                               │ [VULN] Tráfico en texto claro
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│  VM VÍCTIMA (Ubuntu Server — 192.168.10.102)                        │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ CAPA DE PRESENTACIÓN                                        │    │
│  │ Spring Boot — puerto 8080                                   │    │
│  │ AuthController.java                                         │    │
│  │                                                             │    │
│  │  Recibe: username, password del JSON                        │    │
│  │  Pasa los valores sin modificar a AuthRepository            │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │                                       │
│                             ▼                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ CAPA DE ACCESO A DATOS                                      │    │
│  │ AuthRepository.java                                         │    │
│  │                                                             │    │
│  │  [VULN] Concatenación directa — CWE-89                      │    │
│  │  String query = "SELECT * FROM empleados                    │    │
│  │                  WHERE username = '" + user +               │    │
│  │                  "' AND password = '" + pass + "'";         │    │
│  │                                                             │    │
│  │  Consulta resultante con el payload:                        │    │
│  │  SELECT * FROM empleados                                    │    │
│  │  WHERE username = 'admin' OR 1=1 -- ' AND password = 'x'   │    │
│  │                                                             │    │
│  │  ► El comentario "--" anula la validación de contraseña     │    │
│  │  ► OR 1=1 siempre es verdadero                              │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │ Query sin parametrizar                │
│                             ▼                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ BASE DE DATOS                                               │    │
│  │ PostgreSQL — localhost:5432 — portal_db                     │    │
│  │                                                             │    │
│  │  Ejecuta la query inyectada y devuelve la fila del ADMIN    │    │
│  │  incluyendo: username, password (texto claro), rol, salario │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │ Fila completa del empleado            │
│                             ▼                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ RESPUESTA HTTP 200                                          │    │
│  │ { "mensaje": "Inicio de sesion exitoso",                    │    │
│  │   "rol": "ADMIN", "username": "admin", ... }                │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
└─────────────────────────────┼───────────────────────────────────────┘
                              │ HTTP 200 — en texto claro
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│  VM ATACANTE                                                        │
│  Acceso de administrador obtenido sin contraseña válida             │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Flujo 2 — Consulta de perfil (GET /api/employees/view?emp_id=N)

```
┌─────────────────────────────────────────────────────────────────────┐
│  VM ATACANTE (Kali Linux — 192.168.10.101)                          │
│                                                                     │
│  Petición con emp_id manipulado:                                    │
│  GET /api/employees/view?emp_id=1                                   │
│  (usuario estándar intentando leer datos del ADMIN)                 │
└──────────────────────────────┬──────────────────────────────────────┘
                               │ HTTP GET — sin cifrar
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│  VM VÍCTIMA (Ubuntu Server — 192.168.10.102)                        │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ CAPA DE PRESENTACIÓN                                        │    │
│  │ EmployeeController.java                                     │    │
│  │                                                             │    │
│  │  [VULN] Sin validación de sesión — CWE-639                  │    │
│  │  @GetMapping("/view")                                       │    │
│  │  public ResponseEntity view(@RequestParam Long emp_id) {    │    │
│  │    return ok(employeeRepository.findById(emp_id));          │    │
│  │    // ← No verifica rol, sesión ni propiedad del recurso    │    │
│  │  }                                                          │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │ emp_id=1 sin validar                  │
│                             ▼                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ CAPA DE ACCESO A DATOS                                      │    │
│  │ EmployeeRepository.java — findById(1)                       │    │
│  │                                                             │    │
│  │  SELECT * FROM empleados WHERE id = 1                       │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │                                       │
│                             ▼                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ BASE DE DATOS                                               │    │
│  │ PostgreSQL                                                  │    │
│  │                                                             │    │
│  │  Devuelve: id=1, username=admin, password=Admin123!,        │    │
│  │            rol=ADMIN, salario=9500.00                       │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
│                             │                                       │
│                             ▼                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ RESPUESTA HTTP 200                                          │    │
│  │ { "id": 1, "username": "admin",                             │    │
│  │   "nombreCompleto": "Gabriel Canino",                       │    │
│  │   "rol": "ADMIN", "salario": 9500.00 }                      │    │
│  └──────────────────────────┬──────────────────────────────────┘    │
└─────────────────────────────┼───────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│  VM ATACANTE                                                        │
│  Datos financieros confidenciales del ADMIN expuestos               │
│  sin ninguna autenticación ni verificación de permisos              │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Resumen de puntos de ruptura

| # | Punto de ruptura | Archivo | Vulnerabilidad |
|---|-----------------|---------|---------------|
| 1 | Tráfico HTTP sin TLS | Configuración del servidor | Interceptación en red |
| 2 | Concatenación de input en SQL | `AuthRepository.java` — método `login()` | CWE-89 — SQL Injection |
| 3 | Ausencia de validación de sesión | `EmployeeController.java` — método `view()` | CWE-639 — IDOR |
| 4 | Contraseñas en texto claro en BD | `database/schema.sql` + `data.sql` | Cryptographic Failure |
