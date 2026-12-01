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

        stage('Deploiement MySQL') {
            steps {
                sh '''
                    docker network create devops-net || true
                    docker rm -f mysql || true
                    docker run -d --name mysql --network devops-net \
                        -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=test_db \
                        -p 3306:3306 -v mysql-data:/var/lib/mysql mysql:8.0
                    for i in $(seq 1 40); do
                        docker exec mysql mysqladmin ping -h 127.0.0.1 -uroot -proot --silent && break
                        sleep 3
                    done
                '''
            }
        }

        stage('Deploiement backend-app') {
            steps {
                sh '''
                    docker rm -f backend-app || true
                    docker pull $DOCKERHUB_USR/backend-app:latest
                    docker run -d --name backend-app --network devops-net -p 8081:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                        -e SPRING_DATASOURCE_USERNAME=root -e SPRING_DATASOURCE_PASSWORD=root \
                        $DOCKERHUB_USR/backend-app:latest
                '''
            }
        }

        stage('Verification') {
            steps {
                sh 'sleep 25'
                sh 'docker ps'
                sh 'docker logs backend-app'
            }
        }
    }
}