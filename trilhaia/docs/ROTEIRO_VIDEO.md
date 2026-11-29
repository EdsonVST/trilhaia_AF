# Roteiro do vídeo (20 minutos, 3 pessoas)

P1 = Tech Lead (RF01, RF05) · P2 = RF02, RNF02 · P3 = RF03, RF04

**Câmera aberta para os três durante toda a gravação** (câmera fechada = zero). Publicar no YouTube como **não listado**.

## Antes de gravar

- [ ] `docker compose up --build` já executado, tudo no ar (não esperem build no vídeo)
- [ ] Abas abertas: aplicação, README no GitHub, RabbitMQ, lista de PRs, IDE
- [ ] Um terminal na pasta do projeto
- [ ] Nomes, RAs e data preenchidos aqui e no README
- [ ] Ensaio cronometrado

| Tempo | Item | Quem |
|---|---|---|
| 0:00–1:00 | a) Apresentação | Todos |
| 1:00–2:15 | b) Problema e requisitos | P1 |
| 2:15–3:30 | c) C4 contexto e contêineres | P1 |
| 3:30–4:15 | c) C4 componentes do core | P2 |
| 4:15–5:00 | c) C4 componentes da IA | P3 |
| 5:00–7:30 | d) RF01 e RF05 | P1 |
| 7:30–10:15 | d) RF02 e RNF02 | P2 |
| 10:15–14:15 | d) RF03 e RF04 | P3 |
| 14:15–15:30 | e) Microsserviços e gateway | P1 |
| 15:30–16:45 | f) Arquitetura hexagonal | P2 |
| 16:45–18:15 | g) Síncrono e assíncrono | P2 |
| 18:15–19:15 | h) Limitações | P3 |
| 19:15–20:00 | i) Considerações finais | Todos |

## a) Apresentação (0:00)

Cada um: "Sou [nome completo], RA [número], fiquei com [requisitos]."
P1: "Nosso projeto é o **TrilhaIA**. Hoje é [data]."

## b) Problema e requisitos (1:00) — P1

"Uma empresa de educação corporativa quer apoiar a formação de profissionais: avaliar competências, recomendar cursos e acompanhar a evolução. A equipe técnica é pequena, mas há previsão de crescimento. Implementamos seis requisitos, dois por pessoa." Mostrar a tabela do README e citar a divisão.

## c) Arquitetura C4 direto no README

**P1 (2:15)** — Contexto: quem usa e o LLM opcional. Contêineres: seguir uma requisição do front ao gateway e aos serviços; apontar banco, RabbitMQ, volume do modelo e o limite do Compose. "Escolhemos um híbrido: negócio em monólito modular e IA em serviços separados." Citar o ADR.

**P2 (3:30)** — Componentes do core: entradas, casos de uso, portas e adaptadores. Mostrar o diagrama de estados.

**P3 (4:15)** — Componentes do ia-service: recomendação e agente, e que o agente só acessa dados por `FerramentasAgente`.

## d) Serviços, módulos e código

Para cada um: mostrar o PR no GitHub, o código e a demonstração.

### P1 (5:00)

- Código: `Colaborador` (validação no domínio), `CadastroService`, `CadastroRepositorio` e `CadastroRepositorioJpa`.
- Demo: cadastrar colaborador; tentar e-mail repetido.
- Código RF05: `StatusTreinamento.podeIrPara`, `StatusListener`, `AcompanharTreinamentoService`.
- Demo: solicitar treino e acompanhar os status até `CONCLUIDO`.
- Frase-chave: "O status só avança, então mensagem repetida ou atrasada não estraga o resultado."

### P2 (7:30)

- Código RF02: `modelo.py` (dados sintéticos, regressão logística), `app.py`, `ClassificadorHttp` (timeouts).
- Demo: classificar perfil iniciante e avançado; mostrar a evolução.
- Código RNF02: `SolicitarTreinamentoService`, `PublicadorRabbit` (confirmação), `worker.py` (ack, DLQ).
- Demo: `docker compose stop ml-service ml-worker`, solicitar, mostrar a fila no RabbitMQ, `docker compose start ml-service ml-worker`.
- Frase-chave: "Aceitar o pedido depende só do nosso banco, não do serviço de ML."

### P3 (10:15)

- Código RF03: documentos em `resources/documentos`, `BaseConhecimentoVetorial`, `EmbeddingLocal`, `RecomendacaoService`, `RedatorLlm`.
- Demo: recomendar, mostrar fontes; mudar a pergunta.
- Código RF04: `Escopo`, `AutorizacaoService`, `FerramentasAgente`, `FerramentasSpringAi` (`@Tool`), `AgenteLlm`.
- Demo: sem permissão de registro (NEGADO) e depois com permissão.
- Frase-chave: "O modelo não escolhe o colaborador nem as permissões; quem decide é o código."
- **Dizer em qual modo está** (LOCAL ou LLM). No LOCAL não há LLM: é uma sequência fixa de ferramentas.

## e) Microsserviços e gateway (14:15) — P1

Mostrar `docker-compose.yml` e as rotas em `gateway/application.yml`. Demo: chamada sem chave retorna 401. Explicar entrada única, autenticação e correlação centralizadas, e deploy independente. Ser transparente: o core é um monólito modular por decisão (equipe pequena).

## f) Hexagonal (15:30) — P2

Abrir os pacotes `domain`, `application`, `adapter`. Mostrar que `ClassificacaoService` não importa Spring, a porta `ClassificadorCompetencia`, o adaptador `ClassificadorHttp` e a ligação em `UseCasesConfig`. Benefício: trocar a tecnologia sem mexer na regra, e testar sem infraestrutura.

## g) Comunicações (16:45) — P2

Usar a tabela do README. REST quando o usuário precisa da resposta agora (cadastro, classificação, recomendação). RabbitMQ no treinamento: demorado, precisa sobreviver à queda do ML. Citar timeout, fila durável, DLQ, outbox e consistência eventual.

## h) Limitações (18:15) — P3

Dados sintéticos; modo local sem LLM e busca lexical; sem login (chave fixa no front); autorizações em memória; sem HTTPS, migrações e observabilidade. Informar o p95 medido no teste de carga: **[executar `docker compose exec ml-service python carga.py` e informar o resultado]**.

## i) Considerações finais (19:15) — Todos

- P1: o que a arquitetura híbrida trouxe.
- P2: aprendizado sobre mensageria e resiliência.
- P3: próximos passos (login, embeddings semânticos, pgvector) e agradecimento.
