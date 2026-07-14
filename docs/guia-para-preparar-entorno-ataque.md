# Guía de Preparación del Entorno de Ataque

Laboratorio de ciberseguridad (UCAB). Configuración completa de las dos VMs en VirtualBox  
con red Host-Only aislada, IPs estáticas y aplicación vulnerable desplegada.

| VM | SO | IP estática | RAM | Disco |
|----|----|-------------|-----|-------|
| VM Atacante | Kali Linux 2024.x | 192.168.10.101 | 4 GB | 30 GB |
| VM Víctima | Ubuntu Server 22.04 LTS | 192.168.10.102 | 2 GB | 20 GB |
| Red | Host-Only — 192.168.10.0/24 | — | — | — |

> **Requisito previo:** tener VirtualBox instalado en el equipo anfitrión (host).  
> Descargar desde virtualbox.org si no está instalado.

---

## Parte 1 — Configurar la red Host-Only en VirtualBox

Antes de crear las VMs hay que definir el adaptador de red que ambas compartirán.

### Paso 1.1 — Crear el adaptador Host-Only

1. Abrir VirtualBox.
2. Ir al menú **Archivo → Administrador de red** (o `Ctrl + H`).
3. En la pestaña **Redes solo-anfitrión**, hacer clic en el ícono **+** (Crear).
4. VirtualBox crea un adaptador nuevo, por ejemplo `vboxnet0`.
5. Seleccionarlo y hacer clic en **Editar** (ícono de lápiz).

### Paso 1.2 — Configurar el adaptador

En la pestaña **Adaptador**, establecer:

| Campo | Valor |
|-------|-------|
| Dirección IPv4 | `192.168.10.1` |
| Máscara de red IPv4 | `255.255.255.0` |

En la pestaña **Servidor DHCP**:
- **Desmarcar** la casilla "Habilitar servidor". Las IPs serán estáticas.

Hacer clic en **Aplicar** y cerrar el Administrador de red.

> 📸 **Captura — Administrador de red VirtualBox**  
> Screenshot del Administrador de red mostrando el adaptador `vboxnet0` con la IP `192.168.10.1` y el servidor DHCP deshabilitado.

---

## Parte 2 — Crear y configurar la VM Víctima (Ubuntu Server)

### Paso 2.1 — Crear la VM en VirtualBox

1. Hacer clic en **Nueva**.
2. Completar los datos:

| Campo | Valor |
|-------|-------|
| Nombre | `VM-Victima-BlueTeam` |
| Tipo | Linux |
| Versión | Ubuntu (64-bit) |
| RAM | 2048 MB (2 GB) |
| Disco duro | Crear nuevo, VDI, asignación dinámica, **20 GB** |

3. Antes de arrancar, ir a **Configuración → Red**:
   - **Adaptador 1** → Conectado a: **Solo anfitrión (Host-Only)** → Nombre: `vboxnet0`
4. Ir a **Configuración → Sistema → Procesador** → asignar **2 CPUs**.

### Paso 2.2 — Instalar Ubuntu Server 22.04 LTS

1. En **Configuración → Almacenamiento**, montar la ISO de Ubuntu Server 22.04.
2. Arrancar la VM e instalar Ubuntu con las opciones por defecto.
3. Durante la instalación, cuando pida configuración de red: **omitir** (lo haremos a mano después).
4. Crear un usuario, por ejemplo `ubuntu` con contraseña `ubuntu`.
5. Al terminar, desmontar la ISO y reiniciar.

### Paso 2.3 — Asignar IP estática en Ubuntu Server

Al arrancar, iniciar sesión y editar la configuración de red con Netplan.

Primero identificar el nombre de la interfaz de red:

```bash
ip link show
```

Buscar la interfaz que no sea `lo`, por ejemplo `enp0s3` o `eth0`.

Ahora editar el archivo de Netplan:

```bash
sudo nano /etc/netplan/00-installer-config.yaml
```

Reemplazar el contenido completo con esto (sustituir `enp0s3` por el nombre real de tu interfaz):

```yaml
network:
  version: 2
  ethernets:
    enp0s3:
      dhcp4: false
      addresses:
        - 192.168.10.102/24
```

Guardar (`Ctrl + O`, `Enter`) y salir (`Ctrl + X`). Aplicar los cambios:

```bash
sudo netplan apply
```

Verificar que la IP quedó configurada:

```bash
ip addr show enp0s3
```

Debe aparecer `192.168.10.102/24`.

> 📸 **Captura — IP estática en VM Víctima**  
> Screenshot de la terminal de Ubuntu Server mostrando el resultado de `ip addr show` con la IP `192.168.10.102`.

### Paso 2.4 — Instalar Java 17 y PostgreSQL

```bash
sudo apt update
sudo apt install -y openjdk-17-jre postgresql
```

Verificar Java:

