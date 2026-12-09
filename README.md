# Futurjob - despliegue de Astro + Spring + MySQL con Docker Compose

Este repositorio reúne el frontend Astro, el backend Spring Boot y la base de datos MySQL en una única pila Docker Compose, pensada para desplegarse en tu VM Ubuntu de Azure.

## Arquitectura

- **Frontend:** Astro genera la web estática y Nginx la sirve por el puerto 80.
- **Backend:** Spring Boot (Java 21) escucha en el puerto interno 8080.
- **API:** Nginx reenvía `/api/`, `/v3/api-docs` y `/swagger-ui/` al backend.
- **Base de datos:** MySQL 8.4 en un contenedor, con volumen persistente `futurjob_mysql_data`.
- **Inicialización:** `database/init/01-schema.sql` crea las 12 tablas del esquema facilitado; `02-seed.sql` añade los roles, ramas y ciclos iniciales que utiliza el proyecto.
- **Orquestación:** `docker-compose.yml` arranca los tres servicios con `docker compose up -d`.

La base de datos no publica el puerto 3306 en la VM. Solo el backend llega a MySQL por una red Docker interna. El backend tampoco publica el puerto 8080 en Internet; el único puerto público de la aplicación es el 80 del frontend/Nginx.

## Estructura

```text
Futurjob-Deploy/
├── backend/                  # Spring Boot + Dockerfile
├── frontend/                 # Astro + Dockerfile + nginx.conf
├── database/
│   └── init/
│       ├── 01-schema.sql     # Esquema futurclab (12 tablas)
│       └── 02-seed.sql       # Roles, ramas y ciclos iniciales
├── docs/
│   └── Guia_Despliegue_Futurjob.docx
├── docker-compose.yml
├── .env.example
└── README.md
```

## 1. Construir y publicar las imágenes

Realiza este paso en tu ordenador, desde la raíz `Futurjob-Deploy/`. Sustituye `USUARIO` por tu usuario/nombre de espacio del Container Registry. Ejemplo usando GitHub Container Registry (GHCR):

```bash
# Iniciar sesión en GHCR (usa un token con permiso de escritura de paquetes)
docker login ghcr.io -u USUARIO

# Backend Spring
docker build -t ghcr.io/USUARIO/futurjob-backend:1.0.0 -f backend/Dockerfile backend
docker push ghcr.io/USUARIO/futurjob-backend:1.0.0

# Frontend Astro
docker build -t ghcr.io/USUARIO/futurjob-frontend:1.0.0 -f frontend/Dockerfile frontend
docker push ghcr.io/USUARIO/futurjob-frontend:1.0.0
```

Comprueba en el Container Registry que aparecen las dos imágenes y la etiqueta `1.0.0`. Si utilizas otro registro, cambia los nombres de imagen y el comando de inicio de sesión.

## 2. Preparar la VM de Azure

1. Inicia la VM `PokeAPI` desde Azure Portal.
2. Cuando esté iniciada, actualiza la pantalla y vuelve a comprobar la IP pública. Si la IP es dinámica puede cambiar al iniciar una VM que estaba desasignada; no des por hecho que la IP de una captura antigua sigue siendo válida.
3. En **Redes > Reglas de puerto de entrada** del NSG, permite TCP 80 desde Internet para la web y TCP 22 solo desde tu IP para SSH. No abras 3306 ni 8080.
4. Conéctate por SSH:

```bash
ssh USUARIO_LINUX@IP_PUBLICA_ACTUAL
```

Docker ya está instalado en esta VM. Compruébalo, no hace falta reinstalarlo:

```bash
sudo docker --version
sudo docker compose version
```

Antes de desplegar, revisa si la antigua PokeAPI tiene el puerto 80 ocupado:

```bash
sudo docker ps --format 'table {{.Names}}\t{{.Ports}}'
```

Si hay un contenedor anterior escuchando en `0.0.0.0:80->...`, identifica primero qué servicio es. No borres contenedores ni volúmenes a ciegas; para usar Futurjob en el puerto 80 habrá que detener o reconfigurar el servicio que ya ocupa ese puerto.

## 3. Preparar el `.env` privado en la VM

En la VM crea la carpeta del despliegue:

```bash
mkdir -p ~/futurjob/database/init
cd ~/futurjob
```

Copia desde tu ordenador a esa carpeta `docker-compose.yml`, `.env.example` y la carpeta `database/init/`. Por ejemplo, ejecuta desde la raíz del proyecto en tu ordenador (sustituye usuario e IP):

```bash
scp docker-compose.yml .env.example USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/
scp database/init/*.sql USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/database/init/
```

Entra por SSH y crea el archivo privado:

```bash
cd ~/futurjob
cp .env.example .env
nano .env
```

Cambia **todos** estos valores:

