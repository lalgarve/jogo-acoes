# Plan: CI em dois níveis e verification loop

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- `.github/workflows/ci.yml`: um job, sobe Postgres, LocalStack, DNS, `config-server`,
  `email-service`; roda `mvn verify` por módulo; comenta cobertura com `madrapps/jacoco-report`.
- Depois da refatoração (spec 05-069): `mvn test` não precisa de infraestrutura; `*IT` roda no
  failsafe (ou a alternativa aprovada na análise da 05-068).
- `blackbox-tests/`: Python (`behave` + `pytest`), roda contra o ambiente com o overlay
  `docker-compose.blackbox.yml`; hoje fora da CI.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Quantos níveis | Dois: `development` (rápido) e `master` (completo) | resolvida (Leila, 2026-12-01) | Feedback rápido no dia a dia; rigor antes de `master` |
| "Integração progressiva" | Só os módulos tocados | resolvida (Leila, 2026-12-01) | — |
| Cobertura de código novo | `diff-cover` sobre o XML do JaCoCo | resolvida (Leila, 2026-12-01) | Roda na própria CI, sem serviço externo |
| Teste de mutação | PIT com `withHistory` | resolvida (Leila, 2026-12-01) | Incremental; só reprocessa o que mudou |
| Análise estática | Checkstyle | resolvida (Leila, 2026-12-01) | É onde o check de given/when/then entra |
| Branch protection | Já existe em `development` e `master`; só trocar os checks exigidos | resolvida (Leila, 2026-12-01) | — |
| Onde fica o verification loop | Nesta spec: script no `jogo-acoes`; skill no repositório de skills | resolvida (Leila, 2026-12-02, skill movida da 05-067) | Loop e CI usam o mesmo script |
| Detecção de módulo tocado | `git diff --name-only origin/<base>...HEAD` mapeado para módulos; `paths-filter` ou script | proposta | Sem dependência nova obrigatória |
| Pisos e regras | Ver decisões em aberto da `spec.md` | em aberto | — |

## Estrutura

```
.github/workflows/ci-development.yml   # PR -> development
.github/workflows/ci-master.yml        # PR -> master
scripts/verify.sh                      # camadas 1-3 do loop; usado pelas pipelines
pom.xml                                # perfis/plugins: pitest-maven (withHistory), checkstyle
```

## Riscos e trade-offs

- **Bug que só aparece em módulo não tocado** passa em `development` e só é pego na PR para
  `master`. Aceito: a PR para `master` roda tudo.
- **PIT lento**: limitado aos testes de unidade e incremental; se ainda for lento, restringir às
  classes alteradas.
- **Check de given/when/then depende da 05-067**: esta spec liga o Checkstyle sem ele e o acrescenta
  quando o artefato existir.
- **O check 0.1.0 ainda não pode ser ligado como está.** Dois pontos do TST-005 da spec 05-068:
  - ele acusa as 40 regras de arquitetura escritas com `@Test`, que a constitution isenta. As opções
    estão no [`analise.md`](../05-068-analise-do-codigo-com-skills/analise.md), TST-005;
  - ele ignora o método que tem comentário antes da anotação `@Test`, e deixaria passar erros nele
    ([registro](../05-069-refatoracao-guiada-pela-analise/registro/TST-005.md)). O conserto é no
    próprio check, no `dev-process`.
