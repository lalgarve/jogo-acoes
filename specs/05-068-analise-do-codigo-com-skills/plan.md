# Plan: análise do código com as skills

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Depende da spec 05-067 (skills disponíveis e versão fixada no `jogo-acoes`).
- Regras já automatizadas por ArchUnit em `app` e `email-service` (camadas, ciclos, isolamento de
  repositories, fronteira entre serviços): achados que elas já cobririam não se repetem.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Classificação de cada achado | Severidade, esforço, decisão fazer / adiar / não fazer com motivo | resolvida (proposta aceita em 2026-12-01) | Torna rastreável o "não precisa seguir 100%" da 05-070 |
| Escopo inclui o e-mail? | Sim na análise; a refatoração do e-mail fica no repositório novo | resolvida (Leila, 2026-12-01, trocando a ordem da 070 e da 071) | Evita refatorar e mover |
| Critérios por skill | <preencher quando a 05-067 fechar a lista> | em aberto | — |
| Local do documento | Ver `spec.md` | em aberto | — |

## Estrutura

```
specs/05-068-analise-do-codigo-com-skills/
  spec.md
  plan.md
  tasks.md
  analise.md        # achados
```

## Riscos e trade-offs

- **Lista longa demais para agir.** Mitigação: severidade e esforço permitem cortar.
- **Skill genérica contra decisão local** (ex.: Testcontainers): o achado é marcado como conflito
  com a constitution e não vira tarefa.
