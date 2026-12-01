# Tasks: processo de testes

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Nenhuma task começa sem pedido explícito (constitution, "Nunca começar a implementar sem pedido
explícito"). A regra ArchUnit (T006) segue a fase vermelha: escrita e rodada antes dos renames,
falhando com a lista das classes fora da convenção.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver as decisões em aberto da `spec.md` num commit `decision:` | — | | — |
| T002 | `templates/tests-template.md` e referência a ele no `plan-template.md`, no `tasks-template.md` e em `specs/README.md` | T001 | [P] | — |
| T003 | `scripts/check-tests-md.sh`: lê os `tests.md`, extrai `Classe#método`, falha se algum não existe. Testar com um `tests.md` de exemplo válido e um inválido | T002 | | — |
| T004 | Constitution, seção de testes: `tests.md` obrigatório para spec com código, given/when/then, critério para mock | T001 | [P] | — |
| T005 | Contar os testes executados hoje por `mvn verify` em cada módulo; registrar abaixo | — | [P] | — |
| T006 | Regra ArchUnit do sufixo `IT` em cada módulo. Rodar contra o código atual e registrar a lista de violações (vermelho). Commit `test:` | T001 | | — |
| T007 | Renomear as classes da lista da T006 para `*IT`, num commit só de rename | T006 | | — |
| T008 | surefire (`*Test`) + failsafe (`*IT`) + JaCoCo juntando as duas execuções, nos `pom.xml` | T007 | | — |
| T009 | Conferir: `mvn test` sem nenhum container de pé passa em todos os módulos; `mvn verify` com a infra roda o mesmo número de testes da T005 e a mesma cobertura. Registrar abaixo | T008 | | — |
| T010 | Investigar `ArchitectureTest` da `email-lambda` (`@QuarkusTest`) e aplicar a decisão | T001 | [P] | — |
| T011 | README: comandos `mvn test` (sem infra) e `mvn verify` (com infra) por módulo | T008 | | — |

## Registro

<comandos rodados e resultados>
