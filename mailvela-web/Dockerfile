FROM node:24-alpine AS build
WORKDIR /app
COPY mailvela-web/package*.json ./
RUN npm ci --no-fund --no-audit
COPY mailvela-web/ .
RUN npm run build

FROM nginx:stable-alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY infra/nginx/default.conf /etc/nginx/conf.d/default.conf
