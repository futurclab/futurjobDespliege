Futurjob - despliegue en Azure VM con Astro, Spring Boot y MySQL (Docker Compose)

Este proyecto agrupa el sitio web en Astro, la API en Spring Boot y MySQL dentro de un único archivo Docker Compose, preparado para ejecutarse en una máquina virtual Ubuntu en Microsoft Azure.

Cómo está montado

Interfaz web (Frontend): Astro compila el sitio estático y Nginx lo expone en el puerto 80.

Servidor de aplicación (Backend): servicio en Spring Boot (Java 21) operando internamente en el puerto 8080.

Enrutado de API: Nginx dirige /api/, /v3/api-docs y /swagger-ui/ hacia el servicio de Spring Boot.

Base de datos: instancia de MySQL 8.4 contenedorizada, respaldada por el volumen persistente futurjob_mysql_data.

Scripts iniciales: database/init/01-schema.sql genera las 12 tablas base y 02-seed.sql carga los roles, ramas y ciclos de partida.

Gestión de servicios: docker-compose.yml levanta todo el conjunto mediante docker compose up -d.

Ni MySQL (puerto 3306) ni Spring Boot (puerto 8080) se exponen hacia fuera: la base de datos solo es accesible desde la red interna de Docker para el backend, y el puerto 80 de Nginx es el único punto de entrada público.

Árbol del proyecto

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


1. Compilar y subir las imágenes

Desde tu equipo local y situándote en la carpeta raíz Futurjob-Deploy/, genera y sube ambas imágenes. Reemplaza USUARIO por tu cuenta o espacio de nombres en el registro. Aquí se muestra el flujo con GitHub Container Registry:

# Autenticarse en GHCR (emplea un token con permiso write:packages)
docker login ghcr.io -u USUARIO

# Imagen del backend (Spring Boot)
docker build -t ghcr.io/USUARIO/futurjob-backend:1.0.0 -f backend/Dockerfile backend
docker push ghcr.io/USUARIO/futurjob-backend:1.0.0

# Imagen del frontend (Astro)
docker build -t ghcr.io/USUARIO/futurjob-frontend:1.0.0 -f frontend/Dockerfile frontend
docker push ghcr.io/USUARIO/futurjob-frontend:1.0.0


Verifica en tu registro que ambas imágenes queden publicadas con el tag 1.0.0. Si usas otro registry, adapta las rutas de imagen y el comando docker login.

2. Preparar la máquina virtual en Azure

Arranca la VM llamada PokeAPI desde el portal de Azure.

Una vez activa, refresca la vista y anota la IP pública actual; si es dinámica, puede cambiar tras haber estado detenida/desasignada.

En el grupo de seguridad de red (Redes > Reglas de puerto de entrada), abre TCP 80 desde Internet para el tráfico web y restringe TCP 22 a tu IP actual para SSH. Mantén cerrados 3306 y 8080.

Conéctate por SSH:

ssh USUARIO_LINUX@IP_PUBLICA_ACTUAL


Docker y Compose ya vienen instalados en la VM; solo necesitas confirmar que responden:

sudo docker --version
sudo docker compose version


Comprueba si algún contenedor anterior ya está usando el puerto 80 (por ejemplo, de la antigua PokeAPI):

sudo docker ps --format 'table {{.Names}}\t{{.Ports}}'


Si ves algo publicado en 0.0.0.0:80->..., identifica primero de qué se trata antes de detenerlo o reconfigurarlo; evita eliminar contenedores o volúmenes sin saber qué almacenan.

3. Configurar el archivo .env en la VM

Crea el directorio de trabajo en la máquina virtual:

mkdir -p ~/futurjob/database/init
cd ~/futurjob


Desde tu equipo local (en la raíz del repositorio), envía docker-compose.yml, .env.example y los scripts SQL:

