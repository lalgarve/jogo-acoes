# Spec: processo de testes

**Status:** aprovada (Leila, 2026-12-02)
**Issue:** [#219](https://github.com/lalgarve/jogo-acoes/issues/219)
**Iteração:** iteration-5

## Resumo

Define como os testes de uma feature são planejados e escritos, **só no nível do processo**:
um arquivo próprio (`tests.md`) com template, criado antes das tasks e acompanhado até os testes
ficarem verdes; a convenção given/when/then; as categorias de teste; e o critério para mock.

Esta spec **não muda código**: nem de produção, nem de teste, nem `pom.xml`, nem scripts.
Renomear testes, separar unidade de integração no build e qualquer outra mudança no código só
acontecem depois da análise detalhada da spec
[05-068](../05-068-analise-do-codigo-com-skills/spec.md) (decisão da Leila, 2026-12-02).

## Motivação

Levantamento preliminar das classes de teste em `origin/development` (2026-12-01): 139 arquivos
`.java` de teste, cerca de 85 com `@Test`.

| Categoria | Precisa de infra? | app | email-service | email-lambda | config-server |
|---|---|---|---|---|---|
| Unidade pura (sem Spring, sem mock) | não | 10 | 3 | – | 1 |
| Unidade com Mockito | não | 6 | – | – | – |
| Arquitetura (ArchUnit) | não | 3 | 3 | 1 (`@QuarkusTest`) | 1 |
| JPA: `@DataJpaTest` com Postgres real (`Replace.NONE`) | Postgres | 5 | – | – | – |
| Integração `@SpringBootTest` | tudo | 19 | 15 | – | 1 |
| Integração `@QuarkusTest` | LocalStack | – | – | 1 | – |
| Aceitação (Cucumber, 14 `.feature`) | tudo | 1 suíte | 1 suíte | – | – |
| Sem anotação, mas usa infra | DNS | – | 1 | – | – |

O levantamento mostrou problemas de código (tudo roda junto no surefire; nomes que não dizem a
categoria; `DnsMailDomainLookupTest` sem anotação usando o DNS de teste). Esses problemas vão
para a análise da spec 05-068, que decide o que muda. Para o processo, o que importa é:

1. **Testes são conferidos, não planejados.** O critério de exceções
   (constitution, "Critério de aceite: exceções e caminhos de erro exercitados por teste") é
   uma task no fim do `tasks.md`. O `plan-template.md` não tem seção de testes, e nada liga um
   requisito do `spec.md` ao teste que o prova.
2. **Não há categorias de teste escritas.** Cada spec decide sozinha o que é "unidade" e o que é
   "integração".
3. **Não há convenção de estrutura dentro do teste.**
4. **Seis classes usam Mockito**, sem critério escrito de quando mock é aceitável diante de
   "Testes: preferir real a fake".

## Cenários (comportamento esperado)

Mudança só de documentação de processo; não há `.feature`.

## Requisitos funcionais

1. **`templates/tests-template.md`** e, a partir desta spec, um `tests.md` em toda spec que
   tenha código testável, criado depois do `plan.md` e antes do `tasks.md`. Spec sem código
   testável (só documentação, processo ou CI, como esta) não tem `tests.md`. Uma linha por teste
   planejado, com:
   - requisito do `spec.md` (ou caminho de erro) que ele prova;
   - categoria (requisito 4);
   - `Classe#método` (ou arquivo `.feature` + nome do cenário);
   - status: `planejado` → `vermelho` (commit `test:` com a falha registrada) → `verde`.
     A linha é riscada quando fica verde.
2. **Caminhos de erro e o que não será testado.** O `tests.md` tem uma seção com as classes de
   exceção e os ramos de erro previstos no `plan.md`, cada um com o teste que vai exercitá-lo, e
   outra com o que não terá teste e por quê, decidido antes da implementação.
3. **Templates ligados ao `tests.md`.** O `plan-template.md` e o `tasks-template.md` apontam
   para o `tests.md` em vez de repetir o critério de exceções; `specs/README.md` lista o arquivo.
4. **Categorias de teste** escritas na constitution: unidade (inclui Mockito e ArchUnit),
   JPA, integração, aceitação (Cucumber) e black-box, com o que cada uma pode usar de
   infraestrutura.
5. **Convenção given/when/then** na constitution: comentários `// given`, `// when`, `// then`,
   nessa ordem, com um único `// when`; `// given` pode faltar quando não há preparação; não se
   aplica a regras ArchUnit nem a steps do Cucumber. Vale para teste escrito a partir da
   aprovação desta spec. A verificação automática (check de Checkstyle) é da spec
   [05-067](../05-067-repositorio-de-skills/spec.md), ligada na CI pela
   [05-071](../05-071-ci-em-dois-niveis/spec.md).
6. **Critério para mock** escrito na constitution: quando Mockito é aceitável e quando o teste
   deve usar a dependência real.

## Requisitos não-funcionais

- Nenhum arquivo fora de `memory/`, `templates/` e `specs/` muda.

## Fora de escopo (vai para depois da análise da 05-068)

- Renomear classes de teste.
- Separar unidade de integração no build (surefire/failsafe, `*IT`, JaCoCo juntando execuções).
- Regra ArchUnit sobre nome ou categoria de teste.
- Script que confere as referências `Classe#método` dos `tests.md`.
- Converter testes existentes para given/when/then.
- O `ArchitectureTest` da `email-lambda` como `@QuarkusTest`.

A análise da 05-068 avalia esses pontos com o levantamento acima como ponto de partida, e o que
for decidido como "fazer" é implementado depois dela, na refatoração (spec
[05-069](../05-069-refatoracao-guiada-pela-analise/spec.md)).

## Decisões em aberto

Nenhuma. A decisão abaixo foi tomada pela Leila em 2026-12-02 e está no `plan.md`:

1. **`tests.md` em spec sem código testável** (só documentação, processo ou CI, como esta):
   dispensado. Se não há código testável, não há plano de testes.
