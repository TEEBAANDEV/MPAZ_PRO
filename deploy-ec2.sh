#!/usr/bin/env bash
set -e

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
DATA_DIR="$HOME/mpaz-data"
JWT_SECRET="MpazPro2026ClaveSecretaSuperSeguraParaJwtTokenDe256Bits"

mkdir -p "$DATA_DIR/auth" "$DATA_DIR/curricular" "$DATA_DIR/evaluaciones"

sudo docker network inspect mpaz-net >/dev/null 2>&1 || sudo docker network create mpaz-net

# Detener únicamente contenedores de MPAZ PRO (sin tocar otros proyectos del servidor)
sudo docker rm -f mpaz-api mpaz-gateway mpaz-auth-service mpaz-curricular-service mpaz-evaluaciones-service >/dev/null 2>&1 || true

# Nota: No exponemos 8081-8083 al host porque 127.0.0.1:8081 y 8082 están ocupados por otro proyecto (Conecta).
# Los 3 microservicios corren aislados en Java 21 dentro de la red Docker 'mpaz-net' y salen por mpaz-gateway (:8080).

echo "Levantando mpaz-auth-service (interno :8081)..."
sudo docker run -d \
  --name mpaz-auth-service \
  --network mpaz-net \
  --restart unless-stopped \
  -e MPAZ_JWT_SECRET="$JWT_SECRET" \
  -e SPRINGDOC_SWAGGER_UI_URLS_0_NAME="1. Auth y Usuarios (:8081)" \
  -e SPRINGDOC_SWAGGER_UI_URLS_0_URL="/v3/api-docs/auth" \
  -e SPRINGDOC_SWAGGER_UI_URLS_1_NAME="2. Curricular UTP (:8082)" \
  -e SPRINGDOC_SWAGGER_UI_URLS_1_URL="/v3/api-docs/curricular" \
  -e SPRINGDOC_SWAGGER_UI_URLS_2_NAME="3. Evaluaciones y Notas (:8083)" \
  -e SPRINGDOC_SWAGGER_UI_URLS_2_URL="/v3/api-docs/evaluaciones" \
  -v "$BASE_DIR/jars/auth-service.jar:/app/app.jar:ro" \
  -v "$DATA_DIR/auth:/app/data" \
  -w /app \
  eclipse-temurin:21-jre-alpine \
  java -Xms96m -Xmx220m -jar /app/app.jar

echo "Levantando mpaz-curricular-service (interno :8082)..."
sudo docker run -d \
  --name mpaz-curricular-service \
  --network mpaz-net \
  --restart unless-stopped \
  -e MPAZ_JWT_SECRET="$JWT_SECRET" \
  -v "$BASE_DIR/jars/curricular-service.jar:/app/app.jar:ro" \
  -v "$DATA_DIR/curricular:/app/data" \
  -w /app \
  eclipse-temurin:21-jre-alpine \
  java -Xms96m -Xmx220m -jar /app/app.jar

echo "Levantando mpaz-evaluaciones-service (interno :8083)..."
sudo docker run -d \
  --name mpaz-evaluaciones-service \
  --network mpaz-net \
  --restart unless-stopped \
  -e MPAZ_JWT_SECRET="$JWT_SECRET" \
  -v "$BASE_DIR/jars/evaluaciones-service.jar:/app/app.jar:ro" \
  -v "$DATA_DIR/evaluaciones:/app/data" \
  -w /app \
  eclipse-temurin:21-jre-alpine \
  java -Xms96m -Xmx220m -jar /app/app.jar

echo "Levantando mpaz-gateway Nginx (:8080)..."
sudo docker run -d \
  --name mpaz-gateway \
  --network mpaz-net \
  --restart unless-stopped \
  -p 8080:8080 \
  -v "$BASE_DIR/gateway/nginx.conf:/etc/nginx/nginx.conf:ro" \
  nginx:alpine

echo "Despliegue MPAZ PRO completado:"
sudo docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"
