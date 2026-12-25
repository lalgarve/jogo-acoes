# Tasks: refatoração guiada pela análise

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Depende das specs 05-066, 05-067 e 05-068. Nenhuma task começa sem pedido explícito.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver a decisão em aberto da `spec.md` num commit `decision:` | — | | — |
| T001p | Instalar o plugin de skills com versão fixa e apontar a constitution para a versão do repositório de skills (requisito 6) | T001 | [P] | — |
| ~~T001a~~ | Contar os testes executados hoje por `mvn verify` e a cobertura de cada módulo; registrar abaixo | — | [P] | #225 |
| T001b | Regra ArchUnit de nome/categoria de teste (se aprovada na análise), rodada contra o código atual: lista de violações (vermelho). Commit `test:` | T001 | | — |
| ~~T001c~~ | TST-001: renomes aprovados na análise, num commit só de rename. Feita antes da T001b, como a análise previa | T001a | | #225 |
| ~~T001d~~ | TST-002: separação no build (surefire/failsafe ou alternativa aprovada) + JaCoCo juntando execuções; conferir `mvn test` sem infra e `mvn verify` com a mesma contagem e cobertura da T001a | T001c | | #225 |
| T001e | `scripts/check-tests-md.sh` (se aprovado na análise), testado com um `tests.md` válido e um inválido | T001 | [P] | — |
| T002 | Gerar uma linha abaixo por achado "fazer" de todos os módulos do `analise.md`, na ordem do `plan.md` | T001, 05-068 | | — |
| ~~T003~~ | APP-004: token de login e id de sessão fora dos logs DEBUG | T001a | [P] | #225 |
| ~~T004~~ | APP-016: imagem do `app` sem root e sem JaCoCo fora do `blackbox` | T001a | [P] | #225 |
| ~~T005~~ | APP-028: novas tentativas com `@Retryable` e desistência ao ser interrompido | T001a | [P] | #225 |
| ~~T006~~ | EMS-005: rota sem permissão recebe 403 no `email-service` | T001a | [P] | #225 |
| ~~T007~~ | TST-005: comentários `// given`, `// when` e `// then` nos testes antigos, com a ação separada da asserção | T001c, T001d | | #225 |
| T008 | EMS-014 e CFG-007: imagens do `email-service` e do `config-server` sem root. A decisão era fazer junto com o APP-016, mas a T004 só tratou da imagem do `app` | T001a | | — |
| T0NN | <uma task por achado, citando o identificador do `analise.md`> | T002 | | — |
| T0NN | Abrir Issue para cada achado adiado durante a refatoração (com aval da Leila) | tasks de achado | | — |

## Registro

Um arquivo por task, em `registro/`. A data é a do merge em `development`.

- 2026-12-24, T001a: [`registro/T001a.md`](registro/T001a.md), [PR #232](https://github.com/lalgarve/jogo-acoes/pull/232).
- 2026-12-24, T003: [`registro/APP-004.md`](registro/APP-004.md), [PR #234](https://github.com/lalgarve/jogo-acoes/pull/234).
- 2026-12-24, T004: [`registro/APP-016.md`](registro/APP-016.md), [PR #235](https://github.com/lalgarve/jogo-acoes/pull/235).
- 2026-12-24, T005: [`registro/APP-028.md`](registro/APP-028.md), [PR #233](https://github.com/lalgarve/jogo-acoes/pull/233).
- 2026-12-24, T006: [`registro/EMS-005.md`](registro/EMS-005.md), [PR #236](https://github.com/lalgarve/jogo-acoes/pull/236).
- 2026-12-24, T001c e T001d: [`registro/TST-001-TST-002.md`](registro/TST-001-TST-002.md), [PR #238](https://github.com/lalgarve/jogo-acoes/pull/238).
- 2026-12-24, T003, correção: [`registro/APP-004.md`](registro/APP-004.md), [PR #240](https://github.com/lalgarve/jogo-acoes/pull/240). O que ficou em aberto sobre e-mails nos logs está na [Issue #245](https://github.com/lalgarve/jogo-acoes/issues/245).
- 2026-12-25, T007: [`registro/TST-005.md`](registro/TST-005.md), [PR #242](https://github.com/lalgarve/jogo-acoes/pull/242) (fase A) e [PR #243](https://github.com/lalgarve/jogo-acoes/pull/243) (fase B).
