# Avaliar o novo visual no servidor

A branch `novo-visual` tem duas versões do site, **Sóbria** e **Colorida**, cada uma com tema claro e escuro. O botão amarelo no canto da tela troca a versão, e o ícone de lua ou sol troca o tema. A escolha fica salva no navegador.

O teste roda na porta **3001**, ao lado da versão atual, que continua na 3000. Só o site é novo: ele usa o backend, o banco e as contas da versão atual. Por isso, **o que for feito no teste vale de verdade**, como uma inscrição, uma aula concluída ou um curso editado.

## Subir

No servidor, com a Grallia atual rodando, cole tudo:

```bash
BACKEND=$(docker ps --filter label=com.docker.compose.service=backend --filter publish=8080 --format '{{.Names}}' | head -1)
export REDE_ATUAL=$(docker inspect -f '{{range $rede, $_ := .NetworkSettings.Networks}}{{$rede}}{{end}}' "$BACKEND")
echo "Backend: $BACKEND | Rede: $REDE_ATUAL"

git clone --branch novo-visual https://github.com/FelipeSGoncalves/grallia.git ~/grallia-visual
cd ~/grallia-visual
docker compose -f avaliacao/docker-compose.yml up --build -d
```

Depois abra `http://IP-DO-SERVIDOR:3001`. Para usar outra porta, rode antes `export PORTA=3005`.

## Atualizar

No mesmo terminal ou definindo `REDE_ATUAL` de novo:

```bash
cd ~/grallia-visual && git pull && docker compose -f avaliacao/docker-compose.yml up --build -d
```

## Remover

```bash
cd ~/grallia-visual && docker compose -f avaliacao/docker-compose.yml down --rmi local
cd ~ && rm -rf ~/grallia-visual
```

Isso apaga só o teste. O banco, os envios e as chaves da versão atual ficam em volumes que ele não usa.

## Depois da escolha

Antes do merge, saem a pasta `avaliacao/`, este arquivo, `frontend/src/components/visual/VisualSwitcher.*` e as variáveis da versão descartada em `frontend/src/app/variaveis.css`.
