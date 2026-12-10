# El proyecto declara Node >= 22.23.4; usamos la última versión de la rama 22.
FROM node:22-bookworm-slim AS build
WORKDIR /app

COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# Astro genera una web estática; Nginx sirve los ficheros y hace de proxy para la API.
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
