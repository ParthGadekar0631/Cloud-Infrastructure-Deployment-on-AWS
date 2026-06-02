locals {
  name_prefix = "${var.project_name}-${var.environment}"
  app_port    = 8080
}

# This demo uses the account default VPC/subnets to keep setup concise.
# For production, replace these data sources with dedicated private/public subnets.
data "aws_vpc" "default" {
  default = true
}

data "aws_subnets" "default" {
  filter {
    name   = "vpc-id"
    values = [data.aws_vpc.default.id]
  }
}
