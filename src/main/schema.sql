CREATE DATABASE IF NOT EXISTS place_de_marche;

USE place_de_marche;

CREATE TABLE IF NOT EXISTS utilisateur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100),
    email VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    telephone VARCHAR(20),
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
    client_id_defaut INT GENERATED ALWAYS AS (
        CASE WHEN par_defaut THEN client_id ELSE NULL END
    ) STORED,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_adresse_client (client_id),
    UNIQUE KEY uq_adresse_client_defaut (client_id_defaut),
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
