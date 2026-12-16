# Tasks: <nome da feature>

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | <tarefa> | — | [P] | #<n> |
| T002 | <tarefa> | T001 | | #<n> |
| T0NN | Conferir o `tests.md`: todas as linhas verdes e riscadas, caminhos de erro incluídos; exceção ou ramo de erro que surgiu na implementação entra lá com o seu teste | todas as tasks de código | | #<n> |
| T0NN | Verificação manual (constitution, "Verificação manual: comandos prontos para copiar"), escrita abaixo da tabela | todas as tasks de código | | #<n> |

- **[P]** marca tarefas que não dependem umas das outras e podem ser feitas em qualquer
  ordem/em paralelo.
- Cada linha vira item da Issue-épico ou Issue própria: constitution, "Rastreamento de trabalho
  via Issues" (labels deste projeto em `memory/processo/issues.md`).
- Testes de cada task: os do `tests.md` que ela cobre. Seguem a constitution, "Fase vermelha:
  testes antes do código, com prova" (formato do registro em `memory/processo/procedimentos.md`),
  e o status de cada um é atualizado no `tests.md`.
- Spec sem código testável não tem `tests.md` nem a task de conferência dele: dizer isso acima da
  tabela.
- Marcar o ID como concluído (`~~T001~~` ou checkbox `[x]`) na mesma PR que resolve a task: constitution,
  "Rastreamento de trabalho via Issues".

## Registro

<data, task, comando rodado e resultado>
