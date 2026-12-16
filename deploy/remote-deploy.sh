#!/usr/bin/env bash
# Déploiement d'une release sur go-stag-back. Lancé par Jenkins via SSH, en sudo.
# Usage : remote-deploy.sh <numero_de_build> <chemin_archive>

set -euo pipefail

BUILD="${1:?numéro de build manquant}"
ARCHIVE="${2:?archive manquante}"

APP_DIR=/opt/green-oasis
RELEASE_DIR="$APP_DIR/releases/$BUILD"
APP_USER=greenoasis

id -u "$APP_USER" >/dev/null 2>&1 || useradd --system --home "$APP_DIR" --shell /usr/sbin/nologin "$APP_USER"

mkdir -p "$RELEASE_DIR"
tar -xzf "$ARCHIVE" -C "$RELEASE_DIR"

# Les dépendances sont livrées dans l'archive : la VM de staging n'a pas
# accès au registre npm, vSwitch121 n'ayant pas d'uplink.
cd "$RELEASE_DIR"
test -d node_modules || { echo "node_modules absent de l'archive"; exit 1; }

echo "RELEASE=$BUILD" > "$APP_DIR/release.env"

ln -sfn "$RELEASE_DIR" "$APP_DIR/current"
chown -R "$APP_USER:$APP_USER" "$APP_DIR"

install -m 644 "$RELEASE_DIR/deploy/green-oasis.service" /etc/systemd/system/green-oasis.service

systemctl daemon-reload
systemctl enable --now green-oasis
systemctl restart green-oasis

# On ne garde que les cinq dernières releases.
ls -1dt "$APP_DIR"/releases/* | tail -n +6 | xargs -r rm -rf

rm -f "$ARCHIVE" /tmp/remote-deploy.sh
systemctl is-active green-oasis
