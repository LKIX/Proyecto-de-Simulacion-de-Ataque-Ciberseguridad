# Guía de Preparación del Entorno de Ataque

Laboratorio de ciberseguridad (UCAB).  
Configuración completa sobre **Oracle VirtualBox 7.2.4** con red Host-Only aislada,  
IPs estáticas y aplicación vulnerable desplegada.

| VM | SO | IP estática | RAM | Disco | CPUs |
|----|----|-------------|-----|-------|------|
| VM Atacante | Kali Linux 2024.x | 192.168.10.101 | 4 GB | 30 GB | 2 |
| VM Víctima | Ubuntu Server 22.04 LTS | 192.168.10.102 | 2 GB | 20 GB | 2 |
| Red | Host-Only — 192.168.10.0/24 | sin DHCP | — | — | — |

---

## Parte 1 — Configurar la red Host-Only en VirtualBox 7.2.4

En VirtualBox 7.x el Administrador de red se movió al panel lateral de herramientas.  
Este paso se hace **una sola vez** antes de crear cualquier VM.

### Paso 1.1 — Abrir el Administrador de red

1. Abrir Oracle VirtualBox 7.2.4.
2. En el panel izquierdo de la ventana principal, buscar la sección **Herramientas** (Tools).
3. Hacer clic en el ícono de tres líneas (≡) que aparece **junto** a "Herramientas".
4. En el menú desplegable, seleccionar **Red** (Network).
5. Se abre el panel **Administrador de red** en la parte derecha de la ventana.

> Ruta alternativa desde el menú superior:  
> **Archivo → Herramientas → Administrador de red**

### Paso 1.2 — Crear el adaptador Host-Only

1. En el panel del Administrador de red, ir a la pestaña **Redes solo-anfitrión** (Host-only Networks).
2. Hacer clic en el botón **Crear** (ícono de hoja con signo +).
3. VirtualBox crea automáticamente un adaptador llamado `VirtualBox Host-Only Ethernet Adapter` (en Windows) o `vboxnet0` (en Linux/Mac).
4. Seleccionar el adaptador recién creado y hacer clic en el ícono de **lápiz** (Propiedades / Edit).

### Paso 1.3 — Configurar la IP del adaptador

En la pestaña **Adaptador**:

| Campo | Valor a ingresar |
|-------|-----------------|
| Dirección IPv4 | `192.168.10.1` |
| Máscara de red IPv4 | `255.255.255.0` |

En la pestaña **Servidor DHCP**:
- **Desmarcar** la casilla **Habilitar servidor** (Enable Server).
- Las IPs serán asignadas manualmente dentro de cada VM.

Hacer clic en **Aplicar** y cerrar el panel.

> 📸 **Captura 1 — Administrador de red VirtualBox 7.2.4**  
> Screenshot del panel de red mostrando el adaptador Host-Only con la IP `192.168.10.1/24` configurada y el servidor DHCP deshabilitado. Captura obligatoria para la Entrega 4 §5.1.4.

---

## Parte 2 — Crear la VM Víctima (Ubuntu Server 22.04 LTS)

### Paso 2.1 — Asistente de creación de VM

En VirtualBox 7.2.4 el asistente de creación cambió: ahora incluye la selección de ISO  
y la configuración de hardware en una sola pantalla con pestañas.

1. Hacer clic en **Nueva** (botón azul en la barra superior).
2. Se abre el asistente. Completar la pestaña **Nombre y sistema operativo**:

| Campo | Valor |
|-------|-------|
| Nombre | `VM-Victima-BlueTeam` |
| Carpeta | (dejar la ruta por defecto) |
| Imagen ISO | **No seleccionar aún** — dejar vacío y montar después |
| Tipo | Linux |
| Subtipo | Ubuntu |
| Versión | Ubuntu 22.04 LTS (64-bit) |

> **Importante en VirtualBox 7.2.4:** si se selecciona la ISO en este paso, el asistente activa la "Instalación desatendida" automáticamente y configura la VM sin que puedas intervenir. Para evitarlo, montar la ISO **después** de crear la VM, o marcar la casilla **"Omitir instalación desatendida"** si aparece.

3. Ir a la pestaña **Hardware**:

| Campo | Valor |
|-------|-------|
| Memoria base | `2048` MB |
| Procesadores | `2` |
| Habilitar EFI | Dejar desmarcado |

4. Ir a la pestaña **Disco duro**:

| Campo | Valor |
|-------|-------|
| Opción | Crear un disco duro virtual ahora |
| Tamaño | `20 GB` |
| Tipo de archivo | VDI |
| Almacenamiento | Reservado dinámicamente |

5. Hacer clic en **Terminar**.

### Paso 2.2 — Montar la ISO de Ubuntu Server

1. Seleccionar la VM `VM-Victima-BlueTeam` en el panel izquierdo.
2. Hacer clic en **Configuración** (ícono de engranaje).
3. Ir a **Almacenamiento**.
4. Bajo el controlador IDE o SATA, hacer clic en el ícono de disco vacío (Vacío / Empty).
5. A la derecha, en **Atributos**, hacer clic en el ícono de disco junto a "Unidad óptica".
6. Seleccionar **Seleccionar un archivo de disco...** y buscar la ISO de Ubuntu Server 22.04.
7. Hacer clic en **Aceptar**.

### Paso 2.3 — Configurar el adaptador de red

Aún en Configuración de la VM:

1. Ir a **Red → Adaptador 1**.
2. Marcar **Habilitar adaptador de red**.
3. Conectado a: **Solo anfitrión (Host-only Adapter)**.
4. Nombre: seleccionar `VirtualBox Host-Only Ethernet Adapter` (el que creamos en la Parte 1).
5. Hacer clic en **Aceptar**.

> 📸 **Captura 2 — Configuración de red VM Víctima**  
> Screenshot de la ventana de Configuración → Red mostrando el Adaptador 1 en modo "Solo anfitrión" conectado al adaptador correcto.

### Paso 2.4 — Instalar Ubuntu Server 22.04 LTS

1. Arrancar la VM con el botón **Iniciar**.
2. Seleccionar **Try or Install Ubuntu Server** en el menú de arranque.
3. Seguir el instalador. Las opciones importantes:
   - Idioma: el que prefieran.
   - Configuración de red: **omitir o dejar como está** — la IP estática la configuramos después.
   - Particionado: usar el disco completo, configuración guiada.
   - Perfil de usuario:
     - Nombre del servidor: `victima`
     - Usuario: `ubuntu`
     - Contraseña: `ubuntu`
   - En la pantalla de servicios adicionales: **no marcar nada**, solo confirmar.
   - Instalar OpenSSH: **sí** (conveniente para transferir archivos después).
4. Esperar que termine la instalación y hacer clic en **Reiniciar ahora**.
5. Cuando pida "remove installation medium", presionar Enter — VirtualBox lo desmontan solo.

### Paso 2.5 — Asignar IP estática con Netplan

Al arrancar, iniciar sesión con `ubuntu` / `ubuntu` y ejecutar:

```bash
# Identificar el nombre de la interfaz
ip link show
```

Buscar la interfaz distinta de `lo`. En VirtualBox suele llamarse `enp0s3` o `enp0s8`.

Editar el archivo de configuración de red:

```bash
sudo nano /etc/netplan/00-installer-config.yaml
```

Borrar el contenido existente y pegar exactamente esto  
(reemplazar `enp0s3` por el nombre real de tu interfaz):

```yaml
network:
  version: 2
  ethernets:
    enp0s3:
      dhcp4: false
      addresses:
        - 192.168.10.102/24
```

> Cuidado con la indentación: YAML usa **espacios**, no tabs.

Guardar con `Ctrl + O` → Enter, salir con `Ctrl + X`. Aplicar:

```bash
sudo netplan apply
```

Verificar:

```bash
ip addr show enp0s3
```

Debe aparecer la línea `inet 192.168.10.102/24`.

> 📸 **Captura 3 — IP estática en VM Víctima**  
> Screenshot de la terminal de Ubuntu Server con `ip addr show` mostrando `192.168.10.102/24`.

### Paso 2.6 — Instalar Java 17 y PostgreSQL

> Para este paso la VM necesita acceso a internet temporalmente.  
> Si la red Host-Only no tiene salida a internet, agregar un segundo adaptador NAT  
> en Configuración → Red → Adaptador 2 solo para la instalación, y deshabilitarlo después.

