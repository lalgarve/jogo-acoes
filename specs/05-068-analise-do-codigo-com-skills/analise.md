# Análise do código com as skills: achados

Documento de achados da spec [05-068](spec.md). Cada achado segue o requisito 3 da `spec.md` e as
escalas do `plan.md` (seção "Escalas"). As decisões aqui são **propostas da sessão**; a Leila
confirma na consolidação (T006). Os achados "adiar" viram Issue nessa hora.

Campos extras, além dos do requisito 3:

- **Evidência**, como pede a `spring-security-review`:
  - **confirmado**: lido no código e, quando cabe, no teste;
  - **suspeito**: o código indica o problema, mas falta um teste ou uma execução que o prove.
- **Muda comportamento?** A 05-069 só aceita refatoração sem mudança de comportamento. Achado
  "fazer" que muda comportamento vai para uma spec própria (`spec.md` da 05-069, "Cenários").

## Revisão (T006)

A coluna **Decisão confirmada**, no fim de cada tabela de resumo, marca a revisão da Leila:

- **—**: a linha ainda não foi revisada;
- **fazer**, **adiar** ou **não fazer**: a decisão confirmada.

A **Decisão proposta** não muda na revisão. Quando as duas colunas diferem, a decisão mudou. A
exceção é a proposta que a Leila pede para rever antes de confirmar: o achado ganha uma nota
"Revisto em", com a proposta anterior e o motivo.

**Progresso: 74 de 74 achados revisados (faltam 0).**

## Versões analisadas

| O quê | Versão |
|---|---|
| `jogo-acoes` | `development` em `42344a4` |
| `addyosmani/agent-skills` | `e997ac5` |
| `rrezartprebreza/spring-boot-skills` | `b90c3db`, pasta `skills/spring-boot-4` |
| `lalgarve/dev-process` | `1a1ae09` (tag `checkstyle-checks-v0.1.0`) |

## `app` (T002)

Escopo:
- o código de produção de `app/src/main`: Java, `application*.yml`, migrations e templates de
  e-mail;
- `app/pom.xml` e o `pom.xml` da raiz;
- o `Dockerfile` da raiz, que gera a imagem do `app`;
- `config-repo/jogo-acoes-*.yml`, só onde muda um achado do `app`. A análise própria do
  `config-repo/` é a T004.

Os testes do `app` ficam para a T005a, e os `.feature`, para a T005.

As regras que o `ArchitectureTest` do `app` já verifica não geram achado: camadas, ciclos entre
módulos, repositório só no módulo dono e fronteira com o `email-service` e o `config-server`.

### Resumo

| ID | Achado | Severidade | Esforço | Muda comportamento? | Decisão proposta | Decisão confirmada |
|---|---|---|---|---|---|---|
| APP-001 | `AlwaysPassCaptchaVerifier` e `application-blackbox.yml` no módulo de produção | alta | M | sim | fazer (spec própria, com APP-031 a APP-033) | fazer |
| APP-002 | `StubEmailSender` no módulo de produção, e como padrão | alta | M | sim (configuração ausente passa a falhar) | fazer | fazer |
| APP-003 | Limite de dispositivos não encerra a sessão HTTP | alta | P | sim | fazer (spec própria) | fazer |
| APP-004 | Token de login e id de sessão nos logs DEBUG | alta | P | não | fazer | fazer |
| APP-005 | Segredo do ALTCHA com valor padrão versionado | alta | P | sim (sem segredo, não sobe) | fazer | fazer |
| APP-006 | Consumo do link sem trava contra uso simultâneo | média | M | sim | fazer (spec própria) | fazer |
| APP-007 | Login por link não troca o id da sessão | média | P | sim | fazer (spec própria) | fazer |
| APP-008 | Token do link guardado em claro (`link_record`, `sent_email`) | média | M | não | adiar | adiar para a 05-058 |
| APP-009 | `POST /login-requests` sem limite de frequência | média | M | sim | adiar | adiar |
| APP-010 | Contrato sem os limites do banco: entrada inválida vira 500 | média | M | sim | fazer (spec própria) | fazer |
| APP-011 | Exceção sem tratamento vira 500 fora do formato `Error` | média | M | sim | fazer (spec própria) | fazer |
| APP-012 | E-mails enviados dentro da transação, em laço | média | G | sim | adiar | fazer (spec própria) |
| APP-013 | Fluxo "link + auditoria + e-mail + status" repetido em quatro lugares | média | M | não | fazer | fazer |
| APP-014 | `competition`, `log` e `email` mapeiam a entidade `User` do módulo `user` | média | G | não | adiar | adiar |
| APP-015 | Gerador do OpenAPI configurado para Boot 3, com nomes que colidem com o domínio | média | M | não | fazer | fazer |
| APP-016 | Imagem roda como root e leva o agente do JaCoCo para todo ambiente | média | M | não | fazer | fazer |
| APP-017 | CSRF desligado, com sessão em cookie | baixa | P | não | não fazer | não fazer |
| APP-018 | Flag `registered` sempre verdadeira: ramos mortos | baixa | M | não | fazer | fazer |
| APP-019 | `pom.xml`: versão repetida do BOM e starters fora do padrão do Boot 4 | baixa | P | não | fazer | fazer |
| APP-020 | Configuração espalhada em `@Value`, sem validação | baixa | P | não | fazer | fazer |
| APP-021 | Faltam índices em colunas de busca | baixa | P | não | fazer | fazer |
| APP-022 | Controller lê o `SecurityContextHolder` e decide o fluxo | baixa | P | não | fazer | fazer |
| APP-023 | Relações `@ManyToOne`/`@OneToOne` carregadas sempre (EAGER) | baixa | M | não | fazer (spec própria) | fazer |
| APP-024 | Hora sem `Clock` e `LocalDateTime` sem fuso | baixa | M | não | fazer antes da produção | fazer |
| APP-025 | Sem SBOM nem auditoria de dependências | baixa | M | não | adiar | adiar |
| APP-026 | Listas sem paginação e filtro feito em memória | baixa | M | sim | fazer (spec própria) | fazer |
| APP-027 | Papéis semeados por migration (V5) | baixa | P | não | não fazer | não fazer |
| APP-028 | Retry feito à mão com `Thread.sleep` no `EmailServiceGateway` | baixa | P | não | não fazer | fazer |
| APP-029 | Métodos de repositório usados só por testes | alta | P | não | fazer | fazer |
| APP-030 | Descrição do `app/pom.xml` em português | alta | P | não | fazer | fazer |
| APP-031 | Nenhum endpoint entrega o desafio do captcha: um cliente real não gera `captchaToken` válido | alta | M | sim | fazer (com APP-001) | fazer |
| APP-032 | Segredo do ALTCHA com valor padrão público | alta | P | sim | fazer (antes de APP-001) | fazer |
| APP-033 | Um token de captcha resolvido serve para vários pedidos durante 5 minutos | média | P | sim | fazer (com APP-001) | fazer |

Três achados de segurança da sessão mudam comportamento: APP-003, APP-006 e APP-007. A proposta é
juntar os três numa spec de correção só, porque tocam o mesmo fluxo (`LinkService.consume` →
`LoginLinkSessionService.establish`). APP-010 e APP-011 também andam juntos, numa spec de erros
de entrada.

### Achados

#### APP-001: `AlwaysPassCaptchaVerifier` e `application-blackbox.yml` no módulo de produção

Revisto em 2026-12-17. A proposta completa, arquivo por arquivo, está em
[`proposta-captcha.md`](proposta-captcha.md).

- **Local:** `captcha/AlwaysPassCaptchaVerifier.java:12-13` e
  `app/src/main/resources/application-blackbox.yml`.
- **Critério:** constitution, "Código de teste/dev nunca dentro da aplicação". A regra cita
  literalmente "verificador que sempre aceita", e o caso de "atrás de profile/flag" também está
  escrito nela. Pela `security-and-hardening`, é um desvio da verificação de captcha ligado por uma
  propriedade.
- **Descrição:**
  - **O que é:** a classe aceita qualquer token e é ativada por `captcha.verifier: always-pass`.
    Ela veio da spec 05-014, anterior à regra.
  - **Por que existe:** nenhum cliente de fora da JVM consegue gerar um token válido, porque
    nenhum endpoint entrega o desafio (APP-031).
  - **Como sai:** o ALTCHA é prova de trabalho, então a suíte `blackbox-tests/` pode resolver o
    desafio de verdade, em Python, com a biblioteca `altcha` (módulo `v2`). Para isso ela precisa
    do endpoint do APP-031 e de um custo baixo no ambiente `docker` (`altcha.cost`). Com o custo
    de hoje, 50 000, resolver leva em média uns 11 s em Python.
  - **O que sai junto:** o perfil `blackbox`, que hoje só existe para o captcha, e o
    `BlackboxProfileIntegrationTest`.
- **Evidência:** confirmado.
- **Severidade / Esforço:** alta / M, sem contar APP-031 a APP-033.
- **Muda comportamento?** Sim. A API ganha a rota do desafio (APP-031), e o formato do
  `captchaToken` passa a ser o padrão do ALTCHA (`proposta-captcha.md`, seção 4.2). Por isso não
  cabe na 05-069.
- **Decisão proposta:** fazer, numa spec própria com APP-031 a APP-033, FEA-006 e TST-007. As
  decisões D1 a D7 da `proposta-captcha.md` foram resolvidas pela Leila em 2026-12-17.
- **Decisão confirmada:** fazer (Leila, 2026-12-17).

#### APP-002: `StubEmailSender` no módulo de produção, e como padrão

- **Local:** `email/StubEmailSender.java:16` (`matchIfMissing = true`) e
  `application.yml:69` (`email.sender: ${EMAIL_SENDER:stub}`).
- **Critério:** constitution, "Código de teste/dev nunca dentro da aplicação". Pela
  `configuration-properties`: "missing credentials or required endpoints should fail startup".
- **Descrição:** o stub não envia e só grava em `sent_email`. Ele é o `EmailSender` padrão: um
  ambiente que esqueça `email.sender` sobe sem erro e nenhum e-mail sai. Staging e produção
  definem `email-service` no `config-repo`, então hoje o risco é de configuração. O comentário da
  classe explica por que ela não está atrás de um `@Profile`: o `application.yml` dos testes
  substitui o principal. Esse motivo some se o stub for registrado em `app/src/test`, como a
  05-056 já fez com o `EmailSender` de teste do Cucumber.
- **Evidência:** confirmado.
- **Severidade / Esforço:** alta / M.
- **Muda comportamento?** Sim: sem `email.sender`, o `app` deixa de subir em vez de não enviar.
- **Decisão proposta:** fazer. O stub vai para `app/src/test`. Em produção não há padrão, e a
  ausência de `email.sender` impede o `app` de subir.
- **Decisão confirmada:** fazer (Leila, 2026-12-17).

#### APP-003: limite de dispositivos não encerra a sessão HTTP

- **Local:** `loginsession/LoginLinkSessionService.java:96-102`.
- **Critério:** `code-review-and-quality` (correção) e `security-and-hardening` (sessões).
- **Descrição:** ao passar do limite, `enforceDeviceLimit` só marca `ended_at` na `LoginSession`
  mais antiga. Não apaga a sessão do Spring Session, como `SessionsService.end` faz
  (`SessionsService.java:67`). O javadoc de `SessionsService` e o comentário da
  `V7__add_http_session_id_to_login_session.sql` dizem que marcar a linha sozinha "would be
  cosmetic": o dispositivo antigo continua autenticado até o cookie expirar (30 dias,
  `spring.session.timeout`). O cenário "Player logs in on a new device beyond the configured
  limit" (`login.feature:104`) só confere a linha (`LoginSteps.java:476-492`), então não pega o
  problema (TST-010).
- **Evidência:** confirmado pela leitura e reproduzido pela Leila em 2026-12-22, com o roteiro 3
  do caderno de testes:
  - login pelo Swagger UI (sessão 28) e depois três logins com os scripts (sessões 29, 30 e 31);
  - no 4º login, a sessão 28 sai da lista de `GET /sessions`;
  - o `GET /sessions` feito em seguida pelo Swagger UI, com a sessão 28, responde `200` em vez de
    `401`, com as sessões 29 a 31 e nenhuma com `current: true`.
- **Severidade / Esforço:** alta / P.
- **Muda comportamento?** Sim.
- **Decisão proposta:** fazer, em spec própria de correção, junto com APP-006 e APP-007. O
  cenário passa a provar que o dispositivo mais antigo recebe 401.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-004: token de login e id de sessão nos logs DEBUG

- **Local:** `common/logging/ControllerLoggingAspect.java:34` (argumentos de todo controller),
  `common/logging/RepositoryLoggingAspect.java:39` e a linha de retorno logo abaixo,
  `application.yml:110`.
