# Observability

Hoje: `@Slf4j` com mensagem livre, Actuator no classpath sem configuração, sem id de correlação, sem métrica de negócio e `show-sql: true` no `application.yml`.

## Logs

- Logger é `@Slf4j`. Mensagem com **placeholders** `{}`, nunca concatenação.
- Níveis:

| Nível | Quando | Exemplo |
|---|---|---|
| `INFO` | Evento de negócio relevante, com o id | `log.info("payment created id={}", id)` |
| `WARN` | Erro do cliente (4xx), **sem** stacktrace | `log.warn("invalid scheduling: {}", ex.getMessage())` |
| `ERROR` | Falha inesperada (5xx), com a exceção como último argumento | `log.error("unexpected error processing payment {}", id, ex)` |
| `DEBUG` | Detalhe técnico, desligado em produção | |

- Ruim: `log.info("find payment by id " + paymentId)` (concatena dado do request).
  Bom: `log.info("find payment by id {}", paymentId)`.
- Ruim: `log.error(ex.getMessage())` (perde o stacktrace e usa o nível errado para 4xx).
- Um evento, uma linha. Não logar payload inteiro, nem em loop quente.
- **Nunca** logar chave PIX, CPF, e-mail, telefone, senha, token nem o objeto `Payment` inteiro: logue o `id`.
- Cada erro é logado **uma vez**, no ponto em que se decide a resposta (`PaymentControllerAdvice`). Não logar e relançar.
- `show-sql: true` e `logging.level.org.hibernate.SQL` só no perfil local.

## Correlação

- Toda requisição deve carregar um `traceId` no log. Com Micrometer Tracing no classpath, o Spring Boot 3.2 inclui `traceId`/`spanId` no padrão de log (confirme ao adicionar a dependência).
- Ao propagar para chamadas externas, repasse o id de correlação.

## Métricas (Micrometer)

- Contador de negócio com tag de **baixa cardinalidade**: `payments.processed{status}`, `payments.rejected{reason}`; timer `payments.process.duration`.
- **Nunca** usar `id`, chave PIX, valor ou data como tag.
- O domínio não importa Micrometer. Métrica é registrada no adapter ou atrás de uma porta de saída (`PaymentMetrics`).

## Health e Actuator

- `management.endpoints.web.exposure.include` explícito: `health` e `info` (e `prometheus` se o time coletar). Nunca `*`.
- `management.endpoint.health.probes.enabled=true` para separar liveness de readiness; o banco entra no readiness.
- `show-details` nunca `always`.

## Como cada regra é verificada

| Regra | Verificação |
|---|---|
| Concatenação no log | Sensor `log-concat` |
| `log.error(ex.getMessage())` | Sensor `log-error-message-only` |
| Dado pessoal em log | Sensores `log-pix-key`, `log-whole-payment` |
| `System.out` / `printStackTrace` | `ArchitectureTest` + sensor `stdout` |
| `show-sql: true` | Sensor `show-sql` |
| Actuator com `*` ou `always` | Sensores `actuator-exposure`, `actuator-details` |
| Nível certo, `traceId`, métricas sem tag de alta cardinalidade | Revisão de PR |

## Dívida conhecida

- `PaymentControllerAdvice` loga erros 4xx com `log.error(...)`; o certo é `warn`. Só o handler do 500 já usa o formato correto (`log.error("...", ex)`).
- `PaymentController` concatena o `paymentId` nos logs de `find` e `delete`.
- `MySQLOutput` loga o `Payment` inteiro (expõe a chave PIX).
- `application.yml` tem `show-sql: true` e nenhuma configuração de Actuator.
