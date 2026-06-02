#!/usr/bin/env bash
set -euo pipefail

DEFAULT_USER="${DEFAULT_USER:-ec2-user}"

echo "Installing Docker and AWS CLI on EC2 host..."

if command -v yum >/dev/null 2>&1; then
  sudo yum update -y
  sudo yum install -y docker awscli
elif command -v apt-get >/dev/null 2>&1; then
  sudo apt-get update -y
  sudo apt-get install -y docker.io awscli
else
  echo "Unsupported package manager. Install Docker and AWS CLI manually." >&2
  exit 1
fi

sudo systemctl enable docker
sudo systemctl start docker

if id "$DEFAULT_USER" >/dev/null 2>&1; then
  sudo usermod -aG docker "$DEFAULT_USER"
  echo "Added $DEFAULT_USER to docker group. Reconnect SSH for group changes to apply."
fi

docker --version
aws --version
echo "EC2 Docker setup complete."
