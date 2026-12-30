pipeline {
  agent any

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Backend Build & Test') {
      steps {
        dir('backend') {
          sh './mvnw -B test jacoco:report'
        }
      }
    }

    stage('Validate Compose') {
      steps {
        withEnv([
          'POSTGRES_PASSWORD=ci-only-not-used',
          'APP_JWT_SECRET=ci-only-not-used',
          'APP_ADMIN_USERNAME=ci-only-not-used',
          'APP_ADMIN_PASSWORD=ci-only-not-used'
        ]) {
          script {
            if (sh(script: 'docker compose version >/dev/null 2>&1', returnStatus: true) == 0) {
              sh 'docker compose config --quiet'
            } else if (sh(script: 'command -v docker-compose >/dev/null 2>&1', returnStatus: true) == 0) {
              sh 'docker-compose config --quiet'
            } else {
              echo 'Skipping Compose validation: neither Docker Compose v2 nor docker-compose is installed on this agent.'
            }
          }
        }
      }
    }
  }
}
