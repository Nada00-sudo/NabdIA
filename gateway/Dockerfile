FROM node:22-bookworm-slim AS frontend
WORKDIR /app
ENV EXPO_NO_TELEMETRY=1
COPY mobile/package*.json ./
RUN npm ci --no-audit --no-fund
COPY mobile/ .
RUN npm run check && npm run build:web
FROM nginx:1.28-alpine
COPY gateway/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=frontend /app/dist /usr/share/nginx/html
EXPOSE 8080
