# Harness: como uma nova feature passa pelos hooks

Este documento mostra, na ordem em que acontecem, **quando cada hook é chamado**, **o que ele executa** e **o que ele injeta de volta no contexto do agente**. O comportamento descrito é o que o código de `.agents/hooks/` faz hoje.

## Estrutura

```
.agents/
  hooks/       scripts chamados pelos eventos do Devin CLI
  rules/       architecture, code-style, security, observability, payments
  skills/      spec-driven-build (SDD: SPEC -> aprovação humana -> tasks)
  scripts/     agent-check.sh (o mesmo comando do CI e do hook Stop)
  config.json  modo (observe, gates, enforce) e limites
  .runtime/    telemetria e contadores de bloqueio (ignorado pelo git)
.devin/
  hooks.v1.json  liga os eventos aos scripts de .agents/hooks
```

O `hooks.v1.json` fica em `.devin/` porque é onde o Devin CLI procura a configuração de hooks do projeto. Todo o resto do harness mora em `.agents/`.

## Fluxo de uma nova feature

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

## O que cada evento executa e injeta

| Evento | Executa | Injeta no contexto do agente | Pode bloquear? | Ativo em |
|---|---|---|---|---|
| `SessionStart` | `telemetry.py`, `session_start.py` | Modo, branch, arquivos alterados, specs e a lista de rules | Não | todos os modos |
| `UserPromptSubmit` | `telemetry.py` | Nada | Não | todos |
| `PreToolUse` | `telemetry.py`, `pre_tool_guard.py` | Nada | Sim, com `exit 2` | `enforce` |
| `PostToolUse` | `telemetry.py`, `post_edit_check.py` | Achados dos 18 sensores (até 15 linhas) | Não | todos |
| `PostCompaction` | `telemetry.py` | Nada | Não | todos |
| `Stop` | `telemetry.py`, `stop_gate.py` | O motivo do bloqueio (teste faltando ou saída do build) | Sim, com `decision: block` | `gates`, `enforce` |
| `SessionEnd` | `telemetry.py` | Nada | Não | todos |

A telemetria roda em todos os eventos, em todos os modos, e grava em `.agents/.runtime/telemetry.jsonl`.

## Do mais rápido ao mais lento

Cada regra é pega no ponto mais barato possível. O que escapa de uma camada cai na seguinte.

```mermaid
flowchart LR
    E["Edição<br/>PostToolUse<br/>sensores em Python, sem Maven"] --> S["Fim do turno<br/>Stop<br/>mvn test + ArchUnit"]
    S --> C["Pull request<br/>CI<br/>o mesmo mvn test"]
    C --> V["Revisão humana<br/>o que não é mecânico"]
```

## Modos (`.agents/config.json`)

| Modo | O que liga | Para quem |
|---|---|---|
| `observe` (padrão) | Telemetria, contexto no `SessionStart`, feedback pós-edição | Começar sem atrito e descobrir o contrato real dos hooks |
| `gates` | `observe` + gate de `Stop` (teste obrigatório e `mvn test`) | Quando o time confia nos sensores |
| `enforce` | `gates` + bloqueios no `PreToolUse` (e gate de SDD, se `sdd_gate` for `block`) | Para o que é crítico: schema, credenciais, CI, comandos destrutivos |

## Limites conhecidos

- `PostCompaction` hoje só registra telemetria. Reinjetar a SPEC e as rules depois de uma compactação exigiria um marcador lido no próximo `UserPromptSubmit`.
- O gate de SDD só confere se existe `specs/*/SPEC.md` com `status: approved`; ele não avalia a qualidade da SPEC. A qualidade vem da skill `spec-driven-build` (checklist da Fase 2) e da revisão humana.
- A aprovação só é protegida contra o agente no modo `enforce` (`block_self_approval`). Nos outros modos, a skill apenas instrui o agente a nunca escrever `status: approved`.
- Os nomes dos campos de `tool_input`, o diretório de execução e a unidade do `timeout` no Devin CLI ainda precisam ser confirmados pela telemetria (`log_raw`).
