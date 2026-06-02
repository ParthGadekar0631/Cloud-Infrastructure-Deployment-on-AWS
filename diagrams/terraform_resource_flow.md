# Terraform Resource Flow

```mermaid
flowchart TD
    TF["Terraform"] --> Provider["AWS Provider"]
    Provider --> SG["Security Groups"]
    Provider --> IAM["IAM Role and Policy"]
    SG --> EC2["EC2 Docker Host"]
    IAM --> EC2
    SG --> RDS["RDS PostgreSQL"]
    Provider --> S3["S3 Static Bucket"]
    S3 --> CF["CloudFront Distribution"]
    EC2 --> Outputs["Outputs"]
    RDS --> Outputs
    S3 --> Outputs
    CF --> Outputs
```
