INSERT INTO deployment_tasks (title, description, environment, status, priority, owner)
SELECT 'Provision EC2 application host',
       'Create and harden the EC2 instance that runs the Dockerized Spring Boot application.',
       'dev',
       'in_progress',
       'high',
       'platform-team'
WHERE NOT EXISTS (SELECT 1 FROM deployment_tasks WHERE title = 'Provision EC2 application host');

INSERT INTO deployment_tasks (title, description, environment, status, priority, owner)
SELECT 'Validate RDS connectivity',
       'Confirm that the application can connect to the PostgreSQL RDS endpoint through private security group rules.',
       'staging',
       'pending',
       'critical',
       'database-team'
WHERE NOT EXISTS (SELECT 1 FROM deployment_tasks WHERE title = 'Validate RDS connectivity');

INSERT INTO deployment_tasks (title, description, environment, status, priority, owner)
SELECT 'Upload dashboard assets to S3',
       'Sync static dashboard assets to the project S3 bucket and invalidate CloudFront cache after deployment.',
       'production',
       'deployed',
       'medium',
       'release-team'
WHERE NOT EXISTS (SELECT 1 FROM deployment_tasks WHERE title = 'Upload dashboard assets to S3');
