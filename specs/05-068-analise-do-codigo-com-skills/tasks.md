# Tasks: análise do código com as skills

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Depende da spec 05-067. Nenhuma task começa sem pedido explícito. Nenhuma task muda código. A
spec não tem código testável, então não há `tests.md` nem task de conferência dele.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver as decisões em aberto da `spec.md` e os critérios por skill no `plan.md`, num commit `decision:` | 05-067 | | — |
| T002 | Análise do `app` | T001 | [P] | — |
| T003 | Análise do `email-service` e da `email-lambda` | T001 | [P] | — |
| T004 | Análise do `config-server` | T001 | [P] | — |
| T005 | Análise dos `.feature` (guia de Gherkin) | T001 | [P] | — |
| T005a | Análise detalhada dos testes, classe por classe, e dos pontos adiados pela 05-066 (requisito 4 da `spec.md`) | T001 | [P] | — |
| T006 | Consolidar `analise.md` e levar as decisões propostas à Leila | T002–T005a | | — |

## Registro

<comandos rodados e resultados>
