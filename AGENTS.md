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

Detalhes e convenções: [`harness/rules/architecture.md`](harness/rules/architecture.md) e [`harness/rules/payments.md`](harness/rules/payments.md).

## Regras que não se negociam

1. `domain/` não importa Spring, Jakarta nem `adapter`/`infrastructure` (o teste `ArchitectureTest` falha o build).
2. Dinheiro é sempre `BigDecimal`. Nunca `double`/`float`.
3. Não logar a chave PIX nem o objeto `Payment` inteiro. Logue só o `id`.
4. Schema do banco: `containers/mysql/init.sql` é a fonte da verdade. Mudou a entidade, muda o SQL.
5. Mudou regra de negócio em `domain/`? Atualize ou crie teste em `src/test`.

## Hooks (`.devin/hooks.v1.json`)

Os hooks em `harness/hooks/` impõem 1, 2, 3 e 5 de forma determinística e registram telemetria em `.devin/harness-telemetry.jsonl`. Modo e limites em `harness/config.json`.
