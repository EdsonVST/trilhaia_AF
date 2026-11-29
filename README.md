# TrilhaIA — Plataforma inteligente de formação profissional

Avaliação AF (Facens). Spring Boot, Spring AI, FastAPI, RabbitMQ, PostgreSQL e Docker.

| Integrante | RA | Requisitos |
|---|---|---|
| Jeovanni Conservani Silva | RA 190691 | RF01 e RF05 |
| Livia Stingelin fanchin | RA 235797 | RF02 e RNF02 |
| Edson Vinicio dos Santos Taveira da Silva | RA 236746 | RF03 e RF04 |

## Como executar

Pré-requisito: Docker com Compose, com acesso à internet no primeiro build.

```bash
docker compose up --build
```

| O quê | Endereço |
|---|---|
| Aplicação (front) | http://localhost:3000 |
| API Gateway | http://localhost:8080/api (cabeçalho `X-API-Key: facens-demo`) |
| RabbitMQ | http://localhost:15672 (usuário e senha `trilhaia`) |


**Modo de IA.** Sem configuração, a recomendação e o agente rodam em modo `LOCAL`: embeddings lexicais, texto por modelo fixo e sequência fixa de ferramentas. Para usar um LLM real, copie `.env.example` para `.env` e preencha `LLM_API_KEY` (e URL/modelo, se não for OpenAI). O comando de execução não muda.

## Problema e requisitos

Uma empresa de educação corporativa quer que colaboradores avaliem competências, recebam recomendações de cursos e acompanhem a evolução, com equipe técnica reduzida e previsão de crescimento.

| ID | Requisito | Implementação |
|---|---|---|
| RF01 | Cadastro e consulta de colaboradores e cursos | core-service, módulo `cadastro` |
| RF02 | Classificar o nível de competência com ML | ml-service (FastAPI + scikit-learn) e módulo `competencia` |
| RF03 | Recomendar cursos com RAG | ia-service (Spring AI `SimpleVectorStore`) |
| RF04 | Agentes coordenam orientação com autorização | ia-service (escopos, auditoria, tool calling) |
| RF05 | Acompanhar solicitações de treinamento | módulo `treinamento` e eventos de status |
| RNF02 | Aceitar treinamento com o ML indisponível | outbox no banco + RabbitMQ + worker |

Tratados parcialmente: RNF01 (script de carga em `ml-service/carga.py`; o resultado depende da máquina e precisa ser medido), RNF03 (chave no gateway, escopos do agente, minimização de dados), RNF04 (IA e ML em serviços separados), RNF05 (um único Compose, um banco).

## a) Organização arquitetural

Escolhemos uma **solução híbrida**: um **monólito modular** para o negócio (`core-service`) e **serviços especializados** para IA (`ml-service`, `ml-worker`, `ia-service`), atrás de um **API Gateway**.

| Critério | Justificativa |
|---|---|
| Modularidade | `cadastro`, `competencia` e `treinamento` são pacotes com domínio, aplicação e adaptadores próprios |
| Acoplamento | IA acessada só por REST ou eventos; o ia-service não lê o banco do core |
| Escalabilidade | ML, worker e IA podem ser replicados ou publicados separadamente do cadastro |
| Manutenção | Python fica onde há ML; Java onde há regra de negócio |
| Complexidade | Menos serviços, bancos e pipelines do que com microsserviços completos |

## b) Arquitetura C4

### Nível 1 — Contexto

```mermaid
flowchart LR
  colab["Colaborador<br/>[Pessoa]"]
  gestor["Equipe de capacitação<br/>[Pessoa]"]
  sis["TrilhaIA<br/>[Sistema]<br/>Avaliação, recomendação e acompanhamento"]
  llm["Provedor de LLM<br/>[Sistema externo, opcional]"]
  colab -->|avalia competências e pede orientação| sis
  gestor -->|cadastra cursos e treina o modelo| sis
  sis -->|HTTPS, sem nome e e-mail| llm
```

### Nível 2 — Contêineres

