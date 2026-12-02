pipeline {
    agent {
        label 'webserver'
    }

    stages {
        stage('Pull') {
            steps {
                sh 'echo "This is the Pull stage"'
                git branch: 'main',
                    url: 'https://github.com/VishwajeetJadhav99/studentui.git'
            }
        }

        stage('Build') {
            steps {
                sh '''
                    mvn clean package
                    mv /home/ubuntu/workspace/webserver/target/studentapp-2.2-SNAPSHOT.war  /home/ubuntu/workspace/webserver/target/student.war
                       aws s3 cp /home/ubuntu/workspace/webserver/target/student.war s3://jeetvish
                    echo "We are in Build stage"
                '''
            }
        }

        stage('Test') {
            steps {
                sh '''
                    mvn clean verify sonar:sonar \
                    -Dsonar.projectKey=studentapp \
                    -Dsonar.host.url=http://13.201.3.152:9000 \
                    -Dsonar.login=sqp_113a436aaeee268a879ec15dd871c27f9a240829

                    echo "We are in Test stage"
                '''
            }
        }
     stage('Deploy') {
            steps {
                sh '''
                    sudo curl -fL -o /home/ubuntu/apache-tomcat-9.0.121.zip \
                    https://archive.apache.org/dist/tomcat/tomcat-9/v9.0.121/bin/apache-tomcat-9.0.121.zip

                    sudo unzip -t /home/ubuntu/apache-tomcat-9.0.121.zip

                    sudo unzip -o /home/ubuntu/apache-tomcat-9.0.121.zip -d /opt/

                    sudo aws s3 cp s3://jeetvish/student.war \
                    /opt/apache-tomcat-9.0.121/webapps/

                    sudo bash /opt/apache-tomcat-9.0.121/bin/catalina.sh start

                    echo "This is a Deploy stage"
                '''
            }
        }
    }
}
 