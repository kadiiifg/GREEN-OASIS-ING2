# Plan d'adressage — Green Oasis (SIRIUS 2)

Aucune passerelle ni DNS n'est déclarée : `vSwitch121` n'a pas d'uplink et aucun routage inter-VLAN n'est mis en place. Chaque interface ne parle qu'à son segment.

## Plan

| Segment | Réseau | VM | Adresse |
|---|---|---|---|
| `pg-GO-ING2` (admin / CI-CD) | 172.31.252.0/24 | GO-Jenkins | 172.31.252.157 *(déjà en place)* |
| | | go-stag-proxy | 172.31.252.151 |
| | | go-stag-back | 172.31.252.152 |
| | | go-prod-proxy | 172.31.252.153 |
| | | go-prod-back | 172.31.252.154 |
| | | go-db | 172.31.252.155 |
| `GO_VLAN_10` (staging) | 10.10.10.0/24 | go-stag-proxy | 10.10.10.1 |
| | | go-stag-back | 10.10.10.2 |
| `GO_VLAN_20` (staging) | 10.10.20.0/24 | go-stag-back | 10.10.20.1 |
| | | go-db | 10.10.20.2 |
| `GO_VLAN_30` (production) | 10.10.30.0/24 | go-prod-back | 10.10.30.1 |
| | | go-db | 10.10.30.2 |
| `GO_VLAN_40` (production) | 10.10.40.0/24 | go-prod-proxy | 10.10.40.1 |
| | | go-prod-back | 10.10.40.2 |
| `LAN` | réseau de l'école | go-stag-proxy | 172.31.253.158 *(déjà en place, à ne pas toucher)* |

## Nommage des interfaces

Vérifié sur `go-stag-back` et `go-db` : les interfaces suivent l'ordre des adaptateurs réseau de la VM dans vSphere — `ens160` pour l'adaptateur 1, `ens192` pour le 2, `ens224` pour le 3, `ens256` pour le 4. Les fichiers ci-dessous appliquent cette correspondance.

## Identifier les interfaces

Les noms d'interface (`ens160`, `ens192`, …) suivent l'ordre des adaptateurs de la VM, mais il faut le vérifier avant d'écrire la configuration. Sur chaque VM, depuis la console vSphere :

```bash
ip -br link
```

Recoupe les adresses MAC affichées avec celles des adaptateurs réseau dans vSphere (Modifier les paramètres → Adaptateur réseau *n*) pour savoir quelle interface correspond à quel groupe de ports. Remplace ensuite les noms dans les fichiers ci-dessous.

## Appliquer

Sur chaque VM :

```bash
sudo nano /etc/netplan/99-green-oasis.yaml   # coller le contenu correspondant
sudo chmod 600 /etc/netplan/99-green-oasis.yaml
sudo netplan try                              # annule tout seul après 120 s si ça casse
sudo netplan apply
ip -br addr                                   # vérifier
```

Si un autre fichier `.yaml` existe déjà dans `/etc/netplan/` et configure les mêmes interfaces, commente son contenu ou renomme-le en `.yaml.bak` pour éviter les conflits.

## Fichiers

### go-stag-proxy

La vNIC `LAN` est déjà configurée : ne la déclare pas ici si elle est gérée par un autre fichier netplan. Une seule des deux vNIC sur `GO_VLAN_10` est utilisée — l'autre est à supprimer dans vSphere.

```yaml
network:
  version: 2
  ethernets:
    ens192:            # GO_VLAN_10
      dhcp4: false
      addresses: [10.10.10.1/24]
    ens256:            # pg-GO-ING2
      dhcp4: false
      addresses: [172.31.252.151/24]
```

### go-stag-back

```yaml
network:
  version: 2
  ethernets:
    ens160:            # GO_VLAN_10
      dhcp4: false
      addresses: [10.10.10.2/24]
    ens192:            # GO_VLAN_20
      dhcp4: false
      addresses: [10.10.20.1/24]
    ens224:            # pg-GO-ING2
      dhcp4: false
      addresses: [172.31.252.152/24]
```

### go-db

```yaml
network:
  version: 2
  ethernets:
    ens160:            # GO_VLAN_20
      dhcp4: false
      addresses: [10.10.20.2/24]
    ens192:            # GO_VLAN_30
      dhcp4: false
      addresses: [10.10.30.2/24]
    ens224:            # pg-GO-ING2
      dhcp4: false
      addresses: [172.31.252.155/24]
```

### go-prod-back

```yaml
network:
  version: 2
  ethernets:
    ens160:            # GO_VLAN_30
      dhcp4: false
      addresses: [10.10.30.1/24]
    ens192:            # GO_VLAN_40
      dhcp4: false
      addresses: [10.10.40.2/24]
    ens224:            # pg-GO-ING2
      dhcp4: false
      addresses: [172.31.252.154/24]
```

### go-prod-proxy

```yaml
network:
  version: 2
  ethernets:
    ens160:            # GO_VLAN_40
      dhcp4: false
      addresses: [10.10.40.1/24]
    ens192:            # pg-GO-ING2
      dhcp4: false
      addresses: [172.31.252.153/24]
```

### GO-Jenkins

Rien à faire : `172.31.252.157/24` sur `pg-GO-ING2` est déjà en place.

## Vérifier

Depuis GO-Jenkins, les cinq autres VM doivent répondre :

```bash
for ip in 151 152 153 154 155; do ping -c1 -W1 172.31.252.$ip >/dev/null && echo "172.31.252.$ip OK" || echo "172.31.252.$ip KO"; done
```

Depuis `go-stag-back`, la base doit répondre sur le VLAN 20 et le proxy sur le VLAN 10 :

```bash
ping -c1 10.10.20.2    # go-db
ping -c1 10.10.10.1    # go-stag-proxy
```

Le cloisonnement doit en revanche tenir : depuis `go-stag-back`, `ping 10.10.30.2` (go-db côté production) doit échouer.

## Renommer les hôtes

Les six VM remontent le nom DNS `toto`, hérité du modèle. Sur chacune :

```bash
sudo hostnamectl set-hostname go-stag-back   # nom de la VM concernée
sudo sed -i "s/toto/go-stag-back/g" /etc/hosts
```
