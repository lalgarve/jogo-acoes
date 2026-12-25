# Tasks: CI em dois níveis e verification loop

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Depende da refatoração (spec 05-069), que deixa os testes separados no build. Nenhuma task começa sem pedido explícito.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver as decisões em aberto da `spec.md` num commit `decision:` | — | | — |
| T002 | Medir o tempo atual da CI (últimas 5 execuções) e registrar abaixo | — | [P] | — |
| T003 | `scripts/verify.sh` com as camadas 1 a 3 (módulo como argumento) | T001 | | — |
| T004 | `ci-development.yml`: `mvn test` em todos os módulos, `*IT` dos módulos tocados, `diff-cover`, comentário de cobertura | T003 | | — |
| T005 | `ci-master.yml`: tudo de `development` em todos os módulos, black-box, PIT `withHistory` com cache, Checkstyle | T004 | | — |
| T006 | Trocar os checks obrigatórios da branch protection de `development` e `master` (feito pela Leila; registrar os nomes) | T004, T005 | | — |
| T007 | Constitution, "CI e cobertura de testes" e seção do verification loop (resumo + link para o detalhe) | T001 | [P] | — |
| T008 | Conferir: PR só de documentação não sobe infra; PR que toca um módulo roda só os `*IT` dele; PR para `master` roda tudo. Registrar tempos abaixo | T004–T006 | | — |
| T010 | Skill do verification loop no repositório de skills (pt + en, com a checagem de pares), chamando o `scripts/verify.sh`; o `jogo-acoes` atualiza a versão fixada do plugin | T003, 05-067 | | — |
| T009 | Quando a 05-067 publicar o check de given/when/then, ligá-lo no Checkstyle de `master`, depois de resolver os dois pontos do risco correspondente no `plan.md` (regras de arquitetura e comentário antes do `@Test`) | 05-067 | | — |

## Registro

<comandos rodados e resultados>
