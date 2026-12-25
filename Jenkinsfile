pipeline {
    agent any
    stages{
        stage('frontend-test'){
            steps{
                dir('frontend'){
                    sh 'npm ci'
                    sh 'npm test'
                }
            }
        }
        stage('backend-test'){
            steps{
                dir('backend'){
                    sh 'chmod +x mvnw'
                    sh '.\mvnw test'
                }
            }
        }
        stage('deploy'){
            steps{
                sh 'docker compose -f dockcompose.yaml up -d --build'
            }
        }
        //run integration tests
    }
}