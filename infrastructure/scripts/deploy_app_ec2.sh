#!/usr/bin/env bash
set -euo pipefail

APP_NAME="${APP_NAME:-cloud-task-manager}"
CONTAINER_NAME="${CONTAINER_NAME:-cloud-task-manager}"
DOCKER_IMAGE="${DOCKER_IMAGE:-cloud-task-manager:latest}"
HOST_PORT="${HOST_PORT:-8080}"
APP_PORT="${APP_PORT:-8080}"
DB_PORT="${DB_PORT:-5432}"
SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-prod}"

required=(DB_HOST DB_NAME DB_USER DB_PASSWORD)
for name in "${required[@]}"; do
  if [[ -z "${!name:-}" ]]; then
    echo "Missing required environment variable: $name" >&2
    exit 1
  fi
done

if docker image inspect "$DOCKER_IMAGE" >/dev/null 2>&1; then
  docker tag "$DOCKER_IMAGE" "$APP_NAME:previous" || true
else
  docker pull "$DOCKER_IMAGE" || true
fi

if docker ps -a --format '{{.Names}}' | grep -Fxq "$CONTAINER_NAME"; then
  docker stop "$CONTAINER_NAME" || true
  docker rm "$CONTAINER_NAME" || true
fi

docker run -d \
  --name "$CONTAINER_NAME" \
  --restart unless-stopped \
  -p "$HOST_PORT:$APP_PORT" \
  -e SERVER_PORT="$APP_PORT" \
  -e SPRING_PROFILES_ACTIVE="$SPRING_PROFILES_ACTIVE" \
  -e DB_HOST="$DB_HOST" \
  -e DB_PORT="$DB_PORT" \
  -e DB_NAME="$DB_NAME" \
  -e DB_USER="$DB_USER" \
  -e DB_PASSWORD="$DB_PASSWORD" \
  "$DOCKER_IMAGE"

docker ps --filter "name=$CONTAINER_NAME"
echo "Deployment started for $DOCKER_IMAGE on port $HOST_PORT."
