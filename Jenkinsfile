pipeline {
  agent any

  options {
    timestamps()
    timeout(time: 20, unit: 'MINUTES')
    buildDiscarder(logRotator(numToKeepStr: '10'))
  }

  environment {
    STAGING_HOST = '172.31.252.152'   // go-stag-back, sur pg-GO-ING2
    STAGING_USER = 'deploy'
    SSH_CRED     = 'go-stag-back-ssh' // identifiant de la clé privée dans Jenkins
    ARTIFACT     = "green-oasis-${env.BUILD_NUMBER}.tar.gz"
  }

  stages {

    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Backend — install et tests') {
      steps {
        dir('backend') {
          // Le backend n'a pas de dépendance de développement :
          // ce node_modules est celui qui partira dans l'archive.
          sh 'npm ci --omit=dev'
          sh 'npm test'
        }
      }
    }

    stage('Frontend — install et build') {
      steps {
        dir('frontend') {
          sh 'npm ci'
          sh 'npm run build'
        }
      }
    }

    stage('Packaging') {
      steps {
        sh '''
          set -eu
          rm -rf build
          mkdir -p build/public
          cp backend/package.json backend/package-lock.json build/
          cp -r backend/src build/
          cp -r backend/node_modules build/
          cp -r deploy build/
          cp -r frontend/dist/. build/public/
          tar -czf "$ARTIFACT" -C build .
        '''
        archiveArtifacts artifacts: "${ARTIFACT}", fingerprint: true
      }
    }

    stage('Déploiement staging') {
      steps {
        sshagent(credentials: [env.SSH_CRED]) {
          sh '''
            set -eu
            SSH_OPTS="-o StrictHostKeyChecking=accept-new"
            scp $SSH_OPTS "$ARTIFACT" deploy/remote-deploy.sh "$STAGING_USER@$STAGING_HOST:/tmp/"
            ssh $SSH_OPTS "$STAGING_USER@$STAGING_HOST" \
              "sudo bash /tmp/remote-deploy.sh $BUILD_NUMBER /tmp/$ARTIFACT"
          '''
        }
      }
    }

    stage('Smoke test') {
      steps {
        sshagent(credentials: [env.SSH_CRED]) {
          sh '''
            set -eu
            ssh -o StrictHostKeyChecking=accept-new "$STAGING_USER@$STAGING_HOST" \
              "curl -fsS --retry 5 --retry-delay 2 http://10.10.10.2:3000/api/health"
          '''
        }
      }
    }
  }

  post {
    success {
      echo "Build ${env.BUILD_NUMBER} déployé en staging."
    }
    failure {
      echo "Échec du build ${env.BUILD_NUMBER} — staging inchangé."
    }
    always {
      sh 'rm -rf build green-oasis-*.tar.gz || true'
      cleanWs()
    }
  }
}
