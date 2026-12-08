pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    environment {
        DOCKERHUB = credentials('dockerhub-credentials')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Test unitaire') {
            steps {
                dir('backend') {
                    sh 'mvn test -Dtest=EntrepriseServiceImplTest'
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh 'docker build -t backend-app:latest .'
                }
            }
        }

        stage('Docker Push') {
            steps {
                sh 'echo $DOCKERHUB_PSW | docker login -u $DOCKERHUB_USR --password-stdin'
                sh 'docker tag backend-app:latest $DOCKERHUB_USR/backend-app:latest'
                sh 'docker push $DOCKERHUB_USR/backend-app:latest'
            }
        }

        stage('Deploiement Docker Compose') {
            steps {
                sh 'docker compose up -d --build'
            }
        }

        stage('Verification') {
            steps {
                sh 'sleep 30'
                sh 'docker ps'
                sh 'docker logs container-backend'
            }
        }
    }
}
