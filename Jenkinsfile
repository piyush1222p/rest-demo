pipeline {
    agent any
    tools {
        maven 'Maven_3'
    }
    stages {
        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }
        stage('Archive'){
            steps{
                archiveArtificats artifacts: 'target/*.jar'
            }
        }
    }
}