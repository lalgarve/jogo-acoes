# Análise dos testes, classe por classe

Tabela do requisito 4 da [`spec.md`](spec.md), feita na T005a. Os achados de teste (`TST-`) e a
avaliação dos pontos que a spec 05-066 deixou para depois estão no [`analise.md`](analise.md),
seção "Testes (T005a)".

## Método

- **Versão analisada:** `development` em `42344a4`, a mesma da T002, com os commits desta spec
  por cima. Nenhum arquivo de teste mudou desde que a regra de given/when/then entrou na
  constitution (commit `523a2de`, 2026-12-02).
- **Levantamento:** um script leu todo `.java` em `*/src/test/java` dos quatro módulos. Para cada
  arquivo, ele anotou:
  - as anotações no começo da linha;
  - se a classe usa Mockito, ArchUnit ou Cucumber;
  - os sinais de infraestrutura, como `JdbcTemplate`, clientes HTTP, AWS e DNS;
  - os comentários `// given`, `// when` e `// then`.

  As classes com mock e as de categoria duvidosa foram lidas inteiras.
- **Categoria real:** pelo que a classe usa, como pedem as "Categorias de teste" da constitution.
  `@DataJpaTest` é persistência; `@SpringBootTest`, `@QuarkusTest` ou subir a aplicação à mão é
  integração; a suíte Cucumber é aceitação; o resto é unidade.
- **"O nome diz a categoria?":** o projeto ainda não tem convenção escrita, e esse é um dos
  desvios conhecidos da 05-066. A coluna usa a convenção que a maioria das classes já segue:
  - integração termina em `IntegrationTest`;
  - persistência termina em `RepositoryTest`;
  - unidade não leva `Integration` no nome.
- **Mock:** contra o "Critério para mock" da constitution.
- **given/when/then:** nenhuma classe usa os comentários `// given`, `// when` e `// then`.
  Todas são anteriores à regra, e a constitution manda converter também os antigos, por decisão
  tomada em TST-005. As regras de arquitetura e os *steps* do Cucumber continuam isentos. A tabela
  não tem coluna para isso.

**Uma correção ao levantamento da 05-066.** O `ArchitectureTest` da `email-lambda` não é
`@QuarkusTest`: é JUnit puro desde a spec 05-053 (2026-10-20). O `@QuarkusTest` aparece só num
javadoc dessa classe. Essa leitura errada também está em `memory/processo/ambiente-de-teste.md`
(TST-006).

## Contagem

141 arquivos de teste. A 05-066 contou 139 em 2026-12-01. Desses arquivos:
- 72 classes têm métodos de teste;
- 2 são suítes Cucumber;
- 22 são classes de *steps*;
- 45 são classes de apoio, como *Object Mothers*, *builders*, *hooks* e servidores falsos.

| Categoria real | `app` | `email-service` | `email-lambda` | `config-server` | 05-066 (`app`/`email-service`/`email-lambda`/`config-server`) |
|---|---|---|---|---|---|
| Unidade, sem mock | 10 | 4 | – | – | 10 / 3 / – / 1 |
| Unidade com Mockito | 6 | – | – | – | 6 / – / – / – |
| Unidade, arquitetura | 3 | 3 | 1 | 1 | 3 / 3 / 1 (como `@QuarkusTest`) / 1 |
| Persistência (`@DataJpaTest`) | 5 | – | – | – | 5 / – / – / – |
| Integração (`@SpringBootTest`, `@QuarkusTest`) | 19 | 16 | 1 | 1 | 19 / 15 / 1 / 1 |
| Integração sem anotação | – | 1 (DNS) | – | 1 (sobe a aplicação) | – / 1 / – / – |
| Aceitação (suíte Cucumber) | 1 | 1 | – | – | 1 / 1 / – / – |
| **Total** | **44** | **25** | **2** | **3** | |

Diferenças em relação à 05-066:
- **`email-service`:** uma unidade e uma integração a mais. O `ApiExceptionHandlerTest` é de
  2026-11-30, então a diferença vem do critério de contagem, que a 05-066 não registrou, e não de
  classes novas.
- **`config-server`:** o `ConfigServerCredentialsTest`, que a 05-066 contou como unidade, sobe a
  aplicação com `SpringApplicationBuilder`. Aqui ele conta como integração sem anotação.

**Nome × categoria:**
- 23 classes têm nome que não diz a categoria: 19 de integração sem `IntegrationTest` e 4 de
  persistência com nome de serviço;
- nenhuma classe de unidade tem `Integration` no nome.

**Mock:** das seis classes com Mockito, quatro atendem ao critério, uma atende em parte e uma não
atende (TST-004). Nenhum teste de integração usa `@MockitoBean`.