- **Critério:** `security-and-hardening`, "Never log sensitive data (passwords, tokens…)".
- **Descrição:** com o pacote em DEBUG, o padrão do `application.yml`, os aspectos registram:
  - `LoginController.consumeLoginLink(token, …)`, com o token do link;
  - `LinkRecordRepository.findByToken(token)` e o `LinkRecord` devolvido;
  - as `LoginSession` com `httpSessionId`, que vale como a credencial da sessão;
  - e-mails e `captchaToken`.

  Só `jogo-acoes-production.yml` volta para INFO; `jogo-acoes-staging.yml` herda DEBUG. O
  `EmailServiceLoggingAspect` já evita os dados do template "because it carries the login link",
  então os outros dois aspectos vão contra uma decisão que o próprio projeto já tomou.
- **Evidência:** confirmado pela leitura da configuração e dos aspectos.
- **Severidade / Esforço:** alta / P.
- **Muda comportamento?** Não, para a API. Muda só o conteúdo dos logs.
- **Decisão proposta:** fazer. Os aspectos passam a omitir parâmetros e campos sensíveis (token,
  `httpSessionId`, `captchaToken`), e staging deixa de herdar DEBUG.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-005: segredo do ALTCHA com valor padrão versionado

- **Local:** `application.yml:55-56`. Nenhum `jogo-acoes-{staging,production}.yml` define
  `altcha.secret`.
