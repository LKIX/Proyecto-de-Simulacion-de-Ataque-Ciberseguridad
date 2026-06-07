## Universidad Católica Andrés Bello 

Facultad de Ingeniería - Escuela de Informática 

Ciberseguridad : 25781 

# **Anteproyecto: Simulación de Ataque Informático y Remediación sobre una Aplicación Web Vulnerable** 

- -. Canino, Gabriel 

- -. El Kareh, Giancarlo 

- -. Fung, Kenneth 

- -. Fung, Jimmy 

- -. Dos Ramos, Eros 

- -. Liendo, Fernando 

Caracas, mayo 2026 

## **Arquitectura de la Aplicación** 

## **Diagrama de componentes** 

## **Componentes y Stack Tecnológico Detallado** 

El sistema emplea una arquitectura por capas para separar la presentación, la lógica de negocio y el acceso a datos. Esta elección se justifica por la escalabilidad y la facilidad para aislar y remediar vulnerabilidades estructurales sin comprometer la aplicación. 

- **Backend (Lógica de Negocio):** Desarrollo en Java utilizando el framework Spring Boot. Se estructurará en Controladores (REST API) y Repositorios (Acceso a datos). El uso específico del patrón Repository (y no Service) para interactuar directamente con la base de datos es fundamental para garantizar una futura remediación limpia de las inyecciones SQL. 

- **Frontend (Capa de Presentación):** HTML5, CSS3 y JavaScript puro. Se implementarán formularios de autenticación y paneles de visualización de datos sin validaciones estrictas en el lado del cliente para habilitar los vectores de manipulación. 

- **Base de Datos:** PostgreSQL. Almacenará tablas con registros de credenciales (en texto claro para la fase vulnerable) y datos confidenciales corporativos que serán objetivo de exfiltración. 

## **Diagrama de Red Virtual y Entorno** 

Se desplegará una red aislada bajo la modalidad "Host-Only" en VirtualBox para garantizar que el ataque no comprometa sistemas externos. La topología planificada es la siguiente: 

- **Subred Aislada:** 192.168.10.0/24 

- **Gateway / Servidor DHCP:** Deshabilitado (se emplearán IPs estáticas). 

- **VM Atacante (Red Team - Kali Linux):** 192.168.10.101 

- **VM Víctima (Blue Team - Ubuntu Server):** 192.168.10.102 

## **Superficie de Ataque** 

El sistema expone múltiples endpoints de API que procesan la entrada del usuario. La superficie de ataque se concentra en los siguientes vectores: 

1. **Endpoint de Autenticación (POST /api/auth/login):** Recibe credenciales a través de un cuerpo JSON. Es el punto de inyección obligatoria (Riesgo ID 2) al carecer de parametrización en sus consultas. 

2. **Endpoint de Consulta de Perfil (GET /api/employees/view?emp_id=XYZ):** Recibe un identificador numérico por parámetro en la URL para devolver información financiera. Es el punto de ruptura de control de acceso (Riesgo ID 1). 

3. **Panel de Administración Explotable:** Interfaz expuesta que renderiza los datos extraídos por la API sin verificar la integridad de la sesión en el backend. 

## **Identificación de Vulnerabilidades y Contramedidas** 

## **Vulnerabilidad 1 (Riesgo ID 1): Broken Access Control (A01:2025)** 

**Descripción Técnica:** Se modificará una vulnerabilidad _Insecure Direct Object Reference (IDOR)_ . Cualquier usuario autenticado podrá consultar los registros de otros usuarios simplemente modificando el parámetro emp_id en la URL de la petición. El servidor procesa la solicitud asumiendo confianza y no verifica los roles. 

**CWE Asociados:** CWE-639 (Authorization Bypass Through User-Controlled Key) y CWE-284 (Improper Access Control). 

## **Ejemplo Conceptual del Vector:** 

GET /api/employees/view?emp_id=5 HTTP/1.1 Host: 192.168.56.102 

Cookie: session_id=usuario_estandar_abc 

**Contramedida (Versión Sanitizada):** Modificación del Controlador de Spring Boot para ignorar el parámetro de la URL. La identidad del usuario se extraerá y validará directamente del token de sesión (JWT) o del contexto de seguridad, asegurando que solo el propietario de los datos o un administrador pueda acceder al recurso. 

## **Vulnerabilidad 2 (Riesgo ID 2): Inyección SQL (A05:2025)** 

**Descripción Técnica:** El módulo de inicio de sesión concatenará las credenciales enviadas directamente en la cadena SQL. Esto permite a un atacante introducir sintaxis SQL en los 

