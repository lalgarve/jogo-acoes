# Banco de dados deste projeto

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). O princípio está na constitution,
seção "Banco de dados: um schema por serviço".

## Casos que motivaram a regra

Os padrões colidem assim que dois donos de tabelas se encontram: aconteceu de verdade com uma
biblioteca que trazia a própria `db/migration/V1__...sql` e quebrou o Flyway do serviço que a
usava (duas migrations `V1`); e dois Flyway no mesmo schema `public` dividem o mesmo histórico
padrão ou dependem da ordem em que rodam (`baseline-on-migrate`).

## Schemas deste projeto

Spec `05-032-schema-proprio-por-servico`:

| Dono | Schema | Migrations | Histórico do Flyway |
|---|---|---|---|
| `app` | `jogo_acoes` | `db/migration-jogo-acoes` | `jogo_acoes_schema_history` |
| `email-service` | `email_service` | `db/migration-email-service` | `email_service_schema_history` |
| CLI do `api-key` (outro repositório) | `api_key` | `db/migration-api-key` | `api_key_schema_history` |

O schema vai em `spring.datasource.hikari.schema` (vira o `search_path` de toda conexão do pool,
inclusive as do Flyway e do Spring Session JDBC), `spring.flyway.schemas`/`table`/`locations` e
`spring.jpa.properties.hibernate.default_schema`, todos no `application.yml` comum. Um teste
(`SchemaLayoutTest` em cada módulo) confere no banco real, depois do Flyway, que nada ficou no
`public`.
