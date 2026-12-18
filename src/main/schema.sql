CREATE DATABASE IF NOT EXISTS place_de_marche;

USE place_de_marche;

CREATE TABLE IF NOT EXISTS utilisateur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100),
    email VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    telephone VARCHAR(20),
    solde DECIMAL(12, 2) NOT NULL DEFAULT 100000.00,
    role ENUM('CLIENT', 'VENDEUR', 'ADMIN') NOT NULL
);

CREATE TABLE IF NOT EXISTS adresse_livraison (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    libelle VARCHAR(80) NOT NULL,
    adresse VARCHAR(255) NOT NULL,
    ville VARCHAR(100) NOT NULL,
    telephone VARCHAR(20),
    par_defaut BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_adresse_client (client_id),
    CONSTRAINT fk_adresse_client FOREIGN KEY (client_id)
        REFERENCES utilisateur(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS boutique (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vendeur_id INT NOT NULL,
    nom VARCHAR(100) NOT NULL,
    description TEXT,
    coordonnees_reversement VARCHAR(255) NOT NULL,
    statut ENUM('EN_ATTENTE', 'VALIDE', 'SUSPENDU') NOT NULL DEFAULT 'EN_ATTENTE',
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_boutique_vendeur FOREIGN KEY (vendeur_id)
        REFERENCES utilisateur(id)
);

CREATE TABLE IF NOT EXISTS offre (
    id INT PRIMARY KEY,
    prix DECIMAL(12, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0
);

INSERT IGNORE INTO offre (id, prix, stock) VALUES
    (1, 12500, 20),
    (2, 8500, 20),
    (3, 6000, 20),
    (4, 18500, 20),
    (5, 16000, 20),
    (6, 4500, 20);

CREATE TABLE IF NOT EXISTS commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    adresse_id INT NOT NULL,
    statut ENUM('EN_ATTENTE', 'VALIDEE', 'ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE',
    total DECIMAL(12, 2) NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_commande_client FOREIGN KEY (client_id)
        REFERENCES utilisateur(id),
    CONSTRAINT fk_commande_adresse FOREIGN KEY (adresse_id)
        REFERENCES adresse_livraison(id)
);

CREATE TABLE IF NOT EXISTS ligne_commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commande_id INT NOT NULL,
    offre_id INT NOT NULL,
    nom_produit VARCHAR(150) NOT NULL,
    nom_boutique VARCHAR(100) NOT NULL,
    prix_unitaire DECIMAL(12, 2) NOT NULL,
    quantite INT NOT NULL,
    sous_total DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_ligne_commande FOREIGN KEY (commande_id)
        REFERENCES commande(id) ON DELETE CASCADE,
    CONSTRAINT fk_ligne_commande_offre FOREIGN KEY (offre_id)
        REFERENCES offre(id)
);

SHOW DATABASES;
USE place_de_marche;
SHOW TABLES;
