---
feature: <feature-em-kebab-case>
status: draft
created: <AAAA-MM-DD>
---

# SPEC: <título curto>

> A aprovação é do desenvolvedor: ele troca o valor de `status` no frontmatter de draft para approved.
> O agente nunca altera esta linha.

## 1. Contexto e Problema

<Até 3 parágrafos. O que acontece hoje, por que é um problema, o que acontece se não fizermos.>

## 2. Escopo da Correção

**O que muda**

- <item específico>

**O que não muda**

- <item específico: contrato, nome, comportamento que não deve ser tocado>

## 3. Design da Solução

<Descrição técnica por camada, com snippets completos.>

```java
// snippet completo, compilável em Java 17 / Spring Boot 3.2
```

## 4. Fluxo após a correção

```
Cliente -> Controller -> Service -> Port output -> MySQL
```

## 5. Arquivos a modificar/criar

| Arquivo | Ação | O que muda | Seção |
|---|---|---|---|
| `app/src/main/java/...` | modificar | <descrição> | 3 |

## 6. Critérios de Aceite

- [ ] <critério verificável, verdadeiro ou falso>
- [ ] <teste automatizado X falha antes e passa depois>
- [ ] `bash .agents/scripts/agent-check.sh` passa

## 7. Considerações adicionais

<Segurança, performance, débito. Apague esta seção inteira se não houver nada.>
