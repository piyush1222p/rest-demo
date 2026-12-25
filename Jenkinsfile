pipeline {
    agent any
    tools {
        maven 'Maven_3'
    }
    environment{
        EC2_HOST = '13.233.136.177'
    }
    triggers{
        pollSCM('H/2 * * * *')

    }
    stages {
        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }
        stage('Archive'){
            steps{
                archiveArtifacts artifacts: 'target/*.jar'
            }
        }

        stage('Deploy'){
            steps{
                withCredentials([sshUserPrivateKey(credentialsId: 'ec2-ssh-key', keyFileVariable: 'SSH_KEY')]){
                    sh 'ssh -i $SSH_KEY -o StrictHostKeyChecking=no ec2-user@$EC2_HOST sudo systemctl stop SpringBoot_1'
                    sh 'scp -i $SSH_KEY target/rest-demo-0.0.1-SNAPSHOT.jar ec2-user@$EC2_HOST:/home/ec2-user/'
                    sh 'ssh -i $SSH_KEY ec2-user@$EC2_HOST sudo systemctl start SpringBoot_1'
                }
            }
        }
    }
}