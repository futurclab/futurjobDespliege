<div align="center">

# 🚀 Futurjob

### Tu plataforma web completa, lista para levantar con un solo comando

![Astro](https://img.shields.io/badge/Frontend-Astro-FF5D01?style=for-the-badge&logo=astro&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Backend-Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/BD-MySQL_8.4-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Deploy-Docker_Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Azure](https://img.shields.io/badge/Cloud-Azure_VM-0078D4?style=for-the-badge&logo=microsoftazure&logoColor=white)

</div>

---

## 📑 Índice

1. [¿Qué es esto?](#-qué-es-esto)
2. [Cómo encajan las piezas](#-cómo-encajan-las-piezas)
3. [Mapa del proyecto](#-mapa-del-proyecto)
4. [Fase 1 · Empaquetar las imágenes](#-fase-1--empaquetar-las-imágenes)
5. [Fase 2 · Poner a punto la VM](#-fase-2--poner-a-punto-la-vm)
6. [Fase 3 · Variables secretas](#-fase-3--variables-secretas)
7. [Fase 4 · Arrancar el sistema](#-fase-4--arrancar-el-sistema)
8. [Fase 5 · Comprobar que todo vive](#-fase-5--comprobar-que-todo-vive)
9. [Fase 6 · Sacar nuevas versiones](#-fase-6--sacar-nuevas-versiones)
10. [Cosas que debes saber del código](#-cosas-que-debes-saber-del-código)

---

## 🎯 ¿Qué es esto?

Un paquete de despliegue que une tres piezas (web, API y base de datos) en una sola orquesta de contenedores. Con un único `docker compose up -d` tienes la aplicación funcionando en tu máquina virtual de Azure, sin instalar Java, Node ni MySQL a mano.

| 🧩 Pieza | 🛠️ Tecnología | 📝 Qué hace |
|---|---|---|
| **Web** | Astro + Nginx | Astro prepara las páginas estáticas y Nginx las entrega a los visitantes por el puerto 80. |
| **API** | Spring Boot · Java 21 | Contiene la lógica de negocio y escucha de forma privada en el 8080. |
| **Datos** | MySQL 8.4 | Almacena la información en el volumen `futurjob_mysql_data`, que sobrevive a reinicios. |

---

## 🗺️ Cómo encajan las piezas

```mermaid
flowchart LR
    U([🌍 Visitante]) -->|HTTP :80| N[🟢 Nginx + Astro]
    N -->|/api · /v3/api-docs · /swagger-ui| S[☕ Spring Boot :8080]
    S -->|red interna| M[(🐬 MySQL)]
    M --- V[(💾 volumen futurjob_mysql_data)]
```

> [!IMPORTANT]
> **Solo la puerta principal está abierta.** Desde Internet únicamente se llega al puerto **80**. El 8080 (API) y el 3306 (MySQL) quedan escondidos dentro de una red interna de Docker, así que nadie puede conectarse directamente a ellos desde fuera.

### 🌱 ¿Cómo se prepara la base de datos?

Al crearse por primera vez, MySQL ejecuta automáticamente dos scripts de la carpeta `database/init/`:

- 📐 `01-schema.sql` → levanta las **12 tablas** del esquema `futurclab`.
- 🌿 `02-seed.sql` → rellena lo básico: **roles, ramas y ciclos** formativos.

---

## 📂 Mapa del proyecto

```text
Futurjob-Deploy/
├── 📁 backend/               → API en Spring Boot + su Dockerfile
├── 📁 frontend/              → Web en Astro + Dockerfile + nginx.conf
├── 📁 database/
│   └── 📁 init/
│       ├── 📄 01-schema.sql  → estructura de tablas
│       └── 📄 02-seed.sql    → datos de arranque
├── 📁 docs/
│   └── 📘 Guia_Despliegue_Futurjob.docx
├── 🐳 docker-compose.yml     → el director de orquesta
├── 🔐 .env.example           → plantilla de variables secretas
└── 📖 README.md
```

---

## 📦 Fase 1 · Empaquetar las imágenes

> 💻 Se hace **en tu ordenador**, desde la carpeta `Futurjob-Deploy/`.

Reemplaza `USUARIO` por tu cuenta en el registro de contenedores. Aquí se usa **GHCR** (GitHub Container Registry) como ejemplo:

```bash
# 🔑 Identifícate (necesitas un token con permiso para escribir paquetes)
docker login ghcr.io -u USUARIO

# ☕ Backend
docker build -t ghcr.io/USUARIO/futurjob-backend:1.0.0 -f backend/Dockerfile backend
docker push ghcr.io/USUARIO/futurjob-backend:1.0.0

# 🎨 Frontend
docker build -t ghcr.io/USUARIO/futurjob-frontend:1.0.0 -f frontend/Dockerfile frontend
docker push ghcr.io/USUARIO/futurjob-frontend:1.0.0
```

✅ Entra en tu registro y confirma que ves las dos imágenes con la etiqueta `1.0.0`. Si usas otro proveedor, solo cambia el nombre de las imágenes y el comando de login.

---

## ☁️ Fase 2 · Poner a punto la VM

**1️⃣ Enciende la máquina.** Arranca la VM `PokeAPI` desde el portal de Azure.

**2️⃣ Revisa su IP.** Cuando esté en marcha, recarga la página y mira la IP pública actual.

> [!WARNING]
> Si la IP es dinámica, puede haber cambiado tras apagar y encender la VM. No reutilices una IP de una captura antigua.

**3️⃣ Configura el firewall (NSG).** En **Redes → Reglas de puerto de entrada**:

| Puerto | Protocolo | Origen | Para qué |
|:---:|:---:|---|---|
| `80` | TCP | 🌍 Cualquiera | Acceso a la web |
| `22` | TCP | 🏠 Solo tu IP | Conexión SSH |
| `3306` | — | ⛔ Cerrado | MySQL |
| `8080` | — | ⛔ Cerrado | API interna |

**4️⃣ Conéctate:**

```bash
ssh USUARIO_LINUX@IP_PUBLICA_ACTUAL
```

**5️⃣ Confirma que Docker está listo** (ya viene instalado, no hay que repetirlo):

```bash
sudo docker --version
sudo docker compose version
```

**6️⃣ Mira quién usa el puerto 80.** Puede que el proyecto antiguo siga ocupándolo:

```bash
sudo docker ps --format 'table {{.Names}}\t{{.Ports}}'
```

> [!CAUTION]
> Si ves algo como `0.0.0.0:80->...`, descubre primero qué servicio es antes de tocarlo. No borres contenedores ni volúmenes a ciegas. Para liberar el 80 tendrás que detenerlo o moverlo a otro puerto.

---

## 🔐 Fase 3 · Variables secretas

**📁 Crea la carpeta de trabajo en la VM:**

```bash
mkdir -p ~/futurjob/database/init
cd ~/futurjob
```

**📤 Sube los archivos desde tu ordenador** (ajusta usuario e IP):

```bash
scp docker-compose.yml .env.example USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/
scp database/init/*.sql USUARIO_LINUX@IP_PUBLICA_ACTUAL:~/futurjob/database/init/
```

**✏️ Crea tu `.env` real en la VM:**

```bash
cd ~/futurjob
cp .env.example .env
nano .env
```

Rellena **todas** estas variables:

| Variable | Qué poner |
|---|---|
| `BACKEND_IMAGE` | Ruta exacta de la imagen del backend que subiste |
| `FRONTEND_IMAGE` | Ruta exacta de la imagen del frontend que subiste |
| `MYSQL_PASSWORD` | Contraseña larga para el usuario `futurjob_app` |
| `MYSQL_ROOT_PASSWORD` | Otra contraseña distinta, solo para administrar MySQL |
| `AUTH_ACCESS_TOKEN_SECRET_KEY` | Clave JWT nueva |
| `AUTH_REFRESH_TOKEN_SECRET_KEY` | Otra clave JWT nueva, diferente a la anterior |

🎲 **Genera las dos claves JWT** directamente en la VM:

```bash
openssl rand -base64 32
openssl rand -base64 32
```

🔒 **Cierra el archivo** para que solo tu usuario pueda leerlo:

```bash
chmod 600 .env
```

> [!NOTE]
> El `.env` jamás debe subirse a GitHub ni meterse en una imagen Docker. El `.gitignore` ya lo excluye.

---

## ▶️ Fase 4 · Arrancar el sistema

**🔑 Identifícate en el registro desde la VM** (ejemplo con GHCR):

```bash
sudo docker login ghcr.io -u USUARIO
```

**⬇️ Descarga las imágenes y 🚀 enciende todo**, desde `~/futurjob`:

```bash
sudo docker compose pull
sudo docker compose up -d
```

> 💡 **El comando que lo arranca todo:**
> ```bash
> sudo docker compose up -d
> ```

Lo que ocurre en el primer encendido:

1. 🐬 MySQL crea la base `futurclab` y ejecuta `01-schema.sql` y luego `02-seed.sql`.
2. ⏳ Spring Boot espera a que MySQL declare que está sano.
3. ☕ Una vez listo, la API se pone en marcha.

> [!WARNING]
> **Sobre tus datos:** viven en el volumen `futurjob_mysql_data`. Los scripts de `database/init/` solo corren cuando MySQL parte de una carpeta de datos vacía; en reinicios posteriores no se repiten. Evita `sudo docker compose down -v` salvo que de verdad quieras **borrar toda la base de datos**.

---

## 🩺 Fase 5 · Comprobar que todo vive

```bash
sudo docker compose ps
sudo docker compose logs --tail=100 db
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend
```

Prueba estas direcciones desde un navegador fuera de la VM:

| 🔗 URL | ✨ Qué deberías ver |
|---|---|
| `http://IP_PUBLICA_ACTUAL/` | La portada de Astro |
| `http://IP_PUBLICA_ACTUAL/perfil` | La página estática de perfil |
| `http://IP_PUBLICA_ACTUAL/api/v1/main/public` | Respuesta del endpoint público de Spring |
| `http://IP_PUBLICA_ACTUAL/v3/api-docs` | JSON de OpenAPI (si el backend funciona) |

<details>
<summary>🔧 <b>¿Algo falla? Pistas rápidas</b></summary>

<br>

- **Error de Hibernate `Schema-validation`** → las tablas o columnas del SQL no coinciden con las entidades Java.
- **Error de conexión a la base de datos** → MySQL aún no está listo, o las credenciales del `.env` no son las correctas.
- Revisa siempre primero los logs del backend y de `db`.

</details>

---

## 🔄 Fase 6 · Sacar nuevas versiones

Sin perder ni un dato:

1. 🏷️ Publica imágenes con una etiqueta nueva (por ejemplo `1.0.1`).
2. ✏️ Cambia `BACKEND_IMAGE` y `FRONTEND_IMAGE` en el `.env`.
3. 🔁 Ejecuta:

```bash
sudo docker compose pull
sudo docker compose up -d
```

El volumen de MySQL se mantiene, así que no hace falta recrear la base de datos.

---

## 🧐 Cosas que debes saber del código

| # | 📌 Observación |
|:---:|---|
| 1 | El frontend solo tiene las rutas `/` y `/perfil`. La portada enlaza a `/login` y `/registro`, pero esas páginas no existen aún y mostrarán **404**. |
| 2 | La web todavía no hace llamadas `fetch` a Spring. Nginx ya deja el mismo origen preparado para usar rutas relativas como `/api/v1/...` más adelante. |
| 3 | El backend usa `ddl-auto: validate`: **no** crea ni modifica tablas. El esquema lo construyen los scripts SQL al iniciar MySQL. |
| 4 | `02-seed.sql` solo mete roles, ramas y ciclos. **No** crea ninguna cuenta administradora con contraseña por defecto. |
| 5 | La VM tiene 2 vCPU y 4 GiB de RAM. Los límites de memoria del Compose están pensados para una **demo académica**, no para producción. |
| 6 | Los ZIP originales traían credenciales de BD y claves JWT. Se quitaron de la configuración empaquetada: **cámbialas** y usa claves nuevas. |

---

<div align="center">

🛠️ Hecho con Astro, Spring Boot, MySQL y mucho Docker

</div>
