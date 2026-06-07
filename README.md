# Portal Corporativo Interno — Fase Vulnerable

Laboratorio de ciberseguridad (UCAB) — Blue Team. Aplicación web **intencionalmente vulnerable** (Inyección SQL + IDOR) usada como entorno de simulación de ataque en una red aislada Host-Only.

> ⚠️ **Advertencia:** contiene vulnerabilidades deliberadas con fines educativos. No desplegar en redes accesibles desde Internet.

## Estructura del proyecto

```
.
├── backend/     → Aplicación Spring Boot (API REST + repositorios JDBC)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/ucab/portal/   → controllers, repository, model
│       └── resources/application.properties
├── frontend/    → Capa de presentación (HTML5 + CSS3 + JS puro)
│   ├── index.html       (login)
│   └── dashboard.html   (perfil / datos financieros)
├── database/    → Scripts SQL de PostgreSQL
│   ├── create_db.sql    (crea la BD portal_db — se corre una vez)
│   ├── schema.sql       (DDL de la tabla, lo ejecuta la app)
│   └── data.sql         (3 empleados de prueba, lo ejecuta la app)
└── docs/        → Anteproyecto e instrucciones
```

Las carpetas están separadas para mayor claridad, pero **al compilar, Maven empaqueta el `frontend/` y los `.sql` de `database/` dentro del JAR**. El artefacto final es autocontenido: se ejecuta con `java -jar` desde cualquier directorio, sin depender de rutas relativas. Solo `create_db.sql` se ejecuta aparte (una vez, con `psql`).

## Requisitos

- Java 17 o superior (JDK)
- Maven 3.8+ (solo para compilar)
- PostgreSQL (usuario `postgres`, clave `admin`)

## Build

Desde la carpeta `backend/`, generas el JAR autocontenido:

```bash
cd backend
mvn clean package
```

El resultado es `backend/target/portal-vulnerable-1.0.0.jar` (incluye el frontend y los scripts SQL). Ese único archivo es lo que copias a la VM víctima.

---

## Despliegue en la VM víctima (Ubuntu Server 22.04)

Esta es la máquina objetivo del laboratorio (`192.168.x.102`, red Host-Only).

### 1. Instalar dependencias

```bash
sudo apt update
sudo apt install -y openjdk-17-jre postgresql
```

### 2. Configurar PostgreSQL

Asignar la clave `admin` al usuario `postgres` y crear la base (en Ubuntu, `sudo -u postgres` usa autenticación local, sin pedir clave):

```bash
# Fijar la contraseña que espera la app
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'admin';"

# Crear la base de datos portal_db (una sola vez)
sudo -u postgres psql -f database/create_db.sql
```

> La tabla `empleados` y los 3 empleados de prueba los crea la aplicación sola al arrancar.

### 3. Copiar y ejecutar el JAR

```bash
# Copiar el jar generado en tu equipo (ejemplo con scp)
# scp backend/target/portal-vulnerable-1.0.0.jar usuario@192.168.x.102:~

java -jar portal-vulnerable-1.0.0.jar
```

Spring Boot escucha en **todas las interfaces** por defecto (`0.0.0.0:8080`), así que la VM atacante (Kali) podrá alcanzarlo.

### 4. Abrir el puerto en el firewall (UFW)

```bash
sudo ufw allow 8080/tcp
```

### 5. Verificar

- Desde la propia VM víctima: `http://localhost:8080/`
- Desde Kali (atacante): `http://192.168.x.102:8080/`

Credenciales de prueba:

| Usuario | Contraseña   | Rol      |
|---------|--------------|----------|
| admin   | `Admin123!`  | ADMIN    |
| jfung   | `password1`  | ESTANDAR |
| eros    | `qwerty2025` | ESTANDAR |

### (Opcional) Ejecutar como servicio systemd

Para que el portal arranque solo y se mantenga corriendo, crea `/etc/systemd/system/portal.service`:

```ini
[Unit]
Description=Portal Corporativo Vulnerable (Lab UCAB)
After=network.target postgresql.service

[Service]
User=ubuntu
ExecStart=/usr/bin/java -jar /home/ubuntu/portal-vulnerable-1.0.0.jar
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now portal
```

Como el JAR es autocontenido, **no importa el directorio de trabajo del servicio** — ese era el problema que evitamos al empaquetar todo dentro del JAR.

---

## Desarrollo local (Windows)

Para probar en tu equipo antes de pasar a la VM:

```powershell
# Crear la BD una vez (con PostgreSQL instalado en Windows)
psql -U postgres -f database/create_db.sql

# Ejecutar
cd backend
mvn spring-boot:run
```

Abrir `http://localhost:8080/`.

## Vulnerabilidades incluidas (intencionales)

- **Inyección SQL (Riesgo ID 2 / CWE-89)** — `POST /api/auth/login`. El repositorio concatena las credenciales en SQL crudo con `java.sql.Statement` (sin `PreparedStatement`). Vector: `admin' OR '1'='1` en el usuario.
- **Broken Access Control / IDOR (Riesgo ID 1 / CWE-639)** — `GET /api/employees/view?emp_id=N`. No valida rol ni sesión; cualquier usuario puede leer el salario de otro cambiando `emp_id`.
