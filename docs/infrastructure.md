# Infrastructure — Green Oasis (SIRIUS 2)

Mise en œuvre sur l'hyperviseur : machines virtuelles, segmentation réseau et commutateur virtuel.

- **Hyperviseur :** VMware ESXi — hôte `esx3.inside.esipe-creteil.info` (vCenter `vcenter.inside.esipe-creteil.info`)
- **vSwitch du projet :** `vSwitch121` (standard, aucun adaptateur physique → isolé sur l'hôte)
- **6 VM**, **5 groupes de ports**, pas de routage inter-VLAN
- **Gabarit commun à toutes les VM :** Ubuntu Linux 64-bit, 1 vCPU, 2 Go de RAM, 16 Go de disque, VM version 14 (ESXi 6.7+), VMware Tools actifs

## Diagramme réseau

```mermaid
flowchart LR
    EXT["Réseau de l'école / WAN<br/>groupe de ports LAN<br/>(hors vSwitch121)"]

    subgraph VSW["vSwitch121 — aucun uplink physique"]
        direction TB
        ADM["pg-GO-ING2 — sans VLAN<br/>administration / CI-CD : les 6 VM"]
        SP["go-stag-proxy"] -- "VLAN 10" --- SB["go-stag-back"] -- "VLAN 20" --- DB["go-db"]
        PP["go-prod-proxy"] -- "VLAN 40" --- PB["go-prod-back"] -- "VLAN 30" --- DB
    end

    EXT -- "NAT : seule sortie vers le WAN" --- SP
```

## Groupes de ports

| Groupe de ports | vSwitch | VLAN ID | VM | Rôle |
|---|---|:---:|---|---|
| `pg-GO-ING2` | vSwitch121 | — | les 6 VM | Administration / CI-CD |
| `GO_VLAN_10` | vSwitch121 | 10 | go-stag-proxy, go-stag-back | proxy ↔ back — staging |
| `GO_VLAN_20` | vSwitch121 | 20 | go-stag-back, go-db | back ↔ db — staging |
| `GO_VLAN_30` | vSwitch121 | 30 | go-prod-back, go-db | back ↔ db — production |
| `GO_VLAN_40` | vSwitch121 | 40 | go-prod-proxy, go-prod-back | proxy ↔ back — production |
| `LAN` | autre vSwitch | — | go-stag-proxy | Accès depuis le réseau de l'école |

## Machines virtuelles

| VM | Groupes de ports (vNIC) | IPv4 | Rôle |
|---|---|---|---|
| `go-stag-proxy` | LAN, GO_VLAN_10 ×2, pg-GO-ING2 | 172.31.253.158 | Reverse proxy staging, point d'entrée externe |
| `go-stag-back` | GO_VLAN_10, GO_VLAN_20, pg-GO-ING2 | — | Applicatif staging |
| `go-prod-proxy` | GO_VLAN_40, pg-GO-ING2 | — | Reverse proxy production |
| `go-prod-back` | GO_VLAN_30, GO_VLAN_40, pg-GO-ING2 | — | Applicatif production |
| `go-db` | GO_VLAN_20, GO_VLAN_30, pg-GO-ING2 | — | Base de données (1 vNIC par environnement) |
| `GO-Jenkins` | pg-GO-ING2 | 172.31.252.157 | CI/CD |

## Choix de segmentation

- Un VLAN par liaison : chaque VLAN ne contient que les deux VM qui doivent communiquer, les VM pivots portent une vNIC par VLAN. Pas d'accès direct proxy → db.
- Staging et production n'ont aucun VLAN en commun.
- `go-db` est mutualisé mais cloisonné : une vNIC par environnement, aucun routage entre VLAN 20 et 30.
- `pg-GO-ING2` (non taggé) sert d'accès d'administration et de canal de déploiement Jenkins, hors des VLAN applicatifs.
- `vSwitch121` n'ayant pas d'uplink, l'exposition vers le réseau de l'école passe uniquement par la vNIC `LAN` de `go-stag-proxy`, qui assure le NAT pour le réseau d'administration.

## Adressage

Le plan d'adressage complet et les configurations netplan correspondantes sont dans [`adressage.md`](adressage.md).

| Segment | Réseau | Adresses |
|---|---|---|
| `pg-GO-ING2` | 172.31.252.0/24 | go-stag-proxy .151, go-stag-back .152, go-prod-proxy .153, go-prod-back .154, go-db .155, GO-Jenkins .157 |
| `GO_VLAN_10` | 10.10.10.0/24 | go-stag-proxy .1, go-stag-back .2 |
| `GO_VLAN_20` | 10.10.20.0/24 | go-stag-back .1, go-db .2 |
| `GO_VLAN_30` | 10.10.30.0/24 | go-prod-back .1, go-db .2 |
| `GO_VLAN_40` | 10.10.40.0/24 | go-prod-proxy .1, go-prod-back .2 |
| `LAN` | réseau de l'école | go-stag-proxy 172.31.253.158/21 (DHCP) |

Aucune passerelle n'est déclarée sur les VLAN applicatifs : il n'y a pas de routage entre segments, chaque interface ne parle qu'à son voisin direct.

L'adressage est appliqué par netplan (`/etc/netplan/99-green-oasis.yaml`) et survit au redémarrage.

## Sortie vers le WAN

`vSwitch121` n'ayant pas d'uplink, une seule machine a un pied sur le réseau de l'école : `go-stag-proxy`, par sa vNIC `LAN`. Elle sert donc de **passerelle NAT** pour le réseau d'administration.

| Élément | Configuration |
|---|---|
| Routage | `net.ipv4.ip_forward=1` sur `go-stag-proxy` |
| NAT | `MASQUERADE` en sortie de `ens160` (vNIC `LAN`) |
| Filtrage | transit autorisé de `ens256` vers `ens160`, retour limité aux connexions établies |
| Route par défaut | `GO-Jenkins` et `go-stag-back` : `0.0.0.0/0 via 172.31.252.151` |

Ce choix donne un **point de sortie unique et contrôlé** : les VM du réseau d'administration atteignent Internet pour récupérer le code et les dépendances, mais aucune n'est joignable depuis l'extérieur. Les VLAN applicatifs, eux, restent sans route par défaut et donc sans aucun accès au WAN.

L'administration de Jenkins depuis un poste du réseau de l'école se fait par un tunnel SSH à travers le proxy, sans exposer de port :

```bash
ssh -L 8080:172.31.252.157:8080 toto@172.31.253.158
```

## Validation

Depuis `GO-Jenkins`, les cinq autres VM répondent sur le réseau d'administration (`172.31.252.151` à `.155`, 0 % de perte, RTT 0,24 à 0,39 ms).

Depuis `go-stag-back` :

| Cible | Attendu | Résultat |
|---|---|---|
| `10.10.10.1` — go-stag-proxy, VLAN 10 | réponse | répond, 0,285 ms |
| `10.10.20.2` — go-db, VLAN 20 | réponse | répond, 0,334 ms |
| `10.10.30.2` — go-db côté production, VLAN 30 | **pas de réponse** | `Network is unreachable` |

Le troisième cas confirme le cloisonnement : la VM de staging n'a aucune route vers le segment de production, alors qu'elle atteint la même machine `go-db` par son propre VLAN.

## État actuel et points ouverts

- **Recouvrement de plages.** Le réseau de l'école est en `172.31.248.0/21`, qui englobe le `172.31.252.0/24` retenu pour `pg-GO-ING2`. Le routage fonctionne — le préfixe le plus spécifique l'emporte — mais une machine de l'école adressée en `172.31.252.x` ne serait plus joignable depuis `go-stag-proxy`. Une plage privée hors du /21 serait plus propre.
- **Nom d'hôte non personnalisé.** Les six VM remontent le nom DNS `toto`, hérité du modèle de clonage.
- **Erreurs de stockage sur `go-db`.** La VM remonte des erreurs `EXT4-fs` et `Buffer I/O error on device dm-0`, avec des tâches bloquées. Le réseau répond mais le disque est à vérifier avant d'y installer la base.
- **vNIC en double.** `go-stag-proxy` porte deux vNIC sur `GO_VLAN_10` (`00:50:56:87:cc:6f`, `00:50:56:87:ed:b5`) ; une seule est nécessaire.
- **Asymétrie staging / production.** `go-prod-proxy` n'a pas de vNIC sur le réseau de l'école, contrairement à `go-stag-proxy`.