## Classes

### `app`

| Classe | Pacote | Testes | Categoria real | O nome diz a categoria? | Mock (critério da constitution) | Observação |
|---|---|---|---|---|---|---|
| `BlackboxProfileIntegrationTest` | blackbox | 1 | Integração | sim | — | testa o `AlwaysPassCaptchaVerifier`; sai junto com APP-001 |
| `AdministratorBootstrapTest` | bootstrap | 5 | Unidade com mock | sim | atende: decisão da própria classe (criar ou não o administrador); o `verify` é o efeito, porque a chamada é a decisão |  |
| `AltchaSmokeTest` | captcha | 2 | Unidade | sim | — | testa a biblioteca ALTCHA, não código do projeto; o javadoc diz "not yet wired", mas o captcha já está ligado (TST-007) |
| `ArchitectureTest` | common | 16 | Unidade (arquitetura) | sim | — |  |
| `ConfigServerClientIntegrationTest` | common | 2 | Integração | sim | — |  |
| `EnvironmentConfigLocationTest` | common | 1 | Unidade | sim | — |  |
| `LayerRulesTest` | common | 4 | Unidade (arquitetura) | sim | — |  |
| `ModuleDependencyGraphTest` | common | 5 | Unidade (arquitetura) | sim | — | testa o grafo usado pelas regras de arquitetura |
| `OpenApiRolesConsistencyTest` | common | 1 | Integração | não | — |  |
| `OpenApiRoutesConsistencyTest` | common | 2 | Integração | não | — |  |
| `RouteOwnershipTest` | common | 2 | Integração | não | — |  |
| `RunCucumberTest` | common | 0 | Aceitação | sim | — |  |
| `SchemaLayoutTest` | common | 3 | Integração | não | — |  |
| `ControllerLoggingAspectIntegrationTest` | common.logging | 1 | Integração | sim | — |  |
| `LogFormatterTest` | common.logging | 6 | Unidade | sim | — |  |
| `ProductionProfileSuppressesLoggingAspectsTest` | common.logging | 1 | Integração | não | — |  |
| `RepositoryLoggingAspectIntegrationTest` | common.logging | 1 | Integração | sim | — | `@SpringBootTest`, porque o `@DataJpaTest` não liga o aspecto |
| `CompetitionAccessResolverTest` | competition | 5 | Unidade | sim | — |  |
| `CompetitionEmailTest` | competition | 4 | Unidade | sim | — |  |
| `CompetitionLinkHandlerTest` | competition | 9 | Unidade com mock | sim | atende em parte: os testes de `consume` isolam decisões da classe; `completeRegistersTheNewPlayerAndConfirmsEntry` simula à mão o `save` de dois repositórios e prova sem banco um cadastro (TST-004) |  |
| `EntryRequestServiceIntegrationTest` | competition | 1 | Integração | sim | — |  |
| `PlayerManagementServiceIntegrationTest` | competition | 1 | Integração | sim | — |  |
| `PlayerSearchQueryIntegrationTest` | competition | 6 | Integração | sim | — |  |
| `PlayerSummaryQueryIntegrationTest` | competition | 5 | Integração | sim | — |  |
| `RecipientDomainRejectionIntegrationTest` | email | 5 | Integração | sim | — |  |
| `StubEmailSenderTest` | email | 3 | Persistência | não | — | teste do stub de produção no recorte JPA; muda com APP-002 |
| `EmailServiceClientIntegrationTest` | email.client | 25 | Integração | sim | — |  |
| `EmailTemplateSynchronizerTest` | email.client | 4 | Unidade | sim | — | só a parte sem rede (a lista de templates); o cliente é `null` |
| `EmailLinkUrlIntegrationTest` | link | 4 | Integração | sim | — |  |
| `LinkRouterKeyUniquenessTest` | link | 2 | Unidade com mock | sim | atende: os mocks só preenchem construtores e nunca são programados |  |
| `LinkServiceTest` | link | 1 | Unidade com mock | sim | atende: decisão da própria classe (token já usado); `verifyNoInteractions` confere o efeito de não seguir adiante |  |
| `LinksPropertiesTest` | link | 3 | Unidade | sim | — |  |
| `AuditLogServiceTest` | log | 2 | Persistência | não | — | teste de serviço no recorte JPA |
| `AuditLoggingIntegrationTest` | log | 6 | Integração | sim | — |  |
| `LogRepositoryTest` | log | 5 | Persistência | sim | — |  |
| `CurrentUserServiceTest` | loginsession | 4 | Persistência | não | — | teste de serviço no recorte JPA, com `@Import` de três serviços |
| `DeviceLabelResolverTest` | loginsession | 8 | Unidade | sim | — |  |
| `LoginLinkEmailTest` | loginsession | 1 | Unidade | sim | — |  |
| `LoginLinkHandlerTest` | loginsession | 6 | Unidade com mock | sim | atende: decisão de redirecionamento por papel |  |
| `LogoutWithoutLoginSessionIntegrationTest` | loginsession | 1 | Integração | sim | — |  |
| `ReturnToValidatorTest` | loginsession | 7 | Unidade | sim | — |  |
| `SpringSessionSmokeTest` | loginsession | 1 | Integração | não | — |  |
| `UserProvisioningServiceTest` | user | 4 | Unidade com mock | sim | não atende: `verify(save)` em repositório quando há efeito observável no banco, e um teste só confere a delegação (TST-004) |  |
| `UserServiceTest` | user | 4 | Persistência | não | — | teste de serviço no recorte JPA |

