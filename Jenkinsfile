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

    stage('Deploy to EC2') {
      when {
        expression {
          ['main', 'origin/main', 'refs/heads/main', 'refs/remotes/origin/main'].contains(
            env.BRANCH_NAME ?: env.GIT_BRANCH
          )
        }
      }
      steps {
        withCredentials([
          sshUserPrivateKey(
            credentialsId: 'ec2-deploy-key',
            keyFileVariable: 'EC2_DEPLOY_KEY',
            usernameVariable: 'EC2_DEPLOY_USER'
          ),
          file(credentialsId: 'ec2-known-hosts', variable: 'EC2_KNOWN_HOSTS')
        ]) {
          sh '''
            set -eu
            ssh -i "$EC2_DEPLOY_KEY" \
              -o BatchMode=yes \
              -o ConnectTimeout=15 \
              -o StrictHostKeyChecking=yes \
              -o UserKnownHostsFile="$EC2_KNOWN_HOSTS" \
              "$EC2_DEPLOY_USER@65.0.138.37" 'set -eu
                cd "$HOME/payroll-management-system"
                test -f .env || { echo "Missing deployment .env" >&2; exit 1; }
                if grep -Eq "^(POSTGRES_PASSWORD|APP_JWT_SECRET|APP_ADMIN_PASSWORD)=replace-with-" .env; then
                  echo "Deployment .env still contains example placeholders" >&2
                  exit 1
                fi
                git checkout main
                git pull --ff-only origin main
                docker compose up -d --build
                docker compose ps
              '
          '''
        }
      }
    }
  }
}
