# AWS Security Notes

## IAM

The EC2 instance role receives only S3 permissions for the generated static asset bucket. Jenkins should use scoped AWS credentials that can upload S3 assets and invalidate CloudFront, or a role assumed through a secure CI identity provider.

## Security Groups

- EC2 allows SSH from `allowed_ssh_cidr`.
- EC2 allows app traffic on port `8080` from `allowed_app_cidr`.
- RDS allows PostgreSQL on `5432` only from the EC2 security group.

## Secret Management

Do not commit `.env`, `terraform.tfvars`, private keys, or AWS credentials. Use Jenkins credentials, GitHub secrets, AWS Secrets Manager, SSM Parameter Store, or environment variables.

## RDS Access Rules

RDS is configured as not publicly accessible. For a stronger production setup, place EC2 in private subnets behind a load balancer and place RDS in private database subnets.

## S3 and CloudFront Access

The S3 bucket blocks public access. CloudFront reads through Origin Access Control. Avoid making the bucket public unless a temporary demo explicitly requires it.
