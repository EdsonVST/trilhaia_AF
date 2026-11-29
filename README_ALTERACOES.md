# TrilhaIA - Registro das alteracoes realizadas

Este documento registra o que foi verificado e alterado nesta sessao.

## 1. Arquivos alterados

### docs/ROTEIRO_VIDEO.md

O texto da limitacao do RNF01 foi atualizado no item h) Limitacoes.

Alteracao:

- o marcador **[preencher]** foi substituido por uma instrucao para executar o teste de carga e informar o resultado real.

Exemplo de texto resultante:

```text
[executar `docker compose exec ml-service python carga.py` e informar o resultado]
```

### docs/TESTES.md

Foi adicionada uma secao chamada **Resultado local ja validado** ao final da secao de testes automatizados.

A secao registra:

- Java: 3 testes de TreinamentoTest aprovados, sem falhas.
- Python: 2 testes de test_modelo.py aprovados, sem falhas.
- Gateway e ia-service: compilados com sucesso por Maven.
- RNF01: ainda depende da execucao real dentro do Docker Compose para medir o p95.

## 2. Arquivos criados nesta sessao

Foram criados estes dois documentos de apoio:

- `README_ALTERACOES.md`: registro desta verificacao.
- `README_DEMONSTRACAO.md`: guia para subir e demonstrar a atividade.

## 3. Validacoes executadas

### Java

Foi executado o Maven no modulo core-service.

Resultado:

- 3 testes executados.
- 0 falhas.
- 0 erros.
- 0 testes ignorados.

Os modulos gateway e ia-service tambem foram compilados por Maven e produziram seus diretorios de classes.

### Python

Foi executado:

```bash
cd ml-service
$env:MODELO_PATH="C:\temp\trilhaia-model.joblib"
python -m pytest -q test_modelo.py
```

Resultado:

```text
2 passed
```

### Docker Compose

O arquivo `docker-compose.yml` foi validado pela configuracao do Compose.

Tambem foi tentado iniciar o ambiente com:

```bash
docker compose up --build -d
```

Nesta sessao, o Docker Desktop estava aberto, mas o daemon nao respondeu aos comandos subsequentes. Por esse motivo, nao foi possivel medir o RNF01 nem demonstrar os cenarios de falha automaticamente.

## 4. O que ainda precisa ser medido

Execute no computador em que o Docker responder normalmente:

```bash
docker compose up --build -d
docker compose exec ml-service python carga.py
```

Anote na entrega:

- quantidade de requisicoes;
- quantidade de erros;
- mediana;
- p95;
- p95 maximo;
- resultado RNF01 ATENDIDO ou NAO ATENDIDO.

Rode duas vezes, porque a primeira execucao pode aquecer os componentes.

## 5. Estado atual da entrega

| Item | Estado |
|---|---|
| Arquitetura hibrida documentada | Completo |
| C4 de contexto e conteineres | Completo |
| C4 de componentes | Completo |
| RF01 | Implementado |
| RF02 | Implementado |
| RF03 | Implementado |
| RF04 | Implementado |
| RF05 | Implementado |
| RNF02 | Implementado |
| RNF01 | Script pronto; resultado p95 ainda precisa ser medido |
| RNF03 | Parcial por falta de autenticacao produtiva |
| RNF04 | Implementado |
| RNF05 | Demonstrado por Compose |
| Testes Java | Aprovados localmente |
| Testes Python | Aprovados localmente |
