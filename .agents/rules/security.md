# Segurança

Contexto: API financeira com dado pessoal (chave PIX). Hoje **não há autenticação** (sem Spring Security). Cada regra marca o que já é verdade e o que é dívida.

## Entrada

- Campo obrigatório no DTO leva `@NotNull`/`@NotBlank`. Objeto aninhado leva `@Valid` + `@NotNull`.
  *Dívida:* `paymentRecurrence` e `paymentDestination` podem chegar `null` e estouram NPE nos serviços (500).
- Enum vindo do cliente é **tipado** no DTO. *Dívida:* `PaymentDestinationDto.typePixKey` é `String`; um valor inválido provavelmente vira 500 em vez de 422 (não testado).
- **Campo controlado pelo servidor nunca vem do cliente**: `id`, `status`, `processedAt` (e, idealmente, `createdAt`).
  *Dívida:* `PaymentDto` os aceita e o `convertValue` os copia, então um `POST` com `id` já existente chega ao `save()`. Endpoint novo usa DTO de entrada sem esses campos e mapeamento explícito.

## Segredos e dados pessoais

- Nenhum segredo no repositório. Credencial vem de variável de ambiente (`${DB_PASSWORD}`). *Dívida:* `application.yml` tem senha literal de desenvolvimento: não copiar para outro perfil.
- Chave PIX, CPF, e-mail e telefone são dado pessoal: **não vão** para log, mensagem de erro, métrica, URL nem telemetria.
- Erro 500 devolve mensagem genérica (o `PaymentControllerAdvice` já faz). Nunca stacktrace nem mensagem de exceção de infraestrutura ao cliente.

## Banco

- Consulta com parâmetro (Spring Data, JPQL com `:nome`). Nunca concatenar string em `@Query`, `createQuery` ou `createNativeQuery`.
- `ddl.auto` `create`/`create-drop`/`update` só em banco local descartável. O schema vem de `containers/mysql/init.sql`. *Dívida:* `application.yml` usa `create`.

## Superfície da API

- Todo endpoint novo diz no PR se é autenticado. Quando o Spring Security entrar, o padrão é negar tudo e liberar por rota.
  *Dívida:* `GET /payment` lista tudo (com a chave PIX) e `DELETE /payment/{id}` não tem autorização.
- Listagem nova é paginada.
- CORS: nunca `*`. Origem explícita.
- Actuator: expor só `health` (e `info`/`prometheus` se necessário). Nunca `include: *`; `show-details` nunca `always`.

## Dependências e infraestrutura

- O agente não adiciona dependência sem justificar no PR.
- `mysql:mysql-connector-java` foi relocado para `com.mysql:mysql-connector-j`: migre ao mexer no `pom.xml`. A imagem `mysql:5.7` do compose está fora de suporte desde outubro de 2023.

## Como cada regra é verificada

| Regra | Verificação |
|---|---|
| Senha literal no YAML | Sensor `hardcoded-secret` |
| `ddl.auto` destrutivo | Sensor `ddl-auto` |
| Concatenação em query | Sensor `sql-concat` |
| CORS `*` | Sensor `cors-wildcard` |
| Actuator exposto demais | Sensores `actuator-exposure`, `actuator-details` |
| Chave PIX / `Payment` inteiro em log | Sensores `log-pix-key`, `log-whole-payment` |
| Editar `application*.yml`, `.env`, `*.pem`, workflows, `init.sql` | `pre_tool_guard` (modo `enforce`) |
| Campos do servidor no DTO, `@Valid`, enum tipado, autenticação | Revisão de PR |
