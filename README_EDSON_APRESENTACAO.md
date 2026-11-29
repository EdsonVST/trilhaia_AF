# Roteiro curto do Edson - apresentacao

**Tempo estimado: 5 a 6 minutos**

Edson apresenta:

- identificacao;
- problema e requisitos;
- C4 de contexto e conteineres;
- RF01;
- RF05;
- API Gateway;
- consideracoes finais.

## Antes da gravacao

No IntelliJ IDEA:

1. Abra a pasta do projeto.
2. Abra o terminal integrado na raiz:

```powershell
cd c:\Users\edson\Downloads\trilhaia\trilhaia
```

3. Inicie o ambiente:

```powershell
docker compose up --build -d
docker compose ps
```

4. Confirme que o ambiente esta no ar:

- aplicacao: http://localhost:3000
- RabbitMQ: http://localhost:15672
- gateway: http://localhost:8080/api

5. Prepare estas abas:

- README no GitHub;
- secao C4 no README;
- PR do Edson;
- tela da aplicacao;
- RabbitMQ;
- arquivos no IntelliJ;
- terminal.

Arquivos para abrir no IntelliJ:

- `core-service/src/main/java/br/edu/facens/trilhaia/core/cadastro/domain/Colaborador.java`
- `core-service/src/main/java/br/edu/facens/trilhaia/core/cadastro/application/CadastroService.java`
- `core-service/src/main/java/br/edu/facens/trilhaia/core/cadastro/application/CadastroRepositorioJpa.java`
- `core-service/src/main/java/br/edu/facens/trilhaia/core/treinamento/domain/StatusTreinamento.java`
- `core-service/src/main/java/br/edu/facens/trilhaia/core/treinamento/application/AcompanharTreinamentoService.java`
- `docker-compose.yml`
- `gateway/src/main/resources/application.yml`

---

# 1. Identificacao

**Tempo: 20 segundos**

## Fala

> Sou Edson Vinicio dos Santos Taveira da Silva, RA 236746. Fiquei responsavel pelos requisitos RF01 e RF05. Vou apresentar o cadastro de colaboradores e cursos, o acompanhamento dos treinamentos, o C4 de contexto e conteineres e o API Gateway.

> Nosso projeto se chama TrilhaIA. Hoje e 29 de novembro de 2026.

---

# 2. Problema e requisitos

**Tempo: 40 segundos**

## Fala

> Uma empresa de educacao corporativa quer apoiar a formacao profissional dos colaboradores. A plataforma precisa avaliar competencias, recomendar cursos e acompanhar a evolucao.

> A equipe tecnica e pequena, mas existe a previsao de crescimento. Por isso, precisamos equilibrar simplicidade operacional, evolucao independente dos componentes e custos.

> Implementamos seis requisitos. Eu fiquei com RF01 e RF05. A Livia ficou com RF02 e RNF02. O Jeovanni ficou com RF03 e RF04.

## Demonstracao

1. Abra o README no GitHub.
2. Mostre rapidamente a tabela de requisitos.
3. Aponte a divisao dos integrantes.

---

# 3. C4 de contexto e conteineres

**Tempo: 1 minuto**

## Fala

> No diagrama de contexto, o colaborador utiliza a plataforma para avaliar competencias, acompanhar cursos e solicitar orientacao. A equipe de capacitacao cadastra cursos e acompanha ou solicita treinamentos.

> O provedor de LLM aparece como um sistema externo opcional. O sistema tambem pode operar no modo LOCAL.

> No diagrama de conteineres, o navegador envia a requisicao ao frontend e o frontend chama o API Gateway. O Gateway encaminha as chamadas ao core-service, ao ia-service ou ao ml-service.

> O core utiliza PostgreSQL. O RabbitMQ trata as solicitacoes de treinamento e os eventos de status. Existe um volume separado para os modelos.

> O Docker Compose representa o limite de implantacao desta entrega. Escolhemos uma arquitetura hibrida: monolito modular para o negocio e componentes separados para ML e IA.

> Essa decisao esta registrada no ADR-001.

## Demonstracao

1. Mostre o C4 de contexto.
2. Mostre o C4 de conteineres.
3. Siga uma requisicao: navegador -> frontend -> gateway -> core.
4. Aponte PostgreSQL e RabbitMQ.
5. Abra o ADR-001 e destaque a decisao.

---

# 4. RF01 - Cadastro e consulta

**Tempo: 1 minuto e 30 segundos**

## Fala

> O RF01 exige o cadastro e a consulta de colaboradores e cursos.

