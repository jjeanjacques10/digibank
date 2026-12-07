# Arquitetura

## Convenção deste repositório (atenção: não é a hexagonal "de manual")

- **Porta `input`** aqui significa *ler do banco*: `domain/port/input/ListPaymentsToDatabase`, implementada por `adapter/input/mysql/MySQLInput`.
- **Porta `output`** significa *escrever no banco*: `SavePaymentToDatabase` / `DeletePaymentToDatabase`, implementadas por `adapter/output/mysql/MySQLOutput`.
- Controllers (`adapter/input/rest`) chamam diretamente `domain/service/*` e convertem DTO ↔ modelo com `ObjectMapper`.
- Serviços de domínio são classes simples, **sem** `@Service`. Quem as registra como bean é `infrastructure/config/BeanConfiguration`.

Ao criar uma nova porta ou adapter, siga essa convenção em vez de "corrigir" para o padrão de manual.

## Dependências permitidas

```
adapter.input.rest ──► domain.service, domain.model, adapter.input.rest.dto
adapter.input.mysql / adapter.output.mysql ──► domain.port, domain.model, adapter.repository, adapter.entity
infrastructure.config ──► domain.*
domain ──► (nada fora de java.* e Lombok)
```

`adapter.input.rest` não toca em `repository`, `entity` nem nos adapters de MySQL.

## Dívida conhecida (congelada no `ArchitectureTest`)

`infrastructure/utils/ConvertPayment` depende de `adapter/entity/PaymentEntity` e é usado por `adapter/*`, o que cria um ciclo `adapter ↔ infrastructure`. O lugar correto desse mapper é dentro de `adapter`. O ciclo está registrado em `app/src/test/resources/archunit_store`: **novos** ciclos quebram o build, o existente não.

## Como adicionar uma validação de pagamento

1. Criar a classe em `domain/service/validations/` implementando `Validation`.
2. Registrá-la na lista de `PaymentService`.
3. Criar o teste ao lado, em `src/test/.../validations/`, usando `PaymentFixture`.
4. Se lançar exceção nova: criar em `domain/exceptions/` e mapear em `PaymentControllerAdvice` (422 para regra inválida, 404 para não encontrado).
