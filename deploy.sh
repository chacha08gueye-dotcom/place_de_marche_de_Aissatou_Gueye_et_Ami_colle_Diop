#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPLOY_DIR="${DEPLOY_DIR:-$ROOT_DIR/deploy}"
JAR_PATH="${JAR_PATH:-$ROOT_DIR/target/place-de-marche-1.0-SNAPSHOT.jar}"

MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_ADMIN_USER="${MYSQL_ADMIN_USER:-root}"
MYSQL_ADMIN_PASSWORD="${MYSQL_ADMIN_PASSWORD:-}"
APP_DB_USER="${APP_DB_USER:-place_marche_app}"
APP_DB_PASSWORD="${APP_DB_PASSWORD:-}"

if [[ -z "$APP_DB_PASSWORD" ]]; then
  echo "APP_DB_PASSWORD est obligatoire." >&2
  exit 1
fi

if [[ ! "$APP_DB_USER" =~ ^[A-Za-z0-9_-]+$ ]]; then
  echo "APP_DB_USER ne peut contenir que des lettres, chiffres, _ ou -." >&2
  exit 1
fi

escape_mysql_string() {
  local valeur="$1"
  valeur="${valeur//\\/\\\\}"
  valeur="${valeur//\'/\\\'}"
  printf '%s' "$valeur"
}

APP_DB_USER_SQL="$(escape_mysql_string "$APP_DB_USER")"
APP_DB_PASSWORD_SQL="$(escape_mysql_string "$APP_DB_PASSWORD")"

command -v mysql >/dev/null || {
  echo "Le client mysql est requis." >&2
  exit 1
}
command -v java >/dev/null || {
  echo "Java 17 ou supérieur est requis." >&2
  exit 1
}
[[ -f "$JAR_PATH" ]] || {
  echo "JAR introuvable : $JAR_PATH" >&2
  echo "Exécutez d'abord : mvn clean package" >&2
  exit 1
}

MYSQL_PWD="$MYSQL_ADMIN_PASSWORD" mysql \
  --host="$MYSQL_HOST" \
  --port="$MYSQL_PORT" \
  --user="$MYSQL_ADMIN_USER" \
  < "$ROOT_DIR/src/main/schema.sql"

MYSQL_PWD="$MYSQL_ADMIN_PASSWORD" mysql \
  --host="$MYSQL_HOST" \
  --port="$MYSQL_PORT" \
  --user="$MYSQL_ADMIN_USER" \
  place_de_marche < "$ROOT_DIR/src/main/data.sql"

MYSQL_PWD="$MYSQL_ADMIN_PASSWORD" mysql \
  --host="$MYSQL_HOST" \
  --port="$MYSQL_PORT" \
  --user="$MYSQL_ADMIN_USER" \
  --execute="CREATE USER IF NOT EXISTS '${APP_DB_USER_SQL}'@'%' IDENTIFIED BY '${APP_DB_PASSWORD_SQL}'; GRANT SELECT, INSERT, UPDATE, DELETE ON place_de_marche.* TO '${APP_DB_USER_SQL}'@'%';"

mkdir -p "$DEPLOY_DIR"
cp "$JAR_PATH" "$DEPLOY_DIR/"
cat > "$DEPLOY_DIR/config.properties" <<EOF
db.url=jdbc:mysql://${MYSQL_HOST}:${MYSQL_PORT}/place_de_marche
db.user=${APP_DB_USER}
db.password=${APP_DB_PASSWORD}
db.pool.max=10
db.pool.timeout=30000
EOF

echo "Déploiement préparé dans $DEPLOY_DIR"
echo "Lancement de l'application..."
cd "$DEPLOY_DIR"
java -jar "$(basename "$JAR_PATH")"
