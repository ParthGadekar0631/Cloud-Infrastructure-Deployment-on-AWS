#!/usr/bin/env bash
set -euo pipefail

HEALTH_URL="${1:-${HEALTH_CHECK_URL:-http://localhost:8080/api/health}}"
MAX_ATTEMPTS="${MAX_ATTEMPTS:-12}"
SLEEP_SECONDS="${SLEEP_SECONDS:-5}"

for attempt in $(seq 1 "$MAX_ATTEMPTS"); do
  echo "Health check attempt $attempt/$MAX_ATTEMPTS: $HEALTH_URL"
  response="$(curl -fsS "$HEALTH_URL" || true)"
  if [[ "$response" == *'"status":"UP"'* || "$response" == *'"status": "UP"'* ]]; then
    echo "$response"
    echo "Application is healthy."
    exit 0
  fi
  sleep "$SLEEP_SECONDS"
done

echo "Application health check failed after $MAX_ATTEMPTS attempts." >&2
exit 1
