# Architecture

CloudTask Manager is split into a static asset tier, application tier, and database tier.

## Request Flow

1. A user opens the dashboard through the CloudFront domain.
2. CloudFront serves cached files from the S3 static assets bucket.
3. The dashboard calls the Spring Boot REST API on EC2.
4. The Spring Boot container connects to PostgreSQL on RDS.
5. RDS security groups allow database access only from the EC2 security group.

## Deployment Flow

1. A developer pushes code to GitHub.
2. Jenkins checks out the repository.
3. Jenkins runs Maven build and test stages.
4. Jenkins builds a Docker image.
5. Jenkins connects to EC2 over SSH and starts the new container.
6. Jenkins uploads static assets to S3.
7. Jenkins optionally invalidates CloudFront.
8. Jenkins runs `/api/health`.

## Database Connection Flow

The application reads `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD` from environment variables. Local development points those values at the Compose PostgreSQL container. Production points them at the RDS endpoint from Terraform outputs.

## Static Asset Delivery Flow

Static dashboard files live under `app/src/main/resources/static`. Jenkins uploads those files to S3 with `aws s3 sync`. CloudFront reads from the private S3 bucket through Origin Access Control and caches responses.
