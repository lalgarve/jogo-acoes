# Tasks: CI em dois níveis e verification loop

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Depende da análise da spec 05-068 (o que ela marcar como "fazer" nos testes) e da spec 05-066.
A regra ArchUnit segue a fase vermelha: rodada antes dos renames, falhando com a lista das
classes fora da convenção. Nenhuma task começa sem pedido explícito.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver as decisões em aberto da `spec.md` num commit `decision:` | — | | — |
| T002 | Medir o tempo atual da CI (últimas 5 execuções) e registrar abaixo | — | [P] | — |
| T002a | Contar os testes executados hoje por `mvn verify` e a cobertura de cada módulo; registrar abaixo | — | [P] | — |
| T002b | Regra ArchUnit de nome/categoria de teste (se aprovada na análise), rodada contra o código atual: lista de violações (vermelho). Commit `test:` | T001 | | — |
| T002c | Renomes aprovados na análise, num commit só de rename | T002b | | — |
| T002d | Separação no build (surefire/failsafe ou alternativa aprovada) + JaCoCo juntando execuções; conferir `mvn test` sem infra e `mvn verify` com a mesma contagem e cobertura da T002a | T002c | | — |
| T002e | `scripts/check-tests-md.sh` (se aprovado na análise), testado com um `tests.md` válido e um inválido | T001 | [P] | — |
| T003 | `scripts/verify.sh` com as camadas 1 a 3 (módulo como argumento) | T002d, T002e | | — |
| T004 | `ci-development.yml`: `mvn test` em todos os módulos, `*IT` dos módulos tocados, `diff-cover`, comentário de cobertura | T003 | | — |
| T005 | `ci-master.yml`: tudo de `development` em todos os módulos, black-box, PIT `withHistory` com cache, Checkstyle | T004 | | — |
| T006 | Trocar os checks obrigatórios da branch protection de `development` e `master` (feito pela Leila; registrar os nomes) | T004, T005 | | — |
| T007 | Constitution, "CI e cobertura de testes" e seção do verification loop (resumo + link para o detalhe) | T001 | [P] | — |
| T008 | Conferir: PR só de documentação não sobe infra; PR que toca um módulo roda só os `*IT` dele; PR para `master` roda tudo. Registrar tempos abaixo | T004–T006 | | — |
| T009 | Quando a 05-067 publicar o check de given/when/then, ligá-lo no Checkstyle de `master` | 05-067 | | — |

## Registro

<comandos rodados e resultados>
