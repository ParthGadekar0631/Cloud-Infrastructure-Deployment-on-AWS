# Deployment Guide

## Local Deployment

```bash
cp .env.example .env
docker-compose up --build
```

Open `http://localhost:8080`.

## Maven Development

Start PostgreSQL first, then run the app:

```bash
docker-compose up -d postgres
cd app
mvn spring-boot:run
```

## Docker Deployment

```bash
docker build -t cloud-task-manager:local .
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  -e DB_HOST=host.docker.internal \
  -e DB_PORT=5432 \
  -e DB_NAME=cloud_task_manager \
  -e DB_USER=postgres \
  -e DB_PASSWORD=postgres \
  cloud-task-manager:local
```

## AWS Terraform Deployment

```bash
cd infrastructure/terraform
cp terraform.tfvars.example terraform.tfvars
terraform init
terraform plan
terraform apply
```

Required real values:

- Existing `key_pair_name`
- Strong `db_password`
- Trusted `allowed_ssh_cidr`
- AWS credentials with permissions for EC2, RDS, S3, CloudFront, IAM, and security groups

## EC2 Setup

Terraform user data installs Docker on Amazon Linux 2023. If setup is incomplete, SSH into EC2 and run:

```bash
chmod +x infrastructure/scripts/install_docker_ec2.sh
DEFAULT_USER=ec2-user infrastructure/scripts/install_docker_ec2.sh
```

## Jenkins Deployment

1. Create Jenkins credentials listed in `jenkins/setup_jenkins.md`.
2. Create a Pipeline job from SCM.
3. Point the job to this repository and `Jenkinsfile`.
4. Run the pipeline.
5. Confirm `http://<ec2-public-ip>:8080/api/health`.
