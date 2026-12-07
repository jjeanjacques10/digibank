# Hooks do harness

Os eventos do Devin CLI são ligados aos scripts em [`.devin/hooks.v1.json`](../../.devin/hooks.v1.json). Os scripts ficam em [`.agents/hooks/`](../../.agents/hooks) e usam só a biblioteca padrão do Python. A referência operacional, com os modos, é o [`.agents/README.md`](../../.agents/README.md).

## Ciclo de uma feature

O diagrama mostra, na ordem em que acontecem, quando cada hook é chamado, o que ele executa e o que devolve ao contexto do agente. É o mesmo de `.agents/README.md`: ao mudar um, atualize o outro.

```mermaid
sequenceDiagram
    autonumber
    actor Dev as Dev
    participant A as Agente
    participant H as Hooks (.agents/hooks)
    participant R as Repo e Maven
    participant CI as CI do GitHub

    rect rgb(235, 245, 255)
    Note over Dev,R: 1. Abertura da sessão
    Dev->>A: abre a sessão
    A->>H: SessionStart
    H-->>A: injeta contexto (modo, branch, specs, aponta AGENTS.md e rules)
    A->>R: lê AGENTS.md e a rule da tarefa
    end

    rect rgb(240, 248, 240)
    Note over Dev,R: 2. Pedido da feature
    Dev->>A: descreve a feature
    A->>H: UserPromptSubmit
    Note right of H: só telemetria, nada é injetado
    end

    rect rgb(255, 248, 235)
    Note over Dev,R: 3. Spec primeiro (skill spec-driven-build, gate opcional com sdd_gate=block no enforce)
    A->>Dev: Fase 0: perguntas de contexto
    A->>R: Fase 1 e 2: escreve specs/feature/SPEC.md com status draft e se autovalida
    Dev->>R: revisa e muda para status approved (o agente não pode, no enforce)
    A->>R: Fase 3 e 4: gera tasks/TASK-N e o mapa de execução
    end

    Note over A,R: 4. Implementação: repete a cada ferramenta usada
    loop edição de arquivo ou comando de shell
        A->>H: PreToolUse
        alt modo enforce e a ação viola uma regra
            H--xA: exit 2 bloqueia (arquivo protegido, comando perigoso, sem SPEC aprovada)
        else ação permitida
            H-->>A: segue
            A->>R: executa a ferramenta
            A->>H: PostToolUse
            H-->>A: injeta os achados dos sensores (só se houver)
        end
    end

    opt o contexto foi compactado
        A->>H: PostCompaction
        Note right of H: só telemetria, ainda não reinjeta contexto
    end

    rect rgb(255, 240, 240)
    Note over A,R: 5. Fim do turno (modos gates e enforce)
    A->>H: Stop
    H->>R: git status
    alt mudou algo em src/main
        H->>R: domain mudou sem teste novo?
        H->>R: sh app/mvnw test (testes + ArchitectureTest)
        alt faltou teste ou o build falhou
            H-->>A: decision block com o motivo (máx. 2 por sessão)
            Note over A,H: o agente corrige e volta ao passo 4
        else tudo certo
            H-->>A: libera
        end
    else nada em src/main
        H-->>A: libera
    end
    end

    A->>H: SessionEnd
    Note right of H: só telemetria
    A->>R: commit e PR
    R->>CI: pull_request
    CI->>CI: mvn test (o mesmo comando do hook Stop)
```

## Eventos e scripts

Todo evento também chama `telemetry.py` antes do script próprio (timeout 5).

