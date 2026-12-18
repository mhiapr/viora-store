#!/bin/sh
set -e

marker=/home/node/.n8n/.workflows-imported

if [ -f "$marker" ]; then
  echo "n8n workflows already imported"
  exit 0
fi

echo "importing n8n workflows from /home/node/workflows"
n8n import:workflow --separate --input=/home/node/workflows
touch "$marker"
echo "n8n workflow import finished"
