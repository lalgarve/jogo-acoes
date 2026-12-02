# Tasks: processo de testes

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Issue-épico: [#219](https://github.com/lalgarve/jogo-acoes/issues/219). As tarefas abaixo viram
checklist dela.

Nenhuma task começa sem pedido explícito (constitution, "Nunca começar a implementar sem pedido
explícito"). Nenhuma task muda código; esta spec não tem fase vermelha nem `tests.md` (sem código testável;
ver `plan.md`).

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| ~~T001~~ | ~~Resolver a decisão em aberto da `spec.md` num commit `decision:`~~ | — | | #219 |
| ~~T002~~ | ~~`templates/tests-template.md`~~ | T001 | | #219 |
| ~~T003~~ | ~~`plan-template.md`, `tasks-template.md` e `specs/README.md` apontando para o `tests.md`~~ | T002 | | #219 |
| ~~T004~~ | ~~Constitution, seção de testes: `tests.md`, categorias de teste, given/when/then, critério para mock (no formato da spec 05-065)~~ | T001 | [P] | #219 |
| ~~T005~~ | ~~Conferir que só `memory/`, `templates/` e `specs/` mudaram (`git diff --stat origin/development`); registrar abaixo~~ | T002–T004 | | #219 |

## Registro

- 2026-12-02, T001: decisão da Leila, `tests.md` dispensado quando a spec não tem código
  testável. Registrada na `spec.md` (requisito 1 e "Decisões em aberto") e no `plan.md`; spec
  marcada como aprovada. Issue-épico criada: #219.
- 2026-12-02, T002: `templates/tests-template.md` criado, com o esqueleto do `plan.md` (tabela
  requisito/categoria/teste/status) e as seções "Caminhos de erro previstos" e "O que não será
  testado, e por quê". Ids `R<n>` (requisito do `spec.md`) e `E<n>` (caminho de erro) ligam as
  duas tabelas. O template diz quando o arquivo é dispensado (decisão da T001). A coluna
  "Categoria" cita as categorias da constitution sem nome de seção: a seção nasce na T004, e o
  template passa a citá-la pelo nome quando ela existir.
- 2026-12-02, T003:
  - `plan-template.md`: seção "Testes" apontando para o `tests.md`.
  - `tasks-template.md`: a task do critério de exceções virou a conferência do `tests.md` (todas
    as linhas verdes, caminhos de erro incluídos); os testes de cada task são os do `tests.md`;
    spec sem código testável diz isso acima da tabela.
  - `specs/README.md`: `tests.md` na árvore da pasta.
  - Fora da lista da task, pela mesma razão: `memory/processo/procedimentos.md`, "Nova spec",
    passa a listar o `tests-template.md`.
- 2026-12-02, T004: constitution com 397 linhas (eram 338).
  - "Documentação viva por feature": item `tests.md` (requisitos 1 e 2 da spec, com o porquê).
  - Seções novas: "Categorias de teste" (unidade, persistência (JPA), integração, aceitação,
    black-box), "Estrutura do teste: given/when/then" e "Critério para mock" (logo depois de
    "Testes: preferir real a fake", que ele detalha).
  - "Critério de aceite: exceções…": os caminhos de erro são planejados no `tests.md`.
  - `memory/processo/ambiente-de-teste.md`: tabela "Categorias de teste neste projeto" (anotação
    e infraestrutura de cada categoria) e os desvios do levantamento, encaminhados à 05-068.
  - `templates/tests-template.md`: a coluna "Categoria" cita as seções novas pelo nome (pendência
    da T002) e usa "persistência" no lugar de "JPA".
  - A conferência dos títulos citados (`chk.py`, da spec 05-065) dá o mesmo resultado de antes:
    nenhuma referência nova quebrada.
- 2026-12-02, T005: `git diff --stat origin/development` (base `446e902`), antes deste commit:

  ```
   memory/constitution.md                   | 66 ++++++++++++++++++++++++++++++--
   memory/processo/ambiente-de-teste.md     | 20 +++++++++-
   memory/processo/procedimentos.md         |  7 ++--
   specs/05-066-processo-de-testes/plan.md  |  1 +
   specs/05-066-processo-de-testes/spec.md  | 13 ++++---
   specs/05-066-processo-de-testes/tasks.md | 46 ++++++++++++++++++----
   specs/README.md                          |  1 +
   templates/plan-template.md               |  6 +++
   templates/tasks-template.md              |  9 +++--
   templates/tests-template.md              | 45 ++++++++++++++++++++++
   10 files changed, 191 insertions(+), 23 deletions(-)
  ```

  Só `memory/`, `templates/` e `specs/` mudaram: requisito não-funcional da spec atendido.