```bash
sudo apt update
sudo apt install -y openjdk-17-jre postgresql
```

Verificar Java:

```bash
java -version
# Resultado esperado: openjdk version "17.x.x" ...
```

### Paso 2.7 — Configurar PostgreSQL

```bash
# Asignar la contraseña que usa la aplicación
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'admin';"

# Crear la base de datos
sudo -u postgres psql -c "CREATE DATABASE portal_db;"

# Verificar que existe
sudo -u postgres psql -l
```

Debe aparecer `portal_db` en la lista.

### Paso 2.8 — Configurar el firewall UFW

```bash
sudo ufw enable

# Confirmar con "y" si pregunta

sudo ufw allow 22/tcp    # SSH
sudo ufw allow 8080/tcp  # Aplicación Spring Boot

sudo ufw status
```

> 📸 **Captura 4 — UFW activo con puertos 22 y 8080**  
> Screenshot del resultado de `sudo ufw status` en Ubuntu Server.

---

## Parte 3 — Crear la VM Atacante (Kali Linux 2024.x)

### Paso 3.1 — Asistente de creación de VM

1. Hacer clic en **Nueva**.
2. Pestaña **Nombre y sistema operativo**:

| Campo | Valor |
|-------|-------|
| Nombre | `VM-Atacante-RedTeam` |
| Imagen ISO | Dejar vacío — montar después |
| Tipo | Linux |
| Subtipo | Debian |
| Versión | Debian (64-bit) |

3. Pestaña **Hardware**:

| Campo | Valor |
|-------|-------|
| Memoria base | `4096` MB |
| Procesadores | `2` |

4. Pestaña **Disco duro**:

| Campo | Valor |
|-------|-------|
| Tamaño | `30 GB` |
| Tipo | VDI, reservado dinámicamente |

5. Hacer clic en **Terminar**.

### Paso 3.2 — Montar la ISO de Kali y configurar red

1. Ir a **Configuración → Almacenamiento** y montar la ISO de Kali Linux 2024.x igual que en el Paso 2.2.
2. Ir a **Configuración → Red → Adaptador 1**:
   - Conectado a: **Solo anfitrión (Host-only Adapter)**
   - Nombre: `VirtualBox Host-Only Ethernet Adapter`
3. Hacer clic en **Aceptar**.

### Paso 3.3 — Instalar Kali Linux

1. Arrancar la VM.
2. Seleccionar **Graphical Install** en el menú de arranque de Kali.
3. Seguir el instalador:
   - Idioma, país, teclado: los que prefieran.
   - Nombre de la máquina: `kali`
   - Usuario: `kali` / Contraseña: `kali`
   - Configuración de red: el instalador puede fallar porque no hay DHCP — **omitir** y continuar sin red.
   - Particionado: usar disco completo, todo en una partición.
   - Selección de software: dejar las opciones por defecto (escritorio XFCE + herramientas).
4. Finalizar la instalación y reiniciar.

### Paso 3.4 — Asignar IP estática en Kali

Kali 2024.x usa NetworkManager. Al arrancar Kali con escritorio gráfico hay dos opciones:

**Opción A — Desde la terminal (recomendado):**

```bash
# Ver el nombre de la interfaz
ip link show
# Buscar la interfaz distinta de lo, por ejemplo eth0 o enp0s3
```

```bash
# Crear conexión estática (reemplazar eth0 por el nombre real)
sudo nmcli connection add \
  type ethernet \
  con-name "lab-static" \
  ifname eth0 \
  ipv4.method manual \
  ipv4.addresses "192.168.10.101/24" \
  connection.autoconnect yes

sudo nmcli connection up lab-static
```

Verificar:

```bash
ip addr show eth0
# Debe mostrar inet 192.168.10.101/24
```

**Opción B — Desde el ícono de red en la barra de tareas:**

1. Clic derecho en el ícono de red → **Editar conexiones**.
2. Seleccionar la conexión cableada existente → botón de engranaje (Editar).
3. Pestaña **IPv4** → Método: **Manual**.
4. Hacer clic en **Agregar** e ingresar:
   - Dirección: `192.168.10.101`
   - Máscara: `255.255.255.0`
   - Puerta de enlace: (dejar vacío)
5. Guardar y reconectar.

