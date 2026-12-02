# Tasks: processo de testes

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Nenhuma task começa sem pedido explícito (constitution, "Nunca começar a implementar sem pedido
explícito"). Nenhuma task muda código; esta spec não tem fase vermelha.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver a decisão em aberto da `spec.md` num commit `decision:` | — | | — |
| T002 | `templates/tests-template.md` | T001 | | — |
| T003 | `plan-template.md`, `tasks-template.md` e `specs/README.md` apontando para o `tests.md` | T002 | | — |
| T004 | Constitution, seção de testes: `tests.md`, categorias de teste, given/when/then, critério para mock (no formato da spec 05-065) | T001 | [P] | — |
| T005 | Conferir que só `memory/`, `templates/` e `specs/` mudaram (`git diff --stat origin/development`); registrar abaixo | T002–T004 | | — |

## Registro

<comandos rodados e resultados>
