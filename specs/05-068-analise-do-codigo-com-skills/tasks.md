# Tasks: análise do código com as skills

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Depende da spec 05-067. Nenhuma task começa sem pedido explícito. Nenhuma task muda código. A
spec não tem código testável, então não há `tests.md` nem task de conferência dele.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| ~~T001~~ | ~~Resolver as decisões em aberto da `spec.md` e os critérios por skill no `plan.md`, num commit `decision:`~~ | 05-067 | | — |
| T002 | Análise do `app` | T001 | [P] | — |
| T003 | Análise do `email-service` e da `email-lambda` | T001 | [P] | — |
| T004 | Análise do `config-server` e do `config-repo/` | T001 | [P] | — |
| T005 | Análise dos `.feature` do `app`, do `email-service` e do `blackbox-tests/` (skill `gherkin`) | T001 | [P] | — |
| T005a | Recontar as classes de teste; análise detalhada, classe por classe, no `analise-testes.md`, e dos pontos adiados pela 05-066 (requisito 4 da `spec.md`) | T001 | [P] | — |
| T006 | Consolidar `analise.md` e levar as decisões propostas à Leila; depois da confirmação, abrir uma Issue por achado "adiar" (com pedido explícito) | T002–T005a | | — |

## Registro

- 2026-12-16, T001: arquivos da spec revistos contra a 05-067 (concluída), a 05-066, a 05-069 e
  os templates. As decisões foram tomadas pela Leila, uma parte por vez, e registradas na
  `spec.md` e no `plan.md`:
  - Correção (commit `docs:`): o resumo citava as skills DDD, que a 05-067 descartou. O
    `plan.md` ganhou de onde cada skill é lida (clones só de leitura com commits fixados) e a
    seção "Testes". A contagem de testes passa a ser refeita no começo da análise.
  - Decisões (commit `decision:`):
    - skills: as que a 05-067 marcou para esta análise, e a tabela de critérios por skill;
    - escalas de severidade e de esforço, e o identificador do achado;
    - escopo com `pom.xml`, Dockerfiles, `config-repo/` e `.feature` do `blackbox-tests/`, sem
      a CI;
    - `analise.md` nesta pasta, com a tabela de testes à parte em `analise-testes.md`;
    - Issues dos "adiar" abertas na T006.
  - A Leila não quis acrescentar à T001 a aprovação da spec nem a criação da Issue-épico.
