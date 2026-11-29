# TrilhaIA - Guia de execucao e demonstracao da atividade

Este guia explica como subir o projeto e demonstrar os requisitos pedidos no estudo de caso.

## Integrantes

| Integrante | RA | Responsabilidade |
|---|---|---|
| Jeovanni Conservani Silva | 190691 | RF01 e RF05 |
| Livia Stingelin Fanchin | 235797 | RF02 e RNF02 |
| Edson Vinicio dos Santos Taveira da Silva | 236746 | RF03 e RF04 |

## 1. Pre-requisitos

- Docker Desktop iniciado.
- Docker Compose disponivel.
- Porta 3000 livre para o frontend.
- Porta 8080 livre para o gateway.
- Porta 15672 livre para o painel do RabbitMQ.
- Conexao com a internet no primeiro build.

## 2. Subir o sistema

Abra o terminal na raiz do projeto e execute:

```powershell
docker compose up --build -d
docker compose ps
```

Aguardando todos os conteineres ficarem `running` ou `healthy`.

Enderecos:

| Recurso | Endereco |
|---|---|
| Aplicacao | http://localhost:3000 |
| Gateway | http://localhost:8080/api |
| RabbitMQ | http://localhost:15672 |
| Usuario RabbitMQ | trilhaia |
| Senha RabbitMQ | trilhaia |
| Chave da API | facens-demo |

Para acompanhar erros:

```powershell
docker compose logs --tail=100 core-service
docker compose logs --tail=100 ml-service
docker compose logs --tail=100 ia-service
docker compose logs --tail=100 gateway
```

Para reiniciar a demonstracao com banco e fila limpos:

```powershell
docker compose down -v
docker compose up --build -d
```

## 3. Demonstrar RF01 - cadastro e consulta

Responsavel: Integrante 1.

Na tela **Colaboradores**:

1. Cadastrar um colaborador com nome, e-mail, cargo e interesses.
2. Mostrar que o colaborador aparece na tabela.
3. Mostrar que ele aparece no seletor usado pelas outras telas.

Na tela **Cursos**:

1. Cadastrar um curso.
2. Mostrar que ele aparece na tabela.

Para testar e-mail repetido:

```powershell
$H=@{"X-API-Key"="facens-demo"; "Content-Type"="application/json"}
Invoke-RestMethod -Uri http://localhost:8080/api/colaboradores -Headers $H
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/colaboradores -Headers $H -Body '{"nome":"Carla","email":"carla@empresa.com","cargo":"QA","interesses":["qualidade"]}'
```

Executar o segundo comando novamente para demonstrar que o mesmo e-mail e recusado.

## 4. Demonstrar RF02 - classificacao com ML

Responsavel: Integrante 2.

Na tela **Classificacao**:

1. Selecionar um colaborador.
2. Informar nota 1, experiencia 0, cursos 0 e horas 0.
3. Mostrar o resultado `INICIANTE`.
4. Informar nota 10, experiencia 15, cursos 20 e horas 40.
5. Mostrar o resultado `AVANCADO`.
6. Abrir **Evolucao** e mostrar que o historico foi registrado.

Teste pela API:

```powershell
$H=@{"X-API-Key"="facens-demo"; "Content-Type"="application/json"}
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/classificacoes -Headers $H -Body '{"notaAvaliacao":7,"anosExperiencia":3,"cursosConcluidos":5,"horasEstudoMes":10}'
```

Validacao da entrada:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/classificacoes -Headers $H -Body '{"notaAvaliacao":11,"anosExperiencia":3,"cursosConcluidos":5,"horasEstudoMes":10}'
```

Este ultimo comando deve retornar HTTP 400 ou 422.

## 5. Demonstrar RNF02 - treinamento com ML indisponivel

Responsavel: Integrante 2.

```powershell
docker compose stop ml-service
docker compose stop ml-worker
```

Na tela **Treinamentos**:

1. Solicitar 3000 amostras.
2. Mostrar status `PENDENTE` ou `ENFILEIRADO`.
3. Abrir RabbitMQ em http://localhost:15672.
4. Mostrar que o pedido foi aceito pelo core e que o broker concentra a entrega.

Restaurar os componentes:

```powershell
docker compose start ml-service
docker compose start ml-worker
```

Acompanhar a transicao:

```text
PENDENTE -> ENFILEIRADO -> PROCESSANDO -> CONCLUIDO
```

## 6. Demonstrar RabbitMQ fora temporariamente

Responsavel: Integrante 2.

```powershell
docker compose stop rabbitmq
```

Solicitar um treinamento na tela. O core deve salvar a solicitacao como `PENDENTE`.

Restaurar:

```powershell
docker compose start rabbitmq
```

O agendador publica os pedidos pendentes em ate cerca de 1 minuto.

## 7. Demonstrar RF05 - acompanhamento

Responsavel: Integrante 1.

Na tela **Treinamentos**:

1. Solicitar um treino.
2. Mostrar a atualizacao automatica a cada 2 segundos.
3. Mostrar status, amostras, acuracia, mensagem e historico.
4. Mostrar que a versao ou acuracia do modelo muda no topo.

API:

```powershell
$H=@{"X-API-Key"="facens-demo"; "Content-Type"="application/json"}
$r=Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/treinamentos -Headers $H -Body '{"amostras":3000}'
$r
Invoke-RestMethod -Uri "http://localhost:8080/api/treinamentos/$($r.id)" -Headers $H
```

Um valor de 10 amostras deve ser recusado.

## 8. Demonstrar RF03 - recomendacao por RAG

Responsavel: Integrante 3.

Na tela **Recomendacao**:

1. Selecionar um colaborador que ja tenha uma classificacao.
2. Fazer uma pergunta sobre o nivel atual.
3. Mostrar ate 3 cursos.
4. Mostrar a justificativa.
5. Mostrar o modo `LOCAL` ou `LLM`.
6. Mostrar o nome dos documentos recuperados.

Para provar que o RAG consulta documentos:

1. Alterar um arquivo em `ia-service/src/main/resources/documentos/`.
2. Reiniciar o ia-service:

```powershell
docker compose up --build -d ia-service
```

3. Fazer a mesma pergunta ou uma pergunta relacionada ao novo texto.
4. Mostrar que a fonte ou o conteudo mudou.

## 9. Demonstrar RF04 - agente com autorizacao

Responsavel: Integrante 3.

Na tela **Agente**:

### Sem registrar plano

1. Selecionar o colaborador.
2. Desmarcar **Registrar plano**.
3. Executar a orientacao.
4. Mostrar auditoria `registrarPlano: NEGADO`.
5. Mostrar que nenhum plano foi criado.

### Com registrar plano

1. Marcar **Registrar plano**.
2. Executar novamente.
3. Mostrar que o plano aparece em **Planos registrados**.

### Sem ler perfil

1. Desmarcar **Ler meu perfil**.
2. Executar novamente.
3. Mostrar `consultarPerfil: NEGADO` na auditoria.

### Revogacao pela API

```powershell
$H=@{"X-API-Key"="facens-demo"; "Content-Type"="application/json"}
$a=Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/ia/autorizacoes -Headers $H -Body '{"colaboradorId":"ID_DO_COLABORADOR","escopos":["LER_PERFIL"]}'
Invoke-RestMethod -Method Delete -Uri "http://localhost:8080/api/ia/autorizacoes/$($a.id)" -Headers $H
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/ia/orientacoes -Headers $H -Body '{"autorizacaoId":"AUTORIZACAO_ID"}'
```

A ultima chamada deve retornar HTTP 403.

## 10. Demonstrar gateway e API key

Sem chave:

```powershell
curl.exe -i http://localhost:8080/api/cursos
```

Resultado esperado: HTTP 401.

Com chave:

```powershell
curl.exe -i -H "X-API-Key: facens-demo" http://localhost:8080/api/cursos
```

Resultado esperado: HTTP 200 e cabecalho `X-Correlation-Id`.

## 11. Medir RNF01 - 300 usuarios

No Docker Compose:

```powershell
docker compose exec ml-service python carga.py
```

O script executa 300 usuarios com 5 requisicoes cada, ou seja, 1500 requisicoes.

Anotar:

- mediana;
- p95;
- tempo maximo;
- quantidade de erros;
- resultado final.

RNF01 atende a prova quando:

- p95 <= 2 segundos;
- nenhum erro ocorre.

Rode duas vezes. A primeira execucao aquece o ambiente e pode causar cache e inicializacao. Reporte o resultado real, sem arredondar ou alterar.

## 12. Executar testes automatizados

### Java

Na raiz do projeto:

```powershell
& "C:\temp\apache-maven\apache-maven-3.9.11\bin\mvn.cmd" -f core-service/pom.xml test
```

Resultado esperado:

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

### Python

No projeto, dentro do conteiner:

```powershell
docker compose exec ml-service sh -c "pip install -q pytest && MODELO_PATH=/tmp/m.joblib python -m pytest -q test_modelo.py"
```

Resultado esperado:

```text
2 passed
```

## 13. Checklist final antes da gravacao

- [ ] Docker Compose iniciado antes da gravacao.
- [ ] Todas as telas carregadas.
- [ ] RabbitMQ aberto.
- [ ] README aberto no GitHub.
- [ ] Lista de PRs aberta.
- [ ] IDE aberta.
- [ ] Camera dos tres integrantes aberta.
- [ ] Fontes e nomes dos integrantes preenchidos.
- [ ] Resultado real do RNF01 registrado.
- [ ] Testes Java e Python executados.
- [ ] Cenarios de queda do ML e RabbitMQ ensaiados.
- [ ] Aplicacao publicada no YouTube como nao listado.

## 14. Arquivos principais para mostrar no video

### Integrante 1

- core-service/cadastro
- core-service/treinamento
- frontend/app.js
- docs/Roteiro da demonstracao de RF01 e RF05

### Integrante 2

- core-service/competencia
- ml-service/modelo.py
- ml-service/app.py
- ml-service/worker.py
- ml-service/carga.py
- core-service/treinamento/application/SolicitarTreinamentoService.java

### Integrante 3

- ia-service/application/RecomendacaoService.java
- ia-service/adapter/rag
- ia-service/application/FerramentasAgente.java
- ia-service/application/AutorizacaoService.java
- ia-service/adapter/llm
