# Ambiente de teste deste projeto

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). Os princípios estão na constitution,
seções "Testes exigem a infraestrutura de pé" e "Verificação manual: comandos prontos para
copiar".

## Infraestrutura dos testes

Os testes rodam contra o ambiente `docker`: banco, fila e e-mail emulados pelo LocalStack. Tudo
o que o teste usa (bancos, LocalStack, DNS de teste, `config-server`, serviços) é levantado antes,
fora do Maven. Nenhum teste sobe container: nem por Testcontainers, nem pelo Dev Services do
Quarkus. Iniciar o próprio serviço na JVM (`@SpringBootTest`, `@QuarkusTest`) continua permitido.
Um teste de arquitetura em cada módulo impede o uso de Testcontainers (spec 05-053). Como todo
lugar onde o projeto roda tem Docker, não há caso legítimo para pular um teste por falta de
infraestrutura. Deixar o Maven subir containers dava problema (spec 05-028), e um container que a suíte
sobe sozinha não é o mesmo ambiente que o resto dos testes usa.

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
