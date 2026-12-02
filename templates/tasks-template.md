# Tasks: <nome da feature>

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | <tarefa> | — | [P] | #<n> |
| T002 | <tarefa> | T001 | | #<n> |
| T0NN | Critério de aceite de exceções (constitution, "Critério de aceite: exceções e caminhos de erro exercitados por teste"): listar cada exceção e branch de exceção e o teste que o exercita | todas as tasks de código | | #<n> |
| T0NN | Verificação manual (constitution, "Verificação manual: comandos prontos para copiar"), escrita abaixo da tabela | todas as tasks de código | | #<n> |

- **[P]** marca tarefas que não dependem umas das outras e podem ser feitas em qualquer
  ordem/em paralelo.
- Cada linha vira item da Issue-épico ou Issue própria: constitution, "Rastreamento de trabalho
  via Issues" (labels deste projeto em `memory/processo/issues.md`).
- Testes de cada task: constitution, "Fase vermelha: testes antes do código, com prova" (formato
  do registro em `memory/processo/procedimentos.md`).
- Marcar o ID como concluído (`~~T001~~` ou checkbox `[x]`) na mesma PR que resolve a task: constitution,
  "Rastreamento de trabalho via Issues".

## Registro

<data, task, comando rodado e resultado>
