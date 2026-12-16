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
| ~~T003~~ | ~~Criar o repositório (pela Leila; feito em 2026-12-02) e o esqueleto: marketplace, `LICENSE`, CI de pares pt/en~~ | T001, T002 | | #221 |
| ~~T004~~ | ~~Mover a constitution agnóstica (saída da spec 05-065)~~ | T003, 05-065 | | #221 |
| ~~T005~~ | ~~Skills do processo, uma por commit, pt + en~~ | T002, T003, 05-065 | | #221 |
| ~~T006~~ | ~~`tests.md` desta spec (template `templates/tests-template.md`, spec 05-066): o check de given/when/then (requisito 5) e a checagem de pares pt/en da CI (requisito 4), com os caminhos de erro~~ | T001 | [P] | #221 |
| ~~T007~~ | ~~Check de Checkstyle: testes do `tests.md` com arquivos de exemplo (vermelho), depois o check; publicação no Maven Central~~ | T003, T006 | | #221 |
| ~~T008~~ | ~~Fase vermelha de código novo (requisito 8): frase na seção "Fase vermelha" da constitution agnóstica e detalhe na skill `red-phase` (pt + en); no `jogo-acoes`, já feito em 2026-12-04~~ | T004, T005 | | #221 |
| ~~T009~~ | ~~Skill `gherkin` (pt + en), adaptada do guia da AutomationPanda (`gherkin-guidelines.md`, MIT) como na análise da T002: as regras do guia, com o nome de arquivo `.feature` seguindo o projeto (`processo/` do projeto); `NOTICE` com a fonte e a licença~~ | T005 |  | #221 |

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
- 2026-12-03, T003, checagem de pares pt/en no `dev-process` (branch `claude/upbeat-ramanujan-budj33`):
  - `fb5c34a` `test:`: os 11 testes do `tests.md` (`scripts/tests/test_check_skill_pairs.py`).
    Contra o código como estava, os 11 falhavam com `python3: can't open file
    '.../check_skill_pairs.py'`: falha de ambiente, que não conta. A sessão parou e perguntou; a
    Leila escolheu um stub no commit de teste.
  - `7fcfd13` `test:`: stub que só lê `--root`/`--base` e sai com 0. `python3 -m pytest -q
    scripts/tests`: `7 failed, 4 passed`. Os 7 de erro falham pela asserção do código de saída:
    `test_reports_missing_en`, `test_reports_missing_pt`, `test_reports_missing_link_to_en`,
    `test_reports_link_not_at_top`, `test_reports_change_to_one_side_only` e
    `test_reports_every_problem_in_one_run` com `assert 0 == 1`;
    `test_fails_when_base_ref_is_missing` com `assert 0 == 2`. Os 4 que passam já contra o stub
    são os de aceitação (`test_accepts_complete_pair`, `test_accepts_change_to_both_sides`,
    `test_ignores_files_outside_skill_folders`,
    `test_accepts_one_side_change_with_declared_exemption`): um script que não checa nada aceita
    tudo; eles protegem contra falso positivo depois que a checagem existir.
  - `88e52dd` `feat:`: `scripts/check_skill_pairs.py`. `python3 -m pytest -q scripts/tests`:
    `11 passed`. Contra o próprio repositório: `--root . --base 36b42dd` sai com 0.
  - `f238fc2` `ci:`: `.github/workflows/ci.yml` roda os testes e a checagem a cada push e PR
    (base: a da PR, ou o push anterior; branch novo só checa as pastas). Primeira execução:
    <https://github.com/lalgarve/dev-process/actions/runs/47012060048>, `success`.
  - Falta a conferência manual do `tests.md` (CI vermelha com uma skill sem `SKILL.en.md`).
- 2026-12-03: requisito 8 e task T008 novos, a pedido da Leila: regra para a fase vermelha de
  código que ainda não existe (stub com resposta neutra no commit `test:`), na constitution do
  `dev-process` e na skill `red-phase`. Origem: a parada da T003 na checagem de pares.
