# Plan: refatoração guiada pela análise

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Entrada: `specs/05-069-analise-do-codigo-com-skills/analise.md`.
- Rede de segurança: separação unidade × integração (05-066), CI em dois níveis com PIT e
  `diff-cover` (05-067).
- Depois da 05-070, o reator do `jogo-acoes` não tem mais os módulos do e-mail.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Seguir a análise 100%? | Não; adiar o que for grande demais, com motivo e Issue | resolvida (Leila, 2026-12-01) | — |
| Ordem em relação ao repositório do e-mail | Depois da 05-070 | resolvida (Leila, 2026-12-01) | — |
| Ordem das tasks | Severidade alta primeiro; esforço P antes de G dentro da mesma severidade | proposta | Ganho cedo, risco controlado |
| Limite para adiar | Ver `spec.md` | em aberto | — |

## Riscos e trade-offs

- **Refatoração que muda comportamento sem querer.** Mitigação: `.feature` intocados e PIT nas
  classes tocadas.
- **Escopo que cresce.** Mitigação: só achados "fazer" e a regra de adiar.
