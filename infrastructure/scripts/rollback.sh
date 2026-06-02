#!/usr/bin/env bash
set -euo pipefail

APP_NAME="${APP_NAME:-cloud-task-manager}"
CONTAINER_NAME="${CONTAINER_NAME:-cloud-task-manager}"
PREVIOUS_DOCKER_IMAGE="${PREVIOUS_DOCKER_IMAGE:-$APP_NAME:previous}"
HOST_PORT="${HOST_PORT:-8080}"
APP_PORT="${APP_PORT:-8080}"
DB_PORT="${DB_PORT:-5432}"
SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-prod}"

required=(DB_HOST DB_NAME DB_USER DB_PASSWORD)
for name in "${required[@]}"; do
  if [[ -z "${!name:-}" ]]; then
    echo "Missing required environment variable for rollback: $name" >&2
    exit 1
  fi
done

if ! docker image inspect "$PREVIOUS_DOCKER_IMAGE" >/dev/null 2>&1; then
  echo "Previous image not found: $PREVIOUS_DOCKER_IMAGE" >&2
  exit 1
fi

docker stop "$CONTAINER_NAME" || true
docker rm "$CONTAINER_NAME" || true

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
  "$PREVIOUS_DOCKER_IMAGE"

"$(dirname "$0")/health_check.sh" "http://localhost:$HOST_PORT/api/health"
echo "Rollback completed to $PREVIOUS_DOCKER_IMAGE."
