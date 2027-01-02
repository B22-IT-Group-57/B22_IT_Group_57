// Jenkins pipeline
pipeline {
  agent any

  tools {
    jdk 'jdk21'
    maven 'maven3'
  }

  parameters {
    string(name: 'TAGS', defaultValue: '',
           description: 'Cucumber tags to run, e.g. "@catalog", "@bug", "not @bug". Leave empty to run every test (default)')
  }

  options {
    timestamps()
    timeout(time: 30, unit: 'MINUTES')
    buildDiscarder(logRotator(numToKeepStr: '20'))
    disableConcurrentBuilds()
  }

  environment {
    // Config.java reads these two. Values come from Jenkins credentials, never from Git.
    ADMIN_PASSWORD  = credentials('qa-admin-password')
    CLIENT_PASSWORD = credentials('qa-client-password')
    // One shared Chromium download for every build
    PLAYWRIGHT_BROWSERS_PATH = 'C:\\pw-browsers'
  }

  stages {
    stage('Check the app is running') {
      steps {
        powershell '''
          try {
            $h = Invoke-RestMethod "http://localhost:8080/api/health" -TimeoutSec 5
            if ($h.data.status -ne "UP") { throw "status is $($h.data.status)" }
            Write-Host "QA Training App is UP"
          } catch {
            throw "The QA Training App is not running on http://localhost:8080. Start it and build again. ($_)"
          }
        '''
      }
    }

    stage('Run tests') {
      steps {
        script {
          def tags = (params.TAGS ?: '').trim()
          def cmd  = 'mvn -B clean test -Dheadless=true'
          if (tags) {
            cmd += " \"-Dcucumber.filter.tags=${tags}\""
          }
          if (tags.contains('@bug') && !tags.contains('not @bug')) {
            // Known-bug tests fail on purpose: show the build yellow, not red
            catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE') { bat cmd }
          } else {
            bat cmd     // any failing test makes the build red and the PR check
          }
        }
      }
    }
  }

  post {
    always {
      junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
      allure results: [[path: 'target/allure-results']]
      archiveArtifacts artifacts: 'target/surefire-reports/**', allowEmptyArchive: true
    }
  }
}