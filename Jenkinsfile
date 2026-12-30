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
          sh 'docker compose config -q'
        }
      }
    }
  }
}
