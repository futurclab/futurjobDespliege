# Futurjob Backend

API REST desarrollada con Spring Boot, Java 21, Spring Security/JWT y MySQL.

## Ejecución mediante Docker

El Dockerfile de esta carpeta compila el proyecto y genera una imagen ejecutable. La configuración de base de datos y JWT se proporciona mediante variables de entorno definidas en el `docker-compose.yml` de la raíz.

Variables obligatorias:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `AUTH_ACCESS_TOKEN_SECRET_KEY`
- `AUTH_REFRESH_TOKEN_SECRET_KEY`

El backend escucha en el puerto 8080. En el despliegue conjunto, solo Nginx (frontend) publica el puerto 80.
