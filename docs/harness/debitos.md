# Achados e dívidas

O que o harness encontrou no código do Digibank quando entrou, sem corrigir nada. As fontes são os sensores (`python3 .agents/hooks/post_edit_check.py --sweep`), a leitura do código e o resultado do CI.

A coluna de prioridade é uma sugestão, não uma decisão: ajuste ao uso real do projeto. Por exemplo, "sem autenticação" pesa muito mais se a API sai do ambiente local.

## 1. Achados dos sensores (10 ocorrências)

| Local | Sensor | Problema | Correção sugerida | Prioridade |
|---|---|---|---|---|
| `adapter/output/mysql/MySQLOutput.java:21` | `log-whole-payment` | Loga o `Payment` inteiro. O `@Data` faz o `toString()` expor a chave PIX | `log.info("Save Transaction id={}", payment.getId())` | Alta |
| `application.yml:8` | `ddl-auto` | `ddl.auto: create` recria o schema a cada start, e o schema já vem do `init.sql` | `none` (ou `validate`) e deixar o `init.sql` como fonte da verdade | Alta se esse arquivo for usado fora de um banco local descartável |
| `application.yml:5` | `hardcoded-secret` | Senha em texto literal | `${DB_PASSWORD}` lido do ambiente | Média |
| `adapter/input/rest/PaymentController.java:54` e `:61` | `log-concat` | Concatena o `paymentId` vindo do request no log (log injection) | `log.info("find payment by id {}", paymentId)` | Média |
| `adapter/input/rest/dto/SuccessResponse.java:4` | `dto-imports-domain` | A resposta da API expõe o modelo de domínio `Payment` | Criar um DTO de resposta e mapear explicitamente | Média |
| `adapter/input/rest/PaymentControllerAdvice.java:33`, `:45` e `:57` | `log-error-message-only` | Erro 4xx logado com `log.error(...)`, sem contexto | `log.warn` para 4xx. O handler do 500 já está correto | Baixa |
| `application.yml:9` | `show-sql` | `show-sql: true` imprime SQL e dados no log | Deixar `true` só em um perfil local | Baixa |

## 2. Achados por leitura de código (sem sensor)

Estes pontos não são pegos automaticamente. Os de segurança já estão registrados como dívida em [`security.md`](../../.agents/rules/security.md) e os de pagamento em [`payments.md`](../../.agents/rules/payments.md).

| Achado | Onde | Risco | Correção sugerida | Prioridade |
|---|---|---|---|---|
| O cliente define `id`, `status` e `processedAt` | `PaymentDto` aceita os campos e `ObjectMapper.convertValue` os copia em `PaymentController.create` | Um `POST` com `id` existente chega ao `save()` e pode sobrescrever um pagamento | DTO de entrada sem esses campos e mapeamento explícito | Alta |
| Objetos aninhados opcionais no DTO | `paymentRecurrence` e `paymentDestination` sem `@NotNull`/`@Valid`; os serviços chamam `.getPaymentRecurrence().finalDate()` direto | Um `null` vira NPE e o cliente recebe 500 em vez de 422 | `@NotNull` + `@Valid` nos dois campos | Média |
| `typePixKey` é `String` no DTO | `PaymentDestinationDto` | Um valor inválido provavelmente vira 500 em vez de 422 (não testado) | Tipar como `PixType` no DTO | Média |
| Sem autenticação | Não há Spring Security. `GET /payment` lista tudo, com a chave PIX, e `DELETE /payment/{id}` não tem autorização | Qualquer chamador lê e apaga qualquer pagamento | Spring Security com negar por padrão; listagem paginada | Alta se a API sair do ambiente local |
| `POST /payment` não é idempotente | `PaymentController.create` | Repetir a chamada duplica o pagamento | Header `Idempotency-Key` | Média |
| Sem controle de concorrência | `PaymentEntity` sem `@Version` | Escritas simultâneas no mesmo registro se sobrescrevem | `@Version` e tratar o conflito | Média |
| Valor sem piso | `PaymentDto.value` só tem `@NotNull`; `SchedulingService` só confere o teto | Valor zero ou negativo é aceito | `@Positive` no DTO | Média |
| Só `EVP` é validado | `PixService` | `CPF`, `EMAIL` e `PHONE` entram sem validação de formato | Validar cada `PixType` | Média |
| O status `EFETUADO` é praticamente inalcançável | `StatusService` compara `LocalDateTime.now().equals(createdAt)` | Só é verdadeiro se os dois instantes forem idênticos; uma data apenas passada cai na exceção. Nenhum teste cobre esse ramo (`StatusServiceTest` só tem data futura e data passada) | Definir a regra para "agora" (por exemplo, tolerância) e cobrir com teste, usando `Clock` | Média, confirmar com teste |
| `createdAt` vem do cliente e decide o status | `PaymentDto` | O cliente controla quando o pagamento conta como agendado ou efetuado | O servidor define o instante | Média |
| Cobertura de testes baixa | 10 testes, todos nas validações de `domain/service/validations` | `PaymentService`, controllers e adapters não têm teste | O gate de `Stop` já exige teste ao alterar `domain/`; priorizar `PaymentService` e o controller | Média |
| Ciclo `adapter ↔ infrastructure` | `infrastructure/utils/ConvertPayment` depende de `adapter/entity` e é usado por `adapter/*` | Acoplamento entre camadas | Mover o mapper para `adapter` | Baixa |
| Driver e imagem desatualizados | `mysql:mysql-connector-java` foi relocado para `com.mysql:mysql-connector-j`; a imagem `mysql:5.7` do compose saiu de suporte em outubro de 2023 | Sem correções de segurança | Migrar o artefato e a imagem | Baixa |
| Actions antigas no CI | `actions/checkout@v2` e `actions/setup-java@v2` | Versões antigas | Atualizar | Baixa |

## 3. Pendências do próprio harness

| Pendência | Por que importa |
|---|---|
| Commitar `app/src/test/resources/archunit_store` | Sem ele o `freeze()` recria a linha de base a cada execução limpa, e as duas regras congeladas nunca falham |
| Confirmar o contrato do Devin CLI pela telemetria | Nomes dos campos de `tool_input`, diretório de execução, unidade do `timeout` e onde aparece a mensagem do `exit 2` |
| Reinjetar contexto após `PostCompaction` | Depois de uma compactação o agente pode perder as rules e a SPEC |
| Spotless ou Checkstyle | Formatação e nomes só são verificados em revisão |
| Validar a skill `spec-driven-build` com uma feature real | A skill foi escrita a partir do post de SDD e ainda não rodou no Devin CLI; os nomes dos campos do frontmatter e a leitura dos templates seguem a doc, mas falta confirmar na prática |

## Ordem de ataque sugerida

1. **Entrada da API**: DTO de entrada sem `id`/`status`/`processedAt`, `@NotNull` + `@Valid` nos objetos aninhados, `PixType` tipado e `@Positive` no valor, com testes. É o que mais reduz risco por esforço.
2. **Logs e dado pessoal**: tirar a chave PIX do log, placeholders e níveis corretos. Os sensores já apontam cada linha.
3. **Configuração**: senha por variável de ambiente, `ddl.auto` e `show-sql` fora do perfil padrão.
4. **Harness**: commitar o `archunit_store` e rodar uma sessão em `observe` para confirmar o contrato do Devin.
5. **Pagamentos**: idempotência, `@Version` e a regra do status `EFETUADO`.
