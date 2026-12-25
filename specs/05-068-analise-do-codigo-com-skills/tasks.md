# Tasks: análise do código com as skills

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Depende da spec 05-067. Nenhuma task começa sem pedido explícito. Nenhuma task muda código. A
spec não tem código testável, então não há `tests.md` nem task de conferência dele.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| ~~T001~~ | ~~Resolver as decisões em aberto da `spec.md` e os critérios por skill no `plan.md`, num commit `decision:`~~ | 05-067 | | — |
| ~~T002~~ | ~~Análise do `app`~~ | T001 | [P] | — |
| ~~T003~~ | ~~Análise do `email-service` e da `email-lambda`~~ | T001 | [P] | — |
| ~~T004~~ | ~~Análise do `config-server` e do `config-repo/`~~ | T001 | [P] | — |
| ~~T005~~ | ~~Análise dos `.feature` do `app`, do `email-service` e do `blackbox-tests/` (skill `gherkin`)~~ | T001 | [P] | — |
| ~~T005a~~ | ~~Recontar as classes de teste; análise detalhada, classe por classe, no `analise-testes.md`, e dos pontos adiados pela 05-066 (requisito 4 da `spec.md`)~~ | T001 | [P] | — |
| ~~T006~~ | ~~Consolidar `analise.md` e levar as decisões propostas à Leila; depois da confirmação, abrir uma Issue por achado "adiar" (com pedido explícito)~~ | T002–T005a | | #226, #227, #228, #229, #230 |

## Registro

- 2026-12-16, T001: arquivos da spec revistos contra a 05-067 (concluída), a 05-066, a 05-069 e
  os templates. As decisões foram tomadas pela Leila, uma parte por vez, e registradas na
  `spec.md` e no `plan.md`:
  - Correção (commit `docs:`): o resumo citava as skills DDD, que a 05-067 descartou. O
    `plan.md` ganhou de onde cada skill é lida (clones só de leitura com commits fixados) e a
    seção "Testes". A contagem de testes passa a ser refeita no começo da análise.
  - Decisões (commit `decision:`):
    - skills: as que a 05-067 marcou para esta análise, e a tabela de critérios por skill;
    - escalas de severidade e de esforço, e o identificador do achado;
    - escopo com `pom.xml`, Dockerfiles, `config-repo/` e `.feature` do `blackbox-tests/`, sem
      a CI;
    - `analise.md` nesta pasta, com a tabela de testes à parte em `analise-testes.md`;
    - Issues dos "adiar" abertas na T006.
  - A Leila não quis acrescentar à T001 a aprovação da spec nem a criação da Issue-épico.
- 2026-12-16, T002: análise do `app`, com os achados APP-001 a APP-028 no `analise.md`.
  - Versões: `jogo-acoes` em `development` `42344a4`, com os commits da spec por cima;
    `agent-skills` `e997ac5`; `spring-boot-skills` `b90c3db`; `dev-process` `1a1ae09` (tag
    `checkstyle-checks-v0.1.0`).
  - Lido: todo o código de `app/src/main`, os `application*.yml`, as migrations V1 a V9,
    `app/pom.xml`, o `pom.xml` da raiz, o `Dockerfile` e os `config-repo/jogo-acoes-*.yml`. Dos
    testes, só os passos que confirmam ou desmentem um achado (APP-003).
  - O BOM `spring-boot-dependencies` 4.1.0 foi baixado do Maven Central para conferir APP-019:
    ele gerencia `spring-session` 4.1.0 e não gerencia `spring-retry`.
  - Nada foi executado contra o ambiente. Os achados marcados "suspeito" (APP-006, APP-007) e o
    500 de APP-010 pedem um teste para virar "confirmado".
  - As decisões são propostas; a confirmação fica para a T006.
- 2026-12-16, T003: análise do `email-service` e da `email-lambda`, com os achados EMS-001 a
  EMS-016 e LBD-001 e LBD-002 no `analise.md`. Mesmas versões da T002.
  - Lido: todo o código de `src/main` dos dois módulos, as migrations V1 a V8 e o seed V6_1, os
    dois `pom.xml`, o `email-service/Dockerfile` e os `config-repo/email-service-*.yml`. Também os
    `spec.md` da 05-059, da 05-060, da 05-064 e da 05-070, para não repetir o que elas já cobrem.
  - A busca por métodos de repositório sem uso no código de produção achou também dois casos no
    `app`, que entraram como APP-029. A busca por texto em português no código achou também a
    descrição do `app/pom.xml`, que entrou como APP-030.
  - Nada foi executado. EMS-003, EMS-004 e EMS-008 estão marcados "suspeito" e pedem um teste.
  - As decisões são propostas; a confirmação fica para a T006.
- 2026-12-16, T004: análise do `config-server` e do `config-repo/`, com os achados CFG-001 a
  CFG-007 no `analise.md`. Mesmas versões da T002.
  - Lido: as duas classes, o `application.yml`, o `pom.xml` e o `Dockerfile` do
    `config-server`; os seis arquivos do `config-repo/`; e, nos `application.yml` do `app` e do
    `email-service`, o perfil padrão, a sessão e o Swagger. Também a decisão da 05-049 sobre o
    Swagger fora do docker.
  - A consulta ao Maven Central sobre os releases do Spring Cloud recebeu 429 (limite de
    requisições). CFG-006 ficou sem essa conferência, e o achado diz isso.
  - Nada foi executado. CFG-003 está marcado "suspeito": depende de como staging e produção vão
    ser montados.
  - As decisões são propostas; a confirmação fica para a T006.
