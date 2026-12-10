Futurjob: guía de puesta en marcha con Docker Compose (Astro + Spring Boot + MySQL)

Este proyecto agrupa en un único docker-compose.yml el frontend (Astro), el backend (Spring Boot) y la base de datos (MySQL). Está preparado para ejecutarse en una máquina virtual Ubuntu alojada en Azure.

Visión general
Componente	Tecnología	Detalle
Frontend	Astro + Nginx	Astro compila el sitio a archivos estáticos y Nginx los sirve en el puerto 80.
Backend	Spring Boot (Java 21)	Atiende peticiones en el puerto 8080, accesible solo dentro de Docker.
Proxy de API	Nginx	Redirige /api/, /v3/api-docs y /swagger-ui/ hacia el backend.
Base de datos	MySQL 8.4	Los datos se guardan en el volumen futurjob_mysql_data.

Sobre la inicialización de la base de datos:

database/init/01-schema.sql crea las 12 tablas del esquema proporcionado.
database/init/02-seed.sql carga los datos de partida: roles, ramas y ciclos formativos.

Sobre la red y la seguridad:

El puerto 3306 de MySQL no se expone fuera de Docker; solo el backend lo alcanza mediante una red interna.
El puerto 8080 del backend tampoco se publica.
El único punto de entrada desde Internet es el puerto 80 (Nginx).

Todo el conjunto se levanta con docker compose up -d.

Organización de carpetas
text
Futurjob-Deploy/
├── backend/                  # Código Spring Boot y su Dockerfile
├── frontend/                 # Código Astro, Dockerfile y nginx.conf
├── database/
│   └── init/
│       ├── 01-schema.sql     # Esquema futurclab (12 tablas)
│       └── 02-seed.sql       # Datos iniciales: roles, ramas y ciclos
├── docs/
│   └── Guia_Despliegue_Futurjob.docx
├── docker-compose.yml
├── .env.example
└── README.md
Paso 1. Generar y subir las imágenes Docker

Este paso se hace en tu equipo local, situado en la carpeta raíz Futurjob-Deploy/. Cambia USUARIO por tu usuario o espacio de nombres en el registro. El ejemplo usa GitHub Container Registry (GHCR):

bash
# Autenticación en GHCR (el token debe tener permiso para escribir paquetes)
docker login ghcr.io -u USUARIO

# Imagen del backend
docker build -t ghcr.io/USUARIO/futurjob-backend:1.0.0 -f backend/Dockerfile backend
docker push ghcr.io/USUARIO/futurjob-backend:1.0.0

# Imagen del frontend
docker build -t ghcr.io/USUARIO/futurjob-frontend:1.0.0 -f frontend/Dockerfile frontend
docker push ghcr.io/USUARIO/futurjob-frontend:1.0.0

Verifica en el registro que existen ambas imágenes con la etiqueta 1.0.0. Si prefieres otro registro, adapta los nombres de las imágenes y el comando de login.

Paso 2. Dejar lista la máquina virtual en Azure
Arranca la VM PokeAPI desde el portal de Azure.
Una vez encendida, refresca la página y consulta de nuevo su IP pública. Si es dinámica, puede haber cambiado tras estar desasignada, así que no te fíes de una IP anotada anteriormente.
En Redes > Reglas de puerto de entrada del NSG, autoriza TCP 80 desde cualquier origen (la web) y TCP 22 únicamente desde tu IP (SSH). Mantén cerrados el 3306 y el 8080.
Accede por SSH:
bash
ssh USUARIO_LINUX@IP_PUBLICA_ACTUAL

Docker ya viene instalado en esta máquina, por lo que no hay que instalarlo otra vez. Basta con comprobar las versiones:

bash
sudo docker --version
sudo docker compose version

Antes de desplegar, mira si el proyecto anterior (PokeAPI) sigue usando el puerto 80:

bash
sudo docker ps --format 'table {{.Names}}\t{{.Ports}}'

Si aparece un contenedor con 0.0.0.0:80->..., averigua primero qué servicio es. No elimines contenedores ni volúmenes sin saber qué contienen: para publicar Futurjob en el puerto 80 deberás parar ese servicio o cambiarle el puerto.

Paso 3. Configurar el archivo .env en la VM

Crea el directorio de trabajo en la VM:

bash
mkdir -p ~/futurjob/database/init
cd ~/futurjob

Desde tu ordenador, y situado en la raíz del proyecto, copia a la VM los archivos necesarios (cambia usuario e IP):

