# Futurjob Frontend

Frontend estático desarrollado con Astro. El Dockerfile ejecuta `npm ci`, construye el sitio con `npm run build` y copia `dist/` a Nginx.

Nginx sirve Astro y reenvía las peticiones `/api/` al backend Spring Boot a través de la red privada de Docker.
