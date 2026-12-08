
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

                // Create a separate PowerShell deployment script
                writeFile file: 'deploy.ps1', text: '''
        $ErrorActionPreference = 'Stop'

        $deployDir = 'C:\\JenkinsDeploy'
        $jar = Join-Path $deployDir 'employeeapp.jar'
        $pidFile = Join-Path $deployDir 'employeeapp.pid'
        $java = Join-Path $env:JAVA_HOME 'bin\\java.exe'

        Write-Host 'Starting deployment...'

        # Verify Java
        if (-not (Test-Path $java)) {
            throw "Java executable not found: $java"
        }

        # Find and stop previous deployed application processes
        $oldProcesses = Get-CimInstance Win32_Process |
            Where-Object {
                $_.CommandLine -and
                $_.CommandLine -like '*C:\\JenkinsDeploy\\employeeapp.jar*'
            }

        foreach ($oldProcess in $oldProcesses) {
            Write-Host "Stopping previous application PID: $($oldProcess.ProcessId)"
            Stop-Process -Id $oldProcess.ProcessId -Force -ErrorAction SilentlyContinue
        }

        # Wait until the previous application releases port 8081
        $portFree = $false

        for ($i = 1; $i -le 15; $i++) {
            $listener = Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue

            if (-not $listener) {
                $portFree = $true
                break
            }

            Start-Sleep -Seconds 1
        }

        if (-not $portFree) {
            throw 'Port 8081 is still occupied. Cannot deploy application.'
        }

        # Start the new application
        $process = Start-Process -FilePath $java `
            -ArgumentList '-jar', $jar `
            -WorkingDirectory $deployDir `
            -RedirectStandardOutput (Join-Path $deployDir 'app.log') `
            -RedirectStandardError (Join-Path $deployDir 'app-error.log') `
            -PassThru

        Set-Content -Path $pidFile -Value $process.Id

        Write-Host "Started Java process with PID: $($process.Id)"

        # Wait for application startup
        $started = $false

        for ($i = 1; $i -le 30; $i++) {
            Start-Sleep -Seconds 2
            $process.Refresh()

            if ($process.HasExited) {
                Get-Content (Join-Path $deployDir 'app.log') -Tail 30
                Get-Content (Join-Path $deployDir 'app-error.log') -Tail 30
                throw 'Spring Boot application stopped during startup.'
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
            throw 'Application did not start on port 8081 within 60 seconds.'
        }

        Write-Host 'SUCCESS: Application is listening on port 8081'
        '''

                // Execute the PowerShell script
                bat '''
                    if not exist "C:\\JenkinsDeploy" mkdir "C:\\JenkinsDeploy"

                    copy /Y target\\employeeapp-0.0.1-SNAPSHOT.jar C:\\JenkinsDeploy\\employeeapp.jar

                    powershell -NoProfile -ExecutionPolicy Bypass -File deploy.ps1
                '''
            }
        }
}
