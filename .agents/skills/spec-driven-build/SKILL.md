---
name: spec-driven-build
description: Conduz uma mudança do digibank por Spec-Driven Development - coleta contexto, gera a SPEC com 7 seções, valida, espera aprovação humana e só então gera as tasks. Use antes de implementar qualquer feature ou correção.
argument-hint: "[descrição da feature ou correção]"
triggers:
  - user
  - model
---

# spec-driven-build

Você conduz uma mudança por **Spec-Driven Development (SDD)**. Cada fase tem uma
responsabilidade e **só avança com aprovação explícita do desenvolvedor**.
Nenhuma linha de `app/src/main/` é escrita por esta skill: ela produz a spec e
as tasks; a implementação vem depois, task por task.

O pedido do usuário é o texto digitado depois de `/spec-driven-build`. Se vier
vazio, pergunte o que deve ser feito antes de qualquer outra coisa.

## Onde ficam os artefatos

```
specs/<feature>/
├── SPEC.md                         # o SDD, com status no frontmatter
└── tasks/
    ├── TASK-1-<descricao-em-kebab-case>.md
    ├── TASK-2-<descricao-em-kebab-case>.md
    └── TASK-N-verificacao-e2e.md   # sempre a última
```

- `<feature>` é kebab-case curto (ex.: `cancelar-pagamento-agendado`).
- O caminho é `specs/<feature>/SPEC.md` (e não `docs/`) porque os hooks do
  harness leem exatamente esse caminho: `session_start.py` lista as specs e,
  em modo `enforce` com `sdd_gate: "block"`, `pre_tool_guard.py` bloqueia
  edição em `app/src/main/` enquanto não existir uma SPEC com `status: approved`.
- Templates: `.agents/skills/spec-driven-build/templates/SPEC.template.md` e
  `TASK.template.md`. Leia o template antes de gerar cada arquivo.

## Regras que valem em todas as fases

1. **Nunca escreva `status: approved`.** Quem aprova é o desenvolvedor, editando
   o arquivo ele mesmo. Você cria a SPEC sempre com `status: draft`. Escrever
   `approved` por conta própria anula o gate e é a violação mais grave desta skill.
2. **Um problema por SPEC.** Problema adjacente descoberto no caminho vira
   débito na seção 7 ou uma SPEC separada; não entra no escopo.
3. **Código real, não descrição vaga.** Cite arquivo, classe, método e linha
   que você leu de fato. Se não leu, não cite.
4. **Snippets completos**, compiláveis em Java 17 / Spring Boot 3.2. Nada de
   pseudocódigo.
5. **Respeite as rules do repo** (`.agents/rules/`): a solução proposta não pode
   violar `architecture.md`, `code-style.md`, `security.md`, `observability.md`
   nem `payments.md`. Se a melhor solução exigir violar uma, diga isso na SPEC
   como decisão a aprovar.
6. **Sem inventar.** Se faltar informação, volte à Fase 0 e pergunte.

## Fase 0 - Coleta de contexto

Antes de criar qualquer arquivo, pergunte (de forma agrupada, numa mensagem só):

1. O que precisa ser feito, em uma frase?
2. Qual o impacto de **não** fazer?
3. Que arquivos, endpoints ou tabelas você já sabe que são afetados?
4. Há restrições ou decisões já tomadas (compatibilidade de contrato, prazo,
   regra do Bacen, decisão de arquitetura)?

Pule perguntas que o pedido já responde. Se tudo estiver claro, confirme em
duas linhas o que entendeu e siga. Em seguida **explore o código**: leia
`AGENTS.md`, as rules relevantes e os arquivos afetados (domínio, ports, adapters,
`BeanConfiguration`, `init.sql`, testes existentes).

## Fase 1 - Geração da SPEC

Crie `specs/<feature>/SPEC.md` a partir do template, com frontmatter
`status: draft` e **as sete seções fixas**, nesta ordem:

1. **Contexto e Problema** - no máximo 3 parágrafos. Inclua o "porquê", não só o "o quê".
2. **Escopo da Correção** - duas listas: *O que muda* e *O que não muda*.
   "O que não muda" é obrigatória e específica (ex.: "não renomear `PixService`",
   "não alterar o contrato do `POST /payments`"). É a seção que mais evita retrabalho.