scp docker-compose.yml .env.example USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/
scp database/init/*.sql USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/database/init/


Ya dentro de la VM por SSH, genera tu .env a partir de la plantilla y ábrelo para editarlo:

cd ~/futurjob
cp .env.example .env
nano .env


Reemplaza todos estos parámetros:

BACKEND_IMAGE y FRONTEND_IMAGE: rutas completas de las imágenes subidas al registro.

MYSQL_PASSWORD: clave robusta para la cuenta de aplicación futurjob_app.

MYSQL_ROOT_PASSWORD: clave distinta y segura para el usuario root de MySQL.

AUTH_ACCESS_TOKEN_SECRET_KEY y AUTH_REFRESH_TOKEN_SECRET_KEY: dos secretos JWT nuevos y distintos entre sí.

Puedes generar claves aleatorias en la VM con:

openssl rand -base64 32
openssl rand -base64 32


Restringe los permisos de lectura del archivo:

chmod 600 .env


Nunca subas .env a Git ni lo incorpores dentro de una imagen Docker (ya figura ignorado en .gitignore).

4. Inicializar datos y arrancar los contenedores

Autentícate en el registro de contenedores desde la VM:

sudo docker login ghcr.io -u USUARIO


Desde ~/futurjob, descarga las imágenes y levanta la pila completa:

sudo docker compose pull
sudo docker compose up -d


Para iniciar o reiniciar el entorno en cualquier momento:

sudo docker compose up -d


Al crearse por primera vez la base de datos, MySQL inicializa futurclab, corre 01-schema.sql y después 02-seed.sql. Spring espera a que el healthcheck de MySQL esté en estado saludable antes de arrancar.

Nota sobre persistencia: los datos quedan guardados en el volumen futurjob_mysql_data. Los archivos de database/init/ solo se ejecutan cuando el directorio de datos está vacío, no en cada reinicio. Evita sudo docker compose down -v a menos que quieras borrar por completo la base de datos y su información.

5. Verificar que todo funciona

Revisa el estado de los contenedores y los registros recientes de cada servicio:

sudo docker compose ps
sudo docker compose logs --tail=100 db
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend


Prueba el acceso desde un navegador externo usando la IP pública de la VM:

http://IP_PUBLICA_ACTUAL/ — página principal de Astro.

http://IP_PUBLICA_ACTUAL/perfil — vista estática incluida en el frontend.

http://IP_PUBLICA_ACTUAL/api/v1/main/public — endpoint público expuesto por Spring.

http://IP_PUBLICA_ACTUAL/v3/api-docs — especificación OpenAPI si el backend está activo.

Si Spring no logra arrancar, revisa los logs de backend y db. Fallos de validación de esquema (Schema-validation) en Hibernate suelen deberse a discrepancias entre las entidades Java y las tablas/columnas SQL; errores de conexión apuntan a que MySQL aún no está listo o a credenciales mal configuradas en .env.

6. Desplegar actualizaciones sin perder datos

Cuando publiques una nueva versión (por ejemplo 1.0.1), actualiza BACKEND_IMAGE y/o FRONTEND_IMAGE en .env y ejecuta:

sudo docker compose pull
sudo docker compose up -d


El volumen futurjob_mysql_data se mantiene intacto, por lo que no necesitas recrear la base de datos.

Notas sobre el código base

El bundle de Astro incluye las rutas / y /perfil. Aunque la home tiene enlaces hacia /login y /registro, esas rutas no existen en el paquete inicial y devolverán 404 hasta que se desarrollen.

El frontend inicial aún no realiza peticiones fetch hacia Spring; Nginx ya está configurado para enrutar llamadas relativas como /api/v1/... al mismo origen.

Spring está configurado con ddl-auto: validate, así que no crea ni altera tablas por sí solo; depende de los scripts SQL iniciales.

02-seed.sql carga únicamente los datos iniciales de roles, ramas y ciclos del proyecto; no crea ningún usuario administrador por defecto.

La VM de referencia cuenta con 2 vCPU y 4 GiB de RAM, y los límites de memoria en Compose están pensados para pruebas docentes ligeras, no para producción.

Las credenciales y claves JWT presentes en los ZIP originales se eliminaron de la configuración empaquetada; es obligatorio definir valores nuevos y distintos.
