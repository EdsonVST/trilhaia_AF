# Como testar cada parte

## 0. Subir

```bash
docker compose up --build
```

O primeiro build baixa dependências e demora vários minutos. Em outro terminal:

```bash
docker compose ps -a
```

Todos devem estar `running`/`healthy`. Abra http://localhost:3000. Se aparecer "Aguardando os serviços", espere um pouco.

Se algo falhar: `docker compose logs core-service` (troque pelo serviço). Para zerar os dados: `docker compose down -v`.

Os comandos `curl` abaixo são para Git Bash, Linux ou macOS. No PowerShell, teste pela tela.

```bash
H='-H X-API-Key:facens-demo -H Content-Type:application/json'
API=http://localhost:8080/api
```

## 1. Gateway

```bash
curl -i $API/cursos                      # esperado: 401
curl -i $H $API/cursos                   # esperado: 200, com X-Correlation-Id
```

## 2. RF01 — Cadastro e consulta (Integrante 1)

Tela **Colaboradores**: cadastre alguém e veja na tabela e no seletor. Tela **Cursos**: cadastre um curso.

Casos de erro: repetir o mesmo e-mail mostra "E-mail já cadastrado".

```bash
curl $H $API/colaboradores
curl $H -d '{"nome":"Carla","email":"carla@empresa.com","cargo":"QA","interesses":["qualidade"]}' $API/colaboradores
```

## 3. RF02 — Classificação com ML (Integrante 2)

Tela **Classificação**: selecione um colaborador.

| Entrada (nota, anos, cursos, horas) | Esperado |
|---|---|
| 1, 0, 0, 0 | INICIANTE |
| 10, 15, 20, 40 | AVANCADO |

A tabela **Evolução** acumula o histórico. Nota 11 deve ser recusada.

```bash
curl $H -d '{"notaAvaliacao":7,"anosExperiencia":3,"cursosConcluidos":5,"horasEstudoMes":10}' $API/classificacoes
```

Isolamento de falha:

```bash
docker compose stop ml-service
# Classificar -> "Serviço de ML indisponível"; cadastro e consulta continuam funcionando
docker compose start ml-service
```

## 4. RNF02 — Treinamento com ML fora (Integrante 2)

```bash
docker compose stop ml-service ml-worker
```

Na tela **Treinamentos**, solicite um treino: deve ser aceito e ficar `ENFILEIRADO`. No RabbitMQ (http://localhost:15672, `trilhaia`/`trilhaia`), a fila `ml.treinamento` mostra 1 mensagem.

```bash
docker compose start ml-service ml-worker
```

O status passa para `PROCESSANDO` e depois `CONCLUIDO`.

Com o RabbitMQ fora:

```bash
docker compose stop rabbitmq
# solicite: fica PENDENTE
docker compose start rabbitmq
# em até cerca de 1 minuto, segue o fluxo
```

## 5. RF05 — Acompanhamento (Integrante 1)

Solicite um treino e observe `ENFILEIRADO → PROCESSANDO → CONCLUIDO` (cerca de 8 s), com acurácia, e a versão do modelo mudando no topo.

```bash
curl $H -d '{"amostras":3000}' $API/treinamentos     # 202, copie o id
curl $H $API/treinamentos/ID                          # campo historico mostra cada etapa
```

Amostras = 10 deve retornar 400.

## 6. RF03 — Recomendação com RAG (Integrante 3)

Tela **Recomendação**, com um colaborador já classificado. Confira: nível, até 3 cursos do catálogo, justificativa, modo (`LOCAL` ou `LLM`) e **fontes recuperadas** com o nome do documento.

Mude a pergunta (ex.: "LGPD e dados pessoais") e veja as fontes mudarem. Para provar que o documento é usado, edite um arquivo em `ia-service/src/main/resources/documentos/` e suba de novo.

## 7. RF04 — Agente com autorização (Integrante 3)

Tela **Agente**:

1. Sem marcar **Registrar plano**: a auditoria mostra `registrarPlano: NEGADO` (modo LOCAL) e nenhum plano aparece.
2. Marcando: o plano aparece em **Planos registrados**.
3. Desmarcando **Ler meu perfil**: a auditoria mostra a negação.

No modo LLM, o modelo decide quais ferramentas chamar, então a auditoria pode variar. A trava de permissão é a mesma.

Autorização revogada (troque pelo id de um colaborador):

```bash
curl $H -d '{"colaboradorId":"ID_COLAB","escopos":["LER_PERFIL"]}' $API/ia/autorizacoes
curl $H -X DELETE $API/ia/autorizacoes/ID_AUT
curl -i $H -d '{"autorizacaoId":"ID_AUT"}' $API/ia/orientacoes     # esperado: 403
```

## 8. RNF01 — Carga

```bash
docker compose exec ml-service python carga.py
```

Mostra mediana, p95 e erros com 300 usuários simultâneos. Rode duas vezes (a primeira aquece a JVM). Anotem o número obtido; se não atender, digam isso no vídeo como limitação.

## 9. Testes automatizados

- Java: `TreinamentoTest` roda durante o build do core-service.
- Python:

```bash
docker compose exec ml-service sh -c "pip install -q pytest && MODELO_PATH=/tmp/m.joblib python -m pytest -q test_modelo.py"
```

### Resultado local já validado

- Java: `TreinamentoTest` — 3 testes executados, 0 falhas.
- Python: `test_modelo.py` — 2 testes executados, 0 falhas.
- Gateway e ia-service: compilados com sucesso por Maven nesta sessão.
- RNF01: ainda exige a execução real do script dentro do Compose para medir p95, mediana e erros com 300 usuários simultâneos.