```bash
java -version
# Debe mostrar: openjdk version "17.x.x"
```

### Paso 2.5 — Configurar PostgreSQL

```bash
# Fijar la contraseña que espera la aplicación
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'admin';"
```

Crear la base de datos (ejecutar el script del repositorio):

```bash
sudo -u postgres psql -f /ruta/al/repo/database/create_db.sql
```

> Si no tenés el repo en la VM todavía, crear la BD manualmente:
> ```bash
> sudo -u postgres psql -c "CREATE DATABASE portal_db;"
> ```

Verificar que la BD existe:

```bash
sudo -u postgres psql -l
# Debe aparecer portal_db en la lista
```

### Paso 2.6 — Configurar UFW (firewall)

```bash
# Habilitar UFW
sudo ufw enable

# Permitir SSH (para no quedarte sin acceso)
sudo ufw allow 22/tcp

# Permitir el puerto de la aplicación
sudo ufw allow 8080/tcp

# Verificar reglas
sudo ufw status
```

> 📸 **Captura — UFW activo en VM Víctima**  
> Screenshot mostrando `sudo ufw status` con las reglas de los puertos 22 y 8080 activas.

---

## Parte 3 — Crear y configurar la VM Atacante (Kali Linux)

### Paso 3.1 — Crear la VM en VirtualBox

1. Hacer clic en **Nueva**.
2. Completar los datos:

| Campo | Valor |
|-------|-------|
| Nombre | `VM-Atacante-RedTeam` |
| Tipo | Linux |
| Versión | Debian (64-bit) |
| RAM | 4096 MB (4 GB) |
| Disco duro | Crear nuevo, VDI, asignación dinámica, **30 GB** |

3. Ir a **Configuración → Red**:
   - **Adaptador 1** → Conectado a: **Solo anfitrión (Host-Only)** → Nombre: `vboxnet0`
4. Ir a **Configuración → Sistema → Procesador** → asignar **2 CPUs**.

### Paso 3.2 — Instalar Kali Linux

1. Montar la ISO de Kali Linux 2024.x en **Configuración → Almacenamiento**.
2. Arrancar e instalar Kali con las opciones por defecto.
3. Durante la instalación de red: **omitir** o dejar DHCP, lo cambiaremos después.
4. Crear usuario `kali` con contraseña `kali` (o la que prefieran).
5. Al terminar, desmontar la ISO y reiniciar.

### Paso 3.3 — Asignar IP estática en Kali Linux

Kali usa NetworkManager. Configurar desde la terminal:

```bash
# Ver el nombre de la interfaz de red
ip link show
# Por ejemplo: eth0 o enp0s3
```

Crear un perfil de conexión estática:

```bash
sudo nmcli connection add \
  type ethernet \
  con-name "lab-static" \
  ifname eth0 \
  ipv4.method manual \
  ipv4.addresses "192.168.10.101/24" \
  ipv4.gateway "" \
  connection.autoconnect yes
```

> Sustituir `eth0` por el nombre real de tu interfaz.

Activar la conexión:

```bash
sudo nmcli connection up lab-static
```

Verificar:

```bash
ip addr show eth0
# Debe mostrar 192.168.10.101/24
```

> 📸 **Captura — IP estática en VM Atacante**  
> Screenshot de la terminal de Kali mostrando `ip addr show` con la IP `192.168.10.101`.

### Paso 3.4 — Verificar herramientas disponibles en Kali

Kali incluye todas las herramientas necesarias por defecto. Verificar:

```bash
# Nmap
nmap --version

# SQLmap
sqlmap --version

# Burp Suite (abrir interfaz gráfica)
burpsuite &

# Wireshark
wireshark --version
```

Si alguna falta:

```bash
sudo apt update
sudo apt install -y nmap sqlmap burpsuite wireshark
```

---

## Parte 4 — Verificar conectividad entre las dos VMs

Esta verificación es obligatoria y debe evidenciarse con capturas.

### Paso 4.1 — Desde Kali hacia Ubuntu Server

```bash
ping -c 4 192.168.10.102
```

Resultado esperado: 4 paquetes enviados, 4 recibidos, 0% pérdida.

> 📸 **Captura — Ping de Kali a Ubuntu Server (obligatoria)**  
> Screenshot de la terminal de Kali con el resultado del ping mostrando respuesta de `192.168.10.102` con TTL y tiempo. Esta captura es requisito explícito del enunciado (Entrega 4, sección 5.4.3).

### Paso 4.2 — Desde Ubuntu Server hacia Kali

En la VM Víctima:

```bash
ping -c 4 192.168.10.101
```

> 📸 **Captura — Ping de Ubuntu Server a Kali**  
> Screenshot confirmando conectividad en ambas direcciones.

---

## Parte 5 — Desplegar la aplicación vulnerable en la VM Víctima

### Paso 5.1 — Transferir el JAR a la VM Víctima

