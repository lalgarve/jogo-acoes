# Ambiente de teste deste projeto

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). Os princípios estão na constitution,
seções "Testes exigem a infraestrutura de pé", "Verificação manual: comandos prontos para
copiar" e "Categorias de teste".

## Infraestrutura dos testes

Os testes rodam contra o ambiente `docker`: banco, fila e e-mail emulados pelo LocalStack. Tudo
o que o teste usa (bancos, LocalStack, DNS de teste, `config-server`, serviços) é levantado antes,
fora do Maven. Nenhum teste sobe container: nem por Testcontainers, nem pelo Dev Services do
Quarkus. Iniciar o próprio serviço na JVM (`@SpringBootTest`, `@QuarkusTest`) continua permitido.
Um teste de arquitetura em cada módulo impede o uso de Testcontainers (spec 05-053). Como todo
lugar onde o projeto roda tem Docker, não há caso legítimo para pular um teste por falta de
infraestrutura. Deixar o Maven subir containers dava problema (spec 05-028), e um container que a suíte
sobe sozinha não é o mesmo ambiente que o resto dos testes usa.

## Categorias de teste neste projeto

| Categoria | Como aparece | Infraestrutura |
|---|---|---|
| Unidade | JUnit puro; `@ExtendWith(MockitoExtension.class)`; ArchUnit (`ArchitectureTest`) | nenhuma |
| Persistência (JPA) | `@DataJpaTest` com `@AutoConfigureTestDatabase(replace = Replace.NONE)` | o Postgres do ambiente `docker` |
| Integração | `@SpringBootTest`; `@QuarkusTest` na `email-lambda` | o ambiente `docker` inteiro |
| Aceitação | Cucumber (`.feature` em `src/test/resources/features`) | o ambiente `docker` inteiro |
| Black-box | `blackbox-tests/` (`behave` + `pytest`), fora do reator Maven | a aplicação de pé (`scripts/cloud-up.sh` numa sessão de nuvem) |

### Nome da classe de teste

O sufixo do nome diz se o teste precisa de infraestrutura, e o Maven decide por ele quem roda
(spec [05-069](../../specs/05-069-refatoracao-guiada-pela-analise/spec.md), TST-001 e TST-002):

| Sufixo | Categorias | Plugin | Comando |
|---|---|---|---|
| `*Test` | unidade, com ou sem mock, e regras de arquitetura | surefire | `mvn test` (sem nada de pé) ou `mvn verify` |
| `*IT` | persistência, integração e aceitação (`RunCucumberIT`) | failsafe | só `mvn verify`, com o ambiente de pé |

- O que decide é o que o teste usa, não a anotação: `DnsMailDomainLookupIT` e
  `ConfigServerCredentialsIT` não têm anotação de teste do Spring, mas um consulta o DNS de teste
  e o outro sobe a aplicação.
- O `IT` substitui `Test` ou `IntegrationTest`: `UserServiceIT`, e não `UserServiceTestIT` nem
  `UserServiceIntegrationIT`.
- O `mvn test` não roda nenhum `*IT` e não avisa. Para saber se a suíte inteira passa, o comando é
  `mvn verify`.
- No `app` e no `email-service`, o JaCoCo junta as duas execuções em `target/jacoco-merged.exec`. O
  relatório, e o piso de 80% do `app`, usam esse arquivo, então só o `mvn verify` gera o relatório.

Desvios conhecidos, levantados na spec
[05-066](../../specs/05-066-processo-de-testes/spec.md) e avaliados na análise da spec
[05-068](../../specs/05-068-analise-do-codigo-com-skills/spec.md): o `ArchitectureTest` da
`email-lambda` é `@QuarkusTest`; `DnsMailDomainLookupIT` não tem anotação e usa o DNS de teste.

## Subir o ambiente para uma verificação manual

O padrão é a sequência da seção 3 do caderno de testes (`docs/disciplina/caderno-de-testes.md`),
com o overlay `blackbox`:

```bash
export COMPOSE_FILE=docker-compose.yml:docker-compose.blackbox.yml
docker compose up -d --wait --build db db-email-service localstack
./scripts/test-api-key.sh restore
docker compose up -d --wait --build email-service
./scripts/test-api-key.sh restore
docker compose up -d --wait --build app
```

**Nunca** escrever só "com `docker compose up`": sozinho ele não funciona, porque sem o
`test-api-key.sh restore` entre as subidas o `email-service` responde 401 e o `app` não sobe.

Os comandos são em bash (WSL), como no caderno de testes.
