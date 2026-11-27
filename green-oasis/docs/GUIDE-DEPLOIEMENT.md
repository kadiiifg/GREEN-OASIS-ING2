# Green Oasis — Guide de déploiement (staging)

Ce guide met en place la chaîne complète demandée pour la démo :

```
GitHub ──(pollSCM horaire)──▶ Jenkins 172.31.252.157
                                 │ build + tests (back et front)
                                 ├─ scp jar ──▶ go-stag-back  172.31.249.138:8080 ──▶ go-db 172.31.253.101 (db_staging)
                                 └─ scp front ─▶ go-stag-proxy 172.31.252.113:80
Navigateur ──▶ go-stag-proxy (Nginx) : /  → front React
                                       /api/* → go-stag-back
```

**Ordre conseillé :** étapes 1 à 7, puis la démo (étape 8). Comptez environ 1 h.

> **Convention** : chaque bloc indique **sur quelle machine** lancer les commandes.
> Les commandes `sudo` demandent le mot de passe de l'utilisateur de la VM.

---

## Étape 0 — Mettre le code sur GitHub

Sur ton PC, dans un clone du dépôt `GREEN-OASIS-ING2` (le PDF demande une branche par user story et une PR) :

```bash
git clone https://github.com/kadiiifg/GREEN-OASIS-ING2.git
cd GREEN-OASIS-ING2
git checkout -b feature/socle-fullstack
# copier ici le contenu du zip : Jenkinsfile, backend/, frontend/, deploy/, docs/, .gitignore, README.md
git add .
git commit -m "Socle fullstack : API Spring Boot, front React, Jenkinsfile, config Nginx"
git push -u origin feature/socle-fullstack
```

Puis ouvrir une **Pull Request vers `main`** sur GitHub et la merger.
Si la branche principale s'appelle `master`, modifier `DEPLOY_BRANCH` dans le `Jenkinsfile`.

---

## Étape 1 — Base de données (go-db, 172.31.253.101)

Flyway doit pouvoir **créer des tables** dans `db_staging`. Depuis PostgreSQL 15, un utilisateur
n'a plus ce droit par défaut sur le schéma `public`. Sur **go-db** :

```bash
sudo -u postgres psql -d db_staging -c "ALTER SCHEMA public OWNER TO user_staging;"
sudo -u postgres psql -d db_prod    -c "ALTER SCHEMA public OWNER TO user_prod;"
```

Les deux bases restent isolées : `user_staging` n'a aucun droit sur `db_prod` et inversement.

---

## Étape 2 — Machine Jenkins (GO-Jenkins, 172.31.252.157)

Jenkins compile le projet : il lui faut **JDK 25**, **Maven** et **Node.js 22**.

```bash
sudo apt update
sudo apt install -y openjdk-25-jdk-headless maven git curl
ls /usr/lib/jvm/          # doit contenir java-25-openjdk-amd64

# Node.js 22 (dépôt officiel NodeSource)
curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
sudo apt install -y nodejs
node -v                   # v22.x
```

> **Si `openjdk-25-jdk-headless` est introuvable** : installer Temurin 25 (Adoptium) :
> ```bash
> sudo apt install -y wget apt-transport-https gpg
> wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public | sudo gpg --dearmor -o /etc/apt/keyrings/adoptium.gpg
> echo "deb [signed-by=/etc/apt/keyrings/adoptium.gpg] https://packages.adoptium.net/artifactory/deb $(. /etc/os-release && echo $VERSION_CODENAME) main" | sudo tee /etc/apt/sources.list.d/adoptium.list
> sudo apt update && sudo apt install -y temurin-25-jdk
> ```
> Le dossier s'appelle alors `/usr/lib/jvm/temurin-25-jdk-amd64` : mettre ce chemin dans
> `JAVA_HOME` du `Jenkinsfile` et dans `ExecStart` du service systemd.

> **Attention** : installer un nouveau JDK peut changer le Java par défaut de la machine.
> Si Jenkins ne redémarre plus, remettre Java 21 par défaut :
> `sudo update-alternatives --config java` puis `sudo systemctl restart jenkins`.
> Le pipeline utilise JDK 25 via `JAVA_HOME`, indépendamment du Java de Jenkins.

---

## Étape 3 — Clé SSH de déploiement (sur GO-Jenkins)

Jenkins se connecte aux VM avec **une clé SSH dédiée**, sans mot de passe, via un utilisateur `deploy`
qui ne peut faire que le strict nécessaire.

```bash
# 1. Générer la paire de clés (dans ton dossier personnel)
ssh-keygen -t ed25519 -N "" -C "jenkins-deploy-greenoasis" -f ~/go-deploy

cat ~/go-deploy.pub       # clé PUBLIQUE : à copier sur les VM (étapes 4 et 5)

# 2. Faire connaître les VM à Jenkins (évite de désactiver la vérification SSH)
sudo -u jenkins mkdir -p /var/lib/jenkins/.ssh
sudo -u jenkins sh -c 'ssh-keyscan -H 172.31.249.138 172.31.252.113 172.31.253.84 172.31.249.43 >> /var/lib/jenkins/.ssh/known_hosts'
```

