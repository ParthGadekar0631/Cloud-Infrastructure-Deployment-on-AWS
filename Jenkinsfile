pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        APP_NAME = 'cloud-task-manager'
        DOCKER_IMAGE_NAME = "${env.DOCKER_IMAGE_NAME ?: 'cloud-task-manager'}"
        AWS_DEFAULT_REGION = "${env.AWS_REGION ?: 'us-east-1'}"
        HEALTH_CHECK_URL = "${env.HEALTH_CHECK_URL ?: 'http://localhost:8080/api/health'}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                dir('app') {
                    sh 'mvn -B clean package -DskipTests'
                }
            }
        }

        stage('Test') {
            steps {
                dir('app') {
                    sh 'mvn -B test'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    set -e
                    docker build -t "$DOCKER_IMAGE_NAME:$BUILD_NUMBER" -t "$DOCKER_IMAGE_NAME:latest" .
                '''
            }
        }

        stage('Docker Login') {
            when {
                expression { return env.DOCKER_REGISTRY && env.DOCKER_REGISTRY.trim() }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'docker-registry-credentials', usernameVariable: 'DOCKER_USERNAME', passwordVariable: 'DOCKER_PASSWORD')]) {
                    sh '''
                        set -e
                        echo "$DOCKER_PASSWORD" | docker login "$DOCKER_REGISTRY" -u "$DOCKER_USERNAME" --password-stdin
                        docker tag "$DOCKER_IMAGE_NAME:$BUILD_NUMBER" "$DOCKER_REGISTRY/$DOCKER_IMAGE_NAME:$BUILD_NUMBER"
                        docker tag "$DOCKER_IMAGE_NAME:latest" "$DOCKER_REGISTRY/$DOCKER_IMAGE_NAME:latest"
                        docker push "$DOCKER_REGISTRY/$DOCKER_IMAGE_NAME:$BUILD_NUMBER"
                        docker push "$DOCKER_REGISTRY/$DOCKER_IMAGE_NAME:latest"
                    '''
                }
            }
        }

        stage('Deploy to EC2') {
            steps {
                withCredentials([
                    string(credentialsId: 'ec2-host', variable: 'EC2_HOST'),
                    sshUserPrivateKey(credentialsId: 'ec2-ssh-key', keyFileVariable: 'EC2_SSH_KEY', usernameVariable: 'EC2_USER'),
                    string(credentialsId: 'db-host', variable: 'DB_HOST'),
                    string(credentialsId: 'db-name', variable: 'DB_NAME'),
                    string(credentialsId: 'db-user', variable: 'DB_USER'),
                    string(credentialsId: 'db-password', variable: 'DB_PASSWORD')
                ]) {
                    sh '''
                        set -e
                        chmod 600 "$EC2_SSH_KEY"
                        scp -i "$EC2_SSH_KEY" -o StrictHostKeyChecking=no infrastructure/scripts/deploy_app_ec2.sh "$EC2_USER@$EC2_HOST:/tmp/deploy_app_ec2.sh"
                        ssh -i "$EC2_SSH_KEY" -o StrictHostKeyChecking=no "$EC2_USER@$EC2_HOST" \
                          "chmod +x /tmp/deploy_app_ec2.sh && DOCKER_IMAGE='$DOCKER_IMAGE_NAME:$BUILD_NUMBER' DB_HOST='$DB_HOST' DB_PORT='5432' DB_NAME='$DB_NAME' DB_USER='$DB_USER' DB_PASSWORD='$DB_PASSWORD' SPRING_PROFILES_ACTIVE='prod' /tmp/deploy_app_ec2.sh"
                    '''
                }
            }
        }

        stage('Upload Static Assets to S3') {
            steps {
                withCredentials([
                    string(credentialsId: 'aws-access-key-id', variable: 'AWS_ACCESS_KEY_ID'),
                    string(credentialsId: 'aws-secret-access-key', variable: 'AWS_SECRET_ACCESS_KEY'),
                    string(credentialsId: 's3-bucket-name', variable: 'S3_BUCKET_NAME')
                ]) {
                    sh '''
                        set -e
                        infrastructure/scripts/upload_static_to_s3.sh "$S3_BUCKET_NAME" app/src/main/resources/static
                    '''
                }
            }
        }

        stage('Invalidate CloudFront Cache') {
            when {
                expression { return env.CLOUDFRONT_DISTRIBUTION_ID && env.CLOUDFRONT_DISTRIBUTION_ID.trim() }
            }
            steps {
                withCredentials([
                    string(credentialsId: 'aws-access-key-id', variable: 'AWS_ACCESS_KEY_ID'),
                    string(credentialsId: 'aws-secret-access-key', variable: 'AWS_SECRET_ACCESS_KEY')
                ]) {
                    sh '''
                        set -e
                        aws cloudfront create-invalidation --distribution-id "$CLOUDFRONT_DISTRIBUTION_ID" --paths "/*"
                    '''
                }
            }
        }

        stage('Post-Deployment Health Check') {
            steps {
                sh 'infrastructure/scripts/health_check.sh "$HEALTH_CHECK_URL"'
            }
        }
    }

    post {
        failure {
            echo 'Pipeline failed. Run infrastructure/scripts/rollback.sh on EC2 with PREVIOUS_DOCKER_IMAGE configured if rollback is required.'
        }
        success {
            echo 'CloudTask Manager deployment pipeline completed successfully.'
        }
    }
}
