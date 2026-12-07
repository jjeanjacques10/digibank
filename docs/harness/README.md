# Harness de IA do Digibank

## O que é e por que existe

Um agente de IA não conhece o projeto por padrão. O harness é a camada de engenharia entre o repositório e o agente: ele diz o que fazer antes de agir, impede o que não pode acontecer e devolve feedback depois de cada ação. A ideia segue a fórmula **Agent = Model + Harness**, descrita no post [AI Harness: construindo uma camada de engenharia para agentes de IA](https://jjeanjacques10.github.io/posts/2026-06-28-ai-harness-construindo-uma-camada-de-engenharia-para-agentes-de-ia/).

A diferença que este PR trouxe em relação a um conjunto de instruções em texto: rules e `AGENTS.md` **orientam** (o agente pode ignorar), enquanto hooks, sensores e testes **verificam** (rodam sempre, em código).

```mermaid
flowchart TB
    subgraph G["Orientação: antes de agir"]
        SS["SessionStart<br/>injeta o contexto"] --> AG["AGENTS.md<br/>índice e comandos"]
        AG --> RU[".agents/rules<br/>arquitetura, estilo, segurança,<br/>observability, pagamentos"]
    end
    subgraph C["Controle: durante a ação"]
        PRE["PreToolUse<br/>bloqueia o que não pode<br/>(modo enforce)"]
    end
    subgraph F["Feedback: depois da ação"]
        POST["PostToolUse<br/>18 sensores"]
        STOP["Stop<br/>teste obrigatório e mvn test"]
        ARCH["ArchitectureTest<br/>9 regras ArchUnit"]
        CI["CI<br/>mvn test em PR e na main"]
    end
    G --> C
    C --> F
    STOP --> ARCH
    CI --> ARCH
```

## O que entrou no PR #8

Mergeado em 07/12/2026 como o commit `ac3e267` (squash), com 21 arquivos e +936 −1 linhas. O PR teve 4 commits antes do squash:

| Commit | O que fez |
|---|---|
| `f0524c4` | Base do harness: `AGENTS.md`, hooks, `ArchitectureTest`, rules iniciais e CI também em pull request |
| `8fa763f` | Rules de code style, segurança e observability, reescrita da de arquitetura, mais 10 sensores e 4 regras ArchUnit |
| `d6e6425` | `README` do harness com o diagrama do fluxo de uma feature |
| `d9d0146` | Centralização de tudo em `.agents/` |

Estrutura resultante:

```
AGENTS.md                         índice curto: comandos reais, mapa do código, rules por tarefa
.devin/
  hooks.v1.json                   liga os eventos do Devin CLI aos scripts
.agents/
  README.md                       referência operacional do fluxo e dos modos
  config.json                     modo (observe, gates, enforce) e limites
  hooks/                          telemetry, session_start, pre_tool_guard,
                                  post_edit_check, stop_gate, _lib
  rules/                          architecture, code-style, security, observability, payments
  skills/spec-driven-build/       SKILL.md e templates (SDD: SPEC, aprovação humana, tasks)
  scripts/agent-check.sh          o mesmo comando do CI e do hook Stop
  .runtime/                       telemetria e contadores (ignorado pelo git)
app/src/test/.../architecture/    ArchitectureTest (ArchUnit)
app/src/test/resources/           archunit.properties
app/pom.xml                       dependência archunit-junit5 (escopo de teste)
.github/workflows/                CI passou a rodar também em pull_request
```

O `hooks.v1.json` fica em `.devin/` porque é onde o Devin CLI procura a configuração de hooks do projeto. O resto mora em `.agents/`.

## Modos

O padrão é `observe`. Troque editando `"mode"` em [`.agents/config.json`](../../.agents/config.json).

| Modo | O que liga | Quando usar |
|---|---|---|
| `observe` | Telemetria, contexto no `SessionStart`, feedback dos sensores depois de cada edição | Começar sem atrito e descobrir o contrato real dos hooks |
| `gates` | `observe` e o gate de `Stop` (teste obrigatório e `mvn test`) | Quando o time confia nos sensores |
| `enforce` | `gates` e os bloqueios do `PreToolUse` (e o gate de SDD, se `sdd_gate` for `block`) | Para o que é crítico: schema, credenciais, CI e comandos destrutivos |

## O que foi verificado

| Verificação | Resultado |
|---|---|
| `mvn test` no CI, em cada commit do PR e na `main` | Sucesso. 19 testes: 10 já existentes e 9 do `ArchitectureTest` |
| Scripts dos hooks com payloads simulados, nos três modos | Bloqueio, liberação, gate de SDD, teto de bloqueios no `Stop` e telemetria se comportaram como esperado |
| Sensores | 29 trechos que devem e que não devem disparar, mais uma varredura do repositório (10 achados) |
| Diagramas Mermaid | Sintaxe validada com o parser do Mermaid |

## O que ainda não foi verificado

- **O contrato real do Devin CLI.** A documentação de hooks não informa os nomes dos campos de `tool_input`, o diretório de execução dos comandos, a unidade do `timeout` nem onde aparece a mensagem de um `exit 2`. Os scripts aceitam vários nomes de campo e a telemetria grava o payload bruto (`log_raw: true`) justamente para descobrir isso na primeira sessão.
- **O `archunit_store` não foi commitado.** O PR pedia para rodar `mvn test` localmente e versionar a pasta `app/src/test/resources/archunit_store`. Sem ela, o `freeze()` não consegue distinguir violação antiga de nova: a cada execução limpa (como no CI) ele recria a linha de base com o que existe. Na prática, as regras congeladas (ciclo `adapter ↔ infrastructure` e DTO dependendo de `domain.model`) passam sempre até a pasta ser versionada.
- **Cobertura do `Stop` gate com Maven real.** O gate foi testado com falhas simuladas do comando de validação, não com uma sessão do Devin rodando `mvn test`.

## Como adotar, em ordem

1. Rodar uma sessão do Devin no modo `observe` e ler `.agents/.runtime/telemetry.jsonl` para confirmar os campos reais dos payloads. Ajustar `_lib.py` se for preciso.
2. Rodar `sh app/mvnw -B -f app/pom.xml test` e commitar `app/src/test/resources/archunit_store`.
3. Subir para `gates`, observar uma ou duas semanas de bloqueios, e só então para `enforce`.
4. Atacar os achados de maior risco listados em [Achados e dívidas](debitos.md).

## Limites conhecidos

- `PostCompaction` só registra telemetria. Reinjetar a SPEC e as rules depois de uma compactação exigiria um marcador lido no próximo `UserPromptSubmit`.
- O gate de SDD só confere se existe `specs/*/SPEC.md` com `status: approved`; a qualidade da SPEC vem da skill `spec-driven-build` e da revisão humana.
- A proteção contra auto-aprovação (`block_self_approval`) só vale no modo `enforce`.
- Não há Spotless nem Checkstyle no `pom.xml`: formatação, nomes e o uso de `Clock` ficam para revisão de PR.
- Os sensores usam regex linha a linha. Pegam os padrões comuns, não substituem análise estática de verdade.
