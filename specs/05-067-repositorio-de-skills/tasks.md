# Tasks: repositório de skills

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Nenhuma task começa sem pedido explícito. Criar o repositório é pedido da Leila, não da sessão.
O check de Checkstyle segue a fase vermelha (testes com exemplos válidos e inválidos antes do
código do check).

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver as decisões em aberto da `spec.md` num commit `decision:` | — | | — |
| T002 | Analisar as quatro referências e preencher a tabela do `plan.md` (licença incluída) | — | [P] | — |
| T003 | Criar o repositório (pela Leila) e o esqueleto: marketplace, CI de pares pt/en | T001 | | — |
| T004 | Mover a constitution agnóstica (saída da spec 05-065) | T003, 05-065 | | — |
| T005 | Skills do processo, uma por commit, pt + en | T002, T003, 05-065 | | — |
| T006 | Skill do verification loop, chamando o script da spec 05-069 | T005, 05-069 | | — |
| T007 | Check de Checkstyle: testes com arquivos de exemplo (vermelho), depois o check; publicação | T001, T003 | [P] | — |
| T008 | `jogo-acoes`: instalar o plugin com versão fixa e apontar a constitution para a versão do repositório | T004–T006 | | — |

## Registro

<comandos rodados e resultados>