- `BACKEND_IMAGE` y `FRONTEND_IMAGE`: las direcciones exactas que publicaste en el registro.
- `MYSQL_PASSWORD`: contraseña larga para el usuario de la aplicación `futurjob_app`.
- `MYSQL_ROOT_PASSWORD`: otra contraseña distinta, reservada para la administración de MySQL.
- `AUTH_ACCESS_TOKEN_SECRET_KEY` y `AUTH_REFRESH_TOKEN_SECRET_KEY`: dos claves JWT nuevas y diferentes.

Genera las claves JWT en la VM:

```bash
openssl rand -base64 32
openssl rand -base64 32
```

Protege el archivo:

```bash
chmod 600 .env
```

No subas `.env` a GitHub ni lo guardes dentro de la imagen Docker. El `.gitignore` ya lo excluye.

## 4. Crear la base de datos y desplegar todo

Inicia sesión en tu Container Registry desde la VM. Para GHCR:

```bash
sudo docker login ghcr.io -u USUARIO
```

Desde `~/futurjob`, descarga las imágenes y levanta los tres servicios:

```bash
sudo docker compose pull
sudo docker compose up -d
```

Este es el comando que arranca el proyecto completo:

```bash
sudo docker compose up -d
```

En el primer arranque, MySQL crea la base `futurclab`, ejecuta `01-schema.sql` y después `02-seed.sql`. Spring espera a que el chequeo de salud de MySQL responda antes de arrancar.

**Importante sobre la persistencia:** MySQL guarda los datos en el volumen `futurjob_mysql_data`. Los scripts de `database/init/` se ejecutan solamente cuando MySQL inicializa un directorio de datos vacío. No vuelven a ejecutarse en cada reinicio. No uses `sudo docker compose down -v` salvo que quieras borrar intencionadamente la base de datos y todos sus datos.

## 5. Comprobar el despliegue

```bash
sudo docker compose ps
sudo docker compose logs --tail=100 db
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend
```

La web debe abrirse desde un navegador externo en:

- `http://IP_PUBLICA_ACTUAL/` - Astro.
- `http://IP_PUBLICA_ACTUAL/perfil` - ruta estática de Astro incluida en el proyecto.
- `http://IP_PUBLICA_ACTUAL/api/v1/main/public` - endpoint público de Spring.
- `http://IP_PUBLICA_ACTUAL/v3/api-docs` - JSON de OpenAPI si el backend está funcionando.

Si la API no arranca, comprueba los logs del backend y de la base de datos. Un error de Hibernate `Schema-validation` suele indicar que las tablas o columnas del SQL no coinciden con las entidades Java. Un error de conexión suele indicar que MySQL aún no está saludable o que las credenciales del `.env` no coinciden.

## 6. Actualizar imágenes sin perder datos

Publica una nueva etiqueta (por ejemplo `1.0.1`), actualiza `BACKEND_IMAGE`/`FRONTEND_IMAGE` en `.env` y ejecuta:

```bash
sudo docker compose pull
sudo docker compose up -d
```

El volumen de MySQL se conserva. No hace falta volver a crear la base de datos para actualizar las imágenes.

## Observaciones del código recibido

1. El frontend Astro recibido contiene las rutas `/` y `/perfil`. La página inicial enlaza también a `/login` y `/registro`, pero esas páginas no aparecen en el ZIP de Astro y devolverán 404 hasta que se implementen.
2. El frontend recibido todavía no contiene llamadas `fetch` a Spring. Nginx deja preparado el mismo origen para futuras peticiones relativas como `/api/v1/...`.
3. El backend usa `ddl-auto: validate`: no crea ni modifica tablas automáticamente. MySQL inicializa el esquema a partir del SQL incluido.
4. El SQL `02-seed.sql` inserta los roles, ramas y ciclos que ya aparecían como datos iniciales en el proyecto. No crea una cuenta administradora con una contraseña predeterminada.
5. La VM de la captura tiene 2 vCPU y 4 GiB de RAM. Los límites de memoria del Compose están ajustados para una demostración académica de baja carga. No es una configuración de producción.
6. Los ZIP originales contenían credenciales de base de datos y claves JWT. Se han retirado de la configuración empaquetada. Cambia las credenciales que aparecían en los ZIP originales y utiliza claves nuevas.

## Lista de comprobación para la entrega

- [ ] README incluido en el repositorio.
- [ ] Imágenes del backend y frontend publicadas en el Container Registry.
- [ ] VM Azure iniciada, con TCP 80 permitido y SSH limitado a tu IP.
- [ ] `.env` privado creado en la VM; sin contraseñas en `docker-compose.yml` ni en Git.
- [ ] `sudo docker compose up -d` levanta base de datos, backend y frontend.
- [ ] `sudo docker compose ps` muestra los tres servicios en ejecución.
- [ ] La web se abre por la IP pública de la VM.
- [ ] El endpoint público de Spring responde.
- [ ] Documento Word con capturas reales de los pasos y URL de acceso.
- [ ] Enlace al repositorio y entrega en Classroom.
- [ ] VM encendida el día de la corrección.
