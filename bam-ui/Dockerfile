FROM node:20-alpine AS build
WORKDIR /app
COPY bam-ui/package*.json ./
RUN npm install
COPY bam-ui/ ./
RUN npm run build

FROM nginx:1.27-alpine
COPY bam-ui/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