- 2026-12-16, T005: análise dos 16 `.feature`, com os achados FEA-001 a FEA-006 no `analise.md`.
  - Critério: a skill `gherkin` do `dev-process` `1a1ae09` e a constitution, "Idioma".
  - Método: uma varredura com script (should, mecânica de tela ou HTTP, ordem das fases,
    tamanho, comentários, história), depois leitura de cada arquivo.
  - Não viraram achado: os domínios `.test` (RFC 2606) e o vocabulário técnico do
    `email-service`, que a skill aceita para um serviço que só existe como API.
- 2026-12-16, T005a: recontagem e análise dos testes.
  - **Contagem:** 141 arquivos, contra 139 na 05-066: 72 classes com teste, 2 suítes Cucumber,
    22 classes de *steps* e 45 de apoio, num total de 287 métodos de teste. A tabela classe por
    classe está no `analise-testes.md`, e os achados TST-001 a TST-008 estão no `analise.md`.
  - **Erro corrigido no levantamento:** a primeira versão do script lia anotações dentro de
    javadoc. Corrigido para contar só anotação no começo da linha.
  - **Desvio que não existia:** o "`ArchitectureTest` da `email-lambda` como `@QuarkusTest`" já
    não existia desde a 05-053 (TST-006).
  - **Check de Checkstyle:** o `GivenWhenThenCheck` do `dev-process` foi lido para avaliar o
    impacto na 05-071 (TST-005).
  - Nada foi executado: as categorias saíram da leitura do código, não de uma execução.
  - As decisões são propostas; a confirmação fica para a T006.
- 2026-12-17, T006 (em andamento):
  - **Marca de revisão:** a coluna "Decisão confirmada" entrou nas tabelas de resumo do
    `analise.md`, com um contador no topo.
  - **Captcha:** a Leila pediu a proposta do APP-001 em detalhe, e ela foi para a
    `proposta-captcha.md`. Ao estudar o caso, apareceram três achados que a análise não tinha:
    APP-031 (sem endpoint de desafio), APP-032 (segredo do ALTCHA com valor padrão público) e
    APP-033 (token reutilizável por 5 minutos).
  - **APP-001 revisto:** passa a mudar comportamento e vai para uma spec própria, com APP-031 a
    APP-033, FEA-006 e TST-007.
  - **Medições:** o tempo de resolução em Python, a biblioteca `altcha` 2.6.0 do PyPI e o código
    da `altcha` 2.0.3 Java foram conferidos nesta sessão, fora do repositório.
- 2026-12-22, T006 (em andamento):
  - **APP-003 reproduzido:** a Leila refez o roteiro 3 do caderno de testes. O passo 5 falhou de
    novo: depois do 4º login, a sessão derrubada pelo limite continua autenticada no Swagger UI
    (`200` em vez de `401`). APP-003 confirmado como "fazer".
  - **Achado novo:** TST-010, o cenário do limite de dispositivos do `login.feature` não prova que
    o dispositivo derrubado perde o acesso. O TST-009 ganhou o resultado da nova execução.
- 2026-12-23, T006 (em andamento):
  - **Achados de banco revistos:** a Leila apontou que "volume baixo" descreve o ambiente de
    desenvolvimento, não o sistema, e que mudar banco e contrato fica mais caro depois da
    produção. As propostas de APP-023, APP-024, APP-026, EMS-004 e EMS-016 mudaram para "fazer",
    cada uma com uma nota "Revisto em" e a proposta anterior.
  - **APP-012:** a decisão confirmada mudou de "adiar" para "fazer, numa spec própria".
  - **EMS-007 e EMS-008 na 05-064:** os dois tratam de `POST /templates` e do contrato, e vão para
    a spec 05-064. Ela diz hoje que não muda comportamento visto por quem usa a API, e os dois
    mudam (o nome do template passa a ser restrito no contrato, e o 500 da corrida vira 409). Por
    isso a 05-064 precisa ser reaberta e aprovada de novo antes de recebê-los. O EMS-006 continua
    com o APP-011, e o EMS-005 vai para uma spec de segurança. **Atualização (2026-12-23):** o
    EMS-005 foi feito na 05-069, a pedido da Leila, sem a spec de segurança
    ([registro](../05-069-refatoracao-guiada-pela-analise/registro/EMS-005.md)).
  - **CFG-004 e CFG-005 revistos:** o CFG-004 passou de "não fazer" para um teste que compara
    staging e produção. O CFG-005 foi separado: TLS antes do primeiro deploy, credencial por
    serviço adiada.
  - **TST-005:** a decisão confirmada é converter os testes antigos para given/when/then, contra a
    proposta de não converter.
  - **Revisão completa:** os 74 achados têm decisão confirmada.
  - **Issues dos "adiar",** abertas a pedido da Leila: #226 (APP-009), #227 (APP-014), #228
    (APP-025), #229 (CFG-006) e #230 (CFG-005, só a credencial por serviço). APP-008 fica na
    #117, a da spec 05-058, e TST-008 vai direto para a 05-071.
  - **Constitution:** a seção "Estrutura do teste: given/when/then" deixa de dispensar os testes
    antigos, por causa de TST-005.
  - T006 concluída, e com ela a spec.
