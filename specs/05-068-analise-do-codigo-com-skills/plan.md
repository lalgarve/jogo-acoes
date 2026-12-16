# Plan: análise do código com as skills

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Depende da spec 05-067 (concluída), cuja análise das referências escolheu as skills desta
  análise. Nada é instalado no `jogo-acoes`: o plugin só é instalado depois, na spec 05-069.
- O `dev-process` tem só as skills de processo, a `gherkin` e a constitution. As skills adotadas
  do `agent-skills` e do `spring-boot-skills` continuam nos repositórios de origem. Todas são
  lidas de clones só de leitura, fora do `jogo-acoes` (no diretório temporário da sessão), nas
  versões que a 05-067 analisou:
  - `addyosmani/agent-skills` `e997ac5`;
  - `rrezartprebreza/spring-boot-skills` `b90c3db`, pasta `spring-boot-4`;
  - `lalgarve/dev-process` no commit ou tag da hora da análise, registrado no `Registro` do
    `tasks.md`.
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

## Testes

Esta spec não tem código testável (só análise e documento), então não tem `tests.md`.

## Riscos e trade-offs

- **Lista longa demais para agir.** Mitigação: severidade e esforço permitem cortar.
- **Skills externas mudam depois da análise.** Mitigação: commits fixados (ver "Contexto
  técnico"); o achado cita a skill na versão lida.
- **Skill genérica contra decisão local** (ex.: Testcontainers): o achado é marcado como conflito
  com a constitution e não vira tarefa.