### `email-service`

| Classe | Pacote | Testes | Categoria real | O nome diz a categoria? | Mock (critério da constitution) | Observação |
|---|---|---|---|---|---|---|
| `RunCucumberTest` | (raiz) | 0 | Aceitação | sim | — |  |
| `ApiKeyIntegrationVerificationTest` | auth | 3 | Integração | não | — |  |
| `HmacPepperStartupCheckTest` | auth | 3 | Unidade | sim | — |  |
| `ApiExceptionHandlerTest` | common | 1 | Unidade | sim | — |  |
| `ArchitectureTest` | common | 10 | Unidade (arquitetura) | sim | — |  |
| `ConfigServerClientIntegrationTest` | common | 2 | Integração | sim | — |  |
| `EnvironmentConfigLocationTest` | common | 1 | Unidade | sim | — |  |
| `LayerRulesTest` | common | 4 | Unidade (arquitetura) | sim | — |  |
| `ModuleDependencyGraphTest` | common | 5 | Unidade (arquitetura) | sim | — | testa o grafo usado pelas regras de arquitetura |
| `SchemaLayoutTest` | common | 3 | Integração | não | — |  |
| `SwaggerUiAccessTest` | common | 5 | Integração | não | — |  |
| `SwaggerUiSwitchedOffTest` | common | 1 | Integração | não | — |  |
| `DisposableDomainImportQueueTest` | disposable | 1 | Integração | não | — |  |
| `DisposableDomainImportSchedulerTest` | disposable | 1 | Integração | não | — |  |
| `DisposableDomainLineProcessorTest` | disposable.batch | 3 | Unidade | sim | — |  |
| `ImportDisposableDomainsJobTest` | disposable.batch | 2 | Integração | não | — |  |
| `DnsMailDomainLookupTest` | domain | 9 | Integração (sem anotação, usa o DNS de teste) | não | — | sem anotação, consulta o DNS de teste em `localhost:1053` (desvio conhecido da 05-066) |
| `RecipientDomainVerifierTest` | domain | 3 | Integração | não | — |  |
| `DeadLetterBurstIntegrationTest` | send | 1 | Integração | sim | — |  |
| `DeadLetterConsumerIntegrationTest` | send | 4 | Integração | sim | — |  |
| `EmailQueuePublisherConcurrencyTest` | send | 1 | Integração | não | — |  |
| `EmailSendIdempotencyIntegrationTest` | send | 15 | Integração | sim | — |  |
| `SesTemplateClientIntegrationTest` | template | 1 | Integração | sim | — |  |
| `SesTemplateReconcilerIntegrationTest` | template | 4 | Integração | sim | — |  |
| `SesUnavailableIntegrationTest` | template | 3 | Integração | sim | — |  |

### `email-lambda`

| Classe | Pacote | Testes | Categoria real | O nome diz a categoria? | Mock (critério da constitution) | Observação |
|---|---|---|---|---|---|---|
| `ArchitectureTest` | (raiz) | 3 | Unidade (arquitetura) | sim | — | JUnit puro desde a 05-053 (2026-10-20); o "`@QuarkusTest`" da 05-066 era um javadoc (TST-006) |
| `EmailSendHandlerTest` | (raiz) | 9 | Integração | não | — | `@QuarkusTest` contra o LocalStack |

### `config-server`

| Classe | Pacote | Testes | Categoria real | O nome diz a categoria? | Mock (critério da constitution) | Observação |
|---|---|---|---|---|---|---|
| `ArchitectureTest` | (raiz) | 3 | Unidade (arquitetura) | sim | — |  |
| `ConfigServerCredentialsTest` | (raiz) | 1 | Integração (sem anotação) | não | — | sobe o `config-server` com `SpringApplicationBuilder`, sem anotação |
| `ConfigServerTest` | (raiz) | 5 | Integração | não | — |  |