bash
scp docker-compose.yml .env.example USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/
scp database/init/*.sql USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/database/init/

Después, conéctate por SSH y genera tu archivo de variables:

bash
cd ~/futurjob
cp .env.example .env
nano .env

Debes modificar todos estos valores:

BACKEND_IMAGE y FRONTEND_IMAGE: las rutas completas de las imágenes que subiste al registro.
MYSQL_PASSWORD: una contraseña larga para el usuario futurjob_app, que usa la aplicación.
MYSQL_ROOT_PASSWORD: una contraseña distinta de la anterior, reservada al administrador de MySQL.
AUTH_ACCESS_TOKEN_SECRET_KEY y AUTH_REFRESH_TOKEN_SECRET_KEY: dos claves JWT nuevas, diferentes entre sí.

Puedes crear las claves JWT directamente en la VM:

bash
openssl rand -base64 32
openssl rand -base64 32

Restringe los permisos del archivo:

bash
chmod 600 .env

Nunca subas el .env a GitHub ni lo incluyas dentro de una imagen Docker. El .gitignore del proyecto ya lo deja fuera.

Paso 4. Desplegar la aplicación y crear la base de datos

Autentícate en el registro desde la VM (ejemplo con GHCR):

bash
sudo docker login ghcr.io -u USUARIO

Estando en ~/futurjob, descarga las imágenes y arranca los tres servicios:

bash
sudo docker compose pull
sudo docker compose up -d

El comando clave que levanta todo el proyecto es:

bash
sudo docker compose up -d

Durante el primer arranque, MySQL genera la base futurclab y ejecuta en orden 01-schema.sql y 02-seed.sql. Spring Boot no se inicia hasta que el healthcheck de MySQL da respuesta positiva.

Ojo con la persistencia: los datos de MySQL viven en el volumen futurjob_mysql_data. Los scripts de database/init/ solo se ejecutan cuando el directorio de datos está vacío, es decir, no se repiten en reinicios posteriores. Evita sudo docker compose down -v a menos que quieras eliminar a propósito toda la base de datos.

Paso 5. Verificar que todo funciona
bash
sudo docker compose ps
sudo docker compose logs --tail=100 db
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend

Desde un navegador externo deberías poder acceder a:

http://IP_PUBLICA_ACTUAL/: página principal de Astro.
http://IP_PUBLICA_ACTUAL/perfil: ruta estática de Astro incluida en el proyecto.
http://IP_PUBLICA_ACTUAL/api/v1/main/public: endpoint público del backend.
http://IP_PUBLICA_ACTUAL/v3/api-docs: documentación OpenAPI en JSON, si el backend está activo.

Si la API no llega a arrancar, revisa los logs del backend y de la base de datos. Un error de Hibernate del tipo Schema-validation normalmente significa que las tablas o columnas del SQL no coinciden con las entidades Java. Un fallo de conexión suele deberse a que MySQL todavía no está listo o a que las credenciales del .env no son correctas.

Paso 6. Publicar nuevas versiones sin perder datos

Sube una etiqueta nueva (por ejemplo 1.0.1), actualiza BACKEND_IMAGE y FRONTEND_IMAGE en el .env y lanza:

bash
sudo docker compose pull
sudo docker compose up -d

El volumen de MySQL permanece intacto, así que no es necesario recrear la base de datos al actualizar las imágenes.

Notas sobre el código entregado
El frontend Astro solo incluye las rutas / y /perfil. La portada enlaza a /login y /registro, pero esas páginas no existen en el ZIP, por lo que darán error 404 hasta que se desarrollen.
Por ahora el frontend no realiza llamadas fetch al backend. Nginx ya deja configurado el mismo origen para que, en el futuro, se puedan usar rutas relativas como /api/v1/....
El backend trabaja con ddl-auto: validate, de modo que no crea ni altera tablas por su cuenta. El esquema lo genera MySQL a partir de los scripts SQL.
02-seed.sql carga los roles, ramas y ciclos que ya figuraban como datos iniciales en el proyecto. No genera ninguna cuenta de administrador con contraseña por defecto.
La VM tiene 2 vCPU y 4 GiB de RAM. Los límites de memoria del Compose están pensados para una demo académica con poca carga, no para producción.
Los ZIP originales incluían credenciales de base de datos y claves JWT, que se han eliminado de la configuración empaquetada. Cambia las credenciales que había en esos ZIP y usa claves nuevas.
