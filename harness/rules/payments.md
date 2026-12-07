# Regras de pagamentos

- **Valores**: `BigDecimal` em todas as camadas. A coluna é `DECIMAL(10, 2)`. Comparar com `compareTo`, nunca `equals`.
- **Limites**: vêm de `Frequency` (`days`, `valueLimit`). Não duplicar números mágicos em outros lugares.
- **Chave PIX é dado pessoal**: não vai para log, mensagem de erro nem telemetria. `Payment` tem `@Data`, então `toString()` expõe a chave. Logue `payment.getId()`.
- **Logs**: usar placeholders (`log.info("deleting id {}", id)`), nunca concatenação com dado vindo do request.
- **Erros**: o contrato é `{"errors": ["..."]}` com 422 (regra de negócio ou validação) e 404 (não encontrado). Todo erro novo passa por `PaymentControllerAdvice`.
- **Schema**: `containers/mysql/init.sql` é a fonte da verdade. Mudou `PaymentEntity`? Mude o SQL no mesmo commit.
- **Configuração**: não commitar credenciais novas. `application.yml` já tem uma senha de desenvolvimento e `ddl.auto: create` (que recria o schema a cada start): não replicar esse padrão em outro perfil.
