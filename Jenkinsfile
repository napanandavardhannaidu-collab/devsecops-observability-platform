
pipeline {
    agent any

    environment {
        IMAGE_NAME = 'devsecops-observability-app'
        CONTAINER_NAME = 'devsecops-app'
    }

    stages {

        stage('Build and Test') {
            steps {
                dir('app/devsecops-observability-app') {
                    sh './mvnw clean verify'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    dir('app/devsecops-observability-app') {
                        sh '''
                          ./mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:5.3.0.6276:sonar \
                          -Dsonar.projectKey=devsecops-observability-platform                  

                        '''
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build \
                    -t ${IMAGE_NAME}:${BUILD_NUMBER} \
                    -t ${IMAGE_NAME}:latest \
                    app/devsecops-observability-app
                '''
            }
        }

        stage('Trivy Security Scan') {
            steps {
                sh '''
                    trivy image \
                    --exit-code 1 \
                    --severity HIGH,CRITICAL \
                    ${IMAGE_NAME}:${BUILD_NUMBER}
                '''
            }
        }

        stage('Deploy Application') {
            steps {
                sh '''
                    docker rm -f ${CONTAINER_NAME} || true

                    docker run -d \
                    --name ${CONTAINER_NAME} \
                    -p 8001:8001 \
                    --memory="512m" \
                    --cpus="0.5" \
                    --read-only \
                    --tmpfs /tmp:rw,noexec,nosuid,size=64m \
                    --restart unless-stopped \
                    ${IMAGE_NAME}:${BUILD_NUMBER}
                '''
            }
        }
    }

    post {
        success {
            echo 'CI/CD Pipeline completed successfully!'
        }

        failure {
            echo 'CI/CD Pipeline failed. Check the stage logs.'
        }
    }
}
