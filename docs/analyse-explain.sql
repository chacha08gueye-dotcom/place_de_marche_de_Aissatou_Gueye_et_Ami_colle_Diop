-- Requête de recherche des commandes d'un client.
EXPLAIN
SELECT id, total, date_creation
FROM commande
WHERE client_id = 1
ORDER BY date_creation DESC;

-- Requête de détail des lignes d'une commande.
EXPLAIN
SELECT lc.id, lc.offre_id, lc.nom_produit, lc.quantite
FROM ligne_commande lc
WHERE lc.commande_id = 42;

-- Requête de vérification du stock.
EXPLAIN
SELECT prix, stock
FROM offre
WHERE id = 1;