- 2026-12-04, T003, conferência manual do `tests.md`: branch temporário
  `claude/t003-manual-red-check` no `dev-process` (commit `7041bc1`) com `skills/manual-check/`
  só com `SKILL.md`. CI <https://github.com/lalgarve/dev-process/actions/runs/47253752161>:
  `failure`; o passo "Test the pair check" passou (`11 passed`) e o passo "Check skill pairs"
  saiu com 1, mostrando `No base commit (new branch): checking folders only.` e
  `skills/manual-check: missing SKILL.en.md`. T003 concluída. O branch local foi apagado; apagar
  o remoto pela sessão (`git push origin --delete`) foi recusado pelo proxy (HTTP 403), então ele
  fica para a Leila apagar no GitHub.
- 2026-12-04, T008 (parte do `jogo-acoes`): a Leila decidiu que a regra já vale aqui.
  Constitution, "Fase vermelha": parágrafo do stub com resposta neutra.
  `memory/processo/procedimentos.md`, "Fase vermelha": item 3 com o detalhe e o exemplo. Falta a
  parte do `dev-process` (constitution agnóstica e skill `red-phase`), depois da T004 e da T005.
- 2026-12-04, T004: `constitution/constitution.md` no `dev-process` (commit `1d76465`), copiada
  de `memory/constitution.md` deste repositório. Só mudou o que a prendia ao `jogo-acoes` (69
  linhas no `diff`):
  - cabeçalho: diz que o arquivo vem do `dev-process`, que o projeto que adota guarda o detalhe
    em `memory/processo/` e que os procedimentos são as skills; origem: spec 05-065 daqui;
  - links `processo/<arquivo>.md` viraram referência em texto ao arquivo do projeto que adota
    (não há esses arquivos no `dev-process`);
  - links para `procedimentos.md` viraram o nome da skill: `commit`, `new-spec`,
    `validate-mermaid`, `red-phase`;
  - saíram os números de spec daqui (05-066, 05-067, 05-068, 05-071) e o sufixo "— a partir da
    Iteração 5" de dois títulos (o começo do título não mudou, então quem cita pelo nome continua
    achando).
  - O texto das regras não mudou, inclusive o parágrafo do stub da fase vermelha: a parte da
    constitution da T008 já está feita no `dev-process`; falta a skill `red-phase`.
  - Ficaram referências a Java e ao ecossistema (título "Baseline Java e upgrades de LTS",
    "serviço Java" na fronteira entre módulos, JPA, Cucumber, Checkstyle), como exemplo.
  `check_skill_pairs.py --root .`: sai com 0 (a pasta `constitution/` não é skill).