- **Critério:** `configuration-properties` ("Agent adds a default credential - fail fast and
  inject secrets externally") e `security-and-hardening` ("Never commit secrets").
- **Descrição:** sem `ALTCHA_SECRET`, o `app` assina e confere os desafios com
  `dev-only-altcha-secret-change-me`, um valor público no repositório. Com ele, qualquer pessoa
  forja um desafio de custo baixo e passa pelo captcha do pedido de entrada.
- **Evidência:** confirmado.
- **Severidade / Esforço:** alta / P.
- **Muda comportamento?** Sim: fora do `docker`, sem segredo, o `app` não sobe.
- **Decisão proposta:** fazer. O valor padrão vai só para `jogo-acoes-docker.yml`, e o
  `application.yml` fica sem padrão.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-006: consumo do link sem trava contra uso simultâneo

- **Local:** `link/LinkService.java:58-75` (`consume`), `:69` (confere `usedAt`) e `:96-103`
  (`finishIfNotPending`).
- **Critério:** `idempotency-patterns` ("Agent checks existence then inserts - enforce uniqueness
  in the database") e `transactional-patterns`.
- **Descrição:** duas requisições simultâneas com o mesmo token leem `usedAt == null` e seguem.
  A restrição única em `login_session.link_record_id` faz uma das duas falhar no commit. Só que
  `establish` grava o `SecurityContext` na sessão HTTP antes do commit
  (`LoginLinkSessionService.java:82`), e o Spring Session salva a sessão fora da transação JPA.
  A requisição que falhou pode sair autenticada mesmo com o banco desfeito.
- **Evidência:** suspeito. Falta um teste com duas chamadas simultâneas.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Sim, sob concorrência.
- **Decisão proposta:** fazer, na mesma spec de correção de APP-003. O caminho é marcar o uso por
  `UPDATE … WHERE used_at IS NULL` (ou lock no `findByToken`) antes de criar a sessão, com teste
  de concorrência.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-007: login por link não troca o id da sessão

- **Local:** `loginsession/LoginLinkSessionService.java:78-91`.
- **Critério:** `security-and-hardening` (sessões) e `spring-security-review` (cadeia de
  segurança).
- **Descrição:** a autenticação é montada à mão e gravada na sessão que já existe. O Spring
  Security 6+ só aplica a proteção contra fixação de sessão (`changeSessionId`) quando a
  autenticação passa pela `SessionAuthenticationStrategy`, e aqui ela não passa. Uma sessão
  anônima criada antes do clique continua com o mesmo id depois do login.
- **Evidência:** suspeito. Falta um teste que compare o cookie `SESSION` antes e depois do
  consumo.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Sim: o id da sessão muda no login.
- **Decisão proposta:** fazer, na spec de correção de APP-003, com `request.changeSessionId()`
  antes de `saveContext`.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-008: token do link guardado em claro

- **Local:** `link/LinkService.java:47`, coluna `link_record.token`
  (`V1__init_schema.sql:46`), e `email/SentEmailRecorder.java:38`, coluna `sent_email.link`
  com a URL e o token.
- **Critério:** `security-and-hardening` (proteção de dados).
- **Descrição:** quem lê o banco, ou um backup dele, tem links de login válidos por 7 dias. A spec
  05-058 (rascunho) conta com o token em claro para reenviar o mesmo link.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Não, para quem usa o link.
- **Decisão proposta:** adiar. Guardar só o hash conflita com a decisão de reenvio da 05-058, e as
  duas coisas precisam ser decididas juntas.
- **Decisão confirmada:** adiar para a 05-058 (Leila, 2026-12-22).
- **Issue:** [#117](https://github.com/lalgarve/jogo-acoes/issues/117), a da spec 05-058.

#### APP-009: `POST /login-requests` sem limite de frequência

- **Local:** `loginsession/LoginLinkRequestService.java:39-55` e
  `LoginSecurityConfigContributor` (`permitAll`).
- **Critério:** `security-and-hardening`, "Rate limiting… auth endpoints strictly".
- **Descrição:** qualquer pessoa pede links para um e-mail conhecido sem limite e sem captcha.
  Isso enche a caixa da vítima. Além disso, cada pedido invalida os links ativos dela (`:45`), então
  quem repete o pedido impede a vítima de entrar. A 05-056 e a 05-058 deixaram o limite de frequência
  fora de escopo; a 05-058 só tira a invalidação, porque passa a reenviar o mesmo link.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Sim.
- **Decisão proposta:** adiar, com Issue. Depende da 05-058 e de escolher onde guardar o contador:
  com mais de uma instância, um contador em memória não funciona, como avisa a skill.
- **Decisão confirmada:** adiar (Leila, 2026-12-22).
- **Issue:** [#226](https://github.com/lalgarve/jogo-acoes/issues/226).

#### APP-010: contrato sem os limites do banco; entrada inválida vira 500

- **Local:** `docs/openapi.yaml:725-739` (`CompetitionCreateRequest`, sem `maxLength` nem
  `maximum`), `competition/CompetitionService.java:141-159` (validação manual) e
  `V1__init_schema.sql:22,27` (`VARCHAR(255)`, `NUMERIC(5, 2)`).
- **Critério:** `openapi-first` e `rest-api-conventions` (validação na fronteira, 400) e
  `security-and-hardening` ("Validate all external input at the system boundary").
- **Descrição:** um nome com mais de 255 caracteres, ou uma taxa de 1000 (o limite de
  `NUMERIC(5, 2)` é 999,99), passa por `validate` e falha no banco com 500. A validação feita à mão
  repete o que o contrato poderia dizer (`minLength`, `minimum`, `maximum`). O gerador já
  transforma essas restrições em Bean Validation, e o `ApiExceptionHandler` já trata
  `MethodArgumentNotValidException`.
- **Evidência:** confirmado pela leitura. O 500 não foi reproduzido.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Sim: o 500 vira 400, e o contrato ganha restrições.
- **Decisão proposta:** fazer, em spec própria de erros de entrada, junto com APP-011.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-011: exceção sem tratamento vira 500 fora do formato `Error`

- **Local:** `common/ApiExceptionHandler.java:23` e `link/LinkHandler.java:24-25`.
- **Critério:** `rest-api-conventions`: um handler sem `ResponseEntityExceptionHandler` transforma
  JSON malformado e 405 em respostas fora do contrato, e o projeto precisa de um tratamento de erro
  consistente.
- **Descrição:** não há tratamento para exceções genéricas. Exemplos:
  - `POST` de completar cadastro com um token de link de login: o `LoginLinkHandler` não
    sobrescreve `complete`, a implementação padrão lança `UnsupportedOperationException` e a
    resposta é 500;
  - o mesmo vale para os `IllegalArgumentException` de dado de link corrompido
    (`CompetitionLinkHandler`).

  JSON malformado e método errado caem no corpo padrão do Spring, e não no `Error` do contrato.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Sim: códigos e corpos de erro.
- **Decisão proposta:** fazer, na spec de erros de entrada de APP-010.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-012: e-mails enviados dentro da transação, em laço

- **Local:** `competition/CompetitionService.java:106-136` (`decideInviteEmailTiming`) e
  `competition/PlayerManagementService.java:63-112` (`invitePlayers`, `resendInviteEmails`).
- **Critério:** `idempotency-patterns` ("A database transaction cannot atomically include an HTTP
  … email. Write an outbox record") e `transactional-patterns` (efeito externo depois do commit).
- **Descrição:** cada e-mail sai durante a transação. Se o terceiro envio falha com
  `EmailServiceUnavailableException`, o banco volta atrás, mas os dois primeiros e-mails já
  saíram. As participações continuam `EMAIL_NOT_SENT`, e repetir a operação envia de novo. A 05-056
  aceitou esse desenho para um envio só ("a failed send changes nothing"); em laço, o efeito é
  parcial.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / G.
- **Muda comportamento?** Sim.
- **Decisão proposta:** adiar, com Issue. Um outbox ou o envio por participação depois do commit
  é uma decisão de desenho que não cabe numa refatoração.
- **Decisão confirmada:** fazer, numa spec própria (Leila, 2026-12-23). Em 2026-12-22 tinha sido
  confirmado adiar; a Leila mudou ao rever os achados de banco, porque o laço cresce com o número
  de convidados.

#### APP-013: fluxo "link + auditoria + e-mail + status" repetido em quatro lugares

- **Local:**
  - o envio: `CompetitionService.java:106-136` repete
    `PlayerManagementService.java:128-147` (`sendInviteEmail`);
  - a criação da participação de convite: `CompetitionService.java:76-91` repete
    `PlayerManagementService.java:63-77`;
  - `EntryRequestService.java:110-135` tem uma terceira variante.
- **Critério:** `code-simplification` (lógica duplicada) e `code-review-and-quality` ("reuse the
  canonical helper").
- **Descrição:** as cópias já divergem em detalhes, que um serviço único deixaria explícitos:
  - `decideInviteEmailTiming` grava `firstEmailSentDate` sempre;
  - `sendInviteEmail` só grava `firstEmailSentDate` quando ainda está vazio;
  - a escolha do template é inline num lugar e fica em `emailFor` no outro.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Não, se a extração mantiver as duas regras de data. A 05-069 decide se
  a divergência é intencional.
- **Decisão proposta:** fazer, depois da 05-057, que mexe nos mesmos métodos.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-014: `competition`, `log` e `email` mapeiam a entidade `User` do módulo `user`

- **Local:**
  - `Competition.java:53-55` e `Participation.java:30`;
  - o JPQL `from User u` em `ParticipationRepository.java:48,78`;
  - `Log.java:29` e `SentEmail.java:25`.
- **Critério:** constitution, "Fronteira entre módulos e serviços": "repositório, entidade interna
  e persistência ficam no módulo dono". O `ArchitectureTest` cobre só repositórios, então não pega
  esse caso.
- **Descrição:** três módulos fazem join e consulta direto na entidade e na tabela de `user`. A
  spec 05-038 escolheu isso conscientemente para a consulta de jogador ("Starts from the `User`
  entity, which this module already maps"). Pode ser um conflito entre o código e a regra, ou um
  sinal de que a regra precisa dizer se uma entidade pode ser tipo público do módulo.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / G.
- **Muda comportamento?** Não.
- **Decisão proposta:** adiar, com Issue para decidir a regra primeiro. Trocar as associações por
  ids é grande e mexe em consultas que a 05-038 otimizou.
- **Decisão confirmada:** adiar (Leila, 2026-12-22).
- **Issue:** [#227](https://github.com/lalgarve/jogo-acoes/issues/227).

#### APP-015: gerador do OpenAPI configurado para Boot 3, com nomes que colidem com o domínio

- **Local:** `app/pom.xml:279` (gerador 7.24.0), `:297` e `:323` (`useSpringBoot3`).
  Colisões: `CompetitionsController.java` e `CompetitionService.java`, com
  `dev.leilaalgarve.jogoacoes.competition.Competition` escrito por extenso; `Error`, gerado,
  esconde `java.lang.Error` em `ApiExceptionHandler`.
- **Critério:** `openapi-first`: no Boot 4, `useSpringBoot4` e `useJackson3`, que pedem o gerador
  7.20+; e `modelNameSuffix` (`Dto`) para não colidir com o domínio.
- **Descrição:** o `app` usa Boot 4.1 e Jackson 3, mas gera código para Boot 3 e precisa de
  `jackson-databind-nullable`. Os modelos gerados têm o mesmo nome das entidades, o que obriga a
  escrever nomes por extenso nos controllers e serviços.
- **Evidência:** confirmado pela leitura. Não foi conferido se o código gerado com `useSpringBoot4`
  compila sem outros ajustes.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Não. O contrato JSON é o mesmo, só mudam os nomes Java.
- **Decisão proposta:** fazer. Primeiro as duas opções do gerador, depois o sufixo, cada um num
  commit.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-016: imagem roda como root e leva o agente do JaCoCo para todo ambiente

- **Local:** `Dockerfile:6,24` (tags sem digest), `:30-31` (`jacocoagent.jar`, `jacococli.jar`) e
  `:33` (nenhum `USER`).
- **Critério:** `java-supply-chain-security` (imagem final e procedência) e
  `security-and-hardening`. Possível conflito com "Código de teste/dev nunca dentro da aplicação":
  o agente é ferramenta de teste dentro do artefato de produção, mesmo inerte fora do overlay
  `blackbox`.
- **Descrição:** o processo Java roda como root no contêiner. As imagens base andam com a tag, sem
  digest fixado. O agente de cobertura vai para staging e produção.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Não, para a API.
- **Decisão proposta:** fazer:
  - um usuário sem privilégio na imagem final;
  - o JaCoCo num estágio ou imagem usado só pelo overlay `blackbox`;
  - fixar o digest fica para a 05-071, junto da atualização automática.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-017: CSRF desligado, com sessão em cookie

- **Local:** `loginsecurity/SecurityConfig.java:39`.
- **Critério:** `spring-security-review`, "Preserve browser CSRF protection when cookies carry
  credentials".
- **Descrição:** a sessão viaja no cookie `SESSION` do Spring Session. A proteção vem de duas
  coisas que o projeto não escreveu em lugar nenhum:
  - o cookie é `SameSite=Lax` por padrão no `DefaultCookieSerializer`, então não vai em `POST`
    de outro site;
  - todo corpo é `application/json`, o que exige preflight de CORS.
- **Evidência:** não verificado. Os atributos do cookie não foram conferidos com o ambiente de pé.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** não fazer no código. A mitigação fica registrada aqui. Conferir os
  atributos do cookie (`SameSite`, `HttpOnly`, `Secure`) numa verificação manual da 05-069.
- **Decisão confirmada:** não fazer (Leila, 2026-12-22).

#### APP-018: flag `registered` sempre verdadeira; ramos mortos

- **Local:**
  - `user/UserProvisioningService.java:39`, o único lugar que cria usuário, sempre com `true`;
  - `user/UserService.java:32-33` (`findRegisteredByEmail`);
  - `competition/EntryRequestService.java:123` (`filter(User::isRegistered)`);
  - a coluna `app_user.registered`.
- **Critério:** `code-simplification` (código morto) e `code-review-and-quality` ("Dead Code
  Hygiene").
- **Descrição:** nenhum caminho cria usuário não registrado. O filtro e o método "registrado"
  equivalem a `findByEmail`, e quem lê o código imagina um estado que não existe.
- **Evidência:** confirmado com `grep` de `setRegistered`.
- **Severidade / Esforço:** baixa / M (código e migration).
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer. Antes, confirmar com a Leila que não há plano de pré-cadastro (a
  skill manda perguntar antes de apagar).
- **Decisão confirmada:** fazer (Leila, 2026-12-22). Não há plano de pré-cadastro.

#### APP-019: `pom.xml` com versão repetida do BOM e starters fora do padrão do Boot 4

- **Local:** `app/pom.xml:205-206` (`spring-session-jdbc` 4.1.0), `:73`
  (`spring-boot-starter-web`) e `:90-95` (`spring-boot-flyway` + `flyway-core`).
- **Critério:**
  - `multi-module-maven`: "prefer the Boot BOM defaults"; `spring-boot-starter-webmvc` no Boot 4;
  - `flyway-migrations`: `spring-boot-starter-flyway`.
- **Descrição:** o BOM do Boot 4.1.0 já gerencia `spring-session` 4.1.0
  (`spring-boot-dependencies-4.1.0.pom`, propriedade `spring-session.version`). A versão escrita à
  mão é a mesma de hoje, mas não acompanha uma atualização do Boot. O `spring-retry` 2.0.13 fica:
  o BOM não o gerencia, e o cliente do config-server precisa dele.
- **Evidência:** confirmado contra o BOM publicado no Maven Central.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-020: configuração espalhada em `@Value`, sem validação

- **Local:**
  - `loginsession/LoginLinkSessionService.java:53` (`login.max-devices-per-user`);
  - `captcha/AltchaCaptchaVerifier.java:33` (`altcha.secret`);
  - `email/client/EmailServiceClientConfiguration.java:31` (`email-service.api-key`, validada à
    mão);
  - `bootstrap/AdministratorBootstrap.java:50-51`.
- **Critério:** `configuration-properties` (registro tipado com `@Validated`) e
  `layered-architecture` ("never raw `@Value` for groups of related settings").
- **Descrição:** `LinksProperties` já segue o padrão; as outras não. Exemplo concreto: com
  `login.max-devices-per-user: 0`, `enforceDeviceLimit` chama `active.get(0)` numa lista vazia e o
  primeiro login falha com `IndexOutOfBoundsException`. Um `@Min(1)` faria o `app` recusar subir.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não, com valores válidos.
- **Decisão proposta:** fazer. Juntar com APP-005 no mesmo registro de propriedades.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-021: faltam índices em colunas de busca

- **Local:** migrations V1 a V9, sem índice em:
  - `participation.competition_id` (`findByCompetition_Id*`);
  - `link_record.user_id` (`invalidateActiveLinksFor`);
  - `login_session.user_id` e `login_session.http_session_id` (`findByHttpSessionIdAndEndedAtIsNull`).
- **Critério:** `flyway-migrations`, "always index foreign keys and columns used in WHERE".
- **Descrição:** a V9 já cobriu duas colunas pelo mesmo motivo. As outras ficaram.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, numa migration nova.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-022: controller lê o `SecurityContextHolder` e decide o fluxo

- **Local:** `competition/EntryRequestsController.java:24-34`. Também
  `competition/EntryRequestService.java:40`, onde o campo `captchaService` guarda um
  `CaptchaVerifier`.
- **Critério:** `layered-architecture` ("Calls ONE service method per endpoint") e
  `code-simplification` (nome enganoso e lógica repetida).
- **Descrição:** o controller repete a checagem de autenticação de
  `CurrentUserService.authenticated` e escolhe entre dois serviços. O nome `captchaService`
  sobrou da classe antiga `CaptchaService`.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).

#### APP-023: relações `@ManyToOne`/`@OneToOne` carregadas sempre (EAGER)

Revisto em 2026-12-23, a pedido da Leila. A proposta anterior era adiar, porque "o volume de
dados não justifica o risco agora". O volume baixo é do ambiente de desenvolvimento, não do
sistema. O custo do EAGER cresce com os dados, e o risco da troca cresce com o código: os dois
pioram com a espera.

- **Local:**
  - `Competition.java:53`, `Participation.java:26,30`, `Log.java:29`, `SentEmail.java:25`;
  - `UserRole.java:20,25`;
  - `LoginSession.linkRecord` (`@OneToOne`).
- **Critério:** `spring-data-jpa`, "Put `fetch = FetchType.LAZY` on `@ManyToOne` and
  `@OneToOne`".
- **Descrição:** é o padrão do JPA, e toda leitura de participação traz competição e usuário.
  Trocar para LAZY com `open-in-view: false` quebra os mapeamentos feitos fora de transação. Por
  exemplo, `CompetitionViewService` não é `@Transactional`.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Não, mas o risco de `LazyInitializationException` é real.
- **Decisão proposta:** fazer, numa spec própria, antes da produção. As relações passam a LAZY,
  e as leituras feitas fora de transação, como as do `CompetitionViewService`, ganham transação
  de leitura ou consultas com `JOIN FETCH`. Com o `open-in-view` desligado (`application.yml:30`),
  os testes de integração pegam a `LazyInitializationException`.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### APP-024: hora sem `Clock` e `LocalDateTime` sem fuso

Revisto em 2026-12-23, a pedido da Leila. A proposta anterior era adiar, por ser uma decisão de
fuso para o sistema inteiro. Depois da produção, a migration teria de adivinhar em que fuso cada
valor gravado está; hoje, o dado de desenvolvimento pode ser descartado.

- **Local:** 17 chamadas a `LocalDateTime.now()`/`LocalDate.now()` no código de produção (por
  exemplo `LinkService.java:52-53`). Em `loginsession/SessionsController.java:50`, o UTC é
  assumido sem motivo.
- **Critério:** `scheduled-tasks` e `configuration-properties` ("Inject a Clock into
  time-dependent work").
- **Descrição:** expiração de link, datas de entrada e auditoria dependem do fuso do servidor, e os
  testes não controlam o tempo.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Não, se o fuso do servidor não mudar.
- **Decisão proposta:** fazer antes da produção: decidir o fuso do sistema (UTC no banco, por
  exemplo) e migrar as colunas `TIMESTAMP` sem fuso (`V1__init_schema.sql`, `V2`, `V4`). O
  `Clock` injetado pode vir na mesma spec ou depois.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### APP-025: sem SBOM nem auditoria de dependências

- **Local:** `app/pom.xml`, sem CycloneDX nem verificação de vulnerabilidades.
- **Critério:** `java-supply-chain-security` e `security-and-hardening` ("Dependencies and supply
  chain").
- **Descrição:** não há inventário da aplicação empacotada nem checagem de avisos de segurança.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Não.
- **Decisão proposta:** adiar para a 05-071. É gate de CI, que esta análise deixou fora do
  escopo.
- **Decisão confirmada:** adiar (Leila, 2026-12-23).
- **Issue:** [#228](https://github.com/lalgarve/jogo-acoes/issues/228).

#### APP-026: listas sem paginação e filtro feito em memória

Revisto em 2026-12-23, a pedido da Leila. A proposta anterior era não fazer, porque "os volumes
são pequenos, e paginar muda o contrato". Os volumes pequenos são do ambiente de desenvolvimento.
Mudar o contrato é o que fica caro depois: hoje nenhum cliente usa essas rotas em produção, e
depois a mudança quebra os clientes. O filtro em memória piora na proporção do número de
jogadores.

- **Local:** `competition/PlayerManagementService.java:53-60` (filtro de status depois de trazer
  tudo), `CompetitionViewService.listPublicCompetitions` e `listMyCompetitions`.
- **Critério:** `rest-api-conventions` e `spring-data-jpa` ("Avoid `findAll()` in endpoints").
- **Descrição:** o contrato dessas rotas não tem paginação. A busca de jogadores (05-039) já
  pagina.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Sim, porque o contrato muda.
- **Decisão proposta:** fazer, numa spec própria, antes da produção: paginação no contrato
  dessas listas, como a busca de jogadores (05-039) já tem, e o filtro de status dentro da
  consulta.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### APP-027: papéis semeados por migration (V5)

- **Local:** `V5__seed_roles.sql:3`.
- **Critério:** `flyway-migrations`, "Agent seeds data in Flyway migrations - use `@Profile("dev")`
  seeders instead".
- **Descrição:** a recomendação vale para dado de desenvolvimento. `ADMINISTRATOR` e `PLAYER` são
  dado de referência que todo ambiente precisa, e um seeder por perfil seria justamente o código
  fora do lugar que a constitution proíbe.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** não fazer. A skill genérica conflita com a constitution aqui ("Código de
  teste/dev nunca dentro da aplicação").
- **Decisão confirmada:** não fazer (Leila, 2026-12-23).

#### APP-028: retry feito à mão com `Thread.sleep` no `EmailServiceGateway`

- **Local:** `email/client/EmailServiceGateway.java:163-182`.
- **Critério:** `layered-architecture` e `transactional-patterns` (`@Retryable` do Framework 7).
- **Descrição:** o retry funciona, está testado e só repete chamadas idempotentes, como a
  constitution pede. Um detalhe: quando a thread é interrompida, a espera é pulada, mas a tentativa
  seguinte acontece.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** não fazer. Trocar por `@Retryable` exige um bean separado para o proxy e
  não reduz conceitos. O detalhe da interrupção é muito pequeno para virar mudança.
- **Decisão confirmada:** fazer (Leila, 2026-12-23), as duas partes:
  - trocar o retry feito à mão pelo `@Retryable`, num bean separado;
  - quando a thread for interrompida durante a espera, desistir na hora, sem fazer a tentativa
    seguinte.

#### APP-029: métodos de repositório usados só por testes

Achado durante a T003, com a mesma busca que deu EMS-001.

- **Local:**
  - `link/LinkRecordRepository.java:14`
    (`findFirstByUserIdAndUsedAtIsNullAndInvalidatedAtIsNullOrderByIdDesc`), usado só por
    `LoginSteps` e `RedirectAfterLoginSteps`;
  - `email/SentEmailRepository.java:10` (`findByLink`), usado só por `StubEmailSenderTest` e
    `EmailServiceClientIntegrationTest`.
- **Critério:** constitution, "Código de teste/dev nunca dentro da aplicação" ("nenhum código que
  existe só para testar").
- **Descrição:** os dois métodos de consulta existem para os testes acharem o link ou o e-mail
  gravado. Ficam na interface de produção e qualquer serviço pode passar a usá-los.
  `LogRepository.findFiltered` também não tem uso no código de produção, mas não é código de
  teste: `docs/diagrams/modulos.md` registra a consulta como pronta para uma futura tela de
  auditoria.
- **Evidência:** confirmado com `grep` de cada método em `app/src/main` e `app/src/test`.
- **Severidade / Esforço:** alta (regra da constitution) / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer. Os testes passam a consultar pelo `JdbcTemplate`, ou por um
  repositório declarado em `app/src/test`.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### APP-030: descrição do `app/pom.xml` em português

Achado durante a T003, junto com EMS-011.

- **Local:** `app/pom.xml:18` ("Jogo de simulacao de negociacao de acoes em competicoes").
- **Critério:** constitution, "Idioma": código em inglês.
- **Descrição:** é o único texto em português no código do `app`. As outras ocorrências de
  palavras em português citam o nome de seções de documentos, como "Decisões em aberto".
- **Evidência:** confirmado com `grep` de caracteres acentuados no código e na configuração dos
  módulos.
- **Severidade / Esforço:** alta (regra da constitution) / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### APP-031: nenhum endpoint entrega o desafio do captcha

Achado em 2026-12-17, ao estudar APP-001 (`proposta-captcha.md`, seção 2).

- **Local:**
  - `captcha/AltchaCaptchaVerifier.java:37` (`createChallenge`): só os testes chamam
    (`RequestCompetitionEntrySteps`, `EmailLinkUrlIntegrationTest`);
  - `docs/openapi.yaml`: nenhuma rota de captcha.
- **Critério:** `code-review-and-quality` (correção) e `openapi-first`.
- **Descrição:**
  - **O fluxo:** um jogador sem sessão precisa mandar `captchaToken` em
    `POST /competitions/{id}/entry-requests`. O token só vale se vier de um desafio que o
    servidor assinou com o segredo, e nenhum endpoint entrega esse desafio.
  - **Consequência:** fora da JVM, ninguém gera um token válido, nem um frontend nem a suíte
    black-box. A entrada pública em competição não funciona para um cliente real.
  - **Origem:** o plano da 05-014 já registrava a falta ("Não existe endpoint que emita o
    desafio pra um cliente real").
  - **O jogador logado não é afetado:** entra sem corpo, sem e-mail e sem captcha.
- **Evidência:** confirmado com `git grep createChallenge` e leitura do contrato.
- **Severidade / Esforço:** alta (bug) / M.
- **Muda comportamento?** Sim: uma rota nova, `GET /captcha/challenge` (D2, resolvida).
- **Decisão proposta:** fazer, com APP-001 (`proposta-captcha.md`, seção 4.4).
- **Decisão confirmada:** fazer (Leila, 2026-12-17).

#### APP-032: segredo do ALTCHA com valor padrão público

Achado em 2026-12-17, ao estudar APP-001.

- **Local:** `app/src/main/resources/application.yml:55-56`
  (`secret: ${ALTCHA_SECRET:dev-only-altcha-secret-change-me}`).
- **Critério:** `security-and-hardening` (segredo no código) e `configuration-properties`.
- **Descrição:**
  - **Onde o segredo está definido:** `ALTCHA_SECRET` não aparece no `config-repo/`, nos compose
    nem na CI.
  - **O risco:** staging e produção ainda não foram criados (Leila, 2026-12-17), então hoje
    nada está exposto. Mas, do jeito que está, o primeiro deploy sobe com o valor padrão se
    ninguém lembrar de `ALTCHA_SECRET`, e esse valor está público no GitHub. Quem o conhece
    assina o próprio desafio com custo mínimo e passa pelo captcha.
  - **Como os outros segredos fazem:** em produção, o `config-repo/` usa `${VARIAVEL}` sem valor
    padrão (por exemplo `SPRING_DATASOURCE_PASSWORD`), e o `app` não sobe sem ela. O ALTCHA não
    segue esse modelo.
- **Evidência:** confirmado. Nenhum ambiente define `ALTCHA_SECRET`, e staging e produção ainda
  não existem (`proposta-captcha.md`, D7).
- **Severidade / Esforço:** alta (segurança) / P.
- **Muda comportamento?** Sim: sem `ALTCHA_SECRET`, o `app` deixa de subir em staging e
  produção.
- **Decisão proposta:** fazer, antes do primeiro deploy de staging e antes do resto do captcha
  (`proposta-captcha.md`, seção 4.1 e D1).
- **Decisão confirmada:** fazer, antes do resto do captcha (Leila, 2026-12-17, D1).
  O valor de desenvolvimento passa para o `config-repo/jogo-acoes-docker.yml`.

#### APP-033: um token de captcha resolvido serve para vários pedidos

Achado em 2026-12-17, ao estudar APP-001.

- **Local:** `captcha/AltchaCaptchaVerifier.java:59-75` (`verify`).
- **Critério:** `security-and-hardening` (proteção contra abuso).
- **Descrição:**
  - **O que o `verify()` confere:** a assinatura, a validade (5 minutos) e a resposta.
  - **O que falta:** ele não guarda os desafios já usados. Um token resolvido serve para quantos
    pedidos de entrada couberem em 5 minutos, e cada pedido manda um e-mail.
  - **Consequência:** o captcha não limita o envio de e-mails, que é o abuso que ele deveria
    conter.
- **Evidência:** confirmado pela leitura do `verify()`. Não há teste que reutilize um token.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Sim: o segundo uso do mesmo token passa a ser recusado.
- **Decisão proposta:** fazer, com APP-001: guardar o nonce do desafio até ele expirar
  (`proposta-captcha.md`, D3 e seção 4.8).
- **Decisão confirmada:** fazer (Leila, 2026-12-17, D3).

## `email-service` e `email-lambda` (T003)

Escopo:
- **`email-service`:** o código de `src/main` (Java, `application.yml`, `orm.xml`, migrations V1 a
  V8 e o seed V6_1), o `email-service/pom.xml` e o `email-service/Dockerfile`. Também os
  `config-repo/email-service-*.yml`, só onde mudam um achado.
- **`email-lambda`:** as duas classes, o `application.properties` e o `pom.xml`. Pelo
  `plan.md`, "Critérios por skill", as skills de Spring não se aplicam a ela. Ficam
  `code-review-and-quality`, `security-and-hardening`, `code-simplification` e
  `idempotency-patterns`.

As regras que o `ArchitectureTest` do `email-service` já verifica não geram achado: biblioteca
`api-key` e headers só no pacote `auth`, nenhuma dependência do `app`, ciclos, APIs de banco só em
repositório, e controller sem repositório.

**Já coberto por outras specs, então sem achado novo:**
- **Spec 05-064 (aprovada, ainda não implementada):**
  - tempo limite nas chamadas ao SES e ao SQS (hoje o SES não tem limite, e o SQS usa 10 s fixos);
  - status de erro iguais aos do contrato;
  - o inventário das exceções.
- **Spec 05-060 (rascunho):** a mesma mensagem mandada duas vezes. Isso acontece quando o SQS
  entrega de novo, quando uma invocação falha e o lote inteiro volta, ou quando o
  `EmailQueuePublisher` publica e o commit falha.
- **Spec 05-070 (rascunho):** a saída dos dois módulos para um repositório próprio. Os achados
  daqui seguem com os módulos.

### Resumo

| ID | Achado | Severidade | Esforço | Muda comportamento? | Decisão proposta | Decisão confirmada |
|---|---|---|---|---|---|---|
| EMS-001 | `ApprovedDomainRepository.deleteAllNotSeeded` existe só para os testes | alta | P | não | fazer | fazer |
| EMS-002 | Migration V4 semeia em todo ambiente um domínio usado pelos testes | média | P | não | fazer | fazer |
| EMS-003 | `POST /emails` consulta DNS dentro da transação e abre uma segunda conexão | média | P | não | fazer | fazer |
| EMS-004 | Importação diária sem coordenação entre instâncias; duas importações simultâneas apagam domínios | média | M | não | fazer antes do primeiro deploy | fazer |
| EMS-005 | Permissão por rota libera, por padrão, o que não está na lista | média | P | não (hoje) | fazer | fazer |
| EMS-006 | Sem tratamento para exceção genérica: 500 fora do formato `Error` | média | M | sim | fazer (com APP-011) | fazer |
| EMS-007 | Nome do template no SES pode colidir entre clientes | baixa | P | sim | adiar | fazer, na 05-064 |
| EMS-008 | Criação de template confere e depois grava: corrida dá 500 e deixa o SES diferente do banco | baixa | P | sim | fazer (spec própria ou 05-064) | fazer, na 05-064 |
| EMS-009 | Agendamento ligado duas vezes, cron sem fuso, uma thread para todas as tarefas | baixa | P | não | fazer | fazer |
| EMS-010 | Download de lista sem proteção contra SSRF | baixa | M | sim | não fazer | não fazer |
| EMS-011 | Descrição do `email-service/pom.xml` em português | alta | P | não | fazer | fazer |
| EMS-012 | `pom.xml`: starters fora do padrão do Boot 4 | baixa | P | não | fazer (com APP-019) | fazer |
| EMS-013 | Gerador do OpenAPI configurado para Boot 3, com nomes que colidem com o domínio | média | M | não | fazer (com APP-015) | fazer |
| EMS-014 | Imagem roda como root, com imagens base sem digest | média | P | não | fazer (com APP-016) | fazer |
| EMS-015 | Configuração espalhada em `@Value` | baixa | P | não | fazer (com APP-020) | fazer |
| EMS-016 | Hora sem `Clock`, com três jeitos de tratar o fuso | baixa | M | não | fazer (com APP-024) | fazer |
| LBD-001 | Mensagem malformada vai inteira para o log, com o link de login | média | P | não | fazer | fazer |
| LBD-002 | Comentários desatualizados no `email-lambda/pom.xml` e no `EmailQueueMessage` | baixa | P | não | fazer | fazer |

Vários achados repetem um do `app` (EMS-006, EMS-012 a EMS-016). A proposta é tratar cada par
num commit só da 05-069, ou na mesma spec própria, para os dois serviços ficarem iguais.

### Achados

#### EMS-001: `ApprovedDomainRepository.deleteAllNotSeeded` existe só para os testes

- **Local:** `domain/ApprovedDomainRepository.java:27-30`. Os únicos usos são
  `common/testsupport/ApprovedDomainCleanupHooks.java:22` e
  `domain/RecipientDomainVerifierTest.java:36`, em `src/test`.
- **Critério:** constitution, "Código de teste/dev nunca dentro da aplicação".
- **Descrição:** é um `DELETE` em massa da lista de domínios aprovados, declarado no repositório
  de produção só para limpar o banco entre testes. Mesmo caso de APP-029.
- **Evidência:** confirmado com `grep`.
- **Severidade / Esforço:** alta (regra da constitution) / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer. A limpeza vai para o `testsupport`, com SQL direto.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-002: migration V4 semeia em todo ambiente um domínio usado pelos testes

- **Local:** `db/migration-email-service/V4__create_approved_domain_table.sql:11-14`.
- **Critério:** constitution, "Código de teste/dev nunca dentro da aplicação", que cita "seed de
  dados".
- **Descrição:** a migration aprova `simulator.amazonses.com`. O comentário diz que o domínio é
  "used by the tests in every environment", porque o DNS de teste do docker não o conhece. Em
  staging e produção, o DNS real responde por ele, então o seed só serve aos testes. É um conflito
  possível, e não certo: o simulador do SES também serve para testes manuais em staging.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não, para um envio real: o DNS aprova o domínio.
- **Decisão proposta:** fazer, se a Leila confirmar que o seed é só de teste. O domínio entra na
  zona do DNS de teste (`docker/dns/`), e uma migration nova apaga a linha `SEED`.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-003: `POST /emails` consulta DNS dentro da transação e abre uma segunda conexão

- **Local:**
  - `send/EmailSendService.java:71`: a transação envolve todo o `record`;
  - `:92-98`: o remetente, o template e o domínio são conferidos (`recipientDomainVerifier.verify`)
    antes do `saveAndFlush`;
  - `domain/ApprovedDomainRepository.java:20-24`: o `approve` roda em `REQUIRES_NEW`.
- **Critério:** `transactional-patterns`: chamada externa fora da transação, e "`REQUIRES_NEW`
  needs another connection while the outer transaction retains its resources".
- **Descrição:**
  - **Conexão presa durante o DNS:** para um domínio novo, a requisição segura uma conexão do
    pool enquanto espera o DNS. São até três consultas (MX, A, AAAA), cada uma com 2 s de limite
    e uma nova tentativa.
  - **Segunda conexão:** quando o DNS aprova o domínio, o `approve` pede outra conexão ao pool.
  - **Risco:** com várias requisições simultâneas para domínios novos, todas as conexões podem
    ficar presas em transações externas, cada uma esperando a segunda. Nenhuma das conferências
    precisa da transação; só a gravação precisa.
- **Evidência:** a estrutura está confirmada no código. O esgotamento do pool é suspeito: não foi
  provocado.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não. A ordem das conferências e as respostas continuam iguais.
- **Decisão proposta:** fazer. As conferências passam para antes de `transaction.execute`, e só o
  `saveAndFlush` fica dentro da transação.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-004: importação diária sem coordenação entre instâncias

Revisto em 2026-12-23, a pedido da Leila. A proposta anterior era adiar até staging ter
réplicas. Esperar a réplica existir é descobrir o problema com a lista de domínios já apagada.

- **Local:**
  - `disposable/DisposableDomainImportService.java:60-65`: o `start` é `synchronized`, e a
    conferência "already running" lê o banco antes de começar;
  - `disposable/DisposableDomainImportScheduler.java:25`: o cron;
  - `disposable/DisposableDomainRepository.java:43-44`: o `deleteNotSeenIn`.
- **Critério:** `scheduled-tasks` ("Every application instance can register the trigger…
  Neither is a cluster-wide lock") e `idempotency-patterns`.
- **Descrição:**
  - **Por que o lock atual não basta:** o `synchronized` e o executor de uma thread só valem
    dentro de uma JVM. Com duas instâncias, o cron das 04:00 dispara nas duas ao mesmo tempo, e as
    duas passam pela conferência.
  - **Como a lista se apaga:** duas importações do mesmo repositório marcam as linhas com
    `last_seen_execution_id`, uma por cima da outra. A primeira a terminar apaga o que a outra
    marcou por último, e a segunda faz o mesmo. A lista pode acabar quase vazia, e domínios
    descartáveis passam.
- **Evidência:** suspeito. Depende de mais de uma instância, e ainda não há staging de pé.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Não, com uma instância.
- **Decisão proposta:** fazer antes do primeiro deploy, se staging ou produção puderem ter mais
  de uma instância, como no APP-032. O caminho provável é um lock consultivo do PostgreSQL
  (`pg_try_advisory_lock`) por repositório, ou o ShedLock no cron.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-005: permissão por rota libera, por padrão, o que não está na lista

- **Local:**
  - `auth/PermissionInterceptor.java:38-45`: o mapeamento rota → permissão devolve `null` para
    rota desconhecida;
  - `:53`: com `null`, a rota passa;
  - `auth/ApiKeyAuthenticationFilter.java:45` e `:61-70`: com
    `springdoc.swagger-ui.enabled` ausente, o padrão é `true`, e as rotas do Swagger abrem sem
    chave.
- **Critério:** `security-and-hardening` e `spring-security-review` (negar por padrão).
- **Descrição:**
  - **Rota nova:** o filtro diz que usa "a closed list of paths, so no new route of the API is
    ever born open by mistake", mas o interceptor faz o contrário. Uma rota nova fora de
    `/emails`, `/templates…` ou `/disposable-domain-…` aceita qualquer chave válida, inclusive a
    de um cliente sem a permissão de administrador. Um exemplo é `/emails/{id}`: o teste é
    `path.equals("/emails")`, e `/emails/{id}` não passa nele.
  - **Swagger:** se staging ou produção esquecerem a chave, o Swagger e o contrato abrem sem chave.
    O contrato já é público no repositório, então o risco é pequeno.
- **Evidência:** confirmado pela leitura. Hoje todas as rotas estão no mapeamento.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não, para as rotas de hoje.
- **Decisão proposta:** fazer:
  - rota sem permissão mapeada recebe 403;
  - um teste percorre os mapeamentos do Spring MVC e confere que toda rota tem permissão;
  - o padrão do `@Value` do Swagger passa a ser `false`.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-006: sem tratamento para exceção genérica

- **Local:** `common/ApiExceptionHandler.java:34`. Exemplos de exceção sem tratamento:
  - o `IllegalStateException` de `template/MimeRenderedTemplateParser.java:36`;
  - o `DataIntegrityViolationException` de EMS-008;
  - o `IllegalStateException` de `DisposableDomainImportService.launch`.
- **Critério:** `rest-api-conventions` (resposta de erro consistente). É o mesmo padrão de
  APP-011.
- **Descrição:** o handler cobre bem as exceções do domínio, mas não há tratamento para exceção
  genérica. O resto cai no corpo padrão do Spring, fora do `Error` do contrato. A 05-064 compara os
  status com o contrato, mas só nos caminhos que os testes exercitam.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Sim: o corpo do 500.
- **Decisão proposta:** fazer, junto com APP-011 e depois da 05-064, para os dois serviços terem o
  mesmo tratamento.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-007: nome do template no SES pode colidir entre clientes

- **Local:** `template/SesTemplateClient.java:43-44` (`clientId + "__" + name`) e
  `docs/openapi-email-service.yaml:546-552`, onde o nome aceita qualquer texto que não seja só
  espaços.
- **Critério:** `security-and-hardening` (isolamento entre clientes).
- **Descrição:** o cliente `a` com o template `b__c` e o cliente `a__b` com o template `c` dão o
  mesmo nome no SES. Um sobrescreve o template do outro, e o banco de cada um continua achando
  que tem o seu. O nome do cliente vem do `--client` da CLI `api-key`, decidido pela operação, o
  que torna o caso improvável. O SES aceita só letras, dígitos, `_` e `-`, com até 64
  caracteres, então nomes fora disso já viram 422.
- **Evidência:** confirmado no código. Depende de um nome de cliente com `__`.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Sim: o contrato passaria a restringir o nome.
- **Decisão proposta:** adiar, com Issue. A correção natural é o contrato aceitar só o que o SES
  aceita, sem `__`, e isso é mudança de contrato.
- **Decisão confirmada:** fazer, na 05-064 (Leila, 2026-12-23).

#### EMS-008: criação de template confere e depois grava

- **Local:** `template/TemplateService.java:58` (`existsByClientIdAndName`), `:64` (SES) e `:68`
  (banco).
- **Critério:** `idempotency-patterns` ("Agent checks existence then inserts - enforce
  uniqueness in the database").
- **Descrição:** dois `POST /templates` simultâneos com o mesmo nome passam pela conferência. Os
  dois gravam no SES, e o último a gravar fica valendo lá. No banco, um dos dois falha na
  restrição única (`UNIQUE (client_id, name)`, V1), e a resposta é 500 (EMS-006). Se quem perde
  no banco gravou por último no SES, o SES fica com o conteúdo do pedido recusado. A
  reconciliação não corrige isso, porque só cria o que falta (`createIfAbsent`).
- **Evidência:** suspeito. Falta um teste com dois pedidos simultâneos.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Sim: o 500 vira 409, e o SES volta ao conteúdo do banco.
- **Decisão proposta:** fazer, numa spec própria ou dentro da 05-064, que ainda não começou.
  Depende da decisão da Leila de ampliar a 05-064.
- **Decisão confirmada:** fazer, na 05-064 (Leila, 2026-12-23).

#### EMS-009: agendamento ligado duas vezes, cron sem fuso, uma thread para todas as tarefas

- **Local:**
  - `common/SchedulingConfiguration.java:11` e `disposable/DisposableDomainImportScheduler.java:14`
    (dois `@EnableScheduling`);
  - `DisposableDomainImportScheduler.java:25` (cron sem `zone`), com
    `config-repo/email-service-{staging,production}.yml` ("04:00 (server time)").
- **Critério:** `scheduled-tasks`: "Enable scheduling once" e "Specify a zone rather than relying
  on a deployment host default".
- **Descrição:** o agendador do Spring tem uma thread só por padrão. Três tarefas dividem essa
  thread: o publicador, a cada segundo; a reconciliação; e o cron da importação. Se uma rodada do
  publicador demorar, por exemplo com o SQS sem responder, a importação espera.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não, se o servidor estiver em UTC.
- **Decisão proposta:** fazer:
  - um `@EnableScheduling` só;
  - `zone = "UTC"` no cron;
  - `spring.task.scheduling.pool.size` com uma thread por tarefa.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-010: download de lista sem proteção contra SSRF

- **Local:** `disposable/batch/DownloadListTasklet.java:62` (segue redirecionamentos) e `:103`.
- **Critério:** `security-and-hardening`, "Server-side fetches (SSRF)": "reject any private or
  reserved address… and forbid redirects".
- **Descrição:** quem tem a permissão `disposable-email:admin` cadastra qualquer URL `http(s)`, e
  o serviço baixa o conteúdo de dentro da rede, inclusive de endereço interno, como o
  `169.254.169.254` da AWS. O corpo nunca volta para quem pediu: só a contagem de linhas que
  pareciam domínio e a mensagem de erro, com o status HTTP.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Sim: algumas URLs passariam a ser recusadas.
- **Decisão proposta:** não fazer. Só um operador com chave de administrador cadastra URL, e o
  que vaza é quase nada. Fica registrado para rever se a permissão um dia for dada a clientes.
- **Decisão confirmada:** não fazer (Leila, 2026-12-23).

#### EMS-011: descrição do `email-service/pom.xml` em português

- **Local:** `email-service/pom.xml:18-22`.
- **Critério:** constitution, "Idioma": código em inglês. É o mesmo caso de APP-030.
- **Descrição:** é o único texto em português no código do `email-service`.
- **Evidência:** confirmado com `grep`.
- **Severidade / Esforço:** alta (regra da constitution) / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, no mesmo commit de APP-030.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-012: `pom.xml` com starters fora do padrão do Boot 4

- **Local:** `email-service/pom.xml:75` (`spring-boot-starter-web`) e `:119-124`
  (`spring-boot-flyway` + `flyway-core`).
- **Critério:** `multi-module-maven` e `flyway-migrations`, como em APP-019.
- **Descrição:** o `spring-retry` 2.0.13 fica, pelo mesmo motivo do `app`. Não há versão repetida
  do BOM, como havia no `app`.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, junto com APP-019.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-013: gerador do OpenAPI configurado para Boot 3

- **Local:** `email-service/pom.xml:308` (`useSpringBoot3`) e `:229`
  (`jackson-databind-nullable`). Nomes por extenso: `template/TemplateService.java`,
  `template/TemplateController.java` e `disposable/DisposableDomainSourceService.java`
  (`dev.leilaalgarve.jogoacoes.emailservice.api.model.EmailTemplate` e
  `…DisposableDomainSource`). O `Error` gerado também esconde `java.lang.Error`.
- **Critério:** `openapi-first`, como em APP-015.
- **Descrição:** mesmo problema do `app`, com as mesmas colisões entre modelo gerado e entidade.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, junto com APP-015.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-014: imagem roda como root, com imagens base sem digest

- **Local:** `email-service/Dockerfile:6`, `:28` e `:32`, sem `USER`.
- **Critério:** `java-supply-chain-security` e `security-and-hardening`, como em APP-016.
- **Descrição:** a imagem não leva o JaCoCo, ao contrário da do `app`.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, junto com APP-016. O digest fica para a 05-071.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-015: configuração espalhada em `@Value`

- **Local:** 16 `@Value` em 8 classes. Exemplos:
  - `email.publisher.*` em `send/EmailQueuePublisher.java` e `send/RetryPolicy.java`;
  - `email.ses.reconciliation.*` em `template/SesTemplateReconciler.java`, só com o padrão no
    código e fora do `application.yml`;
  - `email.disposable-domains.*` em `disposable/batch/DownloadListTasklet.java`;
  - `email.domain-check.*` em `domain/DnsMailDomainLookup.java`.
- **Critério:** `configuration-properties`, como em APP-020.
- **Descrição:** os padrões aparecem duas vezes, no `application.yml` e no `@Value`, e nada é
  validado. Por exemplo, um `batch-size` 0 faria o laço do publicador nunca parar.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não, com valores válidos.
- **Decisão proposta:** fazer, junto com APP-020.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### EMS-016: hora sem `Clock`, com três jeitos de tratar o fuso

Revisto em 2026-12-23, a pedido da Leila, junto com APP-024. A proposta anterior era adiar.

- **Local:**
  - `Instant.now()` em `send/` e `template/`;
  - `LocalDateTime.now(ZoneOffset.UTC)` em `disposable/`;
  - `ZoneId.systemDefault()` em `disposable/DisposableDomainImportService.java:173`, para as
    datas do Spring Batch.

  As colunas são `TIMESTAMP` sem fuso.
- **Critério:** `scheduled-tasks` e `configuration-properties` (`Clock` injetado), como em
  APP-024.
- **Descrição:** num servidor fora de UTC, a importação mostra horários com deslocamento diferente
  do resto do serviço.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Não, com o servidor em UTC.
- **Decisão proposta:** fazer junto com APP-024: o mesmo fuso e a mesma migration das colunas
  `TIMESTAMP`.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### LBD-001: mensagem malformada vai inteira para o log, com o link de login

- **Local:** `email-lambda/src/main/java/dev/leilaalgarve/jogoacoes/email/lambda/EmailSendHandler.java:91`
  e `:103`.
- **Critério:** `security-and-hardening`, "Never log sensitive data", como em APP-004.
- **Descrição:** quando falta um campo ou o JSON não lê, a exceção leva o corpo inteiro da
  mensagem, com o destinatário e o `templateData`. A invocação falha, e o runtime da Lambda grava a
  exceção no CloudWatch. No e-mail de login, o `templateData` tem o link com o token.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não, para o envio. Muda só o texto do erro.
- **Decisão proposta:** fazer. A mensagem de erro passa a citar só o `correlationId`, quando
  existir, e o campo que falta.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### LBD-002: comentários desatualizados

- **Local:**
  - `email-lambda/pom.xml:23-24` ("not yet actually built/run anywhere Docker is available"), mas
    a suíte roda contra o LocalStack desde a 05-053;
  - `:77`, sobre a rede de uma sessão antiga;
  - `email-service/…/send/EmailQueueMessage.java:8`, que cita um `EmailMessage` do `app` que não
    existe mais.
- **Critério:** `code-review-and-quality` (comentários que enganam).
- **Descrição:** os comentários descrevem um estado antigo do projeto.
- **Evidência:** confirmado com `grep`.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

## `config-server` e `config-repo/` (T004)

Escopo:
- **`config-server`:** as duas classes, o `application.yml`, o `pom.xml` e o
  `config-server/Dockerfile`.
- **`config-repo/`:** os seis arquivos, lidos por inteiro.
- **Arquivos dos serviços lidos junto:** o `application.yml` do `app` e o do `email-service`,
  porque é ali que estão o perfil padrão e o Swagger de que dependem os achados.

**Já registrado em outro achado, só com referência aqui:**
- APP-004: o `jogo-acoes-staging.yml` herda DEBUG;
- APP-005: segredo do ALTCHA;
- EMS-005: padrão do Swagger no filtro do `email-service`;
- EMS-009: cron sem fuso, configurado no `config-repo`.

Os valores de teste versionados de propósito (senhas, chave de API e *pepper* do ambiente
`docker`) não geram achado. Cada um tem comentário dizendo que só vale no docker, como decidiram as
specs 05-030 e 05-042.

### Resumo

| ID | Achado | Severidade | Esforço | Muda comportamento? | Decisão proposta | Decisão confirmada |
|---|---|---|---|---|---|---|
| CFG-001 | Perfil padrão `docker` no `app` e no `email-service`: sem perfil, sobem com a configuração de teste | média | M | sim | fazer (spec própria) | fazer |
| CFG-002 | Swagger UI e contrato do `app` abertos em staging e produção | baixa | P | sim | fazer | fazer |
| CFG-003 | Cookie de sessão sem `Secure` garantido atrás de um proxy com TLS | média | P | sim | fazer | fazer |
| CFG-004 | Staging e produção são cópias, e já divergiram | baixa | P | não | fazer (teste que compara os pares) | fazer |
| CFG-005 | `config-server` com uma credencial só para todos os clientes, e transporte não definido | baixa | M | não | TLS: fazer antes do primeiro deploy; credencial por serviço: adiar | fazer o TLS; adiar a credencial por serviço |
| CFG-006 | Spring Cloud 2025.1, feito para o Boot 4.0, usado com o Boot 4.1 | baixa | P | não | adiar (05-071) | adiar |
| CFG-007 | Imagem do `config-server` roda como root, sem digest | média | P | não | fazer (com APP-016) | fazer |

### Achados

#### CFG-001: perfil padrão `docker` no `app` e no `email-service`

- **Local:** `app/src/main/resources/application.yml:27-28` e
  `email-service/src/main/resources/application.yml:25-26` (`spring.profiles.default: docker`).
  O que o perfil traz:
  - `config-repo/email-service-docker.yml:38`: o *pepper* de teste;
  - `:13-14` e `jogo-acoes-docker.yml:12-13`: o Flyway ligado, com o papel de administrador;
  - `jogo-acoes-docker.yml:27`: o `ADMIN_EMAIL` do simulador do SES.
- **Critério:** `configuration-properties`: "Agent adds a default credential - fail fast and
  inject secrets externally".
- **Descrição:** se staging ou produção subirem sem `SPRING_PROFILES_ACTIVE`, os dois serviços
  pedem ao `config-server` a configuração do docker e sobem com ela:
  - o `email-service` passa a calcular o hash das chaves com o *pepper* público, então toda chave
    real recebe 401;
  - os dois tentam rodar o Flyway;
  - o `app` cria o administrador no endereço do simulador.

  A 05-035 escolheu esse padrão porque "every place this project runs has Docker". O risco é uma
  variável esquecida, exatamente o caso que a constitution cita em "Código de teste/dev nunca
  dentro da aplicação".
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / M. Os scripts, a CI e as suítes Cucumber passam a dizer o
  perfil.
- **Muda comportamento?** Sim: sem perfil, o serviço não sobe.
- **Decisão proposta:** fazer, numa spec própria que reveja a decisão da 05-035.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### CFG-002: Swagger UI e contrato do `app` abertos em staging e produção

- **Local:** `app/…/common/SwaggerUiSecurityConfigContributor.java:22` (`permitAll`) e
  `app/src/main/resources/application.yml:94-96`. Nenhum `jogo-acoes-{staging,production}.yml`
  desliga o springdoc. O `email-service-production.yml:46-49` desliga.
- **Critério:** `security-and-hardening` (superfície mínima) e a decisão da 05-049 para o
  `email-service`: "Fora do ambiente de teste, nem a tela nem o contrato ficam abertos".
- **Descrição:** os dois serviços têm a mesma tela, mas regras diferentes. O contrato do `app` já
  é público no repositório, então o que fica aberto a mais é a biblioteca do Swagger UI em
  produção.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Sim: a tela some em staging e produção.
- **Decisão proposta:** fazer, como no `email-service`: springdoc desligado no `config-repo`, e o
  `permitAll` condicionado à propriedade.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### CFG-003: cookie de sessão sem `Secure` garantido atrás de um proxy com TLS

- **Local:** `app/src/main/resources/application.yml:36-38` (Spring Session JDBC). Nenhum arquivo
  define `server.forward-headers-strategy` ou `server.servlet.session.cookie.secure`.
- **Critério:** `spring-security-review` e `security-and-hardening` (cookie de sessão com
  `Secure`, `HttpOnly` e `SameSite`).
- **Descrição:** o `DefaultCookieSerializer` do Spring Session só marca o cookie `SESSION` como
  `Secure` quando a requisição chega como HTTPS. Em produção, o endereço esperado é `https://`
  (`jogo-acoes-production.yml`, `links.base-url`). Se o TLS terminar num proxy na frente do `app`,
  o que é comum, o `app` vê HTTP e manda o cookie sem `Secure`. Completa a verificação manual
  proposta em APP-017.
- **Evidência:** suspeito. Depende de como staging e produção vão ser montados, o que ainda não
  existe.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Sim: o atributo do cookie.
- **Decisão proposta:** fazer: `server.servlet.session.cookie.secure: true` e
  `server.forward-headers-strategy: framework` nos dois perfis de fora do docker.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### CFG-004: staging e produção são cópias, e já divergiram

Revisto em 2026-12-23, a pedido da Leila. A proposta anterior era não fazer, porque um arquivo comum
exigiria um terceiro perfil. APP-004 corrige a divergência de hoje, mas nada impede a próxima.

- **Local:** `config-repo/jogo-acoes-staging.yml` × `jogo-acoes-production.yml` e
  `email-service-staging.yml` × `email-service-production.yml`.
- **Critério:** `code-simplification` (duplicação).
- **Descrição:** cada par repete quase tudo, comentários inclusive. A divergência já aconteceu: o
  `email-service-staging.yml:30` volta o log para INFO, e o `jogo-acoes-staging.yml` não volta
  (APP-004).
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer um teste que compara os arquivos de staging e produção de cada
  serviço e falha quando um tem uma chave ou um valor que o outro não tem. Diferença proposital
  entra numa lista de exceções. Os arquivos continuam separados, sem um terceiro perfil. O teste
  não depende de staging existir.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### CFG-005: `config-server` com uma credencial só para todos os clientes

Revisto em 2026-12-23, a pedido da Leila. A proposta anterior era adiar os dois pontos até staging ser
montado. O risco do transporte aparece justamente no primeiro deploy: em HTTP puro, quem estiver
na rede lê a credencial e pode alterar a configuração entregue, por exemplo o endereço do
`email-service`, para onde o `app` manda a chave de API e os links de login.

- **Local:** `config-server/src/main/java/…/SecurityConfig.java` (um usuário, o do Spring Boot) e
  `config-server/src/main/resources/application.yml:20-23`. O padrão `CONFIG_SERVER_URL` dos
  clientes é `http://localhost:8888`.
- **Critério:** `security-and-hardening` (menor privilégio, e credencial só sobre TLS).
- **Descrição:** o `app` e o `email-service` usam o mesmo usuário e a mesma senha, então cada
  serviço lê a configuração do outro. Nada define se, fora do docker, o HTTP Basic vai passar por
  TLS. Os arquivos não têm segredo (os *placeholders* saem sem resolver), o que limita o dano.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Não.
- **Decisão proposta:** separar os dois pontos:
  - **TLS:** fazer antes do primeiro deploy. Definir como o tráfego é protegido e recusar
    `http://` em staging e produção. Se a infraestrutura já criptografar a rede entre os
    serviços, isso fica escrito como decisão.
  - **Uma credencial por serviço:** adiar, com Issue. O ganho é pequeno enquanto os arquivos não
    tiverem segredo.
- **Decisão confirmada:** fazer o TLS; adiar a credencial por serviço (Leila, 2026-12-23).
- **Issue:** [#230](https://github.com/lalgarve/jogo-acoes/issues/230), só para a credencial por serviço.

#### CFG-006: Spring Cloud 2025.1, feito para o Boot 4.0, usado com o Boot 4.1

- **Local:** `spring-cloud.version` 2025.1.3 em `app/pom.xml:29`, `email-service/pom.xml:31` e
  `config-server/pom.xml:28`. O próprio comentário do `config-server` diz: "2025.1 targets
  Spring Boot 4.0.x, and no train targets 4.1 yet".
- **Critério:** `multi-module-maven` e `java-supply-chain-security` (combinação de versões
  suportada).
- **Descrição:** os três módulos rodam uma combinação de versões que o Spring Cloud não declara
  como suportada. Hoje funciona, porque a suíte passa. O risco é uma atualização do Boot quebrar o
  cliente de configuração sem aviso.
- **Evidência:** a divergência está confirmada pelo comentário do `pom.xml`. Não conferi se já
  existe um release do Spring Cloud para o Boot 4.1: o Maven Central respondeu 429 (limite de
  requisições) nesta sessão.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** adiar para a 05-071, junto da atualização automática de dependências, que
  avisa quando o release sair.
- **Decisão confirmada:** adiar (Leila, 2026-12-23).
- **Issue:** [#229](https://github.com/lalgarve/jogo-acoes/issues/229).

#### CFG-007: imagem do `config-server` roda como root, sem digest

- **Local:** `config-server/Dockerfile:7`, `:20` e `:24`, sem `USER`.
- **Critério:** `java-supply-chain-security`, como em APP-016 e EMS-014.
- **Descrição:** é o mesmo padrão das outras duas imagens.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, junto com APP-016 e EMS-014. O digest fica para a 05-071.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

## `.feature` (T005)

Escopo: os 16 arquivos `.feature`, com 1313 linhas:
- 11 do `app`, em `app/src/test/resources/features/`;
- 3 do `email-service`, em `email-service/src/test/resources/features/`;
- 2 do `blackbox-tests/features/`.

Critério: a skill `gherkin` do `dev-process` (`1a1ae09`) e a constitution, "Idioma" (Gherkin em
inglês).

Método:
- **Varredura automática:** um script procurou "should", mecânica de tela ou de HTTP, passos fora
  da ordem Given → When → Then, cenários com 10 passos ou mais, linhas com 120 caracteres ou
  mais, comentários e história incompleta.
- **Leitura de cada arquivo:** confirmou o que o script achou e pegou o que ele não vê.
- **O que não virou achado:** os domínios `.test` dos cenários do `email-service`. São o TLD que
  a RFC 2606 reserva para teste e são dados realistas para o caso.
- **Exceção da skill:** "SES", "send queue", "dead-letter queue" e "API key" nos cenários do
  `email-service` também não viraram achado. A skill aceita detalhe técnico quando o
  comportamento especificado é dessa camada, e o `email-service` só existe como API.

Os arquivos não têm a mesma qualidade. Os mais antigos do `app` têm a maior parte dos problemas:
`create_competition`, `request_competition_entry`, `login`, `manage_competition_players` e
`redirect_after_login`. Os mais novos seguem a skill quase sem desvio: `search_players`,
`view_player_profile`, `manage_active_sessions` e `browse_public_competitions`. Isso confirma o
que a 05-067 viu.

### Resumo

| ID | Achado | Severidade | Esforço | Muda comportamento? | Decisão proposta | Decisão confirmada |
|---|---|---|---|---|---|---|
| FEA-001 | Cenários antigos do `app` descrevem telas e botões de uma interface que o `app` não tem | média | M | não | fazer | fazer |
| FEA-002 | Cenários fora da ordem Given → When → Then | média | M | não | fazer | fazer |
| FEA-003 | "Serviço de E-mail", em português, nos `.feature` do `email-service` | alta | P | não | fazer | fazer |
| FEA-004 | Formato: história incompleta, linhas longas, comentários | baixa | P | não | fazer | fazer |
| FEA-005 | Redação: sujeito faltando, "should", dois comportamentos num cenário, *Outline* de um exemplo | baixa | P | não | fazer | fazer |
| FEA-006 | Cenário black-box especifica o desvio do captcha | média | P | sim | fazer (com APP-001) | fazer |

Mudar o texto de um cenário muda também a classe de *steps* que o executa, mas não o
comportamento do sistema. Por isso FEA-001, FEA-002, FEA-004 e FEA-005 cabem na 05-069. Cada
arquivo reescrito precisa da leitura da Leila, porque os `.feature` são o contrato de aceite que
as specs referenciam.

### Achados

#### FEA-001: cenários antigos do `app` descrevem telas e botões

- **Local:**
  - `create_competition.feature:10` ("is on the competition creation screen"), `:14`, `:20` e
    `:33` ("click the "create" button", em 10 cenários), `:16`, `:21` e `:34` ("success
    screen"), e `:98-101`;
  - `request_competition_entry.feature:7-8`, `:15-16`, `:23-24`, `:30`, `:36-37` e `:43-44`
    ("clicked on Join a Competition", "clicked on a public competition");
  - `manage_competition_players.feature:9` ("player management screen");
  - `view_my_competitions.feature:55`, `:57` e `:60` ("from that screen").
- **Critério:** `gherkin`: "Declarativo e no nível do domínio: sem seletor, clique…" e "Estado em
  vez de navegação". A 05-067 já tinha apontado esse desvio.
- **Descrição:** o `app` é uma API. Os passos falam de telas, botões e navegação que não existem,
  e a classe de *steps* traduz cada clique numa chamada HTTP. Quem lê o cenário imagina uma
  interface. O nível certo é o dos arquivos novos, por exemplo "Given the user is the system
  administrator / When they create a public competition / Then the system creates the
  competition". "Click the login link received by e-mail", do `login.feature`, fica: abrir o link
  do e-mail é a ação de domínio do login sem senha.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / M, para quatro arquivos e as classes de *steps*.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, um arquivo por commit.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### FEA-002: cenários fora da ordem Given → When → Then

- **Local:**
  - **Sem `When`, com a ação no `Given`:** `request_competition_entry.feature:5-11`, `:13-19` e
    `:21-26`;
  - **Ação do sistema no `Given`:** `create_competition.feature:21` e `:34` ("And the system
    creates the new private competition…");
  - **`When` que é ação do sistema:** `login.feature:74` ("When the system validates the link");
  - **Ação dentro do `Then`:** `redirect_after_login.feature:10` e `:16` ("And clicking that link
    logs them in…");
  - **Duas rodadas de `When`/`Then`:**
    - `manage_competition_players.feature:11-15` (`Given`/`Then`/`When`/`Then`);
    - `send_email.feature:66-73` e `:75-82`, este com uma conferência dentro do `When`, na
      linha 78;
    - `disposable_domains.feature:45-50` e `:56-…`;
    - `blackbox-tests/features/public_competition_entry.feature:9-16`.
- **Critério:** `gherkin`: "`Given` prepara, `When` age, `Then` confere, nessa ordem, sem repetir
  fases no cenário".
- **Descrição:** cada cenário com duas rodadas prova duas coisas. Quando o segundo `Then` falha,
  o relatório não diz qual comportamento quebrou. Os cenários sem `When` escondem qual é a ação
  sob teste.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / M.
- **Muda comportamento?** Não. Os cenários com duas rodadas viram dois cenários.
- **Decisão proposta:** fazer, junto com FEA-001 nos arquivos do `app`.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### FEA-003: "Serviço de E-mail", em português, nos `.feature` do `email-service`

- **Local:** `send_email.feature:2`, `register_templates.feature:2` e
  `disposable_domains.feature:4`.
- **Critério:** constitution, "Idioma": "Especificações de comportamento (Gherkin, `.feature`)"
  em inglês. "Serviço de E-mail" não é um nome definido no `memory/`; o módulo se chama
  `email-service`.
- **Descrição:** a história do `Feature` mistura os dois idiomas. Os textos em português dos
  cenários de acentuação ("sua conta está pronta") são dados de teste, de propósito, e ficam.
- **Evidência:** confirmado com `grep`.
- **Severidade / Esforço:** alta (regra da constitution) / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### FEA-004: formato (história, linhas longas, comentários)

- **Local:**
  - **História:**
    - sem "So that": `create_competition.feature:1-3` e `request_competition_entry.feature:1-3`;
    - papel "the system": `device_identification.feature:2`;
    - sem história: `blackbox-tests/features/manage_active_sessions.feature:1` e
      `public_competition_entry.feature:1-7`, que tem um parágrafo de contexto no lugar dela.
  - **Linhas com 120 caracteres ou mais:**
    - `create_competition.feature:21`, `:30`, `:34` e `:36`;
    - `login.feature:64`;
    - `request_competition_entry.feature:19`;
    - `register_templates.feature:73`, com 168 caracteres.
  - **Comentários:** `register_templates.feature:27-28`, `send_email.feature:121-122` e
    `disposable_domains.feature:176` e `:186`.
- **Critério:** `gherkin`, "Arquivo e formatação" e "Feature, Background e vocabulário".
- **Descrição:** alguns comentários guardam contexto útil, como a spec de origem de um cenário.
  Esse contexto cabe na `spec.md` que referencia o cenário.
- **Evidência:** confirmado pela varredura e pela leitura.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, junto com FEA-001 e FEA-002 nos mesmos arquivos.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### FEA-005: redação

- **Local:**
  - "should": `create_competition.feature:15`, a única ocorrência;
  - sujeito faltando: `view_my_competitions.feature:76` ("Given is not a participant in a
    competition");
  - dois comportamentos num cenário: `manage_competition_players.feature:24-35` ("send or
    resend");
  - `Scenario Outline` com um exemplo só: `create_competition.feature:38`, `:48`, `:58` e `:68`;
  - frase confusa: "the e-mail personalized with the name", em
    `create_competition.feature:36`, `request_competition_entry.feature:19` e
    `manage_competition_players.feature:83`.
- **Critério:** `gherkin`, "Passos" ("presente, terceira pessoa", "inglês correto") e
  "Cenários" ("`Scenario Outline` só quando o mesmo comportamento varia de entrada").
- **Descrição:** cada ponto é pequeno, mas todos deixam o cenário mais difícil de ler.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, junto com FEA-001.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### FEA-006: cenário black-box especifica o desvio do captcha

- **Local:** `blackbox-tests/features/public_competition_entry.feature:3-7` e `:12` ("with an
  empty CAPTCHA token").
- **Critério:** `gherkin` (comportamento, não implementação) e constitution, "Código de teste/dev
  nunca dentro da aplicação", por causa da ligação com APP-001.
- **Descrição:** o cenário só passa porque o perfil `blackbox` liga o `AlwaysPassCaptchaVerifier`.
  Sem esse desvio, um token vazio é recusado. Quando APP-001 tirar o desvio da aplicação, o
  cenário passa a resolver o desafio e o passo muda. As mudanças nos arquivos da suíte estão na
  `proposta-captcha.md`, seção 4.5.
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Sim, o da suíte black-box.
- **Decisão proposta:** fazer, no mesmo trabalho de APP-001.
- **Decisão confirmada:** fazer (Leila, 2026-12-17).

## Testes (T005a)

A tabela classe por classe está em [`analise-testes.md`](analise-testes.md). Esta seção traz os
achados e a avaliação dos pontos que a 05-066 deixou para depois (requisito 4 da `spec.md`).

| Ponto adiado pela 05-066 | Onde está a avaliação |
|---|---|
| Renomear as classes fora da convenção | TST-001 |
| Separar unidade de integração no build | TST-002 |
| Regra ArchUnit sobre nome ou categoria, incluindo o teste sem anotação que usa infraestrutura | TST-003 |
| Script que confere as referências `Classe#método` dos `tests.md` | TST-008 |
| Converter os testes existentes para given/when/then | TST-005 |
| `ArchitectureTest` da `email-lambda` como `@QuarkusTest` | TST-006: já não é |

### Resumo

| ID | Achado | Severidade | Esforço | Muda comportamento? | Decisão proposta | Decisão confirmada |
|---|---|---|---|---|---|---|
| TST-001 | 23 classes com nome que não diz a categoria, e nenhuma convenção escrita | média | M | não | fazer | fazer |
| TST-002 | Todas as categorias rodam juntas no surefire | alta | M | não | fazer | fazer |
| TST-003 | Nenhuma regra confere nome e categoria | média | P | não | fazer (depois de TST-001) | fazer |
| TST-004 | Um teste com mock fora do critério, outro em parte | média | P | não | fazer | fazer |
| TST-005 | Check de given/when/then acusaria 287 métodos antigos, inclusive regras de arquitetura | média | P | não | não converter; ajustar o check na 05-071 | fazer |
| TST-006 | Desvio "`ArchitectureTest` da `email-lambda` é `@QuarkusTest`" registrado sem existir | baixa | P | não | fazer | fazer |
| TST-007 | `AltchaSmokeTest` testa a biblioteca, e o verificador real não tem teste de unidade | baixa | P | não | fazer | fazer |
| TST-008 | Sem script para as referências `Classe#método` dos `tests.md` | baixa | P | não | adiar (05-071) | adiar |
| TST-009 | Caderno de testes manuais fora dos padrões e desatualizado | média | M | não | fazer (spec própria) | fazer |
| TST-010 | Cenário do limite de dispositivos não prova que o dispositivo derrubado perde o acesso | média | P | não | fazer (com APP-003) | fazer |

### Achados

#### TST-001: 23 classes com nome que não diz a categoria

- **Local:** a coluna "O nome diz a categoria?" do `analise-testes.md`:
  - 19 classes de integração sem `IntegrationTest` no nome, por exemplo `SchemaLayoutTest`,
    `SwaggerUiAccessTest`, `RecipientDomainVerifierTest`, `ConfigServerTest` e
    `EmailSendHandlerTest`;
  - 4 classes de persistência com nome de serviço: `CurrentUserServiceTest`, `UserServiceTest`,
    `AuditLogServiceTest` e `StubEmailSenderTest`.
- **Critério:** constitution, "Categorias de teste": o nome do teste deve dizer "o que ele
  precisa para rodar". É um desvio conhecido da 05-066.
- **Descrição:** a convenção de fato é `*IntegrationTest`, mas metade das integrações não segue.
  Nada escrito diz qual é a convenção.
- **Proposta:** uma convenção que o build entenda sozinho. Tudo que precisa de infraestrutura
  (persistência, integração e as duas sem anotação) termina em `IT`, que é o padrão do
  `maven-failsafe-plugin`. Unidade fica em `*Test`. A convenção entra em
  `memory/processo/ambiente-de-teste.md`.
- **Evidência:** confirmado pelo levantamento.
- **Severidade / Esforço:** média / M. São cerca de 45 classes renomeadas, contando as que já
  terminam em `IntegrationTest`.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, junto com TST-002.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### TST-002: todas as categorias rodam juntas no surefire

- **Local:** nenhum `pom.xml` configura o `maven-failsafe-plugin`, *tags* ou *includes*. A CI roda
  `mvn -pl <módulo> -am verify` (`.github/workflows/ci.yml:74`, `:127` e `:132`), ou `test` na
  `email-lambda` (`:142`). O `jacoco-check` do `app` (`app/pom.xml:362-378`, 80% de linhas) mede
  tudo junto.
- **Critério:** constitution, "Categorias de teste" e "CI e cobertura de testes"; requisito 4 da
  `spec.md`. A escala do `plan.md` dá esse caso como exemplo do que trava a 05-071.
- **Descrição:** a CI em dois níveis da 05-071 precisa rodar a unidade sozinha, rápida e sem
  infraestrutura. Hoje não dá: a unidade só roda com o ambiente de pé, junto com o resto.
- **Proposta:**
  - surefire só com `*Test`, e failsafe com `*IT`, depois de TST-001;
  - JaCoCo com `prepare-agent` e `prepare-agent-integration`, e `merge` dos dois arquivos antes do
    `check`.

  A alternativa é `@Tag("integration")`, que não depende do nome. Mas cada classe nova precisaria
  lembrar da anotação, e uma esquecida cai no nível rápido e falha sem infraestrutura.
- **Evidência:** confirmado.
- **Severidade / Esforço:** alta (trava a 05-071) / M.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, antes da 05-071. Pode ser a primeira tarefa dela, se a Leila
  preferir.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### TST-003: nenhuma regra confere nome e categoria

- **Local:** os `ArchitectureTest` dos quatro módulos. Hoje eles conferem `Assumptions` e
  Testcontainers, mas não o nome.
- **Critério:** requisito 4 da `spec.md`, que pede regra ArchUnit sobre nome ou categoria.
- **Descrição:** uma regra por módulo:
  - classe com `@SpringBootTest`, `@DataJpaTest` ou `@QuarkusTest` termina em `IT`;
  - classe que termina em `Test` não tem nenhuma dessas anotações.

  Os dois testes sem anotação que usam infraestrutura, `DnsMailDomainLookupTest` e
  `ConfigServerCredentialsTest`, a regra não vê pela anotação. Eles passam a `*IT` no TST-001, e
  uma regra a mais proíbe, em classe `*Test`, o uso de `SpringApplicationBuilder` e de
  `DnsMailDomainLookup` com servidor (`localhost`).
- **Evidência:** confirmado.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, depois de TST-001.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### TST-004: um teste com mock fora do critério, outro em parte

- **Local:** `app/src/test/java/…/user/UserProvisioningServiceTest.java` e
  `…/competition/CompetitionLinkHandlerTest.java` (`completeRegistersTheNewPlayerAndConfirmsEntry`).
- **Critério:** constitution, "Critério para mock": nunca "no lugar da integração que precisa ser
  provada" nem "só para conferir que um método foi chamado, quando existe um efeito observável".
  A `testing-pyramid` aceita mock de repositório com `verify(save)`. O `plan.md` marcou esse
  ponto como conflito com a constitution, e aqui vale a constitution.
- **Descrição:**
  - **`UserProvisioningServiceTest`:** confere `verify(userRoleRepository).save(any())` e
    `times(2)`, quando o efeito real são linhas em `user_role`. O
    `existsAnyWithRoleDelegatesToTheRepository` só prova a delegação.
  - **`CompetitionLinkHandlerTest`:** os outros testes estão dentro do critério. O teste
    `complete…` programa à mão o `save` de dois repositórios para provar o cadastro de um
    jogador, que é uma integração.
- **Evidência:** confirmado pela leitura.
- **Severidade / Esforço:** média / P. Os dois são anteriores ao critério, e a constitution
  manda avaliá-los aqui.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer:
  - `UserProvisioningServiceTest` vira teste de persistência (`@DataJpaTest`, como o
    `UserServiceTest`);
  - o teste `complete…` sai da classe com mock e vai para um teste de persistência ou de
    integração do handler;
  - as outras quatro classes ficam como estão.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### TST-005: o check de given/when/then acusaria 287 métodos antigos

- **Local:**
  - nenhuma das 72 classes usa os comentários, num total de 287 métodos de teste;
  - o `GivenWhenThenCheck` do `dev-process` (`checkstyle-checks-v0.1.0`) só isenta classes com
    `@AnalyzeClasses`;
  - as regras de arquitetura deste projeto usam `@Test` com `ClassFileImporter`, em 40 métodos.
- **Critério:** constitution, "Estrutura do teste: given/when/then": "converter os antigos não é
  obrigação" e "Não se aplica a regras de arquitetura".
- **Descrição:** ligado na CI sem ajuste (05-071), o check falha em todos os testes antigos,
  inclusive nas regras de arquitetura que a constitution isenta. Converter os 247 métodos
  restantes é trabalho grande sem ganho de comportamento.
- **Evidência:** confirmado: a regra entrou em 2026-12-02 (`523a2de`), e nenhum arquivo de teste
  mudou desde então.
- **Severidade / Esforço:** média / P, para o ajuste. A conversão em massa seria G.
- **Muda comportamento?** Não.
- **Decisão proposta:** não converter em massa. A 05-071 liga o check com duas coisas:
  - uma supressão das classes de teste existentes, que sai à medida que cada classe for alterada;
  - a isenção das regras de arquitetura escritas com `@Test`.

  A segunda pode ser uma mudança no check do `dev-process`, por exemplo isentar também as classes
  que importam `com.tngtech.archunit`, ou trocar as regras para `@AnalyzeClasses` + `@ArchTest`.
- **Decisão confirmada:** fazer (Leila, 2026-12-23): converter os 247 métodos antigos para
  given/when/then. Não converter deixa uma complexidade extra no projeto: a lista de supressão e
  dois estilos de teste convivendo. O custo da conversão em massa só pesaria se ela fosse feita
  por humanos. Com isso, a 05-071 liga o check sem a supressão das classes antigas. A isenção das
  regras de arquitetura (40 métodos) continua, porque a constitution as isenta.

#### TST-006: desvio registrado sem existir

- **Local:** `memory/processo/ambiente-de-teste.md:29-33` ("o `ArchitectureTest` da `email-lambda`
  é `@QuarkusTest`") e a tabela da 05-066, que é histórica.
- **Critério:** `code-review-and-quality` (documentação que engana).
- **Descrição:** o `@QuarkusTest` saiu da classe na spec 05-053 (commit `3bbeceb`, 2026-10-20) e
  hoje aparece só num javadoc. Daí veio a leitura errada da 05-066.
- **Evidência:** confirmado com `git log -S`.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer: tirar o item da lista de desvios. A 05-066 fica como está, porque
  é histórico.
- **Decisão confirmada:** fazer (Leila, 2026-12-23).

#### TST-007: `AltchaSmokeTest` testa a biblioteca

- **Local:** `app/src/test/java/…/captcha/AltchaSmokeTest.java`. Nenhuma classe de unidade testa o
  `AltchaCaptchaVerifier`; ele só aparece em `EmailLinkUrlIntegrationTest` e nos *steps*.
- **Critério:** `code-review-and-quality` (o teste prova o código do projeto?) e `testing-pyramid`.
- **Descrição:** o teste cria, resolve e confere um desafio ALTCHA usando só a biblioteca. Isso
  prova a biblioteca, não o verificador do projeto, que tem a própria lógica: segredo, custo e
  token inválido. O javadoc diz "not yet wired into request_competition_entry.feature", e o
  captcha já está ligado.
- **Evidência:** confirmado com `grep`.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer: trocar o *smoke* por um `AltchaCaptchaVerifierTest` de unidade
  (desafio resolvido aceito, token vazio, segredo errado, desafio expirado). Ele também serve de
  base para APP-001 e FEA-006. A lista de casos está na `proposta-captcha.md`, seção 4.7. O caso do
  token reutilizado (APP-033) depende do banco e fica num teste de integração (seção 4.8).
- **Decisão confirmada:** fazer (Leila, 2026-12-17).

#### TST-008: sem script para as referências `Classe#método` dos `tests.md`

- **Local:** só existe um `tests.md`, o `specs/05-067-repositorio-de-skills/tests.md`.
- **Critério:** requisito 4 da `spec.md` (ponto adiado pela 05-066).
- **Descrição:** sem conferência, uma referência fica errada quando a classe ou o método muda de
  nome, o que TST-001 vai fazer em massa. Com um arquivo só, o ganho hoje é pequeno.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** adiar para a 05-071, como um passo da CI, quando houver mais `tests.md`.
- **Decisão confirmada:** adiar (Leila, 2026-12-23).
- **Issue:** nenhuma; vai direto para a spec 05-071.

#### TST-009: caderno de testes manuais fora dos padrões e desatualizado

Registrado em 2026-12-17, a pedido da Leila, ao discutir APP-003. O `docs/disciplina/` estava
fora do escopo da análise. Este achado só registra o que a revisão precisa cobrir; a revisão em
si fica para a spec própria.

- **Local:** `docs/disciplina/caderno-de-testes.md` e `docs/disciplina/caderno-de-testes/`
  (massa de dados, cabeçalhos de dispositivo e scripts).
- **Critério:** a avaliação da Leila de que o caderno não está totalmente dentro dos padrões, e
  a constitution, "Verificação manual". A lista completa dos desvios sai da revisão.
- **Descrição:** pontos verificados nesta sessão:
  - **Execução antiga:** a última execução completa foi em 2026-10-12, inclusive os logs, os
    ids e os `SELECT`s. O código mudou depois (specs 05-046 a 05-067).
  - **Preparação manual:** o ambiente sobe com `docker compose` passo a passo (seção 3). Depois
    disso, a spec 05-050 criou o `scripts/docker-up.sh` para essa ordem.
  - **Falha sem destino:** o roteiro 3 registra uma falha no passo 5 (APP-003) que nunca virou
    Issue nem decisão, e que a Leila não lembra de ter visto. O resultado precisa ser refeito
    antes de valer como evidência.
  - **Roteiro 3 refeito em 2026-12-22:** a Leila refez o roteiro, e o passo 5 falhou de novo, como
    em 2026-10-12 (APP-003). Os passos 1 a 4 só conferem a lista de `dispositivos-jogador.sh`, e
    passam; só o passo 5 verifica se o dispositivo derrubado perdeu o acesso. A falha ficou dois
    meses registrada no caderno sem virar Issue.
  - **Dependência do captcha vazio:** o caderno depende do perfil `blackbox` (seção 3 e
    roteiro 4, `"captchaToken": ""`). Ele quebra quando APP-001 for feito, então precisa mudar
    junto (`proposta-captcha.md`, seção 4.6).
  - **Apêndice:** o `apendice-a-caderno-de-testes.md` é a versão resumida que foi para o PDF
    entregue. Pelo `docs/disciplina/CLAUDE.md`, ele muda quando o caderno mudar. A spec decide se
    o apêndice acompanha ou fica como foi entregue.
- **Evidência:** confirmado para os pontos acima. Os desvios de padrão que a Leila apontou ainda
  não estão listados.
- **Severidade / Esforço:** média (dificulta a verificação manual e já deixou uma falha sem
  destino) / M.
- **Muda comportamento?** Não: é documentação e scripts de teste manual.
- **Decisão proposta:** fazer, numa spec própria de revisão e modificação do caderno, depois de
  APP-001 ou junto com ele. Na revisão, o roteiro 3 é refeito e o resultado decide o APP-003.
- **Decisão confirmada:** fazer (Leila, 2026-12-17).

#### TST-010: cenário do limite de dispositivos não prova que o dispositivo derrubado perde o acesso

Registrado em 2026-12-22, a pedido da Leila, depois de ela reproduzir APP-003.

- **Local:** `app/src/test/resources/features/login.feature:104-108` e
  `app/src/test/java/…/loginsession/LoginSteps.java:476-492`.
- **Critério:** `code-review-and-quality` (o teste prova o comportamento?) e
  `security-and-hardening` (sessões).
- **Descrição:** os dois `Then` do cenário "Player logs in on a new device beyond the configured
  limit" conferem só o banco: o `ended_at` preenchido na sessão mais antiga e a contagem de
  sessões ativas. Nenhum passo usa a sessão derrubada numa requisição. Por isso o cenário passa
  com APP-003 aberto. Os passos 1 a 4 do roteiro 3 do caderno têm a mesma lacuna (TST-009).
- **Evidência:** confirmado pela leitura dos passos. O cenário não foi executado nesta sessão; a
  execução da Leila em 2026-12-22 (APP-003) mostra que o comportamento que ele devia pegar está
  quebrado.
- **Severidade / Esforço:** média / P.
- **Muda comportamento?** Não.
- **Decisão proposta:** fazer, na spec de correção de APP-003, como teste da fase vermelha: o
  cenário ganha um passo que usa a sessão derrubada e espera `401`.
- **Decisão confirmada:** fazer (Leila, 2026-12-22).