> No codigo, Colaborador valida os dados no dominio. CadastroService coordena o caso de uso. CadastroRepositorio define a porta de persistencia e CadastroRepositorioJpa implementa essa porta com JPA.

## Demonstracao no codigo

1. Abra `Colaborador.java`.
2. Abra `CadastroService.java`.
3. Abra `CadastroRepositorioJpa.java`.
4. Explique em uma frase:

> A regra fica no dominio, o caso de uso coordena a operacao e o JPA fica separado em um adaptador.

## Demonstracao no navegador

1. Abra http://localhost:3000.
2. Clique em **Colaboradores**.
3. Cadastre:

```text
Nome: Carla Almeida
E-mail: carla@empresa.com
Cargo: QA
Interesses: qualidade
```

4. Mostre a colaboradora na tabela.
5. Cadastre novamente o mesmo e-mail com outro nome.
6. Aponte a mensagem **E-mail ja cadastrado**.
7. Clique em **Cursos**.
8. Cadastre rapidamente:

```text
Titulo: Qualidade de Software
Nivel: INTERMEDIARIO
Carga: 20
```

9. Mostre o curso na tabela.

## Fechamento

> O RF01 esta atendido pelo cadastro e consulta com validacao no dominio e persistencia separada por adaptadores JPA.

---

# 5. RF05 - Acompanhamento de treinamento

**Tempo: 1 minuto e 30 segundos**

## Fala

> O RF05 exige que o usuario acompanhe a solicitacao de treinamento.

> StatusTreinamento define as transicoes permitidas. StatusListener recebe o evento do RabbitMQ e atualiza o treinamento.

## Demonstracao no codigo

1. Abra `StatusTreinamento.java`.
2. Abra `AcompanharTreinamentoService.java`.
3. Aponte que um status nao pode voltar para uma etapa anterior.

## Demonstracao no navegador

1. Clique em **Treinamentos**.
2. Informe `3000` amostras.
3. Clique em solicitar.
4. Aguarde a atualizacao.
5. Mostre:

```text
PENDENTE -> ENFILEIRADO -> PROCESSANDO -> CONCLUIDO
```

6. Aponte acuracia, mensagem e historico.

## Demonstracao no RabbitMQ

1. Abra http://localhost:15672.
2. Entre com `trilhaia` / `trilhaia`.
3. Mostre as filas:

- `ml.treinamento`;
- `core.treinamento.status`;
- `ml.treinamento.dlq`.

## Fechamento

> O status somente avanca. Uma mensagem repetida ou atrasada nao estraga o resultado final.

---

# 6. API Gateway

**Tempo: 1 minuto**

## Fala

> O frontend usa apenas o gateway. O gateway concentra entrada unica, chave de API, roteamento e identificador de correlacao.

> A rota `/api/ia/**` vai para o ia-service. `/api/ml/modelo` vai para o ml-service. As demais rotas `/api/**` vao para o core-service.

## Demonstracao sem chave

No terminal do IntelliJ:

```powershell
curl.exe -i "http://localhost:8080/api/cursos"
```

Fale:

> Sem a chave, o gateway retorna HTTP 401.

## Demonstracao com chave

```powershell
curl.exe -i -H "X-API-Key: facens-demo" "http://localhost:8080/api/cursos"
```

Fale:

> Com a chave, o gateway encaminha a requisicao ao core-service e retorna HTTP 200.

## Demonstracao no codigo

Abra `gateway/src/main/resources/application.yml` e aponte as rotas.

Abra `docker-compose.yml` e diga:

> O core permanece como monolito modular nesta entrega para reduzir complexidade operacional. ML, worker e IA sao componentes separados porque podem evoluir ou escalar de forma independente.

---

# 7. Encerramento

**Tempo: 20 segundos**

## Fala

> A arquitetura hibrida separa o dominio principal dos componentes especializados sem criar microsservicos demais para uma equipe pequena.

> Com o cadastro no core, o treinamento por RabbitMQ e os componentes separados de ML e IA, o projeto atende aos requisitos atuais e permite evolucao futura.

> Obrigado pela atencao.

---

# Checklist rapido

- [ ] Ambiente iniciado.
- [ ] C4 aberto.
- [ ] ADR-001 aberto.
- [ ] Arquivos RF01 abertos.
- [ ] Arquivos RF05 abertos.
- [ ] Aplicacao aberta.
- [ ] RabbitMQ aberto.
- [ ] Gateway testado com e sem chave.
- [ ] Nome, RA e data conferidos.
