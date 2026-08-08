pipeline {
    agent { label 'Jenkins-Agent' }
    tools {
        jdk 'Java21'
        maven 'Maven3'
    }
    stages{
        stage("Cleanup Workspace"){
              steps{
                cleanWs()
              }
        }

        stage("Checkout from SCM"){
              steps {
                  git branch: 'main', credentialsId: 'github', url: 'https://github.com/Mohitnegi56/register-app'
              }
        }

        stage("Build application"){
              steps {
                  sh "mvn clean package"
              }
        }

        stage("Test application"){
              steps {
                  sh "mvn test"
              }
        }
    }
}
