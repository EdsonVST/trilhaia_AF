# Fluxo de Git: branch → pull request → aprovação do Tech Lead

Cada integrante usa **a própria conta** e o próprio computador, e deve ler o código que envia (vai explicar no vídeo).

## Preparação

1. Tech Lead cria o repositório no GitHub (com um README inicial, para a `main` existir) e convida os outros dois.
2. Em *Settings → Branches*, protege a `main` exigindo pull request com 1 aprovação.
3. Todos clonam o repositório e extraem o zip em **outra pasta**.

No terminal (Git Bash no Windows), dentro do clone, definam uma vez:

```bash
SRC=/caminho/para/trilhaia-extraido
copiar() { for p in "$@"; do mkdir -p "$(dirname "$p")"; cp -R "$SRC/$p" "$(dirname "$p")/"; done; }
J=core-service/src/main/java/br/edu/facens/trilhaia/core
A=ia-service/src/main/java/br/edu/facens/trilhaia/ia
```

Para cada branch:

```bash
git checkout main && git pull
git checkout -b NOME-DA-BRANCH
copiar ...            # blocos abaixo
git add -A && git commit -m "MENSAGEM"
git push -u origin NOME-DA-BRANCH
# abrir o PR no GitHub; o Tech Lead revisa e faz o merge
```

**Façam os PRs na ordem abaixo.** O projeto só compila depois do último merge.

O GitHub não deixa o autor aprovar o próprio PR. Os PRs do Tech Lead precisam ser aprovados por outro integrante.

## 1. Integrante 1 — `chore/estrutura`

```bash
copiar docker-compose.yml .gitignore .env.example README.md docs gateway frontend \
  core-service/pom.xml core-service/Dockerfile core-service/src/main/resources \
  $J/CoreApplication.java $J/UseCasesConfig.java $J/shared
```

## 2. Integrante 1 — `feature/rf01-cadastro`

```bash
copiar $J/cadastro
```

## 3. Integrante 2 — `feature/rf02-classificacao-ml`

```bash
copiar $J/competencia ml-service/requirements.txt ml-service/Dockerfile ml-service/modelo.py \
  ml-service/app.py ml-service/test_modelo.py ml-service/carga.py
```

## 4. Integrante 1 — `feature/rf05-acompanhamento`

```bash
T=$J/treinamento
copiar $T/domain $T/application/TreinamentoRepositorio.java $T/application/AcompanharTreinamentoService.java \
  $T/adapter/TreinamentoEntity.java $T/adapter/TreinamentoJpa.java $T/adapter/TreinamentoRepositorioJpa.java \
  $T/adapter/StatusListener.java $T/adapter/TreinamentoController.java core-service/src/test
```

## 5. Integrante 2 — `feature/rnf02-treinamento-assincrono`

```bash
T=$J/treinamento
copiar $T/application/PublicadorTreinamento.java $T/application/SolicitarTreinamentoService.java \
  $T/adapter/RabbitConfig.java $T/adapter/PublicadorRabbit.java $T/adapter/AgendadorPublicacao.java \
  ml-service/worker.py
```

## 6. Integrante 3 — `feature/rf03-recomendacao-rag`

```bash
copiar ia-service/pom.xml ia-service/Dockerfile ia-service/src/main/resources \
  $A/IaApplication.java $A/domain/Perfil.java $A/domain/Curso.java $A/domain/Trecho.java \
  $A/application/Plataforma.java $A/application/BaseConhecimento.java $A/application/Redator.java \
  $A/application/RecomendacaoService.java $A/adapter/rag $A/adapter/core \
  $A/adapter/llm/RedatorLocal.java $A/adapter/llm/RedatorLlm.java
```

## 7. Integrante 3 — `feature/rf04-agentes`

```bash
copiar $A/domain/Escopo.java $A/domain/Autorizacao.java $A/domain/Auditoria.java \
  $A/application/Agente.java $A/application/AutorizacaoService.java $A/application/AcessoNegado.java \
  $A/application/FerramentasAgente.java $A/application/OrientacaoService.java \
  $A/adapter/llm/AgenteLocal.java $A/adapter/llm/AgenteLlm.java $A/adapter/llm/FerramentasSpringAi.java \
  $A/adapter/web $A/IaConfig.java
```

## Final

```bash
git checkout main && git pull
docker compose up --build
```

Testem a partir da `main` (clone limpo) antes de gravar e entregar o link.
