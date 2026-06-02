# Terraform Notes

This configuration is intentionally demo-friendly. It uses the default VPC and subnets so the project can be tested without designing a full network stack.

Before applying:

1. Copy `terraform.tfvars.example` to `terraform.tfvars`.
2. Replace the key pair name.
3. Set a strong RDS password.
4. Restrict SSH to your current IP CIDR.
5. Review resource costs.

For production, create dedicated VPC subnets, private RDS subnets, an Application Load Balancer, HTTPS with ACM, centralized logging, and tighter IAM boundaries.
