# Futurjob: Astro + Spring Boot + MySQL con Docker Compose

Aquí se junta todo el proyecto Futurjob (frontend en Astro, backend en Spring Boot y base de datos MySQL) dentro de un único `docker-compose.yml`, listo para desplegarlo en la VM Ubuntu de Azure.

## Cómo está montado

- **Frontend:** Astro compila la web a archivos estáticos y Nginx los sirve en el puerto 80.
- **Backend:** aplicación Spring Boot con Java 21 que escucha en el puerto 8080, solo accesible dentro de Docker.
- **API:** Nginx hace de proxy y redirige al backend las rutas `/api/`, `/v3/api-docs` y `/swagger-ui/`.
- **Base de datos:** contenedor MySQL 8.4 con el volumen persistente `futurjob_mysql_data`.
- **Carga inicial de datos:** `database/init/01-schema.sql` crea las 12 tablas del esquema proporcionado y `02-seed.sql` inserta los roles, ramas y ciclos que necesita el proyecto desde el principio.
- **Orquestación:** con `docker compose up -d` se levantan los tres servicios a la vez.

El puerto 3306 de MySQL no se expone en la VM: solo el backend puede llegar a la base de datos, a través de una red interna de Docker. Lo mismo ocurre con el 8080 del backend, que no es accesible desde Internet. El único puerto público de la aplicación es el 80 (frontend con Nginx).

## Estructura del repositorio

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

## 1. Crear y subir las imágenes al registro

Este paso se hace en tu propio ordenador, situándote en la carpeta raíz `Futurjob-Deploy/`. Cambia `USUARIO` por tu usuario o namespace del Container Registry. Como ejemplo se usa GitHub Container Registry (GHCR):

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

Entra en el Container Registry y verifica que las dos imágenes están ahí con la etiqueta `1.0.0`. Si trabajas con otro registro, adapta los nombres de las imágenes y el comando de login.

## 2. Dejar lista la VM de Azure

1. Arranca la VM `PokeAPI` desde el Azure Portal.
2. Una vez encendida, refresca la página y mira de nuevo la IP pública. Si es dinámica, puede haber cambiado al arrancar una VM que estaba desasignada, así que no te fíes de la IP que salga en una captura antigua.
3. En **Redes > Reglas de puerto de entrada** del NSG, permite TCP 80 desde cualquier origen (la web) y TCP 22 únicamente desde tu IP (SSH). Los puertos 3306 y 8080 deben quedar cerrados.
4. Conéctate por SSH:

```bash
ssh USUARIO_LINUX@IP_PUBLICA_ACTUAL
```

Docker ya viene instalado en esta máquina, así que no hay que instalarlo otra vez. Basta con comprobarlo:

```bash
sudo docker --version
sudo docker compose version
```

Antes de desplegar, mira si la antigua PokeAPI sigue ocupando el puerto 80:

```bash
sudo docker ps --format 'table {{.Names}}\t{{.Ports}}'
```

Si aparece algún contenedor escuchando en `0.0.0.0:80->...`, averigua primero de qué servicio se trata. No elimines contenedores ni volúmenes sin saber qué son: para publicar Futurjob en el puerto 80 tendrás que parar o reconfigurar el servicio que lo está usando.

## 3. Crear el `.env` privado en la VM

Prepara en la VM la carpeta donde vivirá el despliegue:

```bash
mkdir -p ~/futurjob/database/init
cd ~/futurjob
```

Desde tu ordenador, copia a esa carpeta `docker-compose.yml`, `.env.example` y los scripts de `database/init/`. Ejecuta esto en la raíz del proyecto local (cambiando usuario e IP):

```bash
scp docker-compose.yml .env.example USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/
scp database/init/*.sql USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/database/init/
```

Vuelve a la sesión SSH y genera el archivo privado a partir del ejemplo:

```bash
cd ~/futurjob
cp .env.example .env
nano .env
```

Hay que modificar **todos** estos valores:

- `BACKEND_IMAGE` y `FRONTEND_IMAGE`: las direcciones completas de las imágenes que subiste al registro.
- `MYSQL_PASSWORD`: una contraseña larga para el usuario de la aplicación, `futurjob_app`.
- `MYSQL_ROOT_PASSWORD`: una contraseña diferente, reservada para administrar MySQL.
- `AUTH_ACCESS_TOKEN_SECRET_KEY` y `AUTH_REFRESH_TOKEN_SECRET_KEY`: dos claves JWT nuevas, distintas entre sí.

Las claves JWT se generan en la propia VM:

```bash
openssl rand -base64 32
openssl rand -base64 32
```

Restringe los permisos del archivo:

```bash
chmod 600 .env
```

El `.env` nunca debe subirse a GitHub ni incluirse dentro de una imagen Docker. El `.gitignore` ya lo tiene excluido.

## 4. Desplegar la base de datos y el resto de servicios

Haz login en el Container Registry desde la VM. Con GHCR:

```bash
sudo docker login ghcr.io -u USUARIO
```

Dentro de `~/futurjob`, descarga las imágenes y arranca los tres servicios:

```bash
sudo docker compose pull
sudo docker compose up -d
```

Este es el comando que pone en marcha todo el proyecto:

```bash
sudo docker compose up -d
```

La primera vez, MySQL crea la base `futurclab` y lanza `01-schema.sql` seguido de `02-seed.sql`. Spring no arranca hasta que el healthcheck de MySQL da respuesta correcta.

**Ojo con la persistencia:** los datos de MySQL se guardan en el volumen `futurjob_mysql_data`. Los scripts de `database/init/` solo se ejecutan cuando MySQL parte de un directorio de datos vacío, no en cada reinicio. Evita `sudo docker compose down -v` a menos que de verdad quieras borrar la base de datos con todo su contenido.

## 5. Verificar que funciona

```bash
sudo docker compose ps
sudo docker compose logs --tail=100 db
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend
```

Desde un navegador fuera de la VM deberían responder estas URL:

- `http://IP_PUBLICA_ACTUAL/` - la web de Astro.
- `http://IP_PUBLICA_ACTUAL/perfil` - ruta estática de Astro que viene en el proyecto.
- `http://IP_PUBLICA_ACTUAL/api/v1/main/public` - endpoint público de Spring.
- `http://IP_PUBLICA_ACTUAL/v3/api-docs` - JSON de OpenAPI, siempre que el backend esté activo.

Si la API no levanta, revisa los logs del backend y de la base de datos. Un error de Hibernate del tipo `Schema-validation` normalmente significa que las tablas o columnas del SQL no coinciden con las entidades Java. Un error de conexión suele deberse a que MySQL todavía no está saludable o a que las credenciales del `.env` no coinciden.

## 6. Actualizar versiones conservando los datos

Sube a tu registro una etiqueta nueva (por ejemplo `1.0.1`), cambia `BACKEND_IMAGE`/`FRONTEND_IMAGE` en el `.env` y lanza:

```bash
sudo docker compose pull
sudo docker compose up -d
```

El volumen de MySQL se mantiene intacto, de modo que no es necesario recrear la base de datos para actualizar las imágenes.

## Notas sobre el código entregado

1. El frontend Astro contiene únicamente las rutas `/` y `/perfil`. La portada también enlaza a `/login` y `/registro`, pero esas páginas no están en el ZIP de Astro, así que darán 404 hasta que se desarrollen.
2. El frontend aún no hace ninguna llamada `fetch` a Spring. Nginx ya deja configurado el mismo origen para que en el futuro se puedan usar peticiones relativas como `/api/v1/...`.
3. El backend trabaja con `ddl-auto: validate`, es decir, no crea ni cambia tablas por su cuenta. El esquema lo genera MySQL a partir del SQL incluido.
4. `02-seed.sql` inserta los roles, ramas y ciclos que ya figuraban como datos iniciales en el proyecto. No se crea ninguna cuenta de administrador con contraseña por defecto.
5. La VM de la captura dispone de 2 vCPU y 4 GiB de RAM. Los límites de memoria del Compose están pensados para una demo académica con poca carga, no para producción.
6. Los ZIP originales incluían credenciales de base de datos y claves JWT. Se han eliminado de la configuración empaquetada. Cambia las credenciales que había en esos ZIP y usa claves nuevas.

## Checklist de entrega

- [ ] README incluido en el repositorio.
- [ ] Imágenes de backend y frontend publicadas en el Container Registry.
- [ ] VM de Azure encendida, con TCP 80 abierto y SSH restringido a tu IP.
- [ ] `.env` privado creado en la VM; sin contraseñas en `docker-compose.yml` ni en Git.
- [ ] `sudo docker compose up -d` levanta base de datos, backend y frontend.
- [ ] `sudo docker compose ps` muestra los tres servicios en ejecución.
- [ ] La web carga usando la IP pública de la VM.
- [ ] El endpoint público de Spring responde.
- [ ] Documento Word con capturas reales de cada paso y la URL de acceso.
- [ ] Enlace al repositorio y entrega en Classroom.
- [ ] VM encendida el día de la corrección.
