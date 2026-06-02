APP_DIR=app
TERRAFORM_DIR=infrastructure/terraform
DOCKER_IMAGE?=cloud-task-manager:local

.PHONY: build test run-local docker-build docker-up docker-down terraform-init terraform-plan terraform-apply terraform-destroy clean

build:
	cd $(APP_DIR) && mvn clean package

test:
	cd $(APP_DIR) && mvn test

run-local:
	cd $(APP_DIR) && mvn spring-boot:run

docker-build:
	docker build -t $(DOCKER_IMAGE) .

docker-up:
	docker-compose up --build

docker-down:
	docker-compose down

terraform-init:
	cd $(TERRAFORM_DIR) && terraform init

terraform-plan:
	cd $(TERRAFORM_DIR) && terraform plan

terraform-apply:
	cd $(TERRAFORM_DIR) && terraform apply

terraform-destroy:
	cd $(TERRAFORM_DIR) && terraform destroy

clean:
	cd $(APP_DIR) && mvn clean
	docker-compose down --remove-orphans
