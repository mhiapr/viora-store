#!/usr/bin/env bash
set -euo pipefail

REPO_URL="${REPO_URL:-https://github.com/mhiapr/viora-store.git}"
APP_DIR="${APP_DIR:-/opt/vieux-store}"
DOMAIN="${DOMAIN:-}"

if [ "$(id -u)" -ne 0 ]; then
  echo "run as root: sudo bash install-on-server.sh"
  exit 1
fi

export DEBIAN_FRONTEND=noninteractive
apt-get update
apt-get install -y docker.io docker-compose-plugin git curl ufw
systemctl enable --now docker

ufw allow 22/tcp
ufw allow 80/tcp
ufw allow 443/tcp
ufw --force enable

mkdir -p "$APP_DIR"
if [ -d "$APP_DIR/.git" ]; then
  git -C "$APP_DIR" pull --ff-only
else
  git clone "$REPO_URL" "$APP_DIR"
fi

cd "$APP_DIR"
if [ ! -f .env.prod ]; then
  cp .env.prod.example .env.prod
  echo "fill $APP_DIR/.env.prod then run: docker compose --env-file .env.prod -f docker-compose.prod.yml up -d --build"
  exit 0
fi

docker compose --env-file .env.prod -f docker-compose.prod.yml up -d --build
for i in $(seq 1 40); do
  if curl -fsS "http://127.0.0.1:$(grep -E '^HTTP_PORT=' .env.prod | cut -d= -f2)/actuator/health" > /dev/null 2>&1; then
    echo "backend is up"
    break
  fi
  sleep 15
done

if [ -n "$DOMAIN" ]; then
  apt-get install -y nginx certbot python3-certbot-nginx
  PORT="$(grep -E '^HTTP_PORT=' .env.prod | cut -d= -f2)"
  cat > /etc/nginx/sites-available/vieux-store <<EOF
server {
    listen 80;
    server_name $DOMAIN www.$DOMAIN;
    client_max_body_size 8m;
    location / {
        proxy_pass http://127.0.0.1:$PORT;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }
}
EOF
  ln -sf /etc/nginx/sites-available/vieux-store /etc/nginx/sites-enabled/vieux-store
  nginx -t
  systemctl reload nginx
  certbot --nginx --non-interactive --agree-tos --register-unsafely-without-email -d "$DOMAIN" -d "www.$DOMAIN"
  systemctl reload nginx
  echo "https://$DOMAIN is ready"
fi
