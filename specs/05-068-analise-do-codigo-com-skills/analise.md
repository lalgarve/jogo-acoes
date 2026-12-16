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

| ID | Achado | Severidade | Esforço | Muda comportamento? | Decisão proposta |
|---|---|---|---|---|---|
| APP-001 | `AlwaysPassCaptchaVerifier` e `application-blackbox.yml` no módulo de produção | alta | M | não | fazer |
| APP-002 | `StubEmailSender` no módulo de produção, e como padrão | alta | M | sim (configuração ausente passa a falhar) | fazer |
| APP-003 | Limite de dispositivos não encerra a sessão HTTP | alta | P | sim | fazer (spec própria) |
| APP-004 | Token de login e id de sessão nos logs DEBUG | alta | P | não | fazer |
| APP-005 | Segredo do ALTCHA com valor padrão versionado | alta | P | sim (sem segredo, não sobe) | fazer |
| APP-006 | Consumo do link sem trava contra uso simultâneo | média | M | sim | fazer (spec própria) |
| APP-007 | Login por link não troca o id da sessão | média | P | sim | fazer (spec própria) |
| APP-008 | Token do link guardado em claro (`link_record`, `sent_email`) | média | M | não | adiar |
| APP-009 | `POST /login-requests` sem limite de frequência | média | M | sim | adiar |
| APP-010 | Contrato sem os limites do banco: entrada inválida vira 500 | média | M | sim | fazer (spec própria) |
| APP-011 | Exceção sem tratamento vira 500 fora do formato `Error` | média | M | sim | fazer (spec própria) |
| APP-012 | E-mails enviados dentro da transação, em laço | média | G | sim | adiar |
| APP-013 | Fluxo "link + auditoria + e-mail + status" repetido em quatro lugares | média | M | não | fazer |
| APP-014 | `competition`, `log` e `email` mapeiam a entidade `User` do módulo `user` | média | G | não | adiar |
| APP-015 | Gerador do OpenAPI configurado para Boot 3, com nomes que colidem com o domínio | média | M | não | fazer |
| APP-016 | Imagem roda como root e leva o agente do JaCoCo para todo ambiente | média | M | não | fazer |
| APP-017 | CSRF desligado, com sessão em cookie | baixa | P | não | não fazer |
| APP-018 | Flag `registered` sempre verdadeira: ramos mortos | baixa | M | não | fazer |
| APP-019 | `pom.xml`: versão repetida do BOM e starters fora do padrão do Boot 4 | baixa | P | não | fazer |
| APP-020 | Configuração espalhada em `@Value`, sem validação | baixa | P | não | fazer |
| APP-021 | Faltam índices em colunas de busca | baixa | P | não | fazer |
| APP-022 | Controller lê o `SecurityContextHolder` e decide o fluxo | baixa | P | não | fazer |
| APP-023 | Relações `@ManyToOne`/`@OneToOne` carregadas sempre (EAGER) | baixa | M | não | adiar |
| APP-024 | Hora sem `Clock` e `LocalDateTime` sem fuso | baixa | M | não | adiar |
| APP-025 | Sem SBOM nem auditoria de dependências | baixa | M | não | adiar |
| APP-026 | Listas sem paginação e filtro feito em memória | baixa | M | sim | não fazer |
| APP-027 | Papéis semeados por migration (V5) | baixa | P | não | não fazer |
| APP-028 | Retry feito à mão com `Thread.sleep` no `EmailServiceGateway` | baixa | P | não | não fazer |

Três achados de segurança da sessão mudam comportamento: APP-003, APP-006 e APP-007. A proposta é
juntar os três numa spec de correção só, porque tocam o mesmo fluxo (`LinkService.consume` →
`LoginLinkSessionService.establish`). APP-010 e APP-011 também andam juntos, numa spec de erros
de entrada.

### Achados

#### APP-001: `AlwaysPassCaptchaVerifier` e `application-blackbox.yml` no módulo de produção

- **Local:** `captcha/AlwaysPassCaptchaVerifier.java:12-13` e
  `app/src/main/resources/application-blackbox.yml`.
- **Critério:** constitution, "Código de teste/dev nunca dentro da aplicação". A regra cita
  literalmente "verificador que sempre aceita", e o caso de "atrás de profile/flag" também está
  escrito nela. Pela `security-and-hardening`, é um desvio da verificação de captcha ligado por uma
  propriedade.
- **Descrição:** a classe aceita qualquer token e é ativada por `captcha.verifier: always-pass`. Ela
  veio da spec 05-014, anterior à regra. A suíte `blackbox-tests/` já é a aplicação à parte que
  a regra pede. Ela pode resolver o desafio ALTCHA de verdade (prova de trabalho com custo 50 000),
  ou o ambiente black-box pode usar um custo menor, configurado fora do código.
- **Evidência:** confirmado.
- **Severidade / Esforço:** alta / M.
- **Muda comportamento?** Não, para a API. Muda só como a suíte black-box passa pelo captcha.
- **Decisão proposta:** fazer. É a regra da constitution que mais se aplica ao `app`.
  A alternativa a escolher na 05-069 é a suíte resolver o desafio, ou o custo do desafio virar
  configuração do ambiente.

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
  problema.
- **Evidência:** confirmado pela leitura. Não foi reproduzido com o ambiente de pé.
- **Severidade / Esforço:** alta / P.
- **Muda comportamento?** Sim.
- **Decisão proposta:** fazer, em spec própria de correção, junto com APP-006 e APP-007. O
  cenário passa a provar que o dispositivo mais antigo recebe 401.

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

#### APP-023: relações `@ManyToOne`/`@OneToOne` carregadas sempre (EAGER)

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
- **Decisão proposta:** adiar. O volume de dados não justifica o risco agora.

#### APP-024: hora sem `Clock` e `LocalDateTime` sem fuso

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
- **Decisão proposta:** adiar. É uma decisão de fuso para o sistema inteiro.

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

#### APP-026: listas sem paginação e filtro feito em memória

- **Local:** `competition/PlayerManagementService.java:53-60` (filtro de status depois de trazer
  tudo), `CompetitionViewService.listPublicCompetitions` e `listMyCompetitions`.
- **Critério:** `rest-api-conventions` e `spring-data-jpa` ("Avoid `findAll()` in endpoints").
- **Descrição:** o contrato dessas rotas não tem paginação. A busca de jogadores (05-039) já
  pagina.
- **Evidência:** confirmado.
- **Severidade / Esforço:** baixa / M.
- **Muda comportamento?** Sim, porque o contrato muda.
- **Decisão proposta:** não fazer. Os volumes são pequenos, e paginar muda o contrato. Só o
  filtro de status na consulta seria refatoração, e o ganho não justifica.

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
