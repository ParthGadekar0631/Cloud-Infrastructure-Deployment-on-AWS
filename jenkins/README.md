# Jenkins

This directory documents the Jenkins CD side of the project. GitHub Actions handles lightweight validation, while Jenkins is responsible for release-style deployment to EC2 and S3.

The root `Jenkinsfile` performs:

1. Checkout
2. Maven build
3. Unit tests
4. Docker image build
5. Optional registry login and push
6. EC2 deployment over SSH
7. S3 static asset upload
8. Optional CloudFront invalidation
9. Health check

No secrets are hardcoded. Configure Jenkins credentials before running the pipeline.