**Opción A — Con SCP desde Kali (o desde el host):**

```bash
scp /ruta/local/backend/target/portal-vulnerable-1.0.0.jar \
  ubuntu@192.168.10.102:/home/ubuntu/
```

**Opción B — Con una carpeta compartida de VirtualBox:**

1. En VirtualBox → Configuración de la VM Víctima → **Carpetas compartidas**.
2. Agregar la carpeta del repositorio del host.
3. En Ubuntu Server: `sudo mount -t vboxsf nombre_carpeta /mnt/shared`.
4. Copiar el JAR: `cp /mnt/shared/backend/target/portal-vulnerable-1.0.0.jar ~/`.

**Opción C — Compilar directamente en la VM Víctima:**

Si instalaron Maven en Ubuntu Server (`sudo apt install -y maven`):

```bash
# Clonar el repo (con acceso a internet temporalmente)
git clone https://github.com/LKIX/Proyecto-de-Simulacion-de-Ataque-Ciberseguridad.git
cd Proyecto-de-Simulacion-de-Ataque-Ciberseguridad
git checkout version-de-aplicacion-con-vulnerabilidades
cd backend
mvn clean package -DskipTests
```

### Paso 5.2 — Ejecutar la aplicación

En la VM Víctima, desde la carpeta donde está el JAR:

```bash
java -jar portal-vulnerable-1.0.0.jar
```

Spring Boot arranca e imprime en consola algo como:

```
Started PortalApplication in 3.2 seconds
Tomcat started on port(s): 8080
```

> 📸 **Captura — Aplicación arrancando en VM Víctima**  
> Screenshot de la terminal de Ubuntu Server mostrando los logs de Spring Boot con `Started PortalApplication` y el puerto 8080 activo.

### Paso 5.3 — Verificar desde la VM Víctima

```bash
curl http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123!"}'
```

Respuesta esperada:

```json
{"mensaje":"Inicio de sesion exitoso","id":1,"nombreCompleto":"Gabriel Canino","rol":"ADMIN","username":"admin"}
```

### Paso 5.4 — Verificar desde Kali (confirma acceso remoto)

En la VM Atacante:

```bash
curl http://192.168.10.102:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123!"}'
```

Debe devolver la misma respuesta.

> 📸 **Captura — App accesible desde Kali vía curl**  
> Screenshot de la terminal de Kali con el JSON de respuesta exitosa. Esta captura confirma que el entorno de ataque está listo.

### Paso 5.5 — Verificar desde el navegador de Kali

Abrir el navegador en Kali y navegar a:

```
http://192.168.10.102:8080/
```

Debe aparecer el formulario de login del Portal Corporativo.

> 📸 **Captura — Portal visible en el navegador de Kali**  
> Screenshot del navegador de Kali mostrando la página de login con la URL `http://192.168.10.102:8080/` visible en la barra de direcciones.

---

## Parte 6 — (Opcional) Ejecutar la app como servicio systemd

Para que la aplicación arranque automáticamente cuando encienda la VM Víctima:

```bash
sudo nano /etc/systemd/system/portal.service
```

Pegar el siguiente contenido:

```ini
[Unit]
Description=Portal Corporativo Vulnerable - Lab UCAB
After=network.target postgresql.service

[Service]
User=ubuntu
ExecStart=/usr/bin/java -jar /home/ubuntu/portal-vulnerable-1.0.0.jar
Restart=on-failure
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

Activar el servicio:

```bash
sudo systemctl daemon-reload
sudo systemctl enable portal
sudo systemctl start portal

# Verificar que está corriendo
sudo systemctl status portal
```

> Con esto, al encender la VM Víctima la aplicación arranca sola sin necesidad de ejecutar el JAR a mano cada vez.

---

## Resumen: checklist antes de atacar

Antes de ejecutar cualquier payload, confirmar que todo lo siguiente está OK:

- [ ] Adaptador Host-Only `vboxnet0` creado en VirtualBox con IP `192.168.10.1` y DHCP deshabilitado
- [ ] VM Víctima con IP estática `192.168.10.102` configurada en Netplan
- [ ] VM Atacante con IP estática `192.168.10.101` configurada en NetworkManager
- [ ] `ping 192.168.10.102` desde Kali → responde ✓
- [ ] `ping 192.168.10.101` desde Ubuntu Server → responde ✓
- [ ] Java 17 instalado en Ubuntu Server (`java -version`)
- [ ] PostgreSQL corriendo con la BD `portal_db` creada
- [ ] UFW permite puerto 8080 en Ubuntu Server
- [ ] Aplicación arrancada y respondiendo en `http://192.168.10.102:8080/`
- [ ] Portal visible en el navegador de Kali
- [ ] Nmap, SQLmap y Burp Suite disponibles en Kali

Una vez que todos los puntos están marcados, el entorno está listo. Pasar a `docs/ataque.md`.
