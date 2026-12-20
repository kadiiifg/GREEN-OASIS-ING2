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

    stage('Backend — build et tests') {
      steps {
        dir('apps/api') {
          // Compile, lance les tests JUnit, puis produit target/green-oasis-api.jar.
          // Un test rouge arrête la pipeline ici, avant tout déploiement.
          // Le wrapper mvnw télécharge Maven : l'agent n'a besoin que d'un JDK 25.
          sh './mvnw -B verify'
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
          cp apps/api/target/green-oasis-api.jar build/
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
          // Le service est « actif » avant que Spring Boot n'écoute : on réessaie
          // aussi quand la connexion est refusée, pendant 60 secondes au plus.
          sh '''
            set -eu
            ssh -o StrictHostKeyChecking=accept-new "$STAGING_USER@$STAGING_HOST" \
              "curl -fsS --retry 30 --retry-delay 2 --retry-connrefused http://10.10.10.2:3000/api/health"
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
