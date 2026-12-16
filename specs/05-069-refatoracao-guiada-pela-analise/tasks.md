# Tasks: refatoração guiada pela análise

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Depende das specs 05-066, 05-067 e 05-068. Nenhuma task começa sem pedido explícito.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver a decisão em aberto da `spec.md` num commit `decision:` | — | | — |
| T001p | Instalar o plugin de skills com versão fixa e apontar a constitution para a versão do repositório de skills (requisito 6) | T001 | [P] | — |
| T001a | Contar os testes executados hoje por `mvn verify` e a cobertura de cada módulo; registrar abaixo | — | [P] | — |
| T001b | Regra ArchUnit de nome/categoria de teste (se aprovada na análise), rodada contra o código atual: lista de violações (vermelho). Commit `test:` | T001 | | — |
| T001c | Renomes aprovados na análise, num commit só de rename | T001b | | — |
| T001d | Separação no build (surefire/failsafe ou alternativa aprovada) + JaCoCo juntando execuções; conferir `mvn test` sem infra e `mvn verify` com a mesma contagem e cobertura da T001a | T001c | | — |
| T001e | `scripts/check-tests-md.sh` (se aprovado na análise), testado com um `tests.md` válido e um inválido | T001 | [P] | — |
| T002 | Gerar uma linha abaixo por achado "fazer" de todos os módulos do `analise.md`, na ordem do `plan.md` | T001, 05-068 | | — |
| T0NN | <uma task por achado, citando o identificador do `analise.md`> | T002 | | — |
| T0NN | Abrir Issue para cada achado adiado durante a refatoração (com aval da Leila) | tasks de achado | | — |

## Registro

<comandos rodados e resultados>