### Enregistrer la clé privée dans Jenkins

1. `http://172.31.252.157:8080` → **Administrer Jenkins** → **Credentials** → **System** →
   **Global credentials (unrestricted)** → **Add Credentials**.
2. Remplir :
   - **Kind** : `SSH Username with private key`
   - **ID** : `go-deploy-ssh` *(exactement, le Jenkinsfile utilise cet ID)*
   - **Description** : Clé de déploiement Green Oasis
   - **Username** : `deploy`
   - **Private Key** → **Enter directly** → **Add** → coller le résultat de `cat ~/go-deploy`
     (de `-----BEGIN OPENSSH PRIVATE KEY-----` à `-----END OPENSSH PRIVATE KEY-----` inclus)
   - **Passphrase** : vide
3. **Create**.

Ensuite, supprimer la clé privée du disque : `rm ~/go-deploy` (Jenkins la garde chiffrée).

---

## Étape 4 — Utilisateur `deploy` (sur go-stag-back ET go-stag-proxy)

À faire **sur chacune des deux VM** (puis plus tard sur les deux VM de prod) :

```bash
sudo adduser --disabled-password --gecos "" deploy
sudo mkdir -p /home/deploy/.ssh
echo "COLLER_ICI_LE_CONTENU_DE_go-deploy.pub" | sudo tee /home/deploy/.ssh/authorized_keys
sudo chown -R deploy:deploy /home/deploy/.ssh
sudo chmod 700 /home/deploy/.ssh
sudo chmod 600 /home/deploy/.ssh/authorized_keys
```

---

## Étape 5 — VM backend staging (go-stag-back, 172.31.249.138)

### 5.1 Java 25 (le PDF impose Java 25 ; la VM a Java 21)

```bash
sudo apt update
sudo apt install -y openjdk-25-jre-headless   # ou temurin-25-jre (voir étape 2)
ls /usr/lib/jvm/
```

### 5.2 Utilisateur système et dossier de l'application

```bash
# Le service tourne sous un compte sans shell ni droits particuliers
sudo adduser --system --group --no-create-home greenoasis

# /opt/greenoasis : deploy y dépose le jar, greenoasis le lit
sudo mkdir -p /opt/greenoasis
sudo chown deploy:greenoasis /opt/greenoasis
sudo chmod 750 /opt/greenoasis
```

### 5.3 Identifiants de la base (hors du dépôt Git)

```bash
sudo mkdir -p /etc/greenoasis
sudo tee /etc/greenoasis/backend.env > /dev/null <<'EOF'
APP_ENV=staging
DB_URL=jdbc:postgresql://172.31.253.101:5432/db_staging
DB_USER=user_staging
DB_PASSWORD=stagtoto
EOF
sudo chown root:greenoasis /etc/greenoasis/backend.env
sudo chmod 640 /etc/greenoasis/backend.env
```

Vérifier l'accès à la base depuis cette VM :

```bash
psql "host=172.31.253.101 dbname=db_staging user=user_staging" -c "select current_user, current_database();"
```

### 5.4 Service systemd

Copier le contenu de `deploy/systemd/greenoasis-backend.service` :

```bash
sudo nano /etc/systemd/system/greenoasis-backend.service   # coller le fichier, enregistrer
sudo systemctl daemon-reload
sudo systemctl enable greenoasis-backend
```

Le service démarrera au premier déploiement Jenkins (quand `app.jar` existera).

### 5.5 Autoriser `deploy` à redémarrer le service (et rien d'autre)

```bash
echo 'deploy ALL=(root) NOPASSWD: /usr/bin/systemctl restart greenoasis-backend' | sudo tee /etc/sudoers.d/greenoasis-deploy
sudo chmod 440 /etc/sudoers.d/greenoasis-deploy
sudo visudo -c            # doit afficher "parsed OK"
```

### 5.6 (Recommandé) Pare-feu : l'API n'est joignable que par le reverse proxy

Conforme au PDF : seul le reverse proxy est exposé.

```bash
sudo ufw allow OpenSSH                                                # NE PAS OUBLIER, sinon perte de l'accès SSH
sudo ufw allow from 172.31.252.113 to any port 8080 proto tcp         # go-stag-proxy uniquement
sudo ufw enable
sudo ufw status
```

---

## Étape 6 — VM reverse proxy staging (go-stag-proxy, 172.31.252.113)

```bash
sudo apt update
sudo apt install -y nginx

# Dossier du front : deploy y écrit, Nginx (www-data) le lit
sudo mkdir -p /var/www/greenoasis
sudo chown deploy:deploy /var/www/greenoasis
sudo chmod 755 /var/www/greenoasis
echo "<h1>Green Oasis : en attente du premier déploiement Jenkins</h1>" | sudo -u deploy tee /var/www/greenoasis/index.html

# Configuration Nginx : coller le contenu de deploy/nginx/greenoasis-staging.conf
sudo nano /etc/nginx/sites-available/greenoasis
sudo ln -s /etc/nginx/sites-available/greenoasis /etc/nginx/sites-enabled/greenoasis
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t             # doit afficher "syntax is ok" et "test is successful"
sudo systemctl reload nginx
```

