# Estagio 1: Build de producao do Angular
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json* .npmrc* ./
RUN npm ci --legacy-peer-deps

COPY . .
RUN npx ng build --configuration production

# Estagio 2: Nginx servindo os estaticos e proxy /api/ -> api:8081
FROM nginx:1.27-alpine AS runtime
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/unibiblioteca-web/browser /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
