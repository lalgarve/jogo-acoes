# Tasks: repositório de skills

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Issue-épico: [#221](https://github.com/lalgarve/jogo-acoes/issues/221). As tarefas abaixo viram
checklist dela.

Nenhuma task começa sem pedido explícito. Criar o repositório é pedido da Leila, não da sessão.
O check de Checkstyle segue a fase vermelha (testes com exemplos válidos e inválidos antes do
código do check).

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| ~~T001~~ | ~~Resolver as decisões em aberto da `spec.md` num commit `decision:`~~ | — | | #221 |
| T002 | Analisar as quatro referências e preencher a tabela do `plan.md` (licença incluída); decidir a licença do `dev-process` num commit `decision:` | — | [P] | #221 |
| T003 | Criar o repositório (pela Leila; feito em 2026-12-02) e o esqueleto: marketplace, `LICENSE`, CI de pares pt/en | T001, T002 | | #221 |
| T004 | Mover a constitution agnóstica (saída da spec 05-065) | T003, 05-065 | | #221 |
| T005 | Skills do processo, uma por commit, pt + en | T002, T003, 05-065 | | #221 |
| T006 | `tests.md` desta spec (template `templates/tests-template.md`, spec 05-066): o check de given/when/then (requisito 5) e a checagem de pares pt/en da CI (requisito 4), com os caminhos de erro | T001 | [P] | #221 |
| T007 | Check de Checkstyle: testes do `tests.md` com arquivos de exemplo (vermelho), depois o check; publicação no Maven Central | T003, T006 | | #221 |

## Registro

- 2026-12-02, T001: decisões da Leila, uma por commit `decision:` (registradas na `spec.md` e no
  `plan.md`):
  - nome das skills em inglês, com linha nova na tabela "Idioma" da constitution (`7c9748d`);
  - repositório `dev-process`, público (`542b836`); criado pela Leila, link e licença como
    decisão (`71518e8`);
  - check no Maven Central, par em inglês `SKILL.en.md`, constitution como arquivo e skill
    (`c05e25a`); namespace `dev.leilaalgarve` já verificado no Central (`ec8f790`).
  - A licença passa para a T002 (depende das licenças das referências); a T003 passa a depender
    da T002, porque o `LICENSE` entra no esqueleto.
  - Spec aprovada; Issue-épico criada: #221.
  - Task nova T006, `tests.md` (a spec tem código testável, regra da spec 05-066); o check de
    Checkstyle passou de T006 para T007 e depende dela.
