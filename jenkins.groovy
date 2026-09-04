pipeline {
    agent {label 'webserver'}
    stages {
        stage("Pull") {
            steps{
                sh 'echo "this is a pull stage"'
                git branch: 'master', url: 'https://github.com/AnupDudhe/studentapp-ui.git'
            }
        }
        stage('Build') {
            steps {
               sh '''mvn clean package
               echo "we are in build stage"'''
            }
        }
        stage('Test') {
            steps {
              sh '''mvn clean verify sonar:sonar \\
               -Dsonar.projectKey=studentapp \\
               -Dsonar.host.url=http://15.252.157.9:9000 \\
               -Dsonar.login=sqp_0ed91d2e4280d9d68029d3022c87c4eecb8d29b9
                echo "we are in test stage"'''
            }
        }
        stage('Deploy') {
            steps {
                sh 'echo "this is a deploy stage"'
            }
        }
    }
}