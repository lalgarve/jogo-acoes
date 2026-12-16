# Ambientes deste projeto

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). O princípio está na constitution,
seção "Nomenclatura de ambientes".

| Nome | O que descreve |
|---|---|
| `docker` | Infraestrutura real via containers, local (`docker-compose`) ou CI — descartável. Perfil padrão |
| `staging` | Pré-produção: infraestrutura e dados reais, mas isolados de produção |
| `production` | Produção |

O perfil padrão, com a infraestrutura completa, é o `docker`.

## Arquivos de configuração

Spec `05-042-spring-cloud-config-server`: os arquivos de configuração de cada ambiente não
ficam dentro dos artefatos. Moram em `config-repo/<aplicação>-<ambiente>.yml` e são entregues
pelo `config-server` (Spring Cloud Config Server) a cada serviço quando ele sobe, sem nenhum
segredo: fora do `docker`, senha e chave aparecem só como `${VARIAVEL}`, resolvida pelo próprio
serviço.

## Ambiente sem infraestrutura

Este projeto teve um perfil
`sandbox` assim, para um ambiente de desenvolvimento sem Docker; quando esse ambiente passou a
ter Docker, o perfil foi removido (spec 05-035).
