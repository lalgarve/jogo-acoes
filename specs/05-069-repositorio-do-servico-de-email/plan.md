# Plan: repositório próprio do serviço de e-mail

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Módulos: `email-service` (Spring Boot), `email-lambda` (Quarkus, disparada pelo LocalStack).
- O `app` gera o cliente Feign de `docs/openapi-email-service.yaml` (`app/pom.xml`).
- A CI atual sobe o `email-service` a partir do código para os testes do `app`.
- `config-repo/` tem `email-service-{docker,staging,production}.yml`.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Ordem em relação à refatoração | Antes da 05-070 | em aberto (sugestão da sessão em 2026-12-01, não decisão da Leila) | Evitaria refatorar o e-mail e depois movê-lo |
| Incluir a Lambda | Sim, junto com o `email-service` | resolvida (Leila, 2026-12-01) | É parte do mesmo serviço |
| Preservar histórico | `git filter-repo` nos diretórios do e-mail | proposta | Mantém blame e commits das specs |
| Registry da imagem | GHCR | proposta | Mesmo provedor do código, sem conta nova |
| Demais pontos | Ver `spec.md` | em aberto | — |

## Riscos e trade-offs

- **Contrato desencontrado** entre a imagem e o cliente gerado no `app`. Mitigação: versão do
  contrato e da imagem andam juntas; o `app` fixa as duas.
- **CI do `app` depende de imagem externa**: falha de pull quebra a CI. Mitigação: versão fixa e
  cache.
- **Mudança que cruza os dois serviços** passa a exigir duas PRs coordenadas.
