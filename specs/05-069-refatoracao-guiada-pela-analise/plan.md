# Plan: refatoração guiada pela análise

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Entrada: `specs/05-068-analise-do-codigo-com-skills/analise.md`.
- Rede de segurança: a suíte atual e o piso do JaCoCo. A CI em dois níveis (PIT, `diff-cover`)
  vem depois, na spec 05-071.
- O reator ainda tem os módulos do e-mail: eles saem depois, na spec 05-070.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Seguir a análise 100%? | Não; adiar o que for grande demais, com motivo e Issue | resolvida (Leila, 2026-12-01) | — |
| Ordem em relação ao repositório do e-mail | Antes da 05-070 | resolvida (Leila, 2026-12-02, sobre proposta da sessão) | Separação dos testes e achados aplicados uma vez, num build só; mover não toca no código |
| Plugin de skills no `jogo-acoes` | Instalado nesta spec, não na 05-067 | resolvida (Leila, 2026-12-02) | Nenhuma modificação no `jogo-acoes` antes da análise |
| Ordem em relação à CI em dois níveis | Antes da 05-071 | resolvida (Leila, 2026-12-02) | A CI é montada sobre o código já refatorado |
| Separação dos testes no build | Primeira parte desta spec (requisito 3), antes dos achados de código | proposta | Os achados seguintes já rodam com `mvn test` rápido |
| Ordem das tasks | Severidade alta primeiro; esforço P antes de G dentro da mesma severidade | proposta | Ganho cedo, risco controlado |
| Limite para adiar | Ver `spec.md` | em aberto | — |

## Riscos e trade-offs

- **Refatoração que muda comportamento sem querer.** Mitigação: `.feature` intocados e PIT nas
  classes tocadas.
- **Escopo que cresce.** Mitigação: só achados "fazer" e a regra de adiar.