```mermaid
flowchart TB
  user["Colaborador<br/>[Pessoa]"]
  llm["Provedor de LLM<br/>[Externo, opcional]"]
  subgraph compose["Limite de implantação: Docker Compose"]
    front["frontend<br/>[nginx, HTML/JS]"]
    gw["gateway<br/>[Spring Cloud Gateway]"]
    core["core-service<br/>[Spring Boot]<br/>monólito modular"]
    ia["ia-service<br/>[Spring Boot + Spring AI]<br/>RAG e agente"]
    ml["ml-service<br/>[FastAPI]<br/>inferência"]
    worker["ml-worker<br/>[Python]<br/>treinamento"]
    db[("postgres<br/>[PostgreSQL]")]
    mq{{"rabbitmq<br/>[Mensageria]"}}
    vol[("volume modelos<br/>[arquivo joblib]")]
  end
  user -->|HTTP| front
  front -->|REST /api| gw
  gw -->|REST| core
  gw -->|REST /api/ia| ia
  gw -->|REST /api/ml/modelo| ml
  core -->|REST síncrono| ml
  ia -->|REST| core
  ia -.->|HTTPS| llm
  core -->|JPA| db
  core -->|AMQP solicitação| mq
  mq -->|AMQP| worker
  worker -->|AMQP status| mq
  mq -->|AMQP| core
  worker -->|grava| vol
  ml -->|lê| vol
```

### Nível 3 — Componentes do core-service

```mermaid
flowchart LR
  subgraph in["Adaptadores de entrada"]
    cc["CadastroController"]
    clc["ClassificacaoController"]
    tc["TreinamentoController"]
    sl["StatusListener"]
    ag["AgendadorPublicacao"]
  end
  subgraph app["Aplicação e domínio (Java puro)"]
    cs["CadastroService"]
    cls["ClassificacaoService"]
    sol["SolicitarTreinamentoService"]
    acomp["AcompanharTreinamentoService"]
  end
  subgraph out["Adaptadores de saída (implementam as portas)"]
    jpa["Repositórios JPA"]
    http["ClassificadorHttp"]
    pub["PublicadorRabbit"]
  end
  cc --> cs
  clc --> cls
  tc --> sol
  tc --> acomp
  sl --> acomp
  ag --> sol
  cs --> jpa
  cls --> cs
  cls --> http
  cls --> jpa
  sol --> jpa
  sol --> pub
  acomp --> jpa
```

### Nível 3 — Componentes do ia-service

```mermaid
flowchart LR
  ctl["IaController"] --> rec["RecomendacaoService"]
  ctl --> aut["AutorizacaoService"]
  ctl --> ori["OrientacaoService"]
  rec --> base["BaseConhecimento<br/>SimpleVectorStore"]
  rec --> red["Redator<br/>LLM ou Local"]
  rec --> plat["Plataforma<br/>REST para o core"]
  ori --> aut
  ori --> agente["Agente<br/>LLM ou Local"]
  agente --> ferr["FerramentasAgente<br/>verifica escopo e audita"]
  ferr --> aut
  ferr --> base
  ferr --> plat
```

### Nível 4 — Código (estado do treinamento)

```mermaid
stateDiagram-v2
  [*] --> PENDENTE: 202 Accepted
  PENDENTE --> ENFILEIRADO: broker confirmou
  ENFILEIRADO --> PROCESSANDO: worker iniciou
  PROCESSANDO --> CONCLUIDO
  PROCESSANDO --> FALHOU
```

O status só avança; eventos repetidos ou atrasados são ignorados (pode pular etapas se um evento chegar antes).

## Serviços e módulos

| Serviço | Responsabilidade | Endpoints principais |
|---|---|---|
| gateway | Entrada única, chave de API, ID de correlação, roteamento | `/api/**` |
| core-service | Cadastro, histórico de classificação, treinamentos | `/api/colaboradores`, `/api/cursos`, `/api/classificacoes`, `/api/treinamentos` |
| ml-service | Inferência | `/classificar`, `/modelo`, `/health` |
| ml-worker | Consome solicitações e treina | fila `ml.treinamento` |
| ia-service | RAG, autorização e agente | `/api/ia/recomendacoes`, `/api/ia/autorizacoes`, `/api/ia/orientacoes` |

