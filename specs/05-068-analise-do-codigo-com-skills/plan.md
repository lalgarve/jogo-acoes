# Plan: análise do código com as skills

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Depende da spec 05-067 (concluída), cuja análise das referências escolheu as skills desta
  análise. Nada é instalado no `jogo-acoes`: o plugin só é instalado depois, na spec 05-069.
- O `dev-process` tem só as skills de processo, a `gherkin` e a constitution. As skills adotadas
  do `agent-skills` e do `spring-boot-skills` continuam nos repositórios de origem. Todas são
  lidas de clones só de leitura, fora do `jogo-acoes` (no diretório temporário da sessão), nas
  versões que a 05-067 analisou:
  - `addyosmani/agent-skills` `e997ac5`;
  - `rrezartprebreza/spring-boot-skills` `b90c3db`, pasta `spring-boot-4`;
  - `lalgarve/dev-process` no commit ou tag da hora da análise, registrado no `Registro` do
    `tasks.md`.
- Regras já automatizadas por ArchUnit em `app` e `email-service` (camadas, ciclos, isolamento de
  repositories, fronteira entre serviços): achados que elas já cobririam não se repetem.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Classificação de cada achado | Severidade, esforço, decisão fazer / adiar / não fazer com motivo | resolvida (proposta aceita em 2026-12-01) | Torna rastreável o "não precisa seguir 100%" da 05-069 |
| Escopo inclui o e-mail? | Sim; refatorado na 05-069, antes de ir para o repositório próprio (05-070) | resolvida (Leila, 2026-12-02) | — |
| Quais skills entram | As que a 05-067 marcou para esta análise; as DDD ficam de fora | resolvida (Leila, 2026-12-16) | A 05-067 fechou a lista (`plan.md` dela, "Análise das referências") e descartou as `ddd-*` |
| Critérios por skill | Ver "Critérios por skill" abaixo | resolvida (Leila, 2026-12-16) | Requisito 1: critérios escritos antes da análise |
| Escalas e identificador do achado | Ver "Escalas" abaixo | resolvida (Leila, 2026-12-16) | O "G" casa com a proposta de "grande demais" da 05-069 |
| Escopo além dos módulos | `pom.xml` (raiz e módulos), Dockerfiles, `config-repo/`, `.feature` de `blackbox-tests/`; CI e scripts fora | resolvida (Leila, 2026-12-16) | Várias skills adotadas olham para esses arquivos; a CI é da 05-071 |
| Local do documento | `analise.md` nesta pasta | resolvida (Leila, 2026-12-16) | Material para quem desenvolve (constitution, "Onde a documentação mora"); a 05-069 já lê dali |
| Tabela de testes classe por classe | Arquivo próprio, `analise-testes.md`; os achados de teste ficam no `analise.md` | resolvida (Leila, 2026-12-16) | Cerca de 140 classes: a tabela incharia o documento de achados |
| Issues dos achados "adiar" | Abertas nesta spec, na consolidação (T006), com pedido explícito | resolvida (Leila, 2026-12-16) | A 05-069 põe os "adiar" fora de escopo; abrir aqui deixa cada achado com destino |

## Critérios por skill

| Skill / critério | Onde | Pergunta |
|---|---|---|
| `code-review-and-quality` (cinco eixos) | todos | Moldura geral de toda a revisão |
| `security-and-hardening`, `spring-security-review` | `app`, `email-service`, `config-server` | Autenticação, link mágico, sessões, `api-key` |
| `code-simplification` | todos | Código morto, duplicação, complexidade |
| `layered-architecture`, `multi-module-maven` | módulos Spring, `pom.xml` | Só o que o ArchUnit ainda não cobre |
| `spring-data-jpa`, `transactional-patterns`, `flyway-migrations` | `app`, `email-service` | Repositories, limites de transação, migrations |
| `openapi-first`, `rest-api-conventions` | `app`, `email-service` | Controllers contra `docs/openapi*.yaml`, cliente Feign |
| `configuration-properties` | módulos Spring, `config-repo/` | Configuração tipada, perfis |
| `scheduled-tasks`, `idempotency-patterns` | `app`, `email-service`, `email-lambda` | `@Scheduled`, chave de idempotência (specs 05-059 e 05-060) |
| `java-supply-chain-security` | `pom.xml`, Dockerfiles | Versões de dependências, imagens base |
| `testing-pyramid` (só critério, conflitos marcados) e a constitution ("Categorias de teste", "Critério para mock", "Estrutura do teste: given/when/then") | testes | Requisito 4 da `spec.md` |
| `gherkin` (`dev-process`) | `.feature` (`app`, `email-service`, `blackbox-tests`) | Inclui as divergências vistas na 05-067: `Then` com "should" e passos com mecânica de tela |

- `email-lambda` é Quarkus: as skills de Spring não se aplicam a ela. Entram code-review,
  segurança, simplificação e idempotência.
- `testing-pyramid` conflita com a constitution em três pontos: Testcontainers, `// When / Then`
  juntos e mock de repositório com `verify(save)`. Achado baseado nesses pontos é marcado como
  conflito e não vira tarefa.
- As skills que a 05-067 descartou "por enquanto" (`problem-details-rfc9457`,
  `resilience-retry`, `http-interface-clients`, `domain-driven-design`, `hexagonal-architecture`)
  não são critério. Um achado pode recomendar adotar alguma delas.

## Escalas

- **Severidade**
  - **alta**: bug, risco de segurança, quebra de regra da constitution, ou algo que trava a
    05-069 ou a 05-071 (por exemplo, a separação dos testes no build).
  - **média**: dificulta manutenção, leitura ou teste.
  - **baixa**: estilo, cosmético.
- **Esforço**
  - **P**: até meio dia.
  - **M**: até um dia.
  - **G**: mais de um dia.
- **Identificador**: prefixo da área + número de três dígitos.
  - `APP-001` para o `app`, `EMS-` para o `email-service`, `LBD-` para a `email-lambda`;
  - `CFG-` para o `config-server` e o `config-repo/`;
  - `FEA-` para os `.feature` e `TST-` para os testes.

## Estrutura

```
specs/05-068-analise-do-codigo-com-skills/
  spec.md
  plan.md
  tasks.md
  analise.md        # achados, com identificador
  analise-testes.md # tabela classe por classe que fundamenta os achados TST-
```

## Testes

Esta spec não tem código testável (só análise e documento), então não tem `tests.md`.

## Riscos e trade-offs

- **Lista longa demais para agir.** Mitigação: severidade e esforço permitem cortar.
- **Skills externas mudam depois da análise.** Mitigação: commits fixados (ver "Contexto
  técnico"); o achado cita a skill na versão lida.
- **Skill genérica contra decisão local** (ex.: Testcontainers): o achado é marcado como conflito
  com a constitution e não vira tarefa.
