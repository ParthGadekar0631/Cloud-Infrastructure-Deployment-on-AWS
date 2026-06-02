# Architecture Diagram

```mermaid
flowchart TD
    User["User Browser"] --> CF["CloudFront Distribution"]
    CF --> S3["S3 Static Assets Bucket"]
    User --> EC2["EC2 Instance running Dockerized Spring Boot API"]
    EC2 --> RDS["RDS PostgreSQL Database"]

    Jenkins["Jenkins Pipeline"] --> Build["Maven Test and Docker Build"]
    Build --> Deploy["Deploy Container to EC2"]
    Deploy --> EC2
    Jenkins --> Upload["Upload Static Assets to S3"]
    Upload --> S3
    Jenkins --> Invalidate["Invalidate CloudFront Cache"]
    Invalidate --> CF
```
