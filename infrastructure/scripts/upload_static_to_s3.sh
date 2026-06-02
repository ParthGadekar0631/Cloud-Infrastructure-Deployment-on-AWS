#!/usr/bin/env bash
set -euo pipefail

BUCKET_NAME="${1:-${S3_BUCKET_NAME:-}}"
STATIC_DIR="${2:-app/src/main/resources/static}"

if [[ -z "$BUCKET_NAME" ]]; then
  echo "Usage: $0 <bucket-name> [static-directory]" >&2
  echo "Or set S3_BUCKET_NAME." >&2
  exit 1
fi

if [[ ! -d "$STATIC_DIR" ]]; then
  echo "Static directory not found: $STATIC_DIR" >&2
  exit 1
fi

aws s3 sync "$STATIC_DIR" "s3://$BUCKET_NAME/" \
  --delete \
  --cache-control "public, max-age=3600"

echo "Static assets uploaded to s3://$BUCKET_NAME/."
