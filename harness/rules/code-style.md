# Code style (Java 17)

Objetivo: código que parece escrito por uma pessoa só. Siga o que o repo já faz; onde ele é inconsistente, a regra abaixo vale para código novo.

## Formatação e nomes

- 4 espaços, sem tabs; uma classe pública por arquivo.
- Imports explícitos. Os três `import ...*` existentes (Lombok, JPA, Spring Web) são tolerados, não propagar.
- **Código em inglês.** Valores de enum de negócio podem ficar no idioma do negócio (`Status.EFETUADO`, `Status.AGENDADO`).
- DTO termina em `Dto`. Exceção de negócio tem o nome do problema, **sem** sufixo `Exception` (`InvalidScheduling`, `PaymentNotFound`): siga o padrão.
- Validações de pagamento ficam em `domain/service/validations` e implementam `Validation`; o repo as nomeia `<Tema>Service` (`PixService`).

## Tipos e linguagem

- `record` para DTO e value object (`PaymentDestination`, `PaymentRecurrence`).
- `var` quando o tipo é óbvio pela direita. `.toList()` em vez de `collect(Collectors.toList())`.
- Dinheiro é `BigDecimal`; compare com `compareTo`.
- **Tempo**: regra nova não chama `LocalDateTime.now()` direto. Injete `java.time.Clock`, senão o teste depende do relógio (hoje `StatusService` e `SchedulingService` fazem isso).
- Não retorne `null` de método público. `Optional` só como retorno; o padrão do repo é `orElseThrow(() -> new PaymentNotFound(...))`.

## Lombok

- `@RequiredArgsConstructor` para injeção por construtor, `@Slf4j` para log, `@Builder` em modelo.
- Não usar `@Data` em entidade JPA nova (`equals`/`hashCode`/`toString` quebram com proxies e expõem campos). `PaymentEntity` e `Payment` já usam: não replicar.

## Injeção e exceções

- Injeção **sempre por construtor**. Nunca `@Autowired` em campo.
- Lance exceção de negócio específica (`RuntimeException` de `domain/exceptions`). Nunca `RuntimeException`/`Exception` genérica.
- Nunca `catch` vazio e nunca engolir exceção. Capturou? Trate, traduza ou relance com a causa.
- Métodos curtos, retorno antecipado, comentário só para explicar o porquê.

## Testes

- JUnit 5, classe `<Classe>Test` espelhando o pacote, métodos `shouldXxx`.
- Teste de domínio instancia a classe direto (`new PixService()`), sem contexto Spring.
- Dados de teste vêm de `fixture/PaymentFixture`; um comportamento por teste.
- Regra nova em `domain/` sem teste novo ou alterado é barrada pelo gate de `Stop`.

## Como cada regra é verificada

| Regra | Verificação |
|---|---|
| Injeção por campo | `ArchitectureTest` (`NO_CLASSES_SHOULD_USE_FIELD_INJECTION`) + sensor `field-injection` |
| `System.out` / `printStackTrace` | `ArchitectureTest` + sensor `stdout` |
| `java.util.logging` | `ArchitectureTest` |
| Exceção genérica, `catch` vazio | Sensores `generic-exception` e `empty-catch` |
| Teste junto da regra de domínio | Gate de `Stop` |
| Formatação, nomes, `Clock`, Lombok | Revisão de PR (ainda sem Spotless/Checkstyle no `pom.xml`) |
