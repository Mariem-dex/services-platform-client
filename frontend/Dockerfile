FROM node:22-alpine AS build
WORKDIR /workspace
COPY package*.json ./
RUN npm ci
COPY . .
ARG API_BASE_URL=/api
RUN printf 'window.SERVICES_CONFIG = { apiBaseUrl: "%s" };\n' "$API_BASE_URL" > public/app-config.js \
    && npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/dist/services-client/browser /usr/share/nginx/html
EXPOSE 80
