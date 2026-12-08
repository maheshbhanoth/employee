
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

                    powershell -NoProfile -ExecutionPolicy Bypass -Command "& {
                        $ErrorActionPreference = 'Stop'

                        $deployDir = 'C:\\JenkinsDeploy'
                        $jar = Join-Path $deployDir 'employeeapp.jar'
                        $pidFile = Join-Path $deployDir 'employeeapp.pid'
                        $java = Join-Path $env:JAVA_HOME 'bin\\java.exe'

                        if (-not (Test-Path $java)) {
                            throw 'Jenkins JDK Java executable not found'
                        }

                        # Stop previous application process
                        if (Test-Path $pidFile) {
                            $oldPid = Get-Content $pidFile -ErrorAction SilentlyContinue

                            if ($oldPid -match '^\\d+$') {
                                $oldProcess = Get-CimInstance Win32_Process -Filter ('ProcessId = ' + $oldPid)

                                if ($oldProcess -and $oldProcess.CommandLine -like '*employeeapp.jar*') {
                                    Stop-Process -Id ([int]$oldPid) -Force
                                    Start-Sleep -Seconds 3
                                }
                            }
                        }

                        # Start Spring Boot application
                        $process = Start-Process -FilePath $java `
                            -ArgumentList '-jar', $jar `
                            -WorkingDirectory $deployDir `
                            -RedirectStandardOutput (Join-Path $deployDir 'app.log') `
                            -RedirectStandardError (Join-Path $deployDir 'app-error.log') `
                            -PassThru

                        Set-Content $pidFile $process.Id

                        Write-Host ('Started Java process with PID: ' + $process.Id)

                        # Wait for application startup
                        $started = $false

                        for ($i = 1; $i -le 30; $i++) {
                            Start-Sleep -Seconds 2

                            $process.Refresh()

                            if ($process.HasExited) {
                                throw 'Spring Boot process exited. Check app.log and app-error.log'
                            }

                            $client = New-Object System.Net.Sockets.TcpClient

                            try {
                                $client.Connect('127.0.0.1', 8081)
                                $started = $true
                                break
                            }
                            catch {
                                # Application is still starting
                            }
                            finally {
                                $client.Dispose()
                            }
                        }

                        if (-not $started) {
                            throw 'Application did not start listening on port 8081 within 60 seconds'
                        }

                        Write-Host 'SUCCESS: Application is listening on port 8081'
                    }"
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
