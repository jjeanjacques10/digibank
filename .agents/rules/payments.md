# Regras de pagamentos

Regras específicas do domínio. Segurança, log e estilo ficam em `security.md`, `observability.md` e `code-style.md`.

- **Valores**: `BigDecimal` em todas as camadas; coluna `DECIMAL(10, 2)`. Compare com `compareTo`, nunca `equals`.
- **Limites**: vêm de `Frequency` (`days`, `valueLimit`). Não duplicar número mágico em outro lugar.
- **Tempo**: o status (`EFETUADO`/`AGENDADO`) depende do relógio. Regra nova recebe `java.time.Clock` (ver `code-style.md`).
- **Erros**: contrato `{"errors": ["..."]}` com 422 (regra de negócio ou validação) e 404 (não encontrado), sempre via `PaymentControllerAdvice`.
- **Schema**: `containers/mysql/init.sql` é a fonte da verdade. Mudou `PaymentEntity`? Mude o SQL no mesmo commit.

## Lacunas conhecidas (não replicar, não "consertar" sem spec)

- **Sem idempotência**: `POST /payment` não aceita `Idempotency-Key`; repetir a chamada duplica o pagamento. Toda escrita nova de dinheiro deve nascer idempotente.
- **Sem controle de concorrência**: `PaymentEntity` não tem `@Version`; duas escritas simultâneas no mesmo registro se sobrescrevem.
- **Valor sem piso**: nada impede valor zero ou negativo em `PaymentDto.value`; `SchedulingService` só confere o teto.