> 📸 **Captura 5 — IP estática en VM Atacante (Kali)**  
> Screenshot de la terminal de Kali con `ip addr show` mostrando `192.168.10.101/24`.

### Paso 3.5 — Verificar herramientas en Kali

Kali 2024.x incluye todo por defecto. Verificar desde la terminal:

```bash
nmap --version
sqlmap --version
wireshark --version
burpsuite    # abre la interfaz gráfica
```

Si alguna herramienta falta:

```bash
sudo apt update && sudo apt install -y nmap sqlmap burpsuite wireshark
```

---

## Parte 4 — Verificar conectividad entre las dos VMs

Ambas VMs deben estar encendidas al mismo tiempo para este paso.

### Paso 4.1 — Desde Kali → Ubuntu Server

En la terminal de Kali:

```bash
ping -c 4 192.168.10.102
```

Resultado esperado:

```
PING 192.168.10.102 (192.168.10.102) 56(84) bytes of data.
64 bytes from 192.168.10.102: icmp_seq=1 ttl=64 time=0.4 ms
64 bytes from 192.168.10.102: icmp_seq=2 ttl=64 time=0.3 ms
...
4 packets transmitted, 4 received, 0% packet loss
```

> 📸 **Captura 6 — Ping de Kali a Ubuntu Server (obligatoria para el proyecto)**  
> Screenshot completo de la terminal de Kali mostrando el resultado del ping con las 4 respuestas y 0% pérdida. Esta captura cubre el requisito de "demostrar conectividad entre VMs" (Entrega 4, sección 5.4.3).

### Paso 4.2 — Desde Ubuntu Server → Kali

En la terminal de Ubuntu Server:

```bash
ping -c 4 192.168.10.101
```

> 📸 **Captura 7 — Ping de Ubuntu Server a Kali**  
> Screenshot confirmando conectividad bidireccional.

### Solución si el ping no responde

| Síntoma | Causa probable | Solución |
|---------|---------------|----------|
| `Request timeout` | IPs mal configuradas | Verificar `ip addr` en ambas VMs |
| `Network unreachable` | Adaptador de red apagado | Activar con `sudo ip link set enp0s3 up` |
| Adaptador no aparece | Red no asignada en VirtualBox | Verificar Configuración → Red de cada VM |
| Ping OK pero app no responde | UFW bloqueando 8080 | `sudo ufw allow 8080/tcp` en Ubuntu |

---

## Parte 5 — Desplegar la aplicación vulnerable en la VM Víctima

### Paso 5.1 — Transferir el JAR a la VM Víctima

**Opción A — Compilar directamente en la VM Víctima (más simple):**

En Ubuntu Server, instalar Maven temporalmente:

```bash
sudo apt install -y maven git
```

Clonar el repositorio y compilar la rama vulnerable:

```bash
git clone https://github.com/LKIX/Proyecto-de-Simulacion-de-Ataque-Ciberseguridad.git
cd Proyecto-de-Simulacion-de-Ataque-Ciberseguridad
git checkout version-de-aplicacion-con-vulnerabilidades
cd backend
mvn clean package -DskipTests
```

El JAR queda en `backend/target/portal-vulnerable-1.0.0.jar`.

**Opción B — Transferir desde el host con una carpeta compartida de VirtualBox:**

1. Con la VM Víctima apagada, ir a **Configuración → Carpetas compartidas**.
2. Hacer clic en el ícono de carpeta con signo **+**.
3. Seleccionar la ruta del repositorio en el host.
4. Marcar **Montaje automático** y **Hacer permanente**.
5. Arrancar la VM. La carpeta aparece en `/media/sf_NombreCarpeta/`.

```bash
# Instalar las guest additions si el montaje no aparece
sudo apt install -y virtualbox-guest-utils
sudo reboot

# Copiar el JAR
cp /media/sf_repo/backend/target/portal-vulnerable-1.0.0.jar ~/
```

**Opción C — Transferir con SCP desde el host:**

En la terminal del equipo anfitrión (no de la VM):

```bash
scp backend/target/portal-vulnerable-1.0.0.jar ubuntu@192.168.10.102:/home/ubuntu/
```

> Para que SCP funcione la VM Víctima necesita SSH activo (`sudo systemctl start ssh`).

### Paso 5.2 — Ejecutar la aplicación

