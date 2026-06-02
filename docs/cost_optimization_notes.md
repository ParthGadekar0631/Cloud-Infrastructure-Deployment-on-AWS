# Cost Optimization Notes

- Use free-tier eligible or small resources where possible.
- Keep EC2 on `t3.micro` or similar for demos.
- Use the smallest acceptable RDS instance class.
- Stop EC2 when not needed.
- Delete unused S3 objects and CloudFront distributions.
- Run `terraform destroy` after demos.
- Set AWS billing alerts before applying Terraform.
- Keep CloudFront price class limited to `PriceClass_100` for demos.
