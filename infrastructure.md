# Infrastructure réseau — Green Oasis (SIRIUS 2)

- **Hôte ESXi :** `esx3.inside.esipe-creteil.info`
- **vSwitch :** `vSwitch121` (standard, sans uplink physique → isolé sur l'hôte)
- **6 VM**, **5 groupes de ports**, pas de routage inter-VLAN

## Groupes de ports

| Groupe de ports | VLAN ID | VM | Rôle |
|---|:---:|---|---|
| `pg-GO-ING2` | — | les 6 VM | Administration / CI-CD |
| `GO_VLAN_10` | 10 | go-stag-proxy, go-stag-back | proxy ↔ back — staging |
| `GO_VLAN_20` | 20 | go-stag-back, go-db | back ↔ db — staging |
| `GO_VLAN_30` | 30 | go-prod-back, go-db | back ↔ db — production |
| `GO_VLAN_40` | 40 | go-prod-proxy, go-prod-back | proxy ↔ back — production |

## VM

| VM | Groupes de ports | Rôle |
|---|---|---|
| `go-stag-proxy` | pg-GO-ING2, GO_VLAN_10 | Reverse proxy staging |
| `go-stag-back` | pg-GO-ING2, GO_VLAN_10, GO_VLAN_20 | Applicatif staging |
| `go-prod-proxy` | pg-GO-ING2, GO_VLAN_40 | Reverse proxy production |
| `go-prod-back` | pg-GO-ING2, GO_VLAN_40, GO_VLAN_30 | Applicatif production |
| `go-db` | pg-GO-ING2, GO_VLAN_20, GO_VLAN_30 | Base de données (1 vNIC par environnement) |
| `GO-Jenkins` | pg-GO-ING2 | CI/CD |

## Topologie

```mermaid
flowchart LR
    subgraph VSW["vSwitch121 (aucun uplink)"]
        direction TB
        ADM["pg-GO-ING2 — sans VLAN : les 6 VM + GO-Jenkins"]
        SP["go-stag-proxy"] -- "VLAN 10" --- SB["go-stag-back"] -- "VLAN 20" --- DB["go-db"]
        PP["go-prod-proxy"] -- "VLAN 40" --- PB["go-prod-back"] -- "VLAN 30" --- DB
    end
```

## Choix de segmentation

- Un VLAN par liaison : chaque VLAN ne contient que les deux VM qui doivent communiquer, les VM pivots portent une vNIC par VLAN. Pas d'accès direct proxy → db.
- Staging et production n'ont aucun VLAN en commun.
- `go-db` est mutualisé mais cloisonné : une vNIC par environnement, aucun routage entre VLAN 20 et 30.
- `pg-GO-ING2` (non taggé) sert d'accès d'administration et de canal de déploiement Jenkins, hors des VLAN applicatifs.

## Remarque

`go-stag-proxy` porte deux vNIC sur `GO_VLAN_10` (`00:50:56:87:cc:6f`, `00:50:56:87:ed:b5`) ; `go-prod-proxy` n'en a qu'une sur `GO_VLAN_40`.