campos de login, alterando la lógica de la consulta para eludir la validación de contraseñas. **CWE Asociados:** CWE-89 (Improper Neutralization of Special Elements used in an SQL Command). 

## **Ejemplo Conceptual del Código Vulnerable:** 

String query = "SELECT * FROM usuarios WHERE username = '" + user + "' AND password = '" + pass + "'"; 

Statement statement = connection.createStatement(); ResultSet resultSet = statement.executeQuery(query); 

**Contramedida (Versión Sanitizada):** Refactorización total de la capa de acceso a datos para utilizar interfaces de JpaRepository. Esto garantiza el uso de Prepared Statements por debajo, procesando la entrada del usuario estrictamente como literales y neutralizando la inyección. 

## **Configuración del Laboratorio** 

El entorno estará estrictamente confinado al ecosistema de VirtualBox. Las especificaciones son las siguientes: 

|**Componente**|**VM Atacante (Red Team)**|**VM Víctima (Blue Team)**|
|---|---|---|
|**Sistema Operativo**|Kali Linux 2024.x|Ubuntu Server 22.04 LTS|
|**Recursos Asignados**|2 vCPUs, 4 GB RAM, 30 GB<br>Disco|2 vCPUs, 2 GB RAM, 20 GB<br>Disco|
|**Herramientas Principales**|Burp Suite, SQLmap, Nmap,<br>Navegador Web|Java<br>17+,<br>PostgreSQL,<br>UFW (Firewall)|



## **Metodología Seleccionada (MITRE ATT&CK)** 

Se documentará el ataque sistemático utilizando el marco MITRE ATT&CK debido a su alta especificidad técnica en tácticas (TTPs) aplicables a aplicaciones web. 

1. **Reconocimiento (TA0043):** Escaneo de puertos sobre la VM Víctima utilizando Nmap (T1592 - Gather Victim Host Information) para ubicar el puerto HTTP expuesto. 

2. **Acceso Inicial (TA0001):** Intercepción del tráfico con Burp Suite e inyección de payloads SQL en el formulario de login (T1190 - Exploit Public-Facing Application) para obtener acceso de administrador. 

3. **Descubrimiento (TA0007):** Manipulación de parámetros de la URL mediante el fallo IDOR para trazar la estructura de datos internos y listar perfiles (T1087 - Account Discovery). 

4. **Impacto y Exfiltración (TA0040 / TA0010):** Ejecución de consultas masivas a través de los fallos para exfiltrar registros privados y demostrar compromiso total (T1565 - Data Manipulation). 

## **Diagrama de mapeo del ataque** 

## **Organización del Equipo y Cronograma** 

## **Estructura y Roles (3 vs 3)** 

|**Equipo**|**Integrantes**|**Responsabilidades**<br>**Asignadas**|
|---|---|---|
|**Red Team**(Ofensivo)|● Jimmy Fung<br>● Fernando Liendo<br>● Eros Dos Ramos|- Instalación y configuración<br>de entorno en Kali Linux.<br>- Diseño de vectores SQLi e<br>investigación de payloads.<br>- Ejecución del ataque y<br>recolección de evidencias.<br>- Documentación del mapeo<br>en MITRE ATT&CK.|
|**Blue Team**(Defensivo)|● Giancarlo El Kareh<br>Said<br>● Gabriel Canino<br>● Kenneth Fung|- Programación del Backend<br>en Java/Spring Boot.<br>-<br>Despliegue<br>del<br>stack<br>PostgreSQL<br>en<br>Ubuntu<br>Server.<br>- Codificación de la rama<br>"version-sanitizada"<br>con<br>parches aplicados.<br>- Elaboración del README<br>y guías de despliegue.|



## **Cronograma de Hitos Preliminares** 

1. **Semanas 8-9:** Aprobación de este anteproyecto. Inicio de codificación de la versión vulnerable e instalación de máquinas virtuales. 

2. **Semanas 10-11:** Integración de red Host-Only y pruebas preliminares de vulnerabilidad. 

3. **Semana 12 (Entrega 2):** Avance técnico del proyecto con repositorio GitHub configurado y demostración de conectividad y explotación inicial. 

4. **Semanas 13-14:** Documentación de evidencias del ataque, desarrollo de la versión sanitizada y producción de la Video-Exposición. 

5. **Semana 15 (Entregas 3, 4 y 5):** Publicación de repositorios finales, entrega de video y presentación de Defensa (Demo en Vivo). 

