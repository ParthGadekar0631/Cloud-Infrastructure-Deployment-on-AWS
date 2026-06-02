# Monitoring Notes

## Application

- Use `GET /api/health` to confirm application and database status.
- Inspect Docker logs with `docker logs cloud-task-manager`.
- Track failed deployments through Jenkins build logs.

## EC2

- Monitor CPU, network, and status checks in CloudWatch.
- Check Docker service with `systemctl status docker`.

## RDS

- Watch CPU, storage, connections, and freeable memory.
- Enable enhanced monitoring for production workloads.

## S3 and CloudFront

- Review request counts, cache hit ratio, and error rates.
- Invalidate CloudFront after static asset releases when cache TTL prevents fresh content.