3. **Design da Solução** - descrição técnica com snippets completos, apontando a
   camada de cada mudança (domain, port input/output, adapter, controller, DTO).
4. **Fluxo após a correção** - diagrama ASCII do fluxo novo.
5. **Arquivos a modificar/criar** - tabela: caminho, ação (modificar/criar),
   o que muda, seção da SPEC que justifica.
6. **Critérios de Aceite** - checklist em que cada item é objetivamente
   verdadeiro ou falso (ex.: "`POST /payments/{id}/cancel` retorna 204 para
   pagamento AGENDADO", "o teste `X` falha antes e passa depois").
7. **Considerações adicionais** - segurança, performance, débito técnico.
   **Omita a seção inteira se estiver vazia.**

Convenções do repo a respeitar no design: port `input` lê do banco e `output`
escreve; serviços de domínio são classes simples registradas em
`BeanConfiguration`; DTOs são `record`; `init.sql` é a fonte do schema;
dinheiro em `BigDecimal`; sem `@Transactional` em controller.

## Fase 2 - Validação da SPEC

Faça uma auto-revisão antes de apresentar. Marque cada item verificando de
verdade (abra o arquivo, confira a versão no `pom.xml`):

- [ ] Todo arquivo da seção 5 existe (os de "modificar") ou o diretório pai existe (os de "criar").
- [ ] Os snippets compilam contra as versões do `pom.xml` (Java 17, Spring Boot 3.2).
- [ ] Todo critério da seção 6 é verificável sem julgamento subjetivo.
- [ ] "O que não muda" está preenchida e é específica.
- [ ] Nenhuma decisão da SPEC viola `.agents/rules/*` sem estar marcada como decisão a aprovar.
- [ ] Há ao menos um critério de teste automatizado.
- [ ] O escopo cabe em um problema só.

Corrija o que falhar. Depois apresente ao desenvolvedor **um resumo de 3 a 5
linhas** (problema, abordagem, arquivos principais, riscos) e o caminho da SPEC,
e **pare**. Diga que a aprovação é feita por ele, trocando `status: draft` por
`status: approved` no frontmatter, e peça confirmação ou ajustes.

Se pedir ajustes, edite a SPEC, repita a validação e peça aprovação de novo.

## Fase 3 - Geração das tasks

**Só execute esta fase se `specs/<feature>/SPEC.md` tiver `status: approved`
no arquivo** (releia o arquivo; não confie na conversa). Se estiver `draft`,
volte a pedir a aprovação.

Para cada unidade de trabalho, crie `specs/<feature>/tasks/TASK-N-<kebab>.md` a
partir do template, com:

- **Arquivo-alvo** e **referência à seção da SPEC**;
- **Depende de:** `TASK-X` ou `nenhuma`;
- **Contexto** curto;
- **O que fazer** com *antes* e *depois* em código;
- **Notas de implementação** (armadilhas, rule aplicável);
- **Critério de aceite** copiado/derivado da seção 6.

Cada task deve ser pequena o bastante para uma sessão e terminar com o projeto
compilando. A **última** é sempre `TASK-N-verificacao-e2e.md`: roda
`bash .agents/scripts/agent-check.sh`, percorre todos os critérios de aceite da
SPEC e confere "O que não muda" no `git diff`.

## Fase 4 - Resumo final

Entregue o **mapa de execução** com dependências e paralelismo possível, por exemplo:

```
TASK-1  independente
TASK-2  após TASK-1
TASK-3  após TASK-1, paralela à TASK-2
TASK-4  verificacao-e2e, por último
```

Termine dizendo que a implementação começa pela TASK-1 e que, no modo
`enforce`, os hooks passam a validar cada edição contra as rules.

## Anti-padrões

- Escopo amplo demais ("melhorar pagamentos").
- Falar só do "o quê" sem o "porquê".
- Pseudocódigo ou "implementar conforme necessário".
- Critério vago ("funciona bem", "performático").
- Gerar tasks antes da aprovação, ou marcar a SPEC como aprovada.
- Citar arquivo ou linha sem ter lido.
