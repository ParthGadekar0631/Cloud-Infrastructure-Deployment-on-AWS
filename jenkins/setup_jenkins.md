# Jenkins Setup

## Required Plugins

- Pipeline
- Git
- Credentials Binding
- SSH Agent or SSH credentials support

## Credentials

Create these Jenkins credentials:

| Credential ID | Type | Purpose |
| --- | --- | --- |
| `ec2-host` | Secret text | EC2 public IP or DNS |
| `ec2-ssh-key` | SSH username with private key | SSH deploy access |
| `db-host` | Secret text | RDS endpoint |
| `db-name` | Secret text | Database name |
| `db-user` | Secret text | Database username |
| `db-password` | Secret text | Database password |
| `aws-access-key-id` | Secret text | AWS access key for S3/CloudFront |
| `aws-secret-access-key` | Secret text | AWS secret key |
| `s3-bucket-name` | Secret text | Static asset bucket |
| `docker-registry-credentials` | Username/password | Optional Docker Hub or ECR-compatible login |

## Job Setup

1. Create a Pipeline job.
2. Select Pipeline script from SCM.
3. Enter the GitHub repository URL.
4. Set script path to `Jenkinsfile`.
5. Run a build after Terraform outputs are available.