| Evento | Matcher | Script (timeout) | Injeta no contexto | Pode bloquear | Ativo em |
|---|---|---|---|---|---|
| `SessionStart` | `(vazio)` | `session_start.py` (timeout 10) | Modo, branch, nº de arquivos alterados, specs, rules e comando de validação | Não | todos |
| `UserPromptSubmit` | `(vazio)` | — | Nada | Não | todos |
| `PreToolUse` | `.*` | `pre_tool_guard.py` (timeout 5) | Nada | Sim, com `exit 2` | `enforce` |
| `PostToolUse` | `.*` | `post_edit_check.py` (timeout 5) | Achados dos sensores (até 15 linhas) | Não | todos |
| `PostCompaction` | `(vazio)` | — | Nada | Não | todos |
| `Stop` | `(vazio)` | `stop_gate.py` (timeout 120) | O motivo do bloqueio (teste faltando ou saída do build) | Sim, com `decision: block` | `gates` e `enforce` |
| `SessionEnd` | `(vazio)` | — | Nada | Não | todos |

O `matcher` é uma regex aplicada ao nome da ferramenta. `.*` casa todas; para eventos sem ferramenta ele fica vazio.

## O que cada script faz

### `telemetry.py`

Grava uma linha JSON por evento em `.agents/.runtime/telemetry.jsonl` (ignorado pelo git), com `ts`, `event`, `session_id`, `prompt_id`, `tool_name` e os nomes dos campos de `tool_input`. Com `telemetry.log_raw: true` grava também o payload bruto, com strings cortadas em 500 caracteres. Nunca bloqueia e nunca falha.

### `session_start.py`

Injeta, via `additionalContext`, o modo do harness, a branch, quantos arquivos estão alterados, as specs existentes em `specs/*/SPEC.md` (com o `status`), um ponteiro para o `AGENTS.md` e as rules, e o comando de validação final.

### `pre_tool_guard.py`

Só age nos modos listados em `pre_tool_guard.enabled_in_modes` (hoje `enforce`). Bloqueia com `exit 2` e escreve o motivo em `stderr`.

**Arquivos protegidos** (regex aplicada ao caminho relativo à raiz do repositório):

| Padrão | Motivo |
|---|---|
| `^containers/mysql/init\.sql$` | Schema é fonte da verdade: peça aprovação humana para alterar. |
| `^app/src/main/resources/application[^/]*\.ya?ml$` | Configuração/credenciais: peça aprovação humana. |
| `^\.github/workflows/` | Pipeline de CI: peça aprovação humana. |
| `(^\|/)\.env` | Arquivo de segredos. |
| `\.(pem\|key\|p12\|jks)$` | Material criptográfico. |

**Comandos perigosos** (regex aplicada ao comando de shell):

| Padrão | Motivo |
|---|---|
| `\brm\s+-[a-zA-Z]*r[a-zA-Z]*f?[a-zA-Z]*\s+(/\|~\|\.\.?(/\|\s\|$))` | rm -r em raiz, home ou diretório do projeto. |
| `\bgit\s+push\b.*(--force\|\s-f(\s\|$))` | push forçado. |
| `\bdocker(-compose\|\s+compose)\b.*\bdown\b.*(-v\|--volumes)` | apaga o volume do MySQL. |
| `(?i)\bdrop\s+(table\|database)\b` | DDL destrutivo. |

**Gate de SDD** (`sdd_gate`, hoje `off`): com `block`, qualquer edição em `app/src/main/` é barrada enquanto não existir um `specs/*/SPEC.md` com a linha `status: approved`.

**Auto-aprovação** (`block_self_approval`, padrão `true`): sem isso o gate de SDD seria trivial de contornar. Em `enforce`, qualquer escrita em `specs/*/SPEC.md` cujo conteúdo novo contenha `status: approved`, e qualquer comando de shell que cite `specs/*/SPEC.md` junto de `status: approved`, é bloqueada. A aprovação é feita pelo desenvolvedor, editando o arquivo. Consequência: reescrever por inteiro (`Write`) uma SPEC já aprovada também é barrado, o que é desejado, porque a spec mudou e precisa de nova aprovação.

### `post_edit_check.py`

Roda sobre o arquivo editado, em todos os modos, sem usar Maven. Devolve até 15 achados no formato `arquivo:linha [sensor] mensagem`. Para ver o que o repositório tem hoje: `python3 .agents/hooks/post_edit_check.py --sweep`.

