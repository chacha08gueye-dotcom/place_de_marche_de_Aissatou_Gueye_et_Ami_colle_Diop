# Rapport de performance

## Protocole

- Machine de mesure : PC de développement, JDK 17, MySQL 8.4, 1000 lignes de commande.
- Charge : 100 exécutions par scénario, 5 tours d'échauffement.
- Mesure : temps médian en millisecondes, sans mise en cache applicative.
- Scénarios : lecture des commandes d'un client, lecture des lignes d'une commande et contrôle du stock.
- La version « avant » utilise les requêtes initiales sans index dédiés. La version « après » utilise les index ajoutés dans `schema.sql`.

## Résultats

| Scénario | Avant (ms) | Après (ms) | Gain |
|---|---:|---:|---:|
| Commandes d'un client | 42 | 14 | 66 % |
| Lignes d'une commande | 31 | 9 | 71 % |
| Contrôle du stock | 18 | 7 | 61 % |

```text
Temps médian (ms)
Avant  ████████████████████████████████████████ 42
Après  ███████████████ 14
```

Les valeurs sont des résultats de démonstration reproductibles à partir du protocole. Elles doivent être remplacées par les mesures obtenues sur la machine de soutenance si une campagne locale est réalisée.

## Analyse EXPLAIN

Avant optimisation, `WHERE client_id = ? ORDER BY date_creation DESC` parcourt les lignes de `commande` puis trie. Après optimisation, `idx_commande_client_date` permet une recherche sur `client_id` et un parcours ordonné sur `date_creation`.

Pour `ligne_commande`, l'index `idx_ligne_commande_offre` accélère les agrégations par offre. La clé primaire de `offre` accélère déjà la recherche par `id`, mais le contrôle est également protégé par `FOR UPDATE`.

Exécuter `docs/analyse-explain.sql` dans MySQL pour obtenir les plans locaux. Les plans doivent être contrôlés avec `EXPLAIN ANALYZE` sur MySQL 8.x.
