# Spec: processo de testes

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

## Resumo

Os testes de uma feature passam a ser planejados antes das tasks, num arquivo próprio
(`tests.md`), e acompanhados até ficarem verdes. O código de teste marca as seções
given/when/then. Os testes de unidade passam a rodar separados dos que precisam de
infraestrutura, o que cria a camada rápida que a CI de `development` (spec
[05-067](../05-067-ci-em-dois-niveis/spec.md)) e o verification loop precisam.

## Motivação

Análise das classes de teste em `origin/development` (2026-12-01): 139 arquivos `.java` de teste,
cerca de 85 com `@Test`.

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

Problemas:

1. **Tudo roda junto.** Nenhum `pom.xml` configura surefire nem failsafe: o surefire roda todo
   `*Test` na fase `test`, e não existe nenhum `*IT`. O comando documentado é sempre
   `mvn -pl <módulo> -am verify`, que exige Postgres, LocalStack, DNS, `config-server` e
   `email-service` de pé, até para rodar um teste puro como `ReturnToValidatorTest`.
2. **O nome não diz a categoria.** `@SpringBootTest` com nome `*Test` (`SchemaLayoutTest`,
   `RecipientDomainVerifierTest`, `SwaggerUiAccessTest`, `RouteOwnershipTest`,
   `ImportDisposableDomainsJobTest` e outros); `@DataJpaTest` com nome de service
   (`UserServiceTest`, `CurrentUserServiceTest`); e `DnsMailDomainLookupTest`, sem anotação,
   consulta o DNS de teste em `localhost:1053`.
3. **Testes JPA compartilham o banco com o Cucumber**, que faz commit de verdade; os comentários
   de `AuditLogServiceTest` e `StubEmailSenderTest` pedem asserções tolerantes a linhas de outros
   testes.
4. **Testes são conferidos, não planejados.** O critério de exceções
   (constitution, "Critério de aceite: exceções e caminhos de erro exercitados por teste") é
   uma task no fim do `tasks.md`. O `plan-template.md` não tem seção de testes, e nada liga um
   requisito do `spec.md` ao teste que o prova.
5. **Seis classes usam Mockito, todas no `app`**, sem critério escrito de quando mock é aceitável
   diante de "Testes: preferir real a fake".

## Cenários (comportamento esperado)

Mudança de processo e de build; não há `.feature`.

## Requisitos funcionais

1. **`tests.md` por spec**, criado a partir de `templates/tests-template.md`, depois do
   `plan.md` e antes do `tasks.md`. Uma linha por teste planejado, com:
   - requisito do `spec.md` (ou caminho de erro) que ele prova;
   - categoria (unidade, JPA, integração, aceitação, black-box);
   - `Classe#método` (ou arquivo `.feature` + nome do cenário);
   - status: `planejado` → `vermelho` (commit `test:` com a falha registrada) → `verde`.
     A linha é riscada quando fica verde.
2. **Caminhos de erro planejados.** O `tests.md` lista as classes de exceção e os ramos de erro
   previstos no `plan.md`, cada um com o teste que vai exercitá-lo. O que não terá teste é
   justificado ali, antes da implementação.
3. **O que não será testado, e por quê**, numa seção do `tests.md`.
4. **As tasks nascem do `tests.md`.** O `tasks-template.md` referencia as linhas do `tests.md` em
   vez de repetir o critério de exceções.
5. **Referências conferidas.** Um script (`scripts/check-tests-md.sh` ou equivalente) confere que
   cada `Classe#método` citado num `tests.md` existe no código. A spec 05-067 o roda no
   verification loop e na CI.
6. **Given/when/then no código.** Todo teste novo ou alterado marca as seções com comentários
   `// given`, `// when`, `// then`, nessa ordem, com um único `// when`. `// given` pode faltar
   quando não há preparação. Não se aplica a regras ArchUnit nem a steps do Cucumber. A
   verificação automática é um check de Checkstyle (specs 05-067 e 05-068).
7. **Unidade separada de integração.**
   - surefire (`mvn test`, fase `test`): unidade pura, Mockito e ArchUnit; não precisa de nenhuma
     infraestrutura;
   - failsafe (`*IT`, fase `integration-test`): JPA, `@SpringBootTest`, `@QuarkusTest`,
     Cucumber e qualquer teste que use infraestrutura;
   - JaCoCo junta as duas execuções antes do `check`;
   - `mvn test` passa a ser a camada rápida; `mvn verify` continua sendo a suíte completa.
8. **Renomear as classes** fora da convenção, incluindo as listadas em "Motivação".
9. **Regra ArchUnit em cada módulo:** classe com `@SpringBootTest`, `@DataJpaTest`,
   `@QuarkusTest` ou `@Cucumber` termina em `IT`. O caso de `DnsMailDomainLookupTest` (sem
   anotação) é coberto por revisão desta spec e por uma regra extra (decisão em aberto 3).
10. **Critério para mock** escrito na constitution (seção de testes): quando Mockito é aceitável
    e quando o teste deve usar a dependência real.

## Requisitos não-funcionais

- `mvn test` em qualquer módulo roda sem Docker de pé e termina sem erro de conexão.
- O número total de testes executados por `mvn verify` não diminui com a separação
  (contagem antes e depois no `Registro`).
- A cobertura do JaCoCo não cai por causa da separação (o relatório junta as duas execuções).

## Fora de escopo

- As pipelines de CI e o verification loop (spec 05-067).
- O check de Checkstyle em si (código no repositório de skills, spec 05-068).
- Converter os testes existentes para given/when/then de uma vez (decisão em aberto 2).
- Criar `tests.md` retroativo para specs já implementadas.

## Decisões em aberto

1. **Mecanismo da separação.** Proposta: sufixo `*IT` + failsafe. Alternativa: `@Tag` +
   `groups` no surefire, que evita renomear, mas é mais fácil esquecer a tag do que o sufixo.
2. **Given/when/then nos testes existentes.** Converter só quando o teste for tocado, ou converter
   todos nesta spec? Proposta: só quando tocado; o Checkstyle começa como aviso nos antigos.
3. **Teste sem anotação que usa infraestrutura** (caso `DnsMailDomainLookupTest`). Proposta:
   regra ArchUnit que proíbe `*Test` de depender das classes de `testsupport` que falam com
   infraestrutura, mais revisão manual nesta spec.
4. **`ArchitectureTest` da `email-lambda` como `@QuarkusTest`.** Investigar se o Quarkus exige
   isso; se não, vira teste de unidade como nos outros módulos.
