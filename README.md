# Place de marché multi-vendeurs

Application Java desktop de place de marché, construite avec Swing, JDBC et MySQL.

## Prérequis

- JDK 17 ou supérieur
- Maven 3.9 ou supérieur
- MySQL 8.x, avec un utilisateur autorisé à créer la base
- Windows, Linux ou macOS

Vérifier les outils :

```bash
java -version
mvn -version
mysql --version
```

## Création de la base

Depuis la racine du dépôt, exécuter dans cet ordre :

```bash
mysql -u root -p < src/main/schema.sql
mysql -u root -p place_de_marche < src/main/data.sql
```

`schema.sql` crée la base et les tables. `data.sql` charge les comptes, une adresse et une boutique de démonstration.

La base contient les tables `paiement`, `commission` et `expedition`. Une commande est payée en mode test, une commission de 5 % est calculée pour chaque vendeur, puis une expédition est créée par vendeur.

## Configuration

Le fichier `config.properties` est lu depuis le répertoire de lancement. Pour un autre serveur MySQL, modifier :

```properties
db.url=jdbc:mysql://localhost:3306/place_de_marche
db.user=root
db.password=
db.pool.max=10
db.pool.timeout=30000
```

`db.pool.max` est le nombre maximal de connexions et `db.pool.timeout` le délai d'attente en millisecondes. Pour un déploiement, copier le JAR et `config.properties` dans le même répertoire.

## Compilation, tests et lancement

```bash
mvn clean compile
mvn test
mvn exec:java
```

Pour produire le JAR exécutable contenant le pilote JDBC :

```bash
mvn clean package
java -jar target/place-de-marche-1.0-SNAPSHOT.jar
```

Le JAR doit être lancé depuis un répertoire contenant `config.properties`.

## Documents imprimés

- Après une commande confirmée, le client peut imprimer une facture contenant les lignes, le total, l'adresse et le mode de paiement test.
- Dans l'espace vendeur, le bouton « Imprimer le relevé » produit un relevé de ventes, commissions et montants nets.
- La boîte de dialogue d'impression Windows/Linux/macOS est utilisée par `java.awt.print.PrinterJob`.

## Déploiement hors poste de développement

Le script `deploy.sh` crée la base, charge les données, crée un utilisateur MySQL dédié aux droits limités, copie le JAR et lance l'application.

```bash
export MYSQL_HOST=192.168.1.10
export MYSQL_ADMIN_USER=root
export MYSQL_ADMIN_PASSWORD='mot-de-passe-admin'
export APP_DB_USER=place_marche_app
export APP_DB_PASSWORD='mot-de-passe-app'
./deploy.sh
```

Voir [docs/deploiement.md](docs/deploiement.md) pour les variables, les droits et la vérification.

## Comptes de test

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Client | `client@test.sn` | `Client2026!` |
| Vendeur | `vendeur@test.sn` | `Vendeur2026!` |
| Administrateur | `admin@test.sn` | `Admin2026!` |

Les mots de passe sont stockés sous forme de hachage PBKDF2-SHA256. Le compte client possède une adresse par défaut.

## Répartition du travail

| Membre | Contributions principales |
|---|---|
| Aissatou Gueye | Modèle utilisateur, interface marketplace, point d'entrée, corrections Maven et finalisation |
| Amy Cole Diop | Modèle vendeur/utilisateur, boutiques, corrections de nommage et de coordonnées |

Les commits sont visibles dans `git log --all --decorate --graph`. Les deux auteurs apparaissent dans l'historique partagé sur la branche `main`.

- Branche de finalisation : [`livrables-final`](https://github.com/chacha08gueye-dotcom/place_de_marche_de_Aissatou_Gueye_et_Ami_colle_Diop/tree/livrables-final)
- Pull request : [#1](https://github.com/chacha08gueye-dotcom/place_de_marche_de_Aissatou_Gueye_et_Ami_colle_Diop/pull/1)

## Structure

- `src/main/java/sn/isep/modele` : domaine
- `src/main/java/sn/isep/dao` : accès JDBC
- `src/main/java/sn/isep/service` : règles métier
- `src/main/java/sn/isep/ui` : interfaces Swing
- `src/main/java/sn/isep/util` : configuration, pool JDBC et hachage
- `src/main/java/sn/isep/modele/SuiviCommande.java` : état de suivi client/vendeur
- `src/main/java/sn/isep/service/DocumentService.java` : facture et relevé imprimables
- `src/main/schema.sql` : création de la base
- `src/main/data.sql` : données de démonstration
- `docs/` : UML, modèle relationnel, rapport de performance et rapport PDF
