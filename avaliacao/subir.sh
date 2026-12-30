#!/usr/bin/env bash
# Sobe o teste do novo visual ao lado da Grallia atual (docs/avaliacao-visual.md)
set -euo pipefail
cd "$(dirname "$0")"

# Só o backend da Grallia monta /mooc/keys. Vale para qualquer porta e mesmo com ela parada
BACKEND=$(docker ps -a --filter volume=/mooc/keys --filter label=com.docker.compose.service=backend --format '{{.Names}}')

if [ -z "$BACKEND" ]; then
  echo "Não achei a Grallia neste servidor. Contêineres que existem aqui:"
  docker ps -a --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
  exit 1
fi

if [ "$(wc -l <<< "$BACKEND")" -gt 1 ]; then
  echo "Achei mais de uma Grallia. Nada foi alterado:"
  echo "$BACKEND"
  exit 1
fi

if [ "$(docker inspect -f '{{.State.Running}}' "$BACKEND")" != "true" ]; then
  PROJETO=$(docker inspect -f '{{index .Config.Labels "com.docker.compose.project"}}' "$BACKEND")
  echo "A Grallia atual está parada. Ligando os contêineres dela ($PROJETO)..."
  docker compose -p "$PROJETO" start
fi

REDE_ATUAL=$(docker inspect -f '{{range $rede, $_ := .NetworkSettings.Networks}}{{println $rede}}{{end}}' "$BACKEND" | head -1)
export REDE_ATUAL
echo "Backend: $BACKEND | Rede: $REDE_ATUAL"

docker compose up --build -d
echo "Pronto: http://$(hostname -I | awk '{print $1}'):${PORTA:-3001}"
