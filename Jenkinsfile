pipeline {
    agent any

    tools {
        // Names must match the tool configurations under
        // Manage Jenkins -> Tools on your controller.
        maven 'Maven3'
        jdk 'JDK17'
    }

    environment {
        WAR_NAME     = 'casual-games-web.war'
        CONTEXT_PATH = 'casual-games-web'          // deployed at http://<tomcat-host>:8080/casual-games-web
        TOMCAT_URL   = 'http://<tomcat-host>:8080'  // TODO: set your Tomcat host
        // Store as a Jenkins "Username with password" credential
        // (username = Tomcat manager user, password = manager password)
        TOMCAT_CREDS = credentials('tomcat-manager-creds')
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            steps {
                sh 'mvn -B clean verify'
            }
        }

        stage('Archive WAR') {
            steps {
                archiveArtifacts artifacts: "target/${WAR_NAME}", fingerprint: true
            }
        }

        stage('Deploy to Tomcat') {
            steps {
                // Uses Tomcat's /manager/text HTTP API.
                // The manager user needs roles: manager-script
                sh """
                    curl -fsS -u "\$TOMCAT_CREDS_USR:\$TOMCAT_CREDS_PSW" \
                        "${TOMCAT_URL}/manager/text/deploy?path=/${CONTEXT_PATH}&update=true" \
                        --upload-file target/${WAR_NAME}
                """
            }
        }

        stage('Verify Deployment') {
            steps {
                sh """
                    sleep 5
                    curl -fsS -o /dev/null -w "HTTP %{http_code}\\n" \
                        "${TOMCAT_URL}/${CONTEXT_PATH}/"
                """
            }
        }
    }

    post {
        success {
            echo "Deployed: ${TOMCAT_URL}/${CONTEXT_PATH}/"
        }
        failure {
            echo 'Build or deployment failed - check the stage logs above.'
        }
    }
}
