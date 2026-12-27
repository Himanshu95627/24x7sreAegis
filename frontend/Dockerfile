FROM node:20-alpine AS build

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci --no-fund --no-audit

COPY . .
# Called from the shopper's browser, so this must be a host address.
ARG VITE_BFF_URL=http://localhost:8084
RUN VITE_BFF_URL=$VITE_BFF_URL npm run build

FROM nginx:1.27-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