### Microsserviços e gateway

Cada serviço tem imagem, dependências e ciclo de implantação próprios. O cliente conhece apenas o gateway, que concentra autenticação e roteamento. O core é deliberadamente um monólito modular: seus módulos podem ser extraídos depois, se a carga justificar. Só o gateway, o front e o painel do RabbitMQ têm portas publicadas.

### Arquitetura hexagonal

No core e no ia-service, o domínio e os casos de uso não importam Spring. Eles declaram **portas** (interfaces) e os **adaptadores** as implementam. Exemplos: `ClassificadorCompetencia` → `ClassificadorHttp`; `Agente` → `AgenteLlm` ou `AgenteLocal`. A ligação é feita em `UseCasesConfig` e `IaConfig`. No core, os pacotes `domain`, `application` e `adapter` se repetem por módulo.

## c) Comunicação síncrona e assíncrona

| Interação | Tipo | Por quê | Falha |
|---|---|---|---|
| Front → gateway → serviços | REST | O usuário espera a resposta | Erro HTTP exibido na tela |
| core → ml-service (classificar) | REST | Rápido e precisa de resposta imediata | Timeout de 0,5 s (conexão) e 1,5 s (leitura), retorna 503 |
| ia-service → core | REST | Dados necessários na mesma requisição | Retorna 502 |
| ia-service → LLM | HTTPS | Texto exibido na hora | Cai para o modo LOCAL |
| core → worker (treinar) | RabbitMQ | Demorado e não pode depender do ML estar no ar | Fica na fila durável; erro vai para a DLQ |
| worker → core (status) | RabbitMQ | Desacopla o andamento | Mensagem aguarda na fila |

Se o próprio RabbitMQ cair, a solicitação fica `PENDENTE` no PostgreSQL e é publicada depois (outbox). A entrega é "pelo menos uma vez": pode haver treino repetido, mas o status final não muda.

## d) Requisitos arquiteturalmente significativos

1. **RNF02** (aceitar treino com ML fora): impôs RabbitMQ, filas duráveis, outbox e worker separado da API.
2. **RNF03** (dados pessoais e acesso dos agentes): impôs ferramentas controladas por escopo, autorização com expiração, auditoria e envio ao LLM sem nome e e-mail.
3. **RNF04** (evolução independente da IA): impôs serviços de IA separados, contratos REST e portas/adaptadores.

## e) ADR-001 — Arquitetura híbrida

- **Status:** aceito.
- **Contexto:** equipe reduzida, crescimento previsto, componentes de IA com tecnologia e ritmo de mudança diferentes.
- **Decisão:** monólito modular para o negócio, serviços separados para ML e IA, gateway na entrada, RabbitMQ para treinamento.
- **Justificativa:** isola o que muda e escala de forma diferente sem o custo de microsserviços completos.
- **Consequências:** módulos do core são implantados juntos e dividem um banco; há mais contêineres e comunicação em rede do que em um monólito; consistência eventual no status do treinamento.

## Limitações

- Dados de treinamento **sintéticos**: a acurácia não representa competência real.
- Modo LOCAL não é um LLM; a busca lexical não entende sinônimos.
- Sem login de usuários: a chave de API é fixa e visível no JavaScript. Quem a tem pode autorizar o agente para qualquer colaborador.
- Autorizações, auditoria e índice vetorial ficam em memória e se perdem ao reiniciar o ia-service.
- Sem HTTPS, migrações de banco (usa `ddl-auto`), paginação ou observabilidade.
- Senhas de desenvolvimento no Compose.
- Um treinamento que derrube o worker é reentregue sem limite de tentativas.

## Considerações finais

Evoluções possíveis: login com OAuth2/JWT, Flyway, pgvector e embeddings semânticos, persistência da auditoria, métricas e tracing, CI com testes e build das imagens.
