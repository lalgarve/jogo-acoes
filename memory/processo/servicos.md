# Módulos e serviços deste projeto

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). Os princípios estão na constitution,
seções "Fronteira entre módulos e serviços" e "Código de teste/dev nunca dentro da aplicação".

## Módulos

Exemplos de módulo no `app`: `user`, `competition`, `email`. Specs de origem das regras:
repositórios dentro do módulo dono (05-029), sem ciclo entre módulos e o módulo `email`
publicando interfaces que os clientes implementam (05-061), camadas controller → service →
repository (05-063).

Neste projeto (Spring), "acessar o banco" é usar `JdbcTemplate`, `JdbcClient`, `EntityManager`
ou `DataSource`, e o papel da classe vem da anotação ou do tipo do Spring Data.

## Como é verificado

`ArchitectureTest` em cada serviço (nenhuma classe do outro serviço,
nem no pacote raiz que eles compartilham; o cliente HTTP gerado só usado pelo *gateway*; nenhum
ciclo no grafo de dependências entre módulos, spec 05-061; as quatro regras de camada, spec
05-063) e o `maven-enforcer-plugin` com `bannedDependencies` em cada `pom.xml`.

## Exemplo

Spec `05-034-fronteira-sincrona-app-email-service`: o `app`
envia e-mail chamando o `email-service` por OpenFeign, com cliente gerado de
`docs/openapi-email-service.yaml` e `X-API-Key`; o `app` é dono do histórico de quem recebeu qual
link (`sent_email`), o `email-service` é dono dos templates, do registro do envio e da fila.

## Código de teste fora dos módulos de produção

Módulos de produção: `app/`, `email-service/`, `email-lambda/`. O código que existe só para
testar ou simular fica em módulo ou aplicação à parte, como a suíte `blackbox-tests/` (spec
05-015).
