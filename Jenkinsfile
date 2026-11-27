pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                echo '✅ Récupération du code depuis GitHub réussie !'
            }
        }
        stage('Build') {
            steps {
                echo '🔨 Simulation de compilation...'
            }
        }
        stage('Deploy Staging') {
            steps {
                echo '🚀 Envoi vers la VM Staging (172.31.249.138)...'
            }
        }
    }
}