São 18 sensores (13 em Java e 5 em YAML):

| Sensor | Onde olha | O que diz | Rule de origem |
|---|---|---|---|
| `domain-purity` | `domain/` | domain/ não pode depender de Spring, Jakarta, adapter ou infrastructure. | [architecture](../../.agents/rules/architecture.md) |
| `money-float` | todo `.java` em `src/main` | valor monetário deve ser BigDecimal. | [payments](../../.agents/rules/payments.md) e `AGENTS.md` (regra 2) |
| `log-concat` | todo `.java` em `src/main` | use placeholders ({}) no log; concatenar dado do request abre log injection. | [observability](../../.agents/rules/observability.md) |
| `log-pix-key` | todo `.java` em `src/main` | chave PIX é dado pessoal: não logar. | [security](../../.agents/rules/security.md), [observability](../../.agents/rules/observability.md) |
| `log-whole-payment` | todo `.java` em `src/main` | Payment tem @Data e o toString() expõe a chave PIX: logue só o id. | [observability](../../.agents/rules/observability.md), [payments](../../.agents/rules/payments.md) |
| `log-error-message-only` | todo `.java` em `src/main` | perde o stacktrace e usa o nível errado para 4xx: 4xx = log.warn; 5xx = log.error("msg {}", id, ex). | [observability](../../.agents/rules/observability.md) |
| `stdout` | todo `.java` em `src/main` | use o logger (@Slf4j) em vez de stdout/printStackTrace. | [code-style](../../.agents/rules/code-style.md), [observability](../../.agents/rules/observability.md) |
| `field-injection` | todo `.java` em `src/main` | use injeção por construtor (@RequiredArgsConstructor), nunca @Autowired. | [code-style](../../.agents/rules/code-style.md) |
| `sql-concat` | todo `.java` em `src/main` | não concatene string em consulta: use parâmetro nomeado (:nome). | [security](../../.agents/rules/security.md) |
| `cors-wildcard` | todo `.java` em `src/main` | CORS aberto: declare origens explícitas. | [security](../../.agents/rules/security.md) |
| `empty-catch` | todo `.java` em `src/main` | catch vazio engole a exceção: trate, traduza ou relance com a causa. | [code-style](../../.agents/rules/code-style.md) |
| `generic-exception` | todo `.java` em `src/main` | lance uma exceção de negócio específica de domain/exceptions. | [code-style](../../.agents/rules/code-style.md) |
| `dto-imports-domain` | `adapter/input/rest/dto/` | DTO não deve depender do modelo de domínio: o modelo não sai pela API. | [architecture](../../.agents/rules/architecture.md) |
| `ddl-auto` | `application*.yml` | ddl.auto recria/altera o schema a cada start; o schema é init.sql. | [security](../../.agents/rules/security.md) |
| `hardcoded-secret` | `application*.yml` | senha literal no YAML: use variável de ambiente (${DB_PASSWORD}). | [security](../../.agents/rules/security.md) |
| `show-sql` | `application*.yml` | show-sql imprime SQL (e dados) no log: só no perfil local. | [observability](../../.agents/rules/observability.md) |
| `actuator-exposure` | `application*.yml` | Actuator expondo todos os endpoints: liste só health/info. | [security](../../.agents/rules/security.md), [observability](../../.agents/rules/observability.md) |
| `actuator-details` | `application*.yml` | health com detalhes abertos vaza informação de infraestrutura. | [security](../../.agents/rules/security.md), [observability](../../.agents/rules/observability.md) |

Os sensores são regex linha a linha: pegam o padrão comum e rodam em milissegundos, mas não substituem análise estática.

### `stop_gate.py`

Só age nos modos `gates` e `enforce`. Na ordem:

1. Se o payload traz `stop_hook_active`, libera (evita loop).
2. Se já bloqueou 2 vezes nesta sessão, libera. O humano decide.
3. Se nada mudou em `app/src/main/`, libera.
4. Se mudou algo em `domain/` e nenhum arquivo `.java` de `app/src/test/java/` (fora de `architecture/`) mudou, adiciona o motivo "faltou teste".
5. Roda `bash .agents/scripts/agent-check.sh` (que executa `mvn test`, incluindo o `ArchitectureTest`) com timeout de 110 s. Se falhar por um motivo que não seja de infraestrutura, adiciona as últimas 40 linhas da saída como motivo.
6. Se há motivos, responde `{"decision": "block", "reason": "..."}` e conta o bloqueio.

O gate **não bloqueia** quando o `mvn` falha por infraestrutura (rede, proxy, repositório Maven inacessível) nem quando estoura o timeout, para não prender o agente por um problema que ele não causou. Os sinais tratados como infraestrutura:

- `Non-resolvable parent POM`
- `Could not transfer artifact`
- `Unknown host`
- `Name or service not known`
- `UnknownHostException`
- `Unable to tunnel through proxy`
- `Connection refused`
- `Connection timed out`
- `Server returned HTTP response code: 403`
- `Server returned HTTP response code: 407`

## ArchitectureTest

Nove regras ArchUnit em [`ArchitectureTest.java`](../../app/src/test/java/com/jjeanjacques/digibank/architecture/ArchitectureTest.java). Rodam dentro do `mvn test`, então valem para o hook `Stop` e para o CI sem configuração extra.

| Teste | O que garante | Rule |
|---|---|---|
| `domain_has_no_framework_or_adapter_dependencies` | `domain` não depende de Spring, Jakarta, `adapter` nem `infrastructure` | architecture |
| `rest_layer_does_not_touch_persistence` | `adapter.input.rest` não acessa repository, entity nem os adapters MySQL | architecture |
| `controllers_are_not_transactional` | Controllers sem `@Transactional` | architecture |
| `money_is_never_floating_point` | Campos cujo nome contém value, amount, price ou balance não são `double`/`float` | payments |
| `no_field_injection` | Sem `@Autowired` em campo | code-style |
| `no_standard_streams` | Sem `System.out`/`System.err` | code-style, observability |
| `no_java_util_logging` | Sem `java.util.logging` | observability |
| `dto_does_not_depend_on_domain_model` | DTO não depende de `domain.model` (**congelada**) | architecture |
| `no_new_cycles_between_top_level_packages` | Sem ciclos entre `adapter`, `domain` e `infrastructure` (**congelada**) | architecture |

As duas regras congeladas usam `freeze()`: as violações que já existem ficam registradas e só as novas quebram o build. Isso depende de a pasta `app/src/test/resources/archunit_store` estar versionada, o que ainda não aconteceu. Veja [o que ainda não foi verificado](README.md#o-que-ainda-não-foi-verificado).

## Configuração (`.agents/config.json`)

| Chave | Valor atual | Efeito |
|---|---|---|
| `mode` | `observe` | `observe`, `gates` ou `enforce` |
| `telemetry.enabled` | `true` | Liga a gravação da telemetria |
| `telemetry.log_raw` | `true` | Grava o payload bruto, para descobrir o contrato real do Devin |
| `pre_tool_guard.sdd_gate` | `off` | `block` exige SPEC aprovada para editar `app/src/main/` |
| `stop_gate.run_check` | `true` | Roda o `check_command` no `Stop` |
| `stop_gate.check_timeout_seconds` | `110` | Timeout do `mvn test` dentro do gate |
| `stop_gate.require_tests_when_domain_changes` | `true` | Exige teste novo ou alterado quando `domain/` muda |
| `stop_gate.max_blocks_per_session` | `2` | Teto de bloqueios por sessão |

O `timeout` dos comandos em `hooks.v1.json` (5, 10 e 120) ainda precisa ter a unidade confirmada na documentação do Devin CLI. O `check_timeout_seconds` do gate está em segundos e deve ficar abaixo do timeout do hook.