- 2026-12-04, T005: nove skills no `dev-process`, um commit `feat:` por skill, cada uma com
  `SKILL.md` (pt) e `SKILL.en.md` (en): `constitution` (`8df444b`), `commit` (`03cca14`),
  `open-pr` (`eb2c1b9`), `epic-issue` (`18874e0`), `new-spec` (`d076e86`), `red-phase`
  (`b31f9c5`), `exception-inventory` (`83242f6`), `manual-verification` (`6f13cff`),
  `validate-mermaid` (`b6c1374`). As oito do requisito 2 mais a `constitution` (estrutura do
  `plan.md`). O conteúdo vem da constitution e do `memory/processo/procedimentos.md` daqui, sem
  os detalhes do `jogo-acoes`, que ficam no `processo/` do projeto que adota.
  - Adaptado de `addyosmani/agent-skills` (MIT), como na análise da T002: `commit`
    (`git-workflow-and-versioning`), `new-spec` (`spec-driven-development`,
    `planning-and-task-breakdown`), `red-phase` (`test-driven-development`, padrão "reproduzir
    antes de corrigir"). Cada arquivo diz a fonte no topo; `NOTICE` e
    `licenses/addyosmani-agent-skills.txt` entraram no commit da `commit`. A `open-pr` não
    aproveitou conteúdo de lá (trunk-based e feature flag foram descartados), então não cita fonte.
  - `check_skill_pairs.py --root . --base 1d76465`: sai com 0. `claude plugin validate .`:
    "Validation passed", com as nove skills listadas (`dev-process:<skill>`); único aviso: sem
    ícone. CI: <https://github.com/lalgarve/dev-process/actions/runs/47255404865>, `success`.
  - A skill `gherkin`, que a análise da T002 propôs adaptar do guia da AutomationPanda, não entrou:
    não está no requisito 2. Fica para decidir.
- 2026-12-04, T008 (fim): a parte do `dev-process` está na constitution agnóstica (parágrafo do
  stub, copiado na T004) e na skill `red-phase` (passo 3 e o exemplo da checagem de pares).
- 2026-12-04: task nova T009, a pedido da Leila: a skill `gherkin` proposta na análise da T002.
- 2026-12-04, T009: skill `gherkin` no `dev-process` (commit `39101e9`), `SKILL.md` e
  `SKILL.en.md`, adaptada do `gherkin-guidelines.md` da AutomationPanda: princípios, formatação,
  `Feature`/`Background`/vocabulário, cenários, passos, checklist e esqueleto. Mudança em relação
  ao guia: nome e pasta dos `.feature` seguem o projeto, em vez de kebab-case; `Rule` entra na
  lista de seções indentadas. `NOTICE` e `licenses/automationpanda-gherkin-guidelines-for-ai.txt`
  no mesmo commit. Checagem de pares: 0. `claude plugin validate .`: "Validation passed", com
  `dev-process:gherkin`. CI: <https://github.com/lalgarve/dev-process/actions/runs/47255893552>,
  `success`. Os `.feature` do `jogo-acoes` que divergem (ex.: "should" no `Then`, "click the
  \"create\" button") ficam para a análise da 05-068.
- 2026-12-04, T007 (vermelho): módulo `checkstyle-checks` no `dev-process` (commit `0ada1e7`),
  `dev.leilaalgarve.devprocess:checkstyle-checks:0.1.0-SNAPSHOT`, Checkstyle 14.5.0. Os 13
  testes de `GivenWhenThenCheckTest` rodam o `Checker` real do Checkstyle num arquivo de exemplo
  por caso (`src/test/resources/.../Input*.java`); o teste de integração (invoker,
  `src/it/uses-check`) roda o check pelo `maven-checkstyle-plugin` 3.6.0 num build de exemplo
  com uma violação. O check é um stub sem tokens (regra do stub, requisito 8). `mvn -B verify`:
  - `Tests run: 13, Failures: 8, Errors: 0`. As oito falhas são de asserção
    (`AssertionFailedError`; ex.: `reportsViolationAtTestMethodLine`: "Expected size: 1 but
    was: 0"): `checksEveryKindOfTestMethod`, `reportsMissingWhen`, `reportsMissingThen`,
    `reportsMoreThanOneWhen`, `reportsSectionsOutOfOrder`, `reportsCombinedWhenThenComment`,
    `reportsCapitalizedMarker`, `reportsViolationAtTestMethodLine`.
  - Passam já com o stub, porque esperam nenhuma violação: `acceptsGivenWhenThenInOrder`,
    `acceptsMissingGivenWhenNothingToPrepare`, `ignoresNonTestMethods`, `ignoresArchUnitRules`,
    `ignoresCucumberStepDefinitions`. Viram prova de verdade no verde, junto com os outros.
  - Invoker: `uses-check ... FAILED`, "violation not reported; expected: SampleTest.java:8:5:
    Test method 'sendsTheEmail' has no '// when' comment: mark the action under test.
    [GivenWhenThen]". O build de exemplo carregou o check (o `checkstyle:check` rodou sem erro
    de configuração); falha só a asserção.
- 2026-12-04, T007 (verde): `GivenWhenThenCheck` no `dev-process` (commit `c984c87`), com as
  mensagens em `messages.properties`. Visita `METHOD_DEF` com nós de comentário; teste é método
  com `@Test`, `@ParameterizedTest`, `@RepeatedTest` ou `@TestFactory` (nome simples ou
  qualificado), fora de classe com `@AnalyzeClasses`. Marcador é comentário de linha cujo texto
  inteiro é `given`, `when` ou `then`, em minúscula. Uma violação por método, a primeira regra
  quebrada, na linha do tipo de retorno: maiúscula, comentário combinado, sem `// when`, mais de
  um `// when`, fora de ordem, sem `// then`. `mvn -B verify`: `Tests run: 13, Failures: 0`;
  invoker `uses-check ... SUCCESS`. Job `checkstyle-checks` na CI (commit `bca5f03`, Java 21,
  `mvn -B verify`): <https://github.com/lalgarve/dev-process/actions/runs/47258229389>,
  `success`. Falta a publicação no Maven Central; a T007 continua aberta.
- 2026-12-14, T007 (publicação, preparo): a Leila gerou a chave GPG (RSA 4096, impressão
  digital `9AE59A4D54FF929FC2C76856BE22E551A3AAF6C8`, válida até 2028-12-08), publicou em
  `keyserver.ubuntu.com` e `keys.openpgp.org` e cadastrou no `dev-process` os secrets
  `CENTRAL_USERNAME`, `CENTRAL_TOKEN`, `GPG_PRIVATE_KEY` e `GPG_PASSPHRASE`. No `dev-process`:
  perfil `release` no `pom.xml` (commit `9349665`: sources, javadoc, assinatura GPG,
  `central-publishing-maven-plugin` 0.12.0 com `autoPublish=false`, o deploy para em
  "validated" e é publicado à mão no portal) e workflow `release.yml` (commit `619e6b9`:
  roda com a tag `checkstyle-checks-v<versão>` e falha se a tag não bate com a versão do
  `pom.xml`). Conferido aqui com uma chave descartável: `mvn -Prelease verify` gera e assina
  os quatro arquivos. CI: <https://github.com/lalgarve/dev-process/actions/runs/49343210507>,
  `success`. A release em si ainda não rodou.
- 2026-12-16, T007 (fim):
  - O `main` do `dev-process` ficava em `-SNAPSHOT` e só muda por PR, então cada release exigiria
    uma PR de versão. Com a Leila, o `release.yml` passou a tirar a versão da tag (commit
    `acb3973`, [PR #2](https://github.com/lalgarve/dev-process/pull/2); a primeira foi a
    [PR #1](https://github.com/lalgarve/dev-process/pull/1), com todo o conteúdo da spec).
  - Tag `checkstyle-checks-v0.1.0` no `main` (`1a1ae09`), criada pela Leila: o proxy da sessão
    não deixa enviar tag. Primeira execução: falhou com "429 Too Many Requests" do Maven Central
    ao baixar o `versions-maven-plugin`, antes de assinar ou enviar qualquer coisa. Segunda
    tentativa: <https://github.com/lalgarve/dev-process/actions/runs/49720971357>, `success`;
    deployment `4405e114-bb61-44df-a38f-7ca2a07d6a2a` validado e publicado à mão pela Leila no
    portal.
  - Conferência manual (`tests.md`, "O que não será testado"): projeto de exemplo igual ao
    `src/it/uses-check`, com repositório Maven local vazio e
    `dev.leilaalgarve.devprocess:checkstyle-checks:0.1.0`. O `checkstyle:check` baixou o pom e o
    jar de `repo.maven.apache.org` e apontou `SampleTest.java:8:5: Test method 'sendsTheEmail'
    has no '// when' comment: mark the action under test. [GivenWhenThen]`. O `.asc` do jar,
    verificado com a chave pública do `keyserver.ubuntu.com`: "Good signature from \"Leila Otto
    Algarve (Maven Central)\"", impressão digital `9AE59A4D54FF929FC2C76856BE22E551A3AAF6C8`.
