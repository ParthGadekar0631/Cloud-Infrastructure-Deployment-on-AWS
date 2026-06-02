# Cloud Infrastructure Deployment on AWS

CloudTask Manager is a portfolio-ready DevOps project that demonstrates a production-style deployment path for a multi-tier Java application on AWS. It includes a Spring Boot REST API, PostgreSQL persistence, Docker local runtime, Jenkins deployment automation, Terraform infrastructure, GitHub Actions CI, and operational documentation.

## Problem Statement

Small engineering teams need repeatable ways to deploy web applications without hardcoding credentials or manually creating cloud resources. This project models that workflow with infrastructure-as-code, containerized application delivery, CI/CD automation, and clear runbooks.

## Cloud Architecture Overview

User traffic reaches static dashboard assets through CloudFront backed by S3. The Spring Boot API runs in a Docker container on EC2 and connects to a private PostgreSQL database on RDS. Jenkins builds, tests, packages, deploys to EC2, uploads static assets to S3, and can invalidate CloudFront.

## Tech Stack

- Java 17, Spring Boot, Maven, Spring Data JPA, Bean Validation
- PostgreSQL for local Docker and AWS RDS-compatible runtime
- Docker and Docker Compose
- Jenkins pipeline for CI/CD release automation
- Terraform for EC2, RDS, S3, CloudFront, IAM, and security groups
- GitHub Actions for lightweight validation CI

## Folder Structure

```text
.
|-- app/                         # Spring Boot application
|-- infrastructure/
|   |-- terraform/               # AWS infrastructure-as-code
|   `-- scripts/                 # EC2, S3, health check, rollback scripts
|-- jenkins/                     # Jenkins setup and pipeline notes
|-- docs/                        # Architecture, deployment, security, ops docs
|-- diagrams/                    # Markdown Mermaid diagrams
|-- .github/workflows/ci.yml     # GitHub Actions CI
|-- Dockerfile
|-- docker-compose.yml
|-- Jenkinsfile
|-- Makefile
`-- .env.example
```

## Application Features

- CRUD operations for deployment task records
- Filters by status, environment, and priority
- REST health endpoint with database connectivity status
- Validation for allowed environments, statuses, and priorities
- JSON error responses for validation, missing resources, database failures, and internal errors
- Seeded deployment tasks and a static dashboard

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/health` | Application and database health |
| GET | `/api/tasks` | List tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| POST | `/api/tasks` | Create task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/status/{status}` | Filter by status |
| GET | `/api/tasks/environment/{environment}` | Filter by environment |
| GET | `/api/tasks/priority/{priority}` | Filter by priority |

## Local Setup

```bash
cp .env.example .env
docker-compose up --build
```

Open:

```text
http://localhost:8080
```

Test the API:

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/tasks
```

Run Maven tests without Docker:

```bash
cd app
mvn test
```

## Docker Setup

The Dockerfile uses a Maven build stage and a lightweight Java 17 runtime stage. Docker Compose starts PostgreSQL first, waits for database health, and then starts the app.

```bash
docker-compose up --build
docker-compose down
```

## Jenkins CI/CD Pipeline

The Jenkinsfile stages are checkout, Maven build, tests, Docker build, optional Docker registry login, EC2 deploy, S3 static upload, optional CloudFront invalidation, and post-deployment health check.

Configure these Jenkins credentials before running a real deployment:

- `ec2-host`
- `ec2-ssh-key`
- `db-host`
- `db-name`
- `db-user`
- `db-password`
- `aws-access-key-id`
- `aws-secret-access-key`
- `s3-bucket-name`
- Optional Docker credential ID: `docker-registry-credentials`

## Terraform Infrastructure

Terraform creates or configures:

- EC2 Docker host
- RDS PostgreSQL database
- Private S3 bucket for static assets
- CloudFront distribution with Origin Access Control
- EC2 IAM role with scoped S3 access
- Security groups for SSH, app traffic, and private database access

Use:

```bash
cd infrastructure/terraform
cp terraform.tfvars.example terraform.tfvars
terraform init
terraform plan
terraform apply
```

Do not commit `terraform.tfvars` or state files.

## AWS Deployment Steps

1. Configure AWS CLI credentials locally or in Jenkins.
2. Create or select an EC2 SSH key pair.
3. Edit `infrastructure/terraform/terraform.tfvars`.
4. Run `terraform init`, `terraform plan`, and `terraform apply`.
5. SSH into EC2 and run `infrastructure/scripts/install_docker_ec2.sh` if user data did not finish setup.
6. Configure Jenkins credentials.
7. Run the Jenkins pipeline.
8. Confirm `http://<ec2-public-ip>:8080/api/health`.
9. Confirm S3 upload and CloudFront URL from Terraform outputs.

## Security Best Practices

- RDS is not publicly exposed.
- RDS accepts PostgreSQL only from the EC2 security group.
- EC2 SSH access is restricted by `allowed_ssh_cidr`.
- S3 blocks public access and CloudFront reads through OAC.
- IAM policy grants EC2 access only to the project S3 bucket.
- Secrets are passed through environment variables or CI credentials.

## Cost Optimization

Use small demo resources, stop EC2 when idle, delete CloudFront/S3/RDS resources after demos, and run `terraform destroy` when finished. AWS resources can incur costs even when the app is idle.

## Monitoring Notes

Use `/api/health`, Docker logs, EC2 system metrics, RDS metrics, CloudFront metrics, S3 access patterns, and Jenkins build logs. CloudWatch alarms are recommended for production.

## Troubleshooting

See [docs/troubleshooting.md](docs/troubleshooting.md) for common database, security group, Docker, Jenkins, CloudFront, and Terraform issues.

## Resume-Ready Bullet Points

- Deployed multi-tier Java web application on AWS EC2, RDS, and S3 with Jenkins-based CI/CD release workflows.
- Configured CloudFront caching and IAM roles to improve application performance, access control, and deployment reliability.
- Containerized application components with Docker and documented deployment steps for repeatable environment setup.
- Applied Terraform infrastructure-as-code concepts to provision cloud resources and reduce manual setup effort.

## Future Improvements

- Add HTTPS with ACM and a custom domain.
- Move EC2 behind an Application Load Balancer.
- Add private subnets and NAT gateway for a stronger production topology.
- Publish Docker images to ECR.
- Add CloudWatch alarms and dashboards.

## AWS Cost Disclaimer

Running Terraform against a real AWS account may create billable resources, including EC2, RDS, S3, and CloudFront. Review pricing and run `terraform destroy` after demos.

## GitHub Repository Setup

```bash
git init
git add .
git commit -m "Initial cloud infrastructure deployment project"
git branch -M main
git remote add origin https://github.com/account-name/cloud-infrastructure-deployment-aws.git
git push -u origin main
```