En Ubuntu Server, desde el directorio donde está el JAR:

```bash
java -jar portal-vulnerable-1.0.0.jar
```

Salida esperada de Spring Boot:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
...
Started PortalApplication in 3.421 seconds (JVM running for 3.9)
```

> 📸 **Captura 8 — Spring Boot arrancando en VM Víctima**  
> Screenshot de la terminal de Ubuntu Server con los logs de arranque de Spring Boot mostrando `Started PortalApplication` y el puerto 8080.

### Paso 5.3 — Verificar localmente desde Ubuntu Server

```bash
curl -s http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123!"}'
```

Respuesta esperada:

```json
{"mensaje":"Inicio de sesion exitoso","id":1,"nombreCompleto":"Gabriel Canino","rol":"ADMIN","username":"admin"}
```

### Paso 5.4 — Verificar desde Kali

En la terminal de Kali:

```bash
curl -s http://192.168.10.102:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123!"}'
```

Debe devolver la misma respuesta.

> 📸 **Captura 9 — App accesible desde Kali**  
> Screenshot de la terminal de Kali mostrando el JSON de respuesta exitosa. Confirma que el entorno de ataque está operativo.

### Paso 5.5 — Verificar desde el navegador de Kali

Abrir el navegador en Kali (Firefox por defecto) y navegar a:

```
http://192.168.10.102:8080/
```

Debe aparecer el formulario de login del Portal Corporativo Interno.

> 📸 **Captura 10 — Portal visible en el navegador de Kali**  
> Screenshot del navegador mostrando la página de login con la URL `http://192.168.10.102:8080/` en la barra de direcciones.

---

## Parte 6 — (Recomendado) Tomar un snapshot antes de atacar

En VirtualBox 7.2.4 los snapshots son muy fáciles de tomar. Sirven para  
restaurar el entorno limpio si algo se rompe durante las pruebas.

### Con la VM Víctima encendida y la app corriendo:

1. En el panel izquierdo de VirtualBox, hacer clic en los **tres puntos (...)** junto al nombre de la VM.
2. Seleccionar **Tomar instantánea** (Take Snapshot).
3. Nombre: `Entorno limpio — app vulnerable corriendo`.
4. Confirmar.

Para restaurar el snapshot después: clic derecho en la VM → **Restaurar instantánea**.

---

## Parte 7 — (Opcional) Ejecutar la app como servicio systemd

Para que la aplicación arranque automáticamente al encender la VM:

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
WorkingDirectory=/home/ubuntu
ExecStart=/usr/bin/java -jar /home/ubuntu/portal-vulnerable-1.0.0.jar
Restart=on-failure
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

Activar:

```bash
sudo systemctl daemon-reload
sudo systemctl enable portal
sudo systemctl start portal
sudo systemctl status portal
```

---

## Checklist final — antes de ejecutar el primer ataque

| # | Verificación | Comando / Dónde verificar |
|---|-------------|--------------------------|
| 1 | Adaptador Host-Only con IP `192.168.10.1` y DHCP off | VirtualBox → Herramientas → Red |
| 2 | VM Víctima con IP `192.168.10.102` | `ip addr show` en Ubuntu Server |
| 3 | VM Atacante con IP `192.168.10.101` | `ip addr show` en Kali |
| 4 | Ping Kali → Ubuntu Server responde | `ping -c 4 192.168.10.102` desde Kali |
| 5 | Ping Ubuntu Server → Kali responde | `ping -c 4 192.168.10.101` desde Ubuntu |
| 6 | Java 17 instalado en Ubuntu Server | `java -version` |
| 7 | PostgreSQL corriendo con `portal_db` | `sudo -u postgres psql -l` |
| 8 | UFW permite puertos 22 y 8080 | `sudo ufw status` |
| 9 | App respondiendo en Ubuntu Server | `curl http://localhost:8080/api/auth/login ...` |
| 10 | App accesible desde Kali vía curl | `curl http://192.168.10.102:8080/api/auth/login ...` |
| 11 | Portal visible en el navegador de Kali | `http://192.168.10.102:8080/` |
| 12 | Nmap, SQLmap y Burp Suite disponibles | `nmap --version`, `sqlmap --version` |

Todos los puntos en verde → pasar a `docs/ataque.md`.
