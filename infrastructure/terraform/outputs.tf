output "ec2_public_ip" {
  description = "Public IP address of the EC2 Docker host."
  value       = aws_instance.app.public_ip
}

output "ec2_public_dns" {
  description = "Public DNS name of the EC2 Docker host."
  value       = aws_instance.app.public_dns
}

output "rds_endpoint" {
  description = "Private RDS PostgreSQL endpoint."
  value       = aws_db_instance.postgres.endpoint
}

output "s3_bucket_name" {
  description = "S3 bucket for static assets."
  value       = aws_s3_bucket.static_assets.bucket
}

output "cloudfront_domain_name" {
  description = "CloudFront distribution domain name for static assets."
  value       = aws_cloudfront_distribution.static_assets.domain_name
}

output "ec2_security_group_id" {
  description = "Security group attached to the EC2 instance."
  value       = aws_security_group.ec2.id
}

output "rds_security_group_id" {
  description = "Security group attached to the RDS instance."
  value       = aws_security_group.rds.id
}
