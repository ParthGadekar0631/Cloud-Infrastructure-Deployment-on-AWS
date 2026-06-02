variable "aws_region" {
  description = "AWS region where demo resources are created."
  type        = string
  default     = "us-east-1"
}

variable "project_name" {
  description = "Project name used in resource names and tags."
  type        = string
  default     = "cloud-task-manager"
}

variable "environment" {
  description = "Deployment environment label."
  type        = string
  default     = "dev"
}

variable "instance_type" {
  description = "EC2 instance type for the Docker host."
  type        = string
  default     = "t3.micro"
}

variable "key_pair_name" {
  description = "Existing AWS EC2 key pair name used for SSH."
  type        = string
}

variable "db_username" {
  description = "RDS PostgreSQL username."
  type        = string
  sensitive   = true
}

variable "db_password" {
  description = "RDS PostgreSQL password. Use terraform.tfvars or TF_VAR_db_password, never commit it."
  type        = string
  sensitive   = true
}

variable "db_name" {
  description = "RDS database name."
  type        = string
  default     = "cloud_task_manager"
}

variable "allowed_ssh_cidr" {
  description = "CIDR allowed to SSH into EC2. Restrict this to your current IP."
  type        = string
}

variable "allowed_app_cidr" {
  description = "CIDR allowed to reach the application port."
  type        = string
  default     = "0.0.0.0/0"
}
