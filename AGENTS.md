# AGENTS.md — Digibank

Banco que intermedeia transações entre humanos e Digimons. Java 17, Spring Boot 3.2, MySQL, Maven. Arquitetura hexagonal.

## Comandos (reais, testados no CI)

| Tarefa | Comando |
|---|---|
| Subir MySQL | `sh start_environment.sh` |
| Testes (= CI = hook de Stop) | `sh app/mvnw -B -f app/pom.xml test` |
| Rodar a API | `sh app/mvnw -f app/pom.xml spring-boot:run` |

## Mapa do código (`app/src/main/java/com/jjeanjacques/digibank`)

- `domain/` — regra de negócio pura: `model`, `enums`, `exceptions`, `port/{input,output}`, `service` (+ `validations`)
- `adapter/` — `input/rest` (controller, advice, dto), `input/mysql` (leitura), `output/mysql` (escrita), `entity`, `repository`
- `infrastructure/` — `config` (beans) e `utils`

## Rules (leia a que se aplica à tarefa)

| Arquivo | Quando ler |
|---|---|
| [`architecture.md`](.agents/rules/architecture.md) | Criar classe, porta, adapter, endpoint ou mexer em dependência |
| [`code-style.md`](.agents/rules/code-style.md) | Escrever ou revisar qualquer código ou teste |
| [`security.md`](.agents/rules/security.md) | Endpoint, DTO, consulta, configuração, segredo ou dado pessoal |
| [`observability.md`](.agents/rules/observability.md) | Log, métrica, tratamento de erro, Actuator |
| [`payments.md`](.agents/rules/payments.md) | Valor, limite, status ou schema de pagamento |

Cada rule traz a tabela "Como é verificada" (o que é automático e o que fica para revisão) e a dívida conhecida.

## Regras que não se negociam

1. `domain/` não importa Spring, Jakarta nem `adapter`/`infrastructure`.
2. Dinheiro é sempre `BigDecimal`. Nunca `double`/`float`.
3. Nunca logar chave PIX nem o objeto `Payment` inteiro. Logue só o `id`.
4. `id`, `status` e `processedAt` nunca vêm do cliente em endpoint novo.
5. Schema: `containers/mysql/init.sql` é a fonte da verdade.
6. Mudou regra de negócio em `domain/`? Crie ou atualize o teste.

## Skills (`.agents/skills/`)

| Skill | Quando usar |
|---|---|
| [`spec-driven-build`](.agents/skills/spec-driven-build/SKILL.md) | Antes de implementar qualquer feature ou correção. Gera `specs/<feature>/SPEC.md` (7 seções), espera a aprovação do desenvolvedor e só então gera as `tasks/`. Invoque com `/spec-driven-build <descrição>`. Nunca escreva `status: approved`: quem aprova é o desenvolvedor. |

## Hooks (`.devin/hooks.v1.json`)

Os hooks em `.agents/hooks/` verificam as regras de forma determinística e registram telemetria em `.agents/.runtime/telemetry.jsonl`. Modo e limites em `.agents/config.json` (`observe` → `gates` → `enforce`).