Test : ouvrir `http://172.31.252.113` → la page « en attente » s'affiche.

---

## Étape 7 — Configurer le job Jenkins `GREEN-OASIS-DEPLOY`

1. Ouvrir le job → **Configurer**.
2. Section **Pipeline** :
   - **Definition** : `Pipeline script from SCM`
   - **SCM** : `Git`
   - **Repository URL** : `https://github.com/kadiiifg/GREEN-OASIS-ING2.git`
   - **Credentials** : `github-token`
   - **Branch Specifier** : `*/main`
   - **Script Path** : `Jenkinsfile`
3. **Enregistrer**, puis **Lancer un build** une première fois.

> **Credential `github-token`** : pour un `git clone` en HTTPS, il doit être de type
> **Username with password** (username = compte GitHub, password = le token).
> S'il est de type *Secret text*, le checkout échoue : le recréer avec le bon type.

> Le **premier build** enregistre aussi les paramètres (`DEPLOY_PROD`, `VERSION_TAG`) et le
> déclencheur horaire. Ensuite, le bouton devient **Build with Parameters**.

### Ce que fait chaque build

| Étape | Rôle |
|---|---|
| Backend : build et tests | `mvn clean verify` : compilation Java 25 + tests JUnit (résultats visibles dans Jenkins) |
| Frontend : build et tests | `npm ci`, lint, tests Vitest, build Vite |
| Déploiement staging | jar → go-stag-back + redémarrage du service ; front → go-stag-proxy |
| Vérification staging | appelle `http://172.31.252.113/api/health` : vérifie Nginx + API + base |

---

## Étape 8 — Démo

1. Montrer Jenkins : `http://172.31.252.157:8080` → job vert, étapes visibles, résultats de tests.
2. Ouvrir `http://172.31.252.113` : la page Green Oasis affiche **Front OK, API OK, Base OK**
   et l'environnement **staging**.
3. Écrire un message → **Enregistrer en base** : il apparaît dans la liste (écriture réelle dans `db_staging`).
4. Montrer la chaîne : `curl http://172.31.252.113/api/health` (via le proxy) alors que
   `curl http://172.31.249.138:8080/api/health` depuis ton PC est bloqué par le pare-feu.
5. Bonus : faire un petit commit (ex. changer un texte du front), pousser, puis **Lancer un build**
   (ou attendre le passage horaire) → le changement apparaît en staging.

---

## Plus tard — Production

Mêmes étapes 4, 5 et 6 sur **go-prod-back (172.31.253.84)** et **go-prod-proxy (172.31.249.43)**, avec :
- `backend.env` : `APP_ENV=prod`, `DB_URL=jdbc:postgresql://172.31.253.101:5432/db_prod`,
  `DB_USER=user_prod`, `DB_PASSWORD=prodtoto` ;
- Nginx : `deploy/nginx/greenoasis-prod.conf` ;
- ufw sur go-prod-back : autoriser le port 8080 depuis `172.31.249.43` uniquement.

Mise en production : créer un tag (`git tag v1.0.0 && git push origin v1.0.0`), puis dans Jenkins
**Build with Parameters** → cocher `DEPLOY_PROD`, `VERSION_TAG = v1.0.0`.

---

## Dépannage

| Symptôme | Commande / piste |
|---|---|
| Le build échoue sur `mvn` ou `java` | vérifier `ls /usr/lib/jvm/` sur Jenkins et le `JAVA_HOME` du Jenkinsfile |
| `Permission denied (publickey)` | clé publique mal copiée dans `/home/deploy/.ssh/authorized_keys`, ou mauvais ID de credential |
| `Host key verification failed` | refaire le `ssh-keyscan` de l'étape 3 |
| `sudo: a password is required` | fichier `/etc/sudoers.d/greenoasis-deploy` absent ou mal écrit |
| Vérification staging en échec | sur go-stag-back : `sudo journalctl -u greenoasis-backend -n 100` |
| Erreur Flyway « permission denied for schema public » | refaire l'étape 1 |
| Page OK mais « API : KO » | sur go-stag-proxy : `sudo tail -n 50 /var/log/nginx/error.log` ; vérifier ufw sur go-stag-back |

## Sécurité

- Les mots de passe de la base ne sont **jamais** dans le dépôt (il est partagé avec l'enseignant) :
  ils sont uniquement dans `/etc/greenoasis/backend.env` sur les VM.
- `stagtoto` / `prodtoto` sont faibles : à changer avant toute exposition réelle
  (`ALTER USER user_staging WITH PASSWORD '...';` puis mettre à jour `backend.env`).
- L'utilisateur `deploy` ne peut que déposer des fichiers et redémarrer le service.
