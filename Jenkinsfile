pipeline {
    agent none
    stages{
        stage('frontend-test'){
            agent{
                docker { image 'node' }
            }
            steps{
                sh 'whoami'
                sh 'echo $HOME'
                sh 'id'
                sh 'pwd'
                dir('frontend'){
                    sh 'npm ci --cache /tmp/npm-cache'
                    sh 'npm test'
                }
            }
        }
        stage('backend-test'){
            agent{
                docker { image 'maven:3.9-eclipse-temurin-17' }
            }
            steps{
                dir('backend'){
                    sh 'chmod +x mvnw'
                    sh './mvnw test -Dmaven.repo.local=/tmp/maven-repository test'
                }
            }
        }
        stage('deploy'){
            agent any
            steps{
                sh 'docker compose -f dockcompose.yaml up -d --build'
            }
        }
    }
}