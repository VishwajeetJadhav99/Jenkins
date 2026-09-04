pipeline {
    agent {label 'webserver'}
    stages {
        stage("Pull") {
            steps{
                sh 'echo "this is a pull stage"'
                git branch: 'main', url: 'https://github.com/VishwajeetJadhav99/studentui.git'
            }
        }
        stage('Build') {
            steps {
               sh '''mvn clean package
               mv /home/ubuntu/workspace/webserver/target/studentapp-2.2-SNAPSHOT.war  /home/ubuntu/workspace/webserver/target/student.war
               aws s3 cp /home/ubuntu/workspace/webserver/target/student.war s3://webappui9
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