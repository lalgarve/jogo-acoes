# Plan: repositório de skills

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Skills do Claude Code: uma pasta por skill com `SKILL.md` (frontmatter `name` e `description`;
  a `description` decide quando a skill é acionada). Um repositório pode ser um marketplace de
  plugins, instalado com `/plugin`.
- O `jogo-acoes` não tem nenhuma skill hoje; `.claude/settings.json` só tem `permissions.ask`
  para PR/Issue.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Repositório próprio ou pasta no `jogo-acoes`? | Repositório próprio | resolvida (Leila, 2026-12-01) | Serve a vários projetos |
| Idioma | Português principal, link no topo para o inglês | resolvida (Leila, 2026-12-01) | — |
| Nome das skills | Inglês (`open-pr`, `red-phase`...); só o conteúdo tem as duas línguas | resolvida (Leila, 2026-12-02) | O nome vira comando (`/<plugin>:<skill>`), e código é em inglês; nomes misturados não ficam padrão |
| Onde fica o check de given/when/then | Neste repositório | resolvida (Leila, 2026-12-01) | Ferramenta reutilizável, fora dos módulos de produção |
| Constitution agnóstica aqui | Sim | resolvida (Leila, 2026-12-01, aceitando a sugestão) | Fonte única para os projetos |
| Distribuição | Plugin/marketplace com versão | resolvida (Leila, 2026-12-01, aceitando a sugestão) | Cada projeto fixa a versão |
| Pares pt/en | Checagem na CI + mesma mudança no mesmo commit | resolvida (Leila, 2026-12-01, aceitando a sugestão) | Evita versões desencontradas |
| Nome e visibilidade do repositório | [`dev-process`](https://github.com/lalgarve/dev-process), público (criado em 2026-12-02) | resolvida (Leila, 2026-12-02) | Curto como prefixo das skills (`/dev-process:open-pr`); descreve o conteúdo inteiro (constitution, skills, check), sem amarrar a uma técnica. Público: funciona em sessões na nuvem sem dar acesso a cada uma, combina com a atribuição de fontes de licença aberta e com publicar o check no Maven Central |
| Publicação do check de Checkstyle | Maven Central | resolvida (Leila, 2026-12-02) | O namespace `dev.leilaalgarve` já está verificado no Central (Leila, 2026-12-02), então o `groupId` do check fica dentro dele, sem passo extra. Mesmo caminho da lib `api-key` (spec 05-062): o projeto depende do check como de qualquer artefato, sem `~/.m2` preparado à mão nem credencial extra no build. Descartadas: GitHub Packages (exige token até para ler) e JitPack (build sob demanda, sem controle da publicação) |
| Nome do arquivo em inglês | `SKILL.en.md`, na pasta da skill | resolvida (Leila, 2026-12-02) | O Claude Code carrega só o `SKILL.md` (pt); o par em inglês fica ao lado, fácil de achar e de conferir na CI |
| Constitution agnóstica: skill ou arquivo | Os dois: `constitution/constitution.md` é a fonte, referenciada pelos projetos; uma skill aponta para ela | resolvida (Leila, 2026-12-02) | O arquivo é o que cada projeto referencia e fixa por versão; a skill faz a sessão consultá-la quando a tarefa toca processo, sem duplicar o texto |
| Licença do repositório | Apache-2.0, com `NOTICE` listando as fontes adaptadas | resolvida (Leila, 2026-12-02, na T002) | As quatro fontes (três MIT, uma Apache-2.0) cabem nela e ela é compatível com a GPL-3.0 do `jogo-acoes`; dá licença de patente explícita ao check publicado no Central e já pede aviso de mudança nos arquivos adaptados. O `LICENSE` entra no esqueleto (T003) |
| Mudança só de um lado do par (ex.: erro de digitação no inglês) | Passa quando o commit traz o trailer `Skill-Pair-Exempt: <skill>: <motivo>`; sem ele, falha | resolvida (Leila, 2026-12-03, proposta da T006) | Mantém a regra "as duas no mesmo commit" e deixa a exceção explícita e registrada no histórico, como pede "nunca silenciosa" |
| Marcador com maiúscula (`// Given`) | É violação; só `// given`, `// when`, `// then` em minúsculas | resolvida (Leila, 2026-12-03, proposta da T006) | É o texto da constitution; aceitar as duas formas deixaria o código com estilos misturados |
| Linguagem da checagem de pares | Python 3 com pytest | resolvida (Leila, 2026-12-03, proposta da T006) | Já roda nos runners do GitHub sem instalar nada; o `jogo-acoes` já usa pytest nos `blackbox-tests` |

## Análise das referências

Feita na T002 (2026-12-02), sobre um clone só de leitura de cada repositório. Versão analisada:
`AutomationPanda/gherkin-guidelines-for-ai` `ce2b49e`, `ForceInjection/domain-driven-design-skills`
`8923ce9`, `addyosmani/agent-skills` `e997ac5`, `rrezartprebreza/spring-boot-skills` `b90c3db`
(pasta `spring-boot-4`, a versão do `jogo-acoes`, que usa Spring Boot 4.1).

"Adotar" é usar a skill como está, com atribuição; "adaptar" é aproveitar o conteúdo numa skill
nossa, reescrito para as regras daqui; "descartar" é não usar. As decisões são propostas da
análise, aprovadas pela Leila em 2026-12-02. Skills de domínio adotadas servem à análise da spec
05-068.

### Licenças

| Repositório | Licença | Exige de quem adapta |
|---|---|---|
| AutomationPanda/gherkin-guidelines-for-ai | MIT | Manter o aviso de copyright e o texto da licença |
| ForceInjection/domain-driven-design-skills | Apache-2.0 | Cópia da licença, aviso de mudança nos arquivos alterados; não tem `NOTICE` |
| addyosmani/agent-skills | MIT | Manter o aviso de copyright e o texto da licença |
| rrezartprebreza/spring-boot-skills | MIT | Manter o aviso de copyright e o texto da licença |

As quatro são permissivas e compatíveis entre si e com a GPL-3.0 do `jogo-acoes`.

### Skills

| Repositório | Skill / trecho | Combina? | Decisão |
|---|---|---|---|
| gherkin-guidelines | `gherkin-guidelines.md` inteiro | Sim, com conflitos: arquivo em kebab-case (aqui `snake_case`); `Then` no presente (aqui "should ..."); proíbe mecânica de tela nos passos (aqui há "click the \"create\" button"). Inglês e given/when/then estritos combinam | Adaptar numa skill `gherkin` (nome a confirmar na T005): as regras ficam, o nome de arquivo segue o projeto; os `.feature` atuais que divergem vão para a análise da 05-068 |
| domain-driven-design-skills | `ddd-*` (9 skills: descoberta, subdomínios, contextos, agregados, revisão do modelo, ponte para OpenSpec) | Não: é um pipeline de modelagem de domínio do zero, ligado ao OpenSpec, não ao spec-kit; marcado como "work in progress". Ponto a favor: usa `SKILL.md` + `SKILL.en.md`, a mesma convenção que escolhemos | Descartar as skills; registrar a convenção de pares como precedente |
| agent-skills | `spec-driven-development` | Sim: fases com revisão humana entre elas (spec → plan → tasks → implementação), como "Nunca começar a implementar sem pedido explícito" | Adaptar em `new-spec` |
| agent-skills | `planning-and-task-breakdown` | Sim: fatias verticais, dependências, checkpoints | Adaptar em `new-spec` (parte do `tasks.md`) |
| agent-skills | `test-driven-development` | Sim: red-green, "Prove-It" para bug, preferir real a mock, testar estado e não interação (bate com "Critério para mock") | Adaptar em `red-phase`, que acrescenta a prova (commit `test:` e saída no `Registro`) |
| agent-skills | `git-workflow-and-versioning` | Em parte: commits atômicos e mensagem que explica a intenção combinam; trunk-based e feature flag para trabalho incompleto não combinam com o fluxo de branch + PR e com "Código de teste/dev nunca dentro da aplicação" | Adaptar em `commit` e `open-pr`, sem trunk-based nem feature flag |
| agent-skills | `code-review-and-quality` | Sim: revisão em cinco eixos, tamanho de mudança | Adotar para a análise da 05-068 e para o `revisao.md` |
| agent-skills | `debugging-and-error-recovery` | Sim: "stop the line" combina com "Nunca desviar de uma diretiva sem perguntar" | Adotar |
| agent-skills | `ci-cd-and-automation` | Sim: gates na CI, banco real como service container | Adaptar na spec 05-071 |
| agent-skills | `incremental-implementation` | Em parte: fatias e contract-first combinam; feature flag para código incompleto não | Descartar (coberto por `tasks.md` e fase vermelha) |
| agent-skills | `documentation-and-adrs` | Em parte: o ADR duplica a tabela de decisões do `plan.md` e o commit `decision:` | Descartar |
| agent-skills | `security-and-hardening`, `code-simplification` | Sim | Adotar para a análise da 05-068 e a refatoração da 05-069 |
| agent-skills | as outras 15 (front-end, acessibilidade, navegador, performance, observabilidade, lançamento, depreciação, desenho de API, entrevista, ideias, e as meta-skills de contexto, de restrições, de dúvida, de fontes oficiais e de uso das skills) | Fora do escopo: o `jogo-acoes` é back-end e o processo já cobre o resto | Descartar |
| spring-boot-skills | `testing-pyramid` | Em parte: unidade, slice e integração combinam com "Categorias de teste"; **conflita** em Testcontainers (aqui nenhum teste sobe container), em `// When / Then` juntos (aqui um único `// when`) e em mock de repositório com `verify(save)` | Adaptar: a análise da 05-068 usa as regras que combinam e marca as outras como conflito; não entra como skill |
| spring-boot-skills | `spring-data-jpa`, `transactional-patterns`, `flyway-migrations`, `multi-module-maven`, `layered-architecture`, `openapi-first`, `rest-api-conventions`, `configuration-properties`, `scheduled-tasks`, `idempotency-patterns`, `spring-security-review`, `java-supply-chain-security` | Sim: cobrem o que o `jogo-acoes` usa (JPA, Flyway, Maven multi-módulo, contract-first com `openapi-generator`, `@Scheduled`, Spring Security, chave de idempotência) | Adotar para a análise da 05-068 |
| spring-boot-skills | `event-driven-messaging` | Em parte: cobre Kafka/RabbitMQ/JMS, não SQS; recomenda Testcontainers | Descartar |
| spring-boot-skills | `problem-details-rfc9457`, `resilience-retry`, `http-interface-clients`, `domain-driven-design`, `hexagonal-architecture` | Não usados hoje (sem `ProblemDetail`, `@Retryable` nem `@HttpExchange`; sem arquitetura hexagonal declarada) | Descartar agora; reavaliar se a 05-068 recomendar a mudança |
| spring-boot-skills | as outras 25 (IA e MCP, Redis, WebFlux, `@Async`, Batch, gateway, OAuth2/JWT, multi-tenancy, HATEOAS, versionamento de API, contêiner nativo, observabilidade, auditoria de segurança, diagnóstico de JVM, incidentes, migração de versão, scaffolding, null-safety, Modulith, regressão no navegador, verificação) | Fora do que o projeto usa; `spring-boot-verification` se sobrepõe ao verification loop da 05-071 | Descartar (`spring-boot-verification` vira referência da 05-071) |

### Licença do `dev-process` (Apache-2.0, decidida pela Leila em 2026-12-02)

Apache-2.0 ou MIT servem: as duas aceitam conteúdo adaptado das quatro fontes, e as duas são
compatíveis com a GPL-3.0 do `jogo-acoes`. Escolhida: **Apache-2.0**, porque o check de
Checkstyle é uma biblioteca no Maven Central (a Apache dá licença de patente explícita) e porque
ela já pede o aviso de mudança nos arquivos adaptados. Em qualquer das duas, um `NOTICE` (ou
`ATTRIBUTION.md`) lista as fontes com o aviso de copyright e a licença de cada uma (requisito 7).

## Estrutura proposta

```
dev-process/
  .claude-plugin/marketplace.json
  constitution/constitution.md      # fonte da constitution agnóstica
  skills/constitution/SKILL.md      # aponta para constitution/constitution.md (+ SKILL.en.md)
  skills/<nome>/SKILL.md            # pt, com link para o en no topo
  skills/<nome>/SKILL.en.md          # en
  checkstyle-checks/                 # módulo Maven do check de given/when/then, publicado no Central
  .github/workflows/ci.yml           # pares pt/en, build e testes do check
```

## Riscos e trade-offs

- **Skill não acionada** quando deveria: a obrigação continua na constitution, então o pior caso
  é a sessão seguir a regra sem o roteiro.
- **Licença incompatível** de alguma referência: descartar ou reescrever do zero, citando só a ideia.
- **Mais um repositório para manter.**
