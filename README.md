# futurjobDespliege
# Futurjob: puesta en marcha con Docker Compose

Futurjob se compone de una web en Astro, una API en Spring Boot y una base de datos MySQL. Las tres piezas se levantan juntas con Docker Compose en una máquina virtual Ubuntu de Azure.

## Cómo está montado

| Pieza | Qué hace |
|---|---|
| Frontend | Nginx sirve la web estática generada por Astro en el puerto 80 |
| Backend | Spring Boot con Java 21, en el puerto interno 8080 |
| Base de datos | MySQL 8.4, que guarda la información en el volumen `futurjob_mysql_data` |

Nginx es la única puerta de entrada: redirige `/api/`, `/v3/api-docs` y `/swagger-ui/` hacia Spring. Ni el 8080 ni el 3306 quedan expuestos a Internet, y a MySQL solo accede el backend a través de una red interna de Docker.

Al crear la base de datos se ejecutan dos scripts de `database/init/`: `01-schema.sql` genera las 12 tablas y `02-seed.sql` carga los roles, ramas y ciclos de partida.

## Carpetas del proyecto

```text
Futurjob-Deploy/
├── backend/             # API Spring Boot y su Dockerfile
├── frontend/            # Web Astro, Dockerfile y nginx.conf
├── database/init/       # 01-schema.sql y 02-seed.sql
├── docs/                # Guia_Despliegue_Futurjob.docx
├── docker-compose.yml
├── .env.example
└── README.md
```

## Paso 1. Crear y subir las imágenes

En tu ordenador, desde la raíz del proyecto. Cambia `USUARIO` por tu nombre en el registro (aquí se usa GitHub Container Registry). Para iniciar sesión necesitas un token con permiso para escribir paquetes.

```bash
docker login ghcr.io -u USUARIO

# API
docker build -t ghcr.io/USUARIO/futurjob-backend:1.0.0 -f backend/Dockerfile backend
docker push ghcr.io/USUARIO/futurjob-backend:1.0.0

# Web
docker build -t ghcr.io/USUARIO/futurjob-frontend:1.0.0 -f frontend/Dockerfile frontend
docker push ghcr.io/USUARIO/futurjob-frontend:1.0.0
```

Antes de seguir, confirma en el registro que están las dos imágenes con la etiqueta `1.0.0`. Con otro registro, adapta los nombres y el inicio de sesión.

## Paso 2. Poner a punto la máquina virtual

1. Enciende la VM `PokeAPI` desde el portal de Azure.
2. Actualiza la página y anota la IP pública actual, ya que una IP dinámica puede haber cambiado.
3. En las reglas de entrada del NSG, abre el TCP 80 a Internet y el TCP 22 únicamente a tu IP. Deja cerrados el 3306 y el 8080.
4. Conéctate:

```bash
ssh USUARIO_LINUX@IP_PUBLICA_ACTUAL
```

Docker ya viene instalado, así que basta con comprobarlo y mirar qué puertos están en uso:

```bash
sudo docker --version
sudo docker compose version
sudo docker ps --format 'table {{.Names}}\t{{.Ports}}'
```

Si algún contenedor ocupa `0.0.0.0:80` (por ejemplo, la antigua PokeAPI), averigua primero qué es y después detenlo o cámbiale el puerto. No elimines contenedores ni volúmenes sin revisarlos.

## Paso 3. Copiar archivos y configurar las claves

En la VM:

```bash
mkdir -p ~/futurjob/database/init
```

En tu ordenador, desde la raíz del proyecto:

```bash
scp docker-compose.yml .env.example USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/
scp database/init/*.sql USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/database/init/
```

De nuevo en la VM, crea tu archivo de configuración:

```bash
cd ~/futurjob
cp .env.example .env
nano .env
```

Rellena estas variables:

| Variable | Valor |
|---|---|
| `BACKEND_IMAGE`, `FRONTEND_IMAGE` | Ruta exacta de las imágenes que subiste |
| `MYSQL_PASSWORD` | Contraseña larga para `futurjob_app` |
| `MYSQL_ROOT_PASSWORD` | Una contraseña distinta, solo para administrar |
| `AUTH_ACCESS_TOKEN_SECRET_KEY` | Clave JWT nueva |
| `AUTH_REFRESH_TOKEN_SECRET_KEY` | Otra clave JWT, diferente de la anterior |

Cada clave JWT se obtiene ejecutando `openssl rand -base64 32`. Al terminar, limita el acceso al archivo:

```bash
chmod 600 .env
```

El `.env` no debe subirse a GitHub ni incluirse en las imágenes. El `.gitignore` ya lo descarta.

## Paso 4. Arrancar la aplicación

```bash
cd ~/futurjob
sudo docker login ghcr.io -u USUARIO
sudo docker compose pull
sudo docker compose up -d
```

La primera vez, MySQL crea la base `futurclab` y ejecuta los dos scripts en orden. Spring no arranca hasta que MySQL responde correctamente.

> **Cuidado con los datos:** los scripts solo se ejecutan cuando la base está vacía, no en cada reinicio. El comando `sudo docker compose down -v` borra el volumen y todo su contenido.

## Paso 5. Verificar que funciona

```bash
sudo docker compose ps
sudo docker compose logs --tail=100 db
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend
```

Desde un navegador externo prueba:

- `http://IP_PUBLICA_ACTUAL/` (inicio)
- `http://IP_PUBLICA_ACTUAL/perfil` (perfil)
- `http://IP_PUBLICA_ACTUAL/api/v1/main/public` (endpoint público)
- `http://IP_PUBLICA_ACTUAL/v3/api-docs` (documentación OpenAPI)

Si falla la API, revisa los registros:

- Un error `Schema-validation` de Hibernate suele significar que las tablas del SQL no coinciden con las entidades Java.
- Un error de conexión suele deberse a que MySQL todavía no está listo o a credenciales mal puestas en el `.env`.

## Publicar una versión nueva

Sube las imágenes con otra etiqueta (por ejemplo `1.0.1`), cámbiala en el `.env` y ejecuta `sudo docker compose pull` seguido de `sudo docker compose up -d`. Los datos de MySQL se mantienen.

## Limitaciones y avisos

- La web solo incluye `/` y `/perfil`. Los enlaces a `/login` y `/registro` darán 404 hasta que se creen esas páginas.
- El frontend aún no hace peticiones a la API, aunque Nginx ya permite llamarla con rutas como `/api/v1/...`.
- El backend usa `ddl-auto: validate`, por lo que comprueba las tablas pero no las crea ni las modifica.
- No se crea ningún administrador con contraseña por defecto.
- Los límites de memoria están pensados para una demostración académica en una VM de 2 vCPU y 4 GiB, no para producción.
- Los ZIP originales traían credenciales y claves JWT. Se han quitado de este paquete, pero hay que sustituirlas por otras nuevas.

## Checklist de entrega

- [ ] README en el repositorio
- [ ] Imágenes de backend y frontend en el registro
- [ ] VM encendida, puerto 80 abierto y SSH solo desde tu IP
- [ ] `.env` creado en la VM, sin contraseñas en Git ni en `docker-compose.yml`
- [ ] Los tres servicios en ejecución tras `docker compose up -d`
- [ ] Web accesible por la IP pública
- [ ] Endpoint público de Spring respondiendo
- [ ] Documento Word con capturas reales y la URL
- [ ] Enlace del repositorio entregado en Classroom
- [ ] VM encendida el día de la corrección
