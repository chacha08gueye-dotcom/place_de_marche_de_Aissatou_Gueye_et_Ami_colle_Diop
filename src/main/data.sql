USE place_de_marche;

INSERT INTO utilisateur
    (nom, prenom, email, mot_de_passe, telephone, solde, role)
VALUES
    ('Client Test', 'Awa', 'client@test.sn',
     'pbkdf2-sha256$600000$Y2xpZW50LXRlc3Qtc2FsdA==$'
     '/49cyOmKsKJRnKOIluytnDClKVPailDyIp2JtR7WJW8=', '770000001',
     100000.00, 'CLIENT'),
    ('Vendeur Test', 'Moussa', 'vendeur@test.sn',
     'pbkdf2-sha256$600000$dmVuZGV1ci10ZXN0LXNhbHQ=$'
     '37Zkop9HufSOgc+Jf6BbKyFov8rFxfe/qGJQZlgG/ZU=', '770000002',
     100000.00, 'VENDEUR'),
    ('Admin Test', 'Fatou', 'admin@test.sn',
     'pbkdf2-sha256$600000$YWRtaW4tdGVzdC1zYWx0$'
     'DnZTUSIgFuZRcGd/XyhhLxsHQWqxFqav8RD9wPH00f0=', '770000003',
     100000.00, 'ADMIN')
ON DUPLICATE KEY UPDATE
    mot_de_passe = VALUES(mot_de_passe),
    telephone = VALUES(telephone),
    role = VALUES(role);

SET @client_id = (SELECT id FROM utilisateur WHERE email = 'client@test.sn');
SET @vendeur_id = (SELECT id FROM utilisateur WHERE email = 'vendeur@test.sn');

INSERT INTO adresse_livraison
    (client_id, libelle, adresse, ville, telephone, par_defaut)
SELECT @client_id, 'Domicile', 'Rue 10, Médina', 'Dakar', '770000001', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM adresse_livraison
    WHERE client_id = @client_id AND libelle = 'Domicile'
);

INSERT INTO boutique
    (vendeur_id, nom, description, coordonnees_reversement, statut)
SELECT @vendeur_id, 'Boutique Test',
       'Boutique de démonstration', 'Wave: 770000002', 'VALIDE'
WHERE NOT EXISTS (
    SELECT 1 FROM boutique
    WHERE vendeur_id = @vendeur_id AND nom = 'Boutique Test'
);

SET @boutique_id = (
    SELECT id FROM boutique WHERE nom = 'Boutique Test'
);

UPDATE offre
SET boutique_id = @boutique_id
WHERE id BETWEEN 1 AND 6;
