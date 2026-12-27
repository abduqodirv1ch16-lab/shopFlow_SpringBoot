#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ "$(id -un)" != vscode || ! -f /etc/debian_version ]]; then
    echo "Run this script inside the ShopFlow dev container." >&2
    exit 1
fi
umask 077
state="$HOME/.local/share/shopflow"
mkdir -p "$state" logs

# Store credentials outside the checkout and reuse them after a restart.
if [[ ! -s "$state/db" ]]; then
    openssl rand -hex 32 > "$state/db"
fi
if [[ ! -s "$state/jwt" ]]; then
    openssl rand -base64 48 > "$state/jwt"
fi
export DB_PASSWORD="$(<"$state/db")"
export JWT_SECRET="$(<"$state/jwt")"
export DB_USERNAME=shopflow
export DB_URL=jdbc:postgresql://127.0.0.1:5432/shopflow
export SERVER_FORWARD_HEADERS_STRATEGY=framework
[[ "$DB_PASSWORD" =~ ^[0-9a-f]{64}$ ]] || exit 1

sudo service postgresql start
sudo runuser -u postgres -- psql -X -v ON_ERROR_STOP=1 -d postgres <<SQL
SELECT 'CREATE ROLE shopflow LOGIN' WHERE NOT EXISTS
  (SELECT FROM pg_roles WHERE rolname = 'shopflow') \gexec
ALTER ROLE shopflow PASSWORD '$DB_PASSWORD';
SELECT 'CREATE DATABASE shopflow OWNER shopflow' WHERE NOT EXISTS
  (SELECT FROM pg_database WHERE datname = 'shopflow') \gexec
SQL

config=src/main/resources/application.properties
if [[ ! -e "$config" ]]; then
    cp "$config.example" "$config"
fi

case "${1:-start}" in
    start)
        if ! curl -fsS --max-time 3 http://localhost:8080/v3/api-docs >/dev/null 2>&1; then
            nohup setsid flock -n "$state/app.lock" ./mvnw -B spring-boot:run \
                >>logs/codespaces.log 2>&1 </dev/null &
        fi
        echo "ShopFlow startup log: tail -f logs/codespaces.log"
        echo "Open port 8080 and append /swagger-ui/index.html"
        ;;
    mvn)
        shift
        exec ./mvnw "$@"
        ;;
    *) echo "Usage: bash .devcontainer/shopflow.sh start | mvn <goals>" >&2; exit 2 ;;
esac
