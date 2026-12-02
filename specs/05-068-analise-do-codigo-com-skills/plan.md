# Plan: análise do código com as skills

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Depende da spec 05-067 (skills disponíveis). As skills são usadas a partir do repositório de
  skills, sem instalar nada no `jogo-acoes`: a instalação do plugin é feita depois, na spec 05-069.
- Regras já automatizadas por ArchUnit em `app` e `email-service` (camadas, ciclos, isolamento de
  repositories, fronteira entre serviços): achados que elas já cobririam não se repetem.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Classificação de cada achado | Severidade, esforço, decisão fazer / adiar / não fazer com motivo | resolvida (proposta aceita em 2026-12-01) | Torna rastreável o "não precisa seguir 100%" da 05-069 |
| Escopo inclui o e-mail? | Sim; refatorado na 05-069, antes de ir para o repositório próprio (05-070) | resolvida (Leila, 2026-12-02) | — |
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
