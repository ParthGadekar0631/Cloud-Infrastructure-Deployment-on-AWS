# CI/CD Flow Diagram

```mermaid
flowchart TD
    Push["GitHub Push"] --> Checkout["Jenkins Checkout"]
    Checkout --> Build["Maven Build"]
    Build --> Tests["Unit Tests"]
    Tests --> Docker["Docker Build"]
    Docker --> Deploy["Deploy to EC2"]
    Deploy --> Health["Health Check"]
    Health --> Static["S3 Static Asset Upload"]
    Static --> CDN["CloudFront Cache Invalidation"]
```
