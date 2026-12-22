# Guide de déploiement

## Objectif

`deploy.sh` crée la base, charge les données, crée un utilisateur MySQL dédié aux droits limités, copie le JAR et génère une configuration externe.

## Prérequis

- Java 17 ou supérieur
- Maven
- Client MySQL
- Serveur MySQL 8.x accessible depuis la machine cible
- JAR produit avec `mvn clean package`

## Déploiement

Depuis la racine du dépôt :

```bash
export MYSQL_HOST=192.168.1.10
export MYSQL_PORT=3306
export MYSQL_ADMIN_USER=root
export MYSQL_ADMIN_PASSWORD='mot-de-passe-admin'
export APP_DB_USER=place_marche_app
export APP_DB_PASSWORD='mot-de-passe-app'
./deploy.sh
```

Le script exécute `schema.sql`, puis `data.sql`, crée l'utilisateur application et lui donne uniquement `SELECT`, `INSERT`, `UPDATE` et `DELETE` sur `place_de_marche`. Il copie le JAR dans `deploy/`, génère `deploy/config.properties` et lance l'application depuis ce répertoire.

Pour utiliser un autre répertoire de déploiement ou un autre JAR :

```bash
DEPLOY_DIR=/opt/place-marche JAR_PATH=/tmp/place-marche.jar ./deploy.sh
```

## Sécurité

- Ne jamais enregistrer les mots de passe dans le dépôt.
- Utiliser des variables d'environnement ou un gestionnaire de secrets.
- Restreindre l'utilisateur application à la base `place_de_marche`.
- Autoriser uniquement les adresses réseau nécessaires dans MySQL.
- Remplacer les comptes de démonstration avant une utilisation publique.

## Vérification

Après le lancement, vérifier :

```bash
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$APP_DB_USER" -p \
  -e "SELECT COUNT(*) FROM place_de_marche.utilisateur;"
```

Cette requête doit réussir avec l'utilisateur application. Une opération de création de table doit échouer, confirmant que les droits sont limités.
