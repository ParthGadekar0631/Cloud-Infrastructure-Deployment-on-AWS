# Pipeline Notes

The Jenkinsfile is realistic but intentionally safe:

- It expects credentials instead of hardcoded secrets.
- It builds and tests before deployment.
- It uploads static assets separately from API deployment.
- It supports optional Docker registry login if `DOCKER_REGISTRY` is set.
- It points rollback operators to `infrastructure/scripts/rollback.sh`.

For a real team, add manual approval before production deploys, publish Docker images to ECR, and assume an AWS role instead of storing long-lived access keys.
