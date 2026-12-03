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
| ~~T002~~ | ~~Analisar as quatro referências e preencher a tabela do `plan.md` (licença incluída); decidir a licença do `dev-process` num commit `decision:`~~ | — | [P] | #221 |
| T003 | Criar o repositório (pela Leila; feito em 2026-12-02) e o esqueleto: marketplace, `LICENSE`, CI de pares pt/en | T001, T002 | | #221 |
| T004 | Mover a constitution agnóstica (saída da spec 05-065) | T003, 05-065 | | #221 |
| T005 | Skills do processo, uma por commit, pt + en | T002, T003, 05-065 | | #221 |
| ~~T006~~ | ~~`tests.md` desta spec (template `templates/tests-template.md`, spec 05-066): o check de given/when/then (requisito 5) e a checagem de pares pt/en da CI (requisito 4), com os caminhos de erro~~ | T001 | [P] | #221 |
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
- 2026-12-02, T002: as quatro referências clonadas só para leitura (`git clone --depth 1`, versões
  no `plan.md`); licença lida do `LICENSE` de cada uma; skills listadas pelo frontmatter
  (`name`, `description`) e lidas as que tocam as regras daqui. Conflitos encontrados: Testcontainers
  e `// When / Then` juntos (`spring-boot-skills`, `testing-pyramid`), trunk-based e feature flag
  (`agent-skills`), nome de arquivo e forma do `Then` (guia de Gherkin). Tabela preenchida no
  `plan.md`, com as decisões como proposta. A licença do `dev-process` fica como proposta
  (Apache-2.0) até a decisão da Leila; a T002 só fecha com ela.
- 2026-12-02, T002 (fim): a Leila aprovou as decisões por skill da tabela e escolheu Apache-2.0
  para o `dev-process`, com `NOTICE` das fontes. Registrado no `plan.md` e na `spec.md`.
- 2026-12-02, T003 (parcial): esqueleto no `dev-process`, branch `claude/upbeat-ramanujan-budj33`,
  commit `d7d473c`: `.claude-plugin/marketplace.json` e `plugin.json` (`dev-process` 0.1.0,
  skills em `./skills`), `LICENSE` (texto oficial da Apache-2.0), `NOTICE` (as fontes entram no
  commit que trouxer o conteúdo adaptado), `README.md` em português e `README.en.md`.
  `claude plugin validate .` e `claude plugin validate .claude-plugin/marketplace.json`:
  "Validation passed" (único aviso: plugin sem ícone). Falta a checagem de pares pt/en na CI: é
  código testável, e o `tests.md` dela é a T006 (fase vermelha antes do código).
- 2026-12-02, T006: `tests.md` criado: 11 testes da checagem de pares (pytest) e 14 do check de
  given/when/then (13 de unidade com o harness do Checkstyle, 1 de integração com
  `maven-invoker-plugin`), com os caminhos de erro E1–E14 e o que não terá teste. Três decisões
  surgiram e estão em aberto no `plan.md`, com proposta: liberação de mudança num lado só,
  marcador com maiúscula, linguagem da checagem. As linhas que dependem delas estão marcadas
  "(proposta)" no `tests.md`. A T003 continua com a checagem de pares, testes vermelhos primeiro.
- 2026-12-03, T006 (fim): a Leila aceitou as três propostas: trailer
  `Skill-Pair-Exempt: <skill>: <motivo>` para mudança num lado só, `// Given` com maiúscula é
  violação, checagem de pares em Python 3 com pytest. `plan.md`, `spec.md` e `tests.md`
  atualizados.
