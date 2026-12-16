# Infrastructure — Green Oasis (SIRIUS 2)

Mise en œuvre sur l'hyperviseur : machines virtuelles, segmentation réseau et commutateur virtuel.

- **Hyperviseur :** VMware ESXi — hôte `esx3.inside.esipe-creteil.info` (vCenter `vcenter.inside.esipe-creteil.info`)
- **vSwitch du projet :** `vSwitch121` (standard, aucun adaptateur physique → isolé sur l'hôte)
- **6 VM**, **5 groupes de ports**, pas de routage inter-VLAN
- **Gabarit commun à toutes les VM :** Ubuntu Linux 64-bit, 1 vCPU, 2 Go de RAM, 16 Go de disque, VM version 14 (ESXi 6.7+), VMware Tools actifs

## Diagramme réseau

```mermaid
flowchart LR
    EXT["Réseau de l'école<br/>groupe de ports LAN<br/>(hors vSwitch121)"]

    subgraph VSW["vSwitch121 — aucun uplink physique"]
        direction TB
        ADM["pg-GO-ING2 — sans VLAN<br/>administration / CI-CD : les 6 VM"]
        SP["go-stag-proxy"] -- "VLAN 10" --- SB["go-stag-back"] -- "VLAN 20" --- DB["go-db"]
        PP["go-prod-proxy"] -- "VLAN 40" --- PB["go-prod-back"] -- "VLAN 30" --- DB
    end

    EXT --- SP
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
- `vSwitch121` n'ayant pas d'uplink, l'exposition vers le réseau de l'école passe uniquement par la vNIC `LAN` de `go-stag-proxy`.

## État actuel et points ouverts

- **Adressage IPv4 incomplet.** Seuls `go-stag-proxy` (172.31.253.158) et `GO-Jenkins` (172.31.252.157) disposent d'une adresse IPv4 ; les quatre autres VM n'ont qu'une adresse IPv6 de lien local. Le plan d'adressage des VLAN 10 à 40 et de `pg-GO-ING2` reste à définir et à appliquer.
- **Nom d'hôte non personnalisé.** Les six VM remontent le nom DNS `toto`, hérité du modèle de clonage.
- **vNIC en double.** `go-stag-proxy` porte deux vNIC sur `GO_VLAN_10` (`00:50:56:87:cc:6f`, `00:50:56:87:ed:b5`) ; une seule est nécessaire.
- **Asymétrie staging / production.** `go-prod-proxy` n'a pas de vNIC sur le réseau de l'école, contrairement à `go-stag-proxy`.
