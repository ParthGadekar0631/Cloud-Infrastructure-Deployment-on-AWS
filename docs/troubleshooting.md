# Troubleshooting

## App Cannot Connect to Database

Check `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD`. For AWS, confirm the RDS endpoint and that the RDS security group allows PostgreSQL from the EC2 security group.

## EC2 Security Group Blocks Traffic

Confirm `allowed_app_cidr` includes your source IP or test network. Confirm port `8080` is open and the Docker container is running.

## Jenkins SSH Failure

Confirm the `ec2-host` and `ec2-ssh-key` credentials. The SSH key must match the EC2 key pair and the Jenkins agent must be allowed to reach port `22`.

## Docker Container Exits

Run:

```bash
docker ps -a
docker logs cloud-task-manager
```

Most failures are missing DB environment variables or unreachable PostgreSQL.

## RDS Endpoint Unavailable

Wait until RDS status is `available`. Confirm the DB subnet group spans valid subnets and that AWS account limits allow RDS creation.

## CloudFront Cache Not Updating

Run a CloudFront invalidation or wait for cache TTL expiration:

```bash
aws cloudfront create-invalidation --distribution-id <id> --paths "/*"
```

## Terraform Authentication Failure

Run `aws sts get-caller-identity`. Confirm the configured principal has permissions for EC2, RDS, S3, CloudFront, IAM, and security groups.
