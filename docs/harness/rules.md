# Rules

As rules ficam em [`.agents/rules/`](../../.agents/rules) e são o que o agente lê antes de agir. Este resumo mostra o essencial de cada uma. O texto completo, os exemplos e a dívida conhecida estão nos arquivos.

Cada rule termina com uma tabela "Como é verificada", que separa o que é automático (sensor, teste ArchUnit ou hook) do que depende de revisão de PR.

| Rule | Quando ler | Essência |
|---|---|---|
| [`architecture.md`](../../.agents/rules/architecture.md) | Criar classe, porta, adapter, endpoint ou mexer em dependência | Convenção do repo (porta `input` lê do banco, `output` escreve), tabela "onde colocar cada coisa", domínio puro, controller fino, DTO sem modelo de domínio, mapeamento explícito, `@Transactional` só em adapter |
| [`code-style.md`](../../.agents/rules/code-style.md) | Escrever ou revisar código e testes | Código em inglês, `record` para DTO e value object, `BigDecimal` para dinheiro, `Clock` em vez de `now()`, Lombok com critério, injeção por construtor, exceção de negócio específica, convenção de testes |
| [`security.md`](../../.agents/rules/security.md) | Endpoint, DTO, consulta, configuração, segredo ou dado pessoal | Validação de entrada, campos que só o servidor define, nenhum segredo no repo, chave PIX não vai para log, consulta parametrizada, CORS e Actuator restritos |
| [`observability.md`](../../.agents/rules/observability.md) | Log, métrica, tratamento de erro, Actuator | Placeholders no log, níveis por tipo de erro (4xx `warn`, 5xx `error` com a exceção), `traceId`, métricas com tag de baixa cardinalidade, health e Actuator explícitos |
| [`payments.md`](../../.agents/rules/payments.md) | Valor, limite, status ou schema de pagamento | `BigDecimal` e `DECIMAL(10, 2)`, limites vêm de `Frequency`, contrato de erro `{"errors": [...]}` com 422 e 404, `init.sql` como fonte da verdade |

## As seis regras que não se negociam

Estão no [`AGENTS.md`](../../AGENTS.md) e são as que o agente sempre vê:

1. `domain/` não importa Spring, Jakarta nem `adapter`/`infrastructure`.
2. Dinheiro é sempre `BigDecimal`. Nunca `double`/`float`.
3. Nunca logar chave PIX nem o objeto `Payment` inteiro. Logue só o `id`.
4. `id`, `status` e `processedAt` nunca vêm do cliente em endpoint novo.
5. Schema: `containers/mysql/init.sql` é a fonte da verdade.
6. Mudou regra de negócio em `domain/`? Crie ou atualize o teste.

## O que é automático e o que depende de revisão

| Tipo de regra | Como é verificada | Exemplos |
|---|---|---|
| Estrutural | `ArchitectureTest` (roda no `mvn test`, no `Stop` e no CI) | Domínio sem framework, REST sem acesso a persistência, sem injeção por campo |
| Padrão de texto | Sensores do `PostToolUse`, na hora da edição | Concatenação em log, chave PIX em log, `ddl.auto` destrutivo, senha literal |
| Proteção de arquivo ou comando | `pre_tool_guard` (modo `enforce`) | `init.sql`, `application*.yml`, workflows, `git push --force` |
| Processo | Gate de `Stop` | Mudou `domain/` sem teste novo |
| Julgamento | Revisão de PR | Campos do servidor no DTO, autenticação, nível de log certo, métricas sem tag de alta cardinalidade, nomes e formatação |

O que depende de revisão está dito de forma explícita em cada rule, para ninguém supor que há uma verificação que não existe.
