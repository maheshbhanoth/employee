
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out source code'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building Spring Boot application'
                bat 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                echo 'Running test cases'
                bat 'mvn test'
            }
        }

        stage('Package') {
            steps {
                echo 'Generating executable JAR'
                bat 'mvn package'
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploying Spring Boot application'

                bat '''
                    if not exist "C:\\JenkinsDeploy" mkdir "C:\\JenkinsDeploy"

                    copy /Y target\\employeeapp-0.0.1-SNAPSHOT.jar C:\\JenkinsDeploy\\employeeapp.jar

                    powershell -NoProfile -Command "if (Test-Path 'C:\\JenkinsDeploy\\employeeapp.pid') { $p = Get-Content 'C:\\JenkinsDeploy\\employeeapp.pid'; Stop-Process -Id $p -Force -ErrorAction SilentlyContinue }"

                    powershell -NoProfile -Command "$p = Start-Process java -ArgumentList '-jar','C:\\JenkinsDeploy\\employeeapp.jar' -PassThru -RedirectStandardOutput 'C:\\JenkinsDeploy\\app.log' -RedirectStandardError 'C:\\JenkinsDeploy\\app-error.log'; Set-Content 'C:\\JenkinsDeploy\\employeeapp.pid' $p.Id"
                '''
            }
        }
    }

    post {
        success {
            echo 'BUILD AND DEPLOYMENT SUCCESSFUL!'
        }
        failure {
            echo 'PIPELINE FAILED! Check console output.'
        }
    }
}
