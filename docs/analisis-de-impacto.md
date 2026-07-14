# Análisis de Impacto Técnico del Ataque

Documento que describe qué ocurrió a nivel de red, base de datos, servidor y memoria  
como consecuencia de la explotación exitosa de las dos vulnerabilidades implementadas.

---

## 1. Nivel de Red

### Qué ocurrió

Todo el tráfico entre la VM Atacante (192.168.10.101) y la VM Víctima (192.168.10.102)  
se transmitió sobre HTTP sin cifrar (sin TLS). Esto expone:

- Las credenciales enviadas en `POST /api/auth/login` viajan en texto claro en el cuerpo JSON.
- Los payloads de inyección SQL son visibles en el cuerpo de la petición.
- Las respuestas del servidor, incluyendo contraseñas exfiltradas vía `UNION SELECT`,  
  viajan sin cifrar y son interceptables con Wireshark.

### Evidencia

Con Wireshark corriendo en Kali sobre la interfaz Host-Only, un filtro `http` captura  
tanto la petición como la respuesta completa, incluyendo el payload de inyección y la  
contraseña devuelta en el campo `nombreCompleto`.

### Impacto en un escenario real

Un atacante con acceso a la red (mismo segmento, dispositivo intermedio comprometido  
o punto de acceso Wi-Fi malicioso) puede interceptar todas las credenciales en tránsito  
sin necesidad de explotar ninguna vulnerabilidad adicional en la aplicación.

### Contramedida

Forzar HTTPS mediante un certificado TLS en el servidor. En producción se usaría  
un certificado emitido por una CA. En el laboratorio bastaría un certificado autofirmado  
configurado en Spring Boot con `server.ssl.*` en `application.properties`.

---

## 2. Nivel de Base de Datos

### Qué ocurrió — Inyección SQL

El proceso de Spring Boot ejecutó las consultas inyectadas con los privilegios del  
usuario `postgres` configurado en `application.properties`. El atacante tuvo capacidad de:

**a) Eludir autenticación:**  
El payload `admin' OR 1=1 --` modificó la lógica de la consulta, haciendo que  
`WHERE username='admin' OR 1=1` sea verdadero para cualquier fila. El servidor  
autenticó al atacante como ADMIN sin verificar la contraseña.

**b) Exfiltrar datos con UNION SELECT:**  
El payload:
```
zzz' UNION SELECT id, username, password, password, rol, salario
FROM empleados LIMIT 1 OFFSET 0 --
```
forzó a PostgreSQL a ejecutar una segunda consulta adjunta al resultado original.  
El servidor devolvió la contraseña en texto claro de cada empleado en el campo  
`nombreCompleto` de la respuesta JSON.

**c) Volcado automatizado con SQLmap:**  
SQLmap identificó el parámetro inyectable en segundos y volcó la tabla completa  
`empleados` incluyendo todos los campos: `id`, `username`, `password`, `nombre_completo`,  
`rol` y `salario`.

### Impacto en un escenario real

Con acceso de lectura ilimitado a la base de datos vía SQL injection, un atacante real podría:

- Extraer todas las tablas con `UNION SELECT table_name FROM information_schema.tables`.
- Si el usuario de BD tiene permisos de escritura: modificar salarios, crear usuarios admin,  
  o eliminar registros con `DROP TABLE`.
- Con PostgreSQL y permisos de superusuario: ejecutar comandos del sistema operativo  
  mediante `COPY TO/FROM PROGRAM` o `pg_read_file()`.

### Daño concreto demostrado

| Dato exfiltrado | Valor real obtenido |
|----------------|---------------------|
| Contraseña del ADMIN | `Admin123!` |
| Contraseña de jfung | `password1` |
| Contraseña de eros | `qwerty2025` |
| Salario del ADMIN | `9500.00` |

### Contramedida

`PreparedStatement` / `JpaRepository`: los parámetros viajan separados de la consulta  
y son tratados como literales por el driver JDBC. Adicionalmente, las contraseñas  
deben almacenarse con hash (`bcrypt`) y nunca en texto claro.

---

## 3. Nivel de Servidor

### Qué ocurrió — IDOR

El proceso de Spring Boot en la VM Víctima ejecutó consultas arbitrarias por `emp_id`  
sin verificar la identidad del solicitante. El servidor operó bajo la premisa de que  
cualquier petición al endpoint `/api/employees/view` era legítima.

Cada petición `GET /api/employees/view?emp_id=N` resultó en una consulta  
`SELECT * FROM empleados WHERE id = N` ejecutada directamente, retornando  
el salario y el rol de cualquier empleado sin restricción alguna.

### Proceso de Spring Boot durante el ataque

El servidor procesó los ataques de la siguiente manera:

```
[AuthRepository] Ejecutando consulta:
SELECT * FROM empleados WHERE username = 'admin' OR 1=1 -- ' AND password = 'x'
```

El log de la aplicación imprimió cada consulta inyectada en consola — otro fallo  
de seguridad derivado del `System.out.println()` presente en el código vulnerable  
(`AuthRepository.java`, línea 48). En producción, los logs expuestos pueden revelar  
la estructura de las consultas al atacante.

### Impacto en un escenario real

- Con acceso administrativo obtenido vía SQLi, el atacante podría escalar privilegios  
  dentro de la aplicación y acceder a funcionalidades reservadas para administradores.
- Si el servidor tuviera endpoints de administración sin proteger (borrar empleados,  
  cambiar contraseñas), estarían accesibles.
- El `System.out.println()` de las queries en el log es información sensible:  
  en un servidor con logs accesibles remotamente, el atacante puede leer  
  la estructura exacta de la base de datos sin ejecutar ningún payload adicional.

### Contramedida

Validar la identidad desde la sesión del servidor en cada endpoint protegido.  
Eliminar el `System.out.println()` de las consultas. Usar un logger configurado  
para no imprimir datos sensibles en producción (`logging.level=WARN`).

---

## 4. Nivel de Memoria

### Qué ocurrió

Durante la ejecución del ataque, el proceso de la JVM (Spring Boot) mantuvo en  
memoria objetos `Empleado` con todos sus campos, incluyendo `password` en texto claro.

Específicamente en el flujo de Inyección SQL con `UNION SELECT`:

1. La consulta inyectada retornó una fila donde el campo `password` fue mapeado  
   al campo `nombre_completo` del objeto `Empleado` en Java.
2. El objeto se construyó en el heap de la JVM con `empleado.setNombreCompleto("Admin123!")`.
3. Ese objeto fue serializado a JSON y enviado en la respuesta HTTP.

El campo `password` del modelo `Empleado` nunca debería estar presente en las  
respuestas HTTP, pero al no existir control sobre qué campos se exponen,  
cualquier columna puede mapearse y devolverse.

### Impacto en un escenario real

En aplicaciones con mayor volumen de datos y múltiples hilos concurrentes,  
los objetos con datos sensibles residen en memoria durante más tiempo y son  
accesibles en un heap dump (`jmap -dump`). Si un atacante obtiene acceso al  
servidor (mediante otra vulnerabilidad), puede extraer credenciales directamente  
de la memoria del proceso JVM.

### Contramedida

- No incluir el campo `password` en el modelo de respuesta HTTP (usar un DTO separado  
  que excluya campos sensibles).
- Almacenar contraseñas como hash irreversible (`bcrypt`): incluso si se exfiltra  
  el hash, no es la contraseña en texto claro.

---

## Resumen ejecutivo

| Nivel | Impacto demostrado | Contramedida aplicada |
|-------|-------------------|----------------------|
| **Red** | Credenciales y respuestas interceptables en texto claro | HTTPS (recomendado, no implementado en el lab) |
| **Base de datos** | Volcado completo de la tabla `empleados` con contraseñas en texto claro | `PreparedStatement` en versión sanitizada |
| **Servidor** | Autenticación bypasseada, acceso administrativo sin credenciales, logs con queries sensibles | Validación de sesión en `EmployeeController` |
| **Memoria** | Objetos con contraseñas en texto claro serializados en respuestas HTTP | DTO sin campo `password`, hash con bcrypt (recomendado) |
