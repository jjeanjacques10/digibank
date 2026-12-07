# Arquitetura

Objetivo: domínio puro, dependências apontando para dentro, controller fino.

## Convenção deste repositório (não é a hexagonal "de manual")

- **Porta `input`** = *ler do banco*: `domain/port/input/ListPaymentsToDatabase`, implementada por `adapter/input/mysql/MySQLInput`.
- **Porta `output`** = *escrever no banco*: `SavePaymentToDatabase` / `DeletePaymentToDatabase`, implementadas por `adapter/output/mysql/MySQLOutput`.
- Controllers (`adapter/input/rest`) chamam direto os serviços de `domain/service`.
- Serviços de domínio são classes simples, **sem** `@Service`; o bean é declarado em `infrastructure/config/BeanConfiguration`.

Ao criar porta ou adapter, siga essa convenção. Não "corrija" para o padrão de manual.

## Onde colocar cada coisa

| Preciso de... | Vai em... | Observação |
|---|---|---|
| Regra de negócio ou validação | `domain/service` (`validations/`) | Classe Java simples, sem anotação de framework |
| Contrato HTTP (request/response) | `adapter/input/rest/dto` | `record`; não depende de `domain.model` |
| Acesso a banco | `adapter/{input,output}/mysql`, `repository`, `entity` | |
| Bean ou configuração | `infrastructure/config` | |
| Mapeamento entidade ↔ modelo | `adapter` | Hoje está em `infrastructure/utils` (dívida) |
| Exceção de negócio nova | `domain/exceptions` + handler em `PaymentControllerAdvice` | 422 regra/validação, 404 não encontrado |

## Dependências permitidas

```
adapter.input.rest ──► domain.service, domain.model, adapter.input.rest.dto
adapter.input.mysql / adapter.output.mysql ──► domain.port, domain.model, adapter.repository, adapter.entity
infrastructure.config ──► domain.*
domain ──► nada além de java.* e Lombok
```

## Regras

1. `domain/` não importa Spring, Jakarta, `adapter` nem `infrastructure`.
2. **Controller fino**: valida (Bean Validation), converte, chama **um** serviço de domínio e devolve DTO. Sem regra de negócio, sem repository.
3. **Conversão DTO → modelo explícita** (método ou mapper), não `ObjectMapper.convertValue`. O `convertValue` escapa do compilador e copia campos que o cliente não pode controlar (ver `security.md`).
4. **O modelo de domínio não sai pela API**: request e response usam DTO.
5. **Transação**: `@Transactional` só em adapter e só quando houver mais de uma escrita. Nunca em controller nem em `domain/`.
6. **Dependência nova no `pom.xml`** exige justificativa no PR. Prefira o que o Spring Boot já gerencia.
7. Mudou `PaymentEntity`? Mude `containers/mysql/init.sql` no mesmo commit.

## Como cada regra é verificada

| Regra | Verificação |
|---|---|
| 1 | `ArchitectureTest` + sensor `domain-purity` (feedback na hora da edição) |
| 2 | `ArchitectureTest` (REST não acessa persistência, nem `@Transactional`) |
| 4 | `ArchitectureTest` (congelado: ver dívida) + sensor `dto-imports-domain` |
| 3, 5, 6 | Revisão de PR |
| 7 | Revisão de PR; `init.sql` é protegido pelo `pre_tool_guard` no modo `enforce` |

## Dívida conhecida (congelada no `archunit_store`: novas violações quebram o build, as atuais não)

- `infrastructure/utils/ConvertPayment` depende de `adapter/entity` e é usado por `adapter/*`: ciclo `adapter ↔ infrastructure`. O mapper pertence a `adapter`.
- `adapter/input/rest/dto/SuccessResponse` expõe `domain.model.Payment` na resposta.
- `PaymentController` usa `ObjectMapper.convertValue` nos dois sentidos.
