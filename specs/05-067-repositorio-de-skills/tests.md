# Tests: repositório de skills

Plano de testes da feature: cada requisito do `spec.md` e cada caminho de erro do `plan.md`
ligado ao teste que o prova. Escrito depois do `plan.md` e antes da implementação (T006), e
acompanhado até todos os testes ficarem verdes.

O código testável desta spec fica no [`dev-process`](https://github.com/lalgarve/dev-process),
não no `jogo-acoes`:

- **Checagem de pares pt/en** (requisito 4): um script rodado na CI do `dev-process`. Testes em
  `scripts/tests/test_check_skill_pairs.py` (pytest), cada um num repositório git temporário
  com pastas de skill montadas pelo próprio teste. Implementação na T003.
- **Check de Checkstyle de given/when/then** (requisito 5): o módulo `checkstyle-checks`.
  Testes em `GivenWhenThenCheckTest`, com o harness de teste do próprio Checkstyle e um arquivo
  `.java` de exemplo por caso; o pacote é definido na T007. Implementação na T007.

## Testes planejados

### Checagem de pares pt/en (requisito 4)

| Requisito / caminho de erro | Categoria | Teste | Status |
|---|---|---|---|
| ~~R4: skill com `SKILL.md` e `SKILL.en.md`, e o link no topo do `SKILL.md`, passa~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_accepts_complete_pair`~~ | ~~verde~~ |
| ~~R4: mudança que altera os dois arquivos da skill passa~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_accepts_change_to_both_sides`~~ | ~~verde~~ |
| ~~R4: arquivos fora de `skills/<nome>/` (README, `.gitkeep`, manifestos) não entram na checagem~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_ignores_files_outside_skill_folders`~~ | ~~verde~~ |
| ~~R4: mudança num lado só passa quando o commit traz o trailer `Skill-Pair-Exempt: <skill>: <motivo>`~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_accepts_one_side_change_with_declared_exemption`~~ | ~~verde~~ |
| ~~E1~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_reports_missing_en`~~ | ~~verde~~ |
| ~~E2~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_reports_missing_pt`~~ | ~~verde~~ |
| ~~E3~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_reports_missing_link_to_en`~~ | ~~verde~~ |
| ~~E4~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_reports_link_not_at_top`~~ | ~~verde~~ |
| ~~E5~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_reports_change_to_one_side_only`~~ | ~~verde~~ |
| ~~E6~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_fails_when_base_ref_is_missing`~~ | ~~verde~~ |
| ~~E7~~ | ~~unidade~~ | ~~`test_check_skill_pairs.py::test_reports_every_problem_in_one_run`~~ | ~~verde~~ |

### Check de Checkstyle de given/when/then (requisito 5)

| Requisito / caminho de erro | Categoria | Teste | Status |
|---|---|---|---|
| ~~R5: `// given`, `// when`, `// then`, nessa ordem, passa~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#acceptsGivenWhenThenInOrder`~~ | ~~verde~~ |
| ~~R5: sem `// given` (nada a preparar), passa~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#acceptsMissingGivenWhenNothingToPrepare`~~ | ~~verde~~ |
| ~~R5: vale para `@ParameterizedTest`, `@RepeatedTest` e `@TestFactory`, não só `@Test`~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#checksEveryKindOfTestMethod`~~ | ~~verde~~ |
| ~~R5: métodos que não são teste (auxiliar, `@BeforeEach`, `@AfterEach`) ficam de fora~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#ignoresNonTestMethods`~~ | ~~verde~~ |
| ~~R5: regras de arquitetura (campo `@ArchTest`; classe com `@AnalyzeClasses`) ficam de fora~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#ignoresArchUnitRules`~~ | ~~verde~~ |
| ~~R5: steps do Cucumber (`@Given`, `@When`, `@Then`) ficam de fora~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#ignoresCucumberStepDefinitions`~~ | ~~verde~~ |
| ~~R5: o artefato funciona num build Maven com o `maven-checkstyle-plugin`, como o `jogo-acoes` vai usar~~ | ~~integração~~ | ~~invoker `checkstyle-checks/src/it/uses-check` (build de exemplo, uma violação esperada)~~ | ~~verde~~ |
| ~~E8~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#reportsMissingWhen`~~ | ~~verde~~ |
| ~~E9~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#reportsMissingThen`~~ | ~~verde~~ |
| ~~E10~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#reportsMoreThanOneWhen`~~ | ~~verde~~ |
| ~~E11~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#reportsSectionsOutOfOrder`~~ | ~~verde~~ |
| ~~E12~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#reportsCombinedWhenThenComment`~~ | ~~verde~~ |
| ~~E13~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#reportsCapitalizedMarker`~~ | ~~verde~~ |
| ~~E14~~ | ~~unidade~~ | ~~`GivenWhenThenCheckTest#reportsViolationAtTestMethodLine`~~ | ~~verde~~ |

- **Requisito / caminho de erro:** `R4` e `R5` são os requisitos funcionais 4 e 5 do `spec.md`;
  `E<n>` é um item de "Caminhos de erro previstos". Um requisito pode ter mais de uma linha.
- **Categoria:** constitution, "Categorias de teste". Nenhum teste usa mock.
- **Teste:** `arquivo::função` para pytest, `Classe#método` para JUnit.
- **Status:** `planejado` → `vermelho` → `verde`; a linha é riscada no verde.

## Caminhos de erro previstos

Nenhum dos dois cria classe de exceção própria: o script sai com código diferente de zero e uma
mensagem por problema; o check registra uma violação do Checkstyle.

| ID | Exceção ou ramo de erro | Onde nasce | Teste |
|---|---|---|---|
| E1 | Skill sem `SKILL.en.md` | checagem de pares | `test_reports_missing_en` |
| E2 | Skill sem `SKILL.md` (só o inglês) | checagem de pares | `test_reports_missing_pt` |
| E3 | `SKILL.md` sem link para o `SKILL.en.md` | checagem de pares | `test_reports_missing_link_to_en` |
| E4 | Link existe, mas não no topo (topo = primeira linha depois do frontmatter) | checagem de pares | `test_reports_link_not_at_top` |
| E5 | Mudança que altera só um lado do par, sem o trailer `Skill-Pair-Exempt: <skill>: <motivo>` | checagem de pares | `test_reports_change_to_one_side_only` |
| E6 | Ref de base do diff não existe (ex.: clone raso na CI): falha com mensagem, nunca passa em silêncio | checagem de pares | `test_fails_when_base_ref_is_missing` |
| E7 | Vários problemas: todos aparecem na mesma execução, não só o primeiro | checagem de pares | `test_reports_every_problem_in_one_run` |
| E8 | Teste sem `// when` | check | `reportsMissingWhen` |
| E9 | Teste sem `// then` | check | `reportsMissingThen` |
| E10 | Mais de um `// when` | check | `reportsMoreThanOneWhen` |
| E11 | Seções fora de ordem (`// then` antes de `// when`; `// given` depois de `// when`) | check | `reportsSectionsOutOfOrder` |
| E12 | `// when / then` num comentário só (estilo das skills de Spring Boot) | check | `reportsCombinedWhenThenComment` |
| E13 | Marcador com maiúscula (`// Given`) é tratado como marcador errado | check | `reportsCapitalizedMarker` |
| E14 | A violação aponta a linha do método de teste, com mensagem que diz qual regra falhou | check | `reportsViolationAtTestMethodLine` |

## O que não será testado, e por quê

- **O workflow da CI do `dev-process` em si** (o arquivo `.github/workflows/`): só chama o
  script já testado. É conferido uma vez à mão, na T003, com uma PR de teste que tira um
  `SKILL.en.md` e precisa ficar vermelha.
- **Quais testes do `jogo-acoes` o check alcança** (só os escritos depois da spec 05-066): é
  configuração do `jogo-acoes`, feita na spec 05-071, não comportamento do check.
- **A publicação no Maven Central**: é um passo de release, conferido na T007 baixando o artefato
  publicado num build limpo, não um teste automatizado. Conferido em 2026-12-16 com a versão
  `0.1.0`: resultado no `Registro` do `tasks.md`.
- **Comentário de bloco (`/* given */`)**: o check reconhece só comentário de linha. Um bloco não
  conta como marcador e cai em E8 ou E9; não ganha teste próprio.
