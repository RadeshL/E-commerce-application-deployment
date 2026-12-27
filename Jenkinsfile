pipeline {
    agent none
    stages{
        stage('frontend-test'){
            agent{
                docker { image 'node' }
            }
            steps{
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
                withEnv([
                    'HOME=/tmp',
                    'MAVEN_USER_HOME=/tmp/.m2'
                ]) {
                sh 'mkdir -p "$HOME" "$MAVEN_USER_HOME"'
                sh 'echo $HOME'
                sh 'echo $MAVEN_USER_HOME'
                sh 'id'
                dir('backend'){
                    sh 'chmod +x mvnw'
                    sh './mvnw -Dmaven.repo.local=/tmp/maven-repository test'
                }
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