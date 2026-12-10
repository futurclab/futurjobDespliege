# Futurjob: instalación en Azure con Docker Compose

Documento de referencia para instalar la aplicación Futurjob en una máquina virtual Ubuntu de Azure. El sistema se compone de una web hecha con Astro, una API desarrollada con Spring Boot y una base de datos MySQL, todo ejecutado en contenedores y gestionado desde un único archivo `docker-compose.yml`.

## Resumen técnico

- **Web:** el contenido de Astro se compila a ficheros estáticos y Nginx los publica en el puerto 80.
- **API:** la aplicación Spring Boot (Java 21) funciona en el puerto 8080, sin acceso desde el exterior.
- **Enrutado:** Nginx actúa de intermediario y envía al backend todo lo que llegue a `/api/`, `/v3/api-docs` y `/swagger-ui/`.
- **Datos:** MySQL 8.4 guarda la información en el volumen `futurjob_mysql_data`.
- **Carga inicial:** `database/init/01-schema.sql` define las 12 tablas del esquema y `database/init/02-seed.sql` inserta los roles, ramas y ciclos básicos.
- **Arranque:** `docker compose up -d` pone en marcha los tres servicios a la vez.

En cuanto a la exposición de puertos, MySQL (3306) y Spring (8080) permanecen dentro de una red interna de Docker. Desde Internet solo se puede acceder al puerto 80, que corresponde a Nginx.

## Contenido del repositorio

```text
Futurjob-Deploy/
├── backend/                  # Proyecto Spring Boot y su Dockerfile
├── frontend/                 # Proyecto Astro, Dockerfile y nginx.conf
├── database/
│   └── init/
│       ├── 01-schema.sql     # Estructura de la base futurclab (12 tablas)
│       └── 02-seed.sql       # Roles, ramas y ciclos de partida
├── docs/
│   └── Guia_Despliegue_Futurjob.docx
├── docker-compose.yml
├── .env.example
└── README.md
```

## 1. Crear y subir las imágenes al registro

Ejecuta estos comandos en tu equipo, dentro de la carpeta `Futurjob-Deploy/`. Cambia `USUARIO` por tu cuenta en el registro. El ejemplo emplea GitHub Container Registry (GHCR):

```bash
# Login en GHCR (token con permiso para escribir paquetes)
docker login ghcr.io -u USUARIO

# Imagen del backend
docker build -t ghcr.io/USUARIO/futurjob-backend:1.0.0 -f backend/Dockerfile backend
docker push ghcr.io/USUARIO/futurjob-backend:1.0.0

# Imagen del frontend
docker build -t ghcr.io/USUARIO/futurjob-frontend:1.0.0 -f frontend/Dockerfile frontend
docker push ghcr.io/USUARIO/futurjob-frontend:1.0.0
```

Entra en el registro y asegúrate de que las dos imágenes aparecen con la etiqueta `1.0.0`. Con otro registro, ajusta los nombres y el comando de login.

## 2. Preparar la máquina virtual

1. Enciende la VM `PokeAPI` en el portal de Azure.
2. Cuando termine de arrancar, recarga la página y anota la IP pública vigente. Si la IP es dinámica, puede cambiar después de que la VM haya estado desasignada, así que no uses una IP antigua.
3. En **Redes > Reglas de puerto de entrada** del NSG, habilita TCP 80 para todo Internet y TCP 22 solo desde tu IP. Los puertos 3306 y 8080 deben seguir cerrados.
4. Entra por SSH:

```bash
ssh USUARIO_LINUX@IP_PUBLICA_ACTUAL
```

Docker ya está instalado, por lo que solo debes verificar las versiones:

```bash
sudo docker --version
sudo docker compose version
```

Después, comprueba que el puerto 80 no esté siendo usado por el despliegue anterior (PokeAPI):

```bash
sudo docker ps --format 'table {{.Names}}\t{{.Ports}}'
```

Si algún contenedor aparece con `0.0.0.0:80->...`, identifica de qué servicio se trata antes de hacer nada. No elimines contenedores ni volúmenes sin estar seguro; para dar el puerto 80 a Futurjob tendrás que parar ese servicio o reasignarle otro puerto.

## 3. Configurar las variables de entorno

Crea el directorio de despliegue en la VM:

```bash
mkdir -p ~/futurjob/database/init
cd ~/futurjob
```

Desde la raíz del proyecto en tu ordenador, copia los archivos necesarios a la VM (cambia usuario e IP):

```bash
scp docker-compose.yml .env.example USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/
scp database/init/*.sql USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/database/init/
```

Ya en la VM, genera el archivo `.env` a partir de la plantilla y edítalo:

```bash
cd ~/futurjob
cp .env.example .env
nano .env
```

Hay que sustituir **todos** los valores siguientes:

- `BACKEND_IMAGE` y `FRONTEND_IMAGE`: la ruta completa de las imágenes que subiste.
- `MYSQL_PASSWORD`: contraseña robusta del usuario `futurjob_app`, con el que trabaja la aplicación.
- `MYSQL_ROOT_PASSWORD`: una segunda contraseña, distinta de la anterior, para el administrador de MySQL.
- `AUTH_ACCESS_TOKEN_SECRET_KEY` y `AUTH_REFRESH_TOKEN_SECRET_KEY`: dos claves JWT nuevas y diferentes entre sí.

Para obtener las claves JWT, ejecuta dos veces en la VM:

```bash
openssl rand -base64 32
openssl rand -base64 32
```

Limita el acceso al archivo:

```bash
chmod 600 .env
```

El `.env` no debe subirse a GitHub ni incluirse en ninguna imagen Docker. El `.gitignore` del proyecto ya lo ignora.

## 4. Desplegar la aplicación

Identifícate en el registro desde la VM (ejemplo con GHCR):

```bash
sudo docker login ghcr.io -u USUARIO
```

Estando en `~/futurjob`, descarga las imágenes y lanza los servicios:

```bash
sudo docker compose pull
sudo docker compose up -d
```

El comando que inicia el proyecto completo es:

```bash
sudo docker compose up -d
```

En la primera ejecución, MySQL crea la base `futurclab` y lanza `01-schema.sql` y después `02-seed.sql`. El backend no se inicia hasta que MySQL supera su comprobación de salud.

**Persistencia de datos:** la información se almacena en el volumen `futurjob_mysql_data`. Los scripts de `database/init/` únicamente se ejecutan si MySQL empieza con el directorio de datos vacío, por lo que no se repiten en arranques posteriores. No uses `sudo docker compose down -v` a no ser que quieras eliminar deliberadamente la base de datos entera.

## 5. Validar el funcionamiento

```bash
sudo docker compose ps
sudo docker compose logs --tail=100 db
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend
```

Desde un navegador que no esté en la VM, abre:

- `http://IP_PUBLICA_ACTUAL/`: portada de Astro.
- `http://IP_PUBLICA_ACTUAL/perfil`: página estática de perfil.
- `http://IP_PUBLICA_ACTUAL/api/v1/main/public`: endpoint público del backend.
- `http://IP_PUBLICA_ACTUAL/v3/api-docs`: especificación OpenAPI en JSON, siempre que el backend esté activo.

Si la API no se inicia, mira los logs del backend y de la base de datos. Un error de Hibernate `Schema-validation` indica normalmente que las tablas o columnas del SQL no se corresponden con las entidades Java. Un error de conexión suele significar que MySQL todavía no está operativo o que las credenciales del `.env` son incorrectas.

## 6. Publicar actualizaciones

Para desplegar una versión nueva sin tocar los datos, publica las imágenes con otra etiqueta (por ejemplo `1.0.1`), modifica `BACKEND_IMAGE` y `FRONTEND_IMAGE` en el `.env` y ejecuta:

```bash
sudo docker compose pull
sudo docker compose up -d
```

El volumen de MySQL no se modifica, por lo que no es necesario recrear la base de datos.

## Aspectos a tener en cuenta

1. La web de Astro solo tiene las rutas `/` y `/perfil`. La portada enlaza a `/login` y `/registro`, pero esas páginas no están en el ZIP y devolverán un 404 hasta que se creen.
2. El frontend todavía no hace peticiones `fetch` al backend. Nginx ya deja preparado el mismo origen para poder usar rutas relativas del tipo `/api/v1/...` en el futuro.
3. El backend utiliza `ddl-auto: validate`, es decir, no crea ni cambia tablas por sí mismo. El esquema se genera a partir de los scripts SQL al inicializar MySQL.
4. `02-seed.sql` inserta los roles, ramas y ciclos que ya existían como datos iniciales. No genera ningún usuario administrador con contraseña por defecto.
5. La VM dispone de 2 vCPU y 4 GiB de RAM. Los límites de memoria del Compose se han ajustado para una demostración académica con poca carga y no sirven como configuración de producción.
6. Los ZIP originales incluían credenciales de la base de datos y claves JWT, que se han eliminado de la configuración empaquetada. Cambia las que aparecían en esos ZIP y emplea claves nuevas.
