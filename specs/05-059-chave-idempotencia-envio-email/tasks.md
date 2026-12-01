# Tasks: chave de idempotência no pedido de envio de e-mail

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

**Ordem:** contrato primeiro, depois os testes do `email-service` falhando, o servidor, e por
último o `app`. Nenhuma task começa sem pedido explícito (constitution, "Nunca começar a
implementar sem pedido explícito").

As tarefas são acompanhadas como checklist na Issue
[#205](https://github.com/lalgarve/jogo-acoes/issues/205), junto com a spec 05-060.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| ~~T001~~ | `docs/openapi-email-service.yaml`: header `Idempotency-Key` obrigatório (1 a 255 caracteres) em `POST /emails`; descrição da repetição (mesma chave e corpo → mesmo `202`; corpo diferente → `422`; sem header → `400`). Regenerar os dois lados (`mvn -pl email-service,app -am generate-sources`) e ajustar o que deixar de compilar só com a assinatura nova (`EmailSendController`, `EmailServiceGateway`) passando a chave adiante, sem lógica ainda | — | | #205 |
| ~~T002~~ | `EmailSendIdempotencyIntegrationTest` (pacote `send` do `email-service`), com os casos da decisão "Testes do `email-service`" do `plan.md`. Rodar e confirmar que falham hoje (segunda linha gravada, `400` sem corpo `Error`) | T001 | [P] | #205 |
| ~~T003~~ | `EmailServiceClientIntegrationTest` (`app`): duas chamadas com a mesma chave devolvem o mesmo `id`, contra o `email-service` real. Rodar e confirmar que falha hoje | T001 | [P] | #205 |
| ~~T004~~ | Migration `V8__add_idempotency_key_to_email_send.sql` e campos em `EmailSend`; `EmailSendRepository.findByClientIdAndIdempotencyKey` | T002 | | #205 |
| ~~T005~~ | `EmailSendService.send(clientId, key, request)`: checagem da chave antes das outras, gravação num `TransactionTemplate` com `saveAndFlush` e tradução da violação do índice. `IdempotencyKeyReusedException` lançada e tratadores de `422`, header faltando e header inválido (`ConstraintViolationException`) no `ApiExceptionHandler`. Contrato: `pattern: '.*\S.*'` no header (decisão "Chave em branco" do `plan.md`). Confirmar T002 e T011 verdes e a suíte do `email-service` verde | T004, T011 | | #205 |
| ~~T011~~ | Reforço dos testes pedido na revisão (`revisao.md`, itens 1, 2.1 a 2.4), antes da T005: repetição depois de remover o remetente do cliente e depois de o domínio virar descartável (o template não pode ser apagado: FK de `email_send.template_id` e nenhum `DELETE /templates`); header vazio; chave só com espaços (`400`); `templateData` ausente e `{}` como o mesmo pedido; `EmailSendService.send` direto lança `IdempotencyKeyReusedException` (classe criada vazia antes, para o teste compilar). Rodar e confirmar que falham hoje | T004 | | #205 |
| ~~T006~~ | `app`: `EmailServiceEmailSender` gera a chave por e-mail; `EmailServiceGateway.sendEmail` recebe a chave e passa a usar `retrying`; Javadoc e comentário do `422` atualizados; `idempotencyKey` nulo recusado como os outros argumentos (`revisao.md`, item 3), com teste. Confirmar T003 verde | T005 | | #205 |
| ~~T007~~ | Documentação: tabela "Operações usadas" de `specs/05-034-fronteira-sincrona-app-email-service/contracts/feign-client.md`; `README.md` (exemplo `curl` com o header, parágrafo sobre repetir o pedido) | T006 | [P] | #205 |
| ~~T008~~ | Critério de aceite de exceções (`memory/constitution.md`, "Critério de aceite: exceções e caminhos de erro exercitados por teste"): classe criada `IdempotencyKeyReusedException` (classe conferida pelo teste de serviço da T011; resposta `422` pela T002); caminhos novos: tradução da violação do índice (T002, pedidos simultâneos), `MissingRequestHeaderException` e `ConstraintViolationException` → `400` (T002, T011), `retrying` em `sendEmail` (coberto pelo mecanismo comum; se não houver teste de `retrying` com `sendEmail`, acrescentar um em `EmailServiceClientIntegrationTest` com o `email-service` parado). Registrar abaixo | T006 | | #205 |
| ~~T009~~ | Rodar as suítes do `email-service` e do `app` (`mvn -pl email-service,app -am verify`) com o ambiente de pé e a chave de teste restaurada (`README.md`), e a suíte `blackbox-tests/`. Se o container da sessão não rodar algum teste, registrar qual e fechar pelo CI da PR para `development` | T006 | | #205 |
| ~~T010~~ | Verificação manual (Leila): rodar o roteiro "Verificação manual (T010)" abaixo e conferir os resultados esperados | T009 | | #205 |

- **[P]** marca tarefas que não dependem umas das outras e podem ser feitas em qualquer
  ordem/em paralelo.
- Marcar o ID como concluído (`~~T001~~` ou checkbox `[x]`) na mesma PR que resolve a task,
  junto com o registro da verificação (`memory/constitution.md`, "Rastreamento de trabalho via
  Issues").

## Verificação manual (T010)

Na raiz do repositório, no WSL, com o branch da implementação. O `down -v` é obrigatório aqui: a
migration nova cria colunas `NOT NULL` e falha num banco com envios antigos.

```bash
export COMPOSE_FILE=docker-compose.yml:docker-compose.blackbox.yml
docker compose down -v
./scripts/docker-up.sh
```

Variáveis e funções usadas nos passos (copiar uma vez no mesmo terminal). A chave de API é a de
teste restaurada pelo `docker-up.sh` (`README.md`).

```bash
KEY_API=dak_IpfF8aaAizW6r1rSC59yi6BwMs4ox3GQDPiAWamRucU
ES=http://localhost:8082/api
PARA=success+0559@simulator.amazonses.com
enviar() {  # $1 = Idempotency-Key (vazio: sem header), $2 = nome no templateData
  curl -s -w ' [%{http_code}]\n' -X POST $ES/emails -H "X-API-Key: $KEY_API" -H 'Content-Type: application/json' \
    ${1:+-H "Idempotency-Key: $1"} \
    -d "{\"templateName\":\"welcome\",\"recipientEmail\":\"$PARA\",\"templateData\":{\"name\":\"$2\"}}"
}
linhas() {
  docker compose exec -T db-email-service psql -U email_service_admin -d email_service -tAc \
    "SELECT count(*) || ' envio(s) com a chave $1' FROM email_service.email_send WHERE idempotency_key = '$1'"
}
emails_ses() {
  curl -s http://localhost:4566/_aws/ses | python3 -c '
import json, sys
print(sum(1 for m in json.load(sys.stdin)["messages"] if sys.argv[1] in json.dumps(m.get("Destination"))), "e-mail(s) no SES")' "$PARA"
}
```

1. Cadastrar o template do exemplo do `README.md`:
   ```bash
   curl -s -o /dev/null -w '%{http_code}\n' -X POST $ES/templates -H "X-API-Key: $KEY_API" -H 'Content-Type: application/json' \
     -d '{"name":"welcome","subject":"Bem-vindo!","body":"Olá {{name}}, bem-vindo!"}'
   ```
   Esperado: `201`.
2. O mesmo pedido duas vezes, com a mesma chave:
   ```bash
   enviar chave-0559-a Ada; enviar chave-0559-a Ada
   linhas chave-0559-a
   sleep 30; emails_ses
   ```
   Esperado: duas respostas ` [202]` com o mesmo `id`, `1 envio(s) com a chave chave-0559-a` e
   `1 e-mail(s) no SES`.
3. A mesma chave com outro corpo:
   ```bash
   enviar chave-0559-a Bia
   ```
   Esperado: `{"message":"Idempotency-Key already used with a different request"} [422]`.
4. Sem o header:
   ```bash
   enviar "" Ada
   ```
   Esperado: ` [400]` com um corpo `{"message": ...}` que cita o header `Idempotency-Key`.
5. O `app` continua mandando e-mail (agora com a chave):
   ```bash
   curl -s -o /dev/null -w '%{http_code}\n' -X POST http://localhost:8080/api/login-requests \
     -H 'Content-Type: application/json' -d '{"email":"success+admin@simulator.amazonses.com"}'
   docker compose exec -T db-email-service psql -U email_service_admin -d email_service -tAc \
     "SELECT count(*) || ' envio(s) do app com chave' FROM email_service.email_send WHERE recipient_email = 'success+admin@simulator.amazonses.com' AND idempotency_key IS NOT NULL"
   ```
   Esperado: `202` e `1 envio(s) do app com chave`.

Para derrubar: `docker compose down -v`.

## Registro

### T001 (2026-11-18)

- `docs/openapi-email-service.yaml`: header `Idempotency-Key` (`required`, 1 a 255 caracteres) em
  `POST /emails`, com a descrição da repetição; `400` e `422` citam os casos novos.
- Regenerado com `mvn -pl email-service,app -am generate-sources`: `EmailsApi.sendEmail` ganhou o
  parâmetro `idempotencyKey` nos dois lados.
- Ajustes só de assinatura, sem lógica: `EmailSendController` passa a chave a
  `EmailSendService.send(clientId, idempotencyKey, request)`, que ainda a ignora;
  `EmailServiceGateway.sendEmail(idempotencyKey, ...)` manda a chave no header, ainda sem repetir;
  `EmailServiceEmailSender` gera `UUID.randomUUID()` por e-mail; os pointcuts do
  `EmailServiceLoggingAspect` pulam o primeiro argumento novo (`args(*, templateName, recipientEmail, ..)`).
- Testes que já faziam `POST /emails` (`SendEmailSteps`, `DeadLetterBurstIntegrationTest`,
  `EmailQueuePublisherConcurrencyTest`) passam a mandar uma chave nova por pedido: o controller
  gerado já exige o header, e sem ele esses testes receberiam `400`.
- Verificado: `mvn -q -pl email-service,app -am test-compile` sem erro. A suíte não foi rodada nesta
  sessão: o Docker não está disponível no WSL (Docker Desktop parado, integração com o WSL
  desligada).

### T002 (2026-11-24)

- `EmailSendIdempotencyIntegrationTest` (pacote `send` do `email-service`): os casos da decisão
  "Testes do `email-service`" do `plan.md`, mais o de chave com mais de 255 caracteres (limite do
  contrato, T001).
- Ambiente (README, etapa 2): `docker compose up -d --wait db-email-service localstack dns
  config-server` e `./scripts/test-api-key.sh restore`, sem o container do `email-service`.
  Comando: `mvn -pl email-service -am test -Dtest=EmailSendIdempotencyIntegrationTest
  -Dsurefire.failIfNoSpecifiedTests=false`.
- Resultado: `Tests run: 8, Failures: 6, Errors: 0`. Cada falha é a asserção do comportamento que
  ainda não existe:

  ```
  repeatingTheSameRequestWithTheSameKeyGivesTheSameSendAndQueuesItOnce:113
    expected: "4af7ee45-ba5f-4f38-9358-e89c2742c476"
     but was: "a2a0b628-1759-4903-a53b-2e89c940c2ac"
  theSameTemplateDataInAnotherOrderIsTheSameRequest:135
    expected: "1a5f3ebd-f456-49b1-a866-1b646a6fa538"
     but was: "1def5919-e165-4924-9016-2afe9ea7f692"
  theSameKeyWithAnotherBodyIsRejectedAndRecordsNothing:147
    expected: 422
     but was: 202
  withoutTheHeaderTheRequestIsMalformedAndRecordsNothing:177
    Expecting actual not to be null          (400 sem corpo Error: message nulo)
  aKeyLongerThan255CharactersIsMalformedAndRecordsNothing:187
    expected: 400
     but was: 500
  simultaneousRequestsWithTheSameKeyRecordOneSend:226
    Expecting ArrayList: [8 ids diferentes] to contain only: ["e3d72c98-..."]
  ```

- Passam já hoje, de propósito: `anotherClientMayUseTheSameKey` e
  `aRejectedRequestDoesNotKeepItsKey`. Hoje todo pedido grava um envio novo, então "outro cliente,
  envio novo" e "recusado não guarda a chave" já valem; os dois protegem esse comportamento quando
  a checagem da chave entrar (T005).
- Para a T005: a chave longa chega como `jakarta.validation.ConstraintViolationException`
  (`sendEmail.idempotencyKey: size must be between 1 and 255`, sem tratador, por isso `500`), não
  como `HandlerMethodValidationException`, como dizem a T005 e a T008. O header faltando chega
  como `MissingRequestHeaderException`, resolvida pelo `DefaultHandlerExceptionResolver` (`400`
  sem corpo).

### T003 (2026-11-24)

- `EmailServiceClientIntegrationTest.repeatingASendWithTheSameKeyReturnsTheSameIdAndSendsOneEmail`
  (`app`): duas chamadas de `sendEmail` com a mesma chave, contra o `email-service` real; confere o
  mesmo `id` e um único e-mail no SES do LocalStack. Os helpers `sesMessagesTo`/`countSentToSes`
  saem do `sentToSes` existente.
- Ambiente (README, etapa 1): `db`, `db-email-service`, `localstack`, `dns`, `config-server`,
  `restore`, `email-service`, `restore`. Comando: `mvn -pl app -am test
  -Dtest=EmailServiceClientIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false`.
- Resultado: `Tests run: 38, Failures: 1, Errors: 0`. O teste novo falha na asserção do `id`; os
  37 já existentes passam:

  ```
  repeatingASendWithTheSameKeyReturnsTheSameIdAndSendsOneEmail:153
    expected: 3e84ee75-11be-46d5-9957-8fa8b4b08a4c
     but was: f13e390b-f638-4380-bf3a-c97b3e84869d
  ```

- Obstáculos de ambiente resolvidos no caminho, sem mudar código: (1) o LocalStack ficava
  `unhealthy` com a `EmailLambda` presa em `Pending`, porque um container parado de seis semanas
  atrás ocupava o nome do container da Lambda; resolvido com `docker rm` desse container e
  `docker compose restart localstack`. (2) O build da imagem do `email-service` falhava com
  `api-key-validation:jar:1.1.0 was not found`: a camada do `install-api-key-lib.sh` vinha do cache
  do BuildKit, mas o cache mount `/root/.m2` tinha sido descartado; resolvido com `docker compose
  build --no-cache email-service`. A correção do `Dockerfile` fica separada desta spec.

### T004 (2026-11-25)

- `V8__add_idempotency_key_to_email_send.sql`: `idempotency_key VARCHAR(255) NOT NULL`,
  `request_hash CHAR(64) NOT NULL` e `UNIQUE (client_id, idempotency_key)`
  (`email_send_client_idempotency_key_uq`).
- `EmailSend`: os dois campos, no construtor e com getters. `request_hash` precisa de
  `@JdbcTypeCode(SqlTypes.CHAR)`: sem isso, a validação de schema do Hibernate recusa o `CHAR(64)`
  (`found [bpchar (Types#CHAR)], but expecting [varchar(255)]`), mesmo com `columnDefinition`.
- `EmailSendRepository.findByClientIdAndIdempotencyKey`.
- Desvio combinado com a Leila antes de começar: as colunas `NOT NULL` obrigam o
  `EmailSendService.send` a passar valores já aqui. Por isso o cálculo do `request_hash` (SHA-256
  hexadecimal do JSON de `{templateName, recipientEmail, templateData}` com
  `ORDER_MAP_ENTRIES_BY_KEYS`, `templateData` ausente como `{}`) veio da T005 para cá. A checagem da
  chave, o `TransactionTemplate`, a tradução da violação, a exceção e os tratadores continuam na T005.
- `DeadLetterConsumerIntegrationTest` cria `EmailSend` direto: passa uma chave nova e um hash fixo.
- Ambiente: `docker compose down -v` (o banco tinha 12 envios da T003, e a migration `NOT NULL`
  falharia), depois `docker compose up -d --wait db-email-service localstack dns config-server` e
  `./scripts/test-api-key.sh restore`. Comando: `mvn -pl email-service -am verify`.
- Resultado: `Tests run: 177, Failures: 6, Errors: 0, Skipped: 2`. Os 6 que falham são os da T002,
  que dependem da T005. As repetições agora param no índice único e respondem `500`:

  ```
  repeatingTheSameRequestWithTheSameKeyGivesTheSameSendAndQueuesItOnce:111  Expected status code <202> but was <500>.
  theSameTemplateDataInAnotherOrderIsTheSameRequest:133                     Expected status code <202> but was <500>.
  theSameKeyWithAnotherBodyIsRejectedAndRecordsNothing:147                  expected: 422 but was: 500
  simultaneousRequestsWithTheSameKeyRecordOneSend:223                       expected: 202 but was: 500
  withoutTheHeaderTheRequestIsMalformedAndRecordsNothing:177                Expecting actual not to be null
  aKeyLongerThan255CharactersIsMalformedAndRecordsNothing:187               expected: 400 but was: 500
  ```

  Os 2 pulados são cenários do `RunCucumberTest`, fora desta spec. O resto da suíte passa.

### T011 (2026-11-30)

- Pedida pela Leila depois da revisão do código gerado (`revisao.md`). Decisões tomadas com ela antes
  de começar: a chave em branco é recusada (commit `decision:`, `plan.md`, "Chave em branco"); a
  classe `IdempotencyKeyReusedException` foi criada vazia, sem ser lançada, num commit `feat:`
  próprio, para o teste de serviço compilar; e o item 2.1 testa o remetente removido e o domínio
  descartável em vez do template apagado. O template não pode ser apagado enquanto houver envio
  (FK de `email_send.template_id`), e o contrato não tem `DELETE /templates`.
- Testes novos em `EmailSendIdempotencyIntegrationTest`: `theRepeatOfAnAcceptedSendIgnoresASenderRemovedSince`,
  `theRepeatOfAnAcceptedSendIgnoresADomainThatBecameDisposable`, `anEmptyKeyIsMalformedAndRecordsNothing`,
  `aKeyOfOnlySpacesIsMalformedAndRecordsNothing`, `aMissingTemplateDataAndAnEmptyOneAreTheSameRequest`
  e `theServiceRefusesTheSameKeyWithAnotherBodyWithItsOwnException`. Os dois do item 2.1 conferem
  antes que a mudança tem efeito: o mesmo corpo com uma chave nova responde `409` (remetente) ou
  `422` (domínio).
- Ambiente: o mesmo da T004 (`db-email-service`, `localstack`, `dns`, `config-server`, sem o
  container do `email-service`). Comando: `mvn -pl email-service -am test
  -Dtest=EmailSendIdempotencyIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false`.
- Resultado: `Tests run: 14, Failures: 12, Errors: 0`. Os 6 testes novos falham pela asserção
  esperada (os outros 6 são os da T002, já registrados):

  ```
  theRepeatOfAnAcceptedSendIgnoresASenderRemovedSince:258           expected: 202 but was: 409
  theRepeatOfAnAcceptedSendIgnoresADomainThatBecameDisposable:283   expected: 202 but was: 422
  anEmptyKeyIsMalformedAndRecordsNothing:297                        expected: 400 but was: 500
  aKeyOfOnlySpacesIsMalformedAndRecordsNothing:309                  expected: 400 but was: 500
  aMissingTemplateDataAndAnEmptyOneAreTheSameRequest:323            Expected status code <202> but was <500>.
  theServiceRefusesTheSameKeyWithAnotherBodyWithItsOwnException:339
    Expecting actual throwable to be an instance of: ...IdempotencyKeyReusedException
    but was: org.springframework.dao.DataIntegrityViolationException: ... duplicate key value
    violates unique constraint "email_send_client_idempotency_key_uq"
  ```

- Observação para a T005: a chave vazia e a só com espaços dão o mesmo
  `ConstraintViolationException` (`size must be between 1 and 255`) da chave longa. A chave
  `"   "` chega ao controller como `""`, porque o Tomcat tira os espaços das pontas do valor do
  header (OWS, RFC 9110). Com isso, o `pattern` da decisão "Chave em branco" não chega a ser
  exercitado por HTTP: quem recusa a chave só com espaços é o `minLength: 1`.

### T005 (2026-11-30)

- Contrato: `pattern: '.*\S.*'` no header `Idempotency-Key` e "blank" na descrição do `400`.
  Regenerado com `mvn -pl email-service,app -am generate-sources`: o parâmetro ganhou `@Pattern`.
- `EmailSendService.send` deixou de ser `@Transactional`. Agora ele:
  1. calcula o hash e procura (cliente, chave) antes de qualquer outra checagem: hash igual
     devolve o `id` já gravado, hash diferente lança `IdempotencyKeyReusedException`;
  2. num pedido novo, roda as checagens de antes e grava com `saveAndFlush`, dentro de um
     `TransactionTemplate`;
  3. se o índice único recusar (`DataIntegrityViolationException`), lê a linha do outro pedido
     fora da transação e responde como repetição. Sem essa linha, relança a violação.
- `ApiExceptionHandler`:
  - `IdempotencyKeyReusedException` → `422`;
  - `MissingRequestHeaderException` → `400` (`Missing Idempotency-Key header`);
  - `ConstraintViolationException` → `400`. A mensagem cita o header pelo nome HTTP (lido do
    `@RequestHeader` da interface gerada, com `AnnotatedMethod`), por exemplo
    `Idempotency-Key header size must be between 1 and 255`.
- Ambiente: o mesmo da T004/T011. Comandos e resultados:
  - `mvn -pl email-service -am test -Dtest=EmailSendIdempotencyIntegrationTest
    -Dsurefire.failIfNoSpecifiedTests=false` → `Tests run: 14, Failures: 0, Errors: 0`. T002 e T011
    verdes.
  - `mvn -pl email-service -am verify` → `Tests run: 183, Failures: 0, Errors: 0, Skipped: 2`,
    `BUILD SUCCESS`. Os 2 pulados são os mesmos cenários do `RunCucumberTest` de antes.
- Cobertura (JaCoCo, `EmailSendService`), para a T008: o `catch` da violação do índice é exercitado
  pelo teste de pedidos simultâneos. Ficam parcialmente cobertos ou descobertos:
  - o `orElseThrow(() -> e)` de uma violação que não é da chave (parcial);
  - o `NoSuchAlgorithmException` do SHA-256 (todo Java tem SHA-256, então esse caminho não tem
    como acontecer);
  - no `ApiExceptionHandler`, o nome de um parâmetro que não é header: só o header tem restrição
    hoje.

### T006 (2026-11-30)

- Fase vermelha: teste novo `sendingWithoutAnIdempotencyKeyIsRejectedBeforeCallingEmailService` em
  `EmailServiceClientIntegrationTest` (`revisao.md`, item 3). A chave nula é recusada com
  `IllegalArgumentException` antes de qualquer chamada, como já acontece com o nome do template.
- Ambiente (README, etapa 1): `db` e `email-service` (imagem reconstruída com a T005) sobre o
  ambiente da T005, e `./scripts/test-api-key.sh restore`. Comando: `mvn -pl app -am test
  -Dtest=EmailServiceClientIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false`.
- Resultado: `Tests run: 39, Failures: 3, Errors: 0`. O teste novo falha pelo motivo esperado:

  ```
  sendingWithoutAnIdempotencyKeyIsRejectedBeforeCallingEmailService:283
    Expecting actual throwable to be an instance of: java.lang.IllegalArgumentException
    but was: java.lang.NullPointerException: Cannot invoke "java.util.UUID.toString()" because "idempotencyKey" is null
  ```

  O teste da T003 (`repeatingASendWithTheSameKeyReturnsTheSameIdAndSendsOneEmail`) já passa: o
  `email-service` da T005 basta, porque o teste chama o gateway duas vezes com a mesma chave.
- As outras duas falhas não têm relação com a spec e passaram rodadas sozinhas logo depois
  (`Tests run: 7, Failures: 0`):
  - `previewWithIncompleteDataIsRejectedWithoutRetrying:234`, por tempo:
    `Expecting actual: 0.242230788S to be less than: 0.2S`;
  - `sendingRecordsEmailServiceIdAndReachesSesWithTheTemplate:339`, `no e-mail to success+send-...`:
    a primeira entrega pela Lambda depois de quatro dias de ambiente parado.
- Implementação:
  - `EmailServiceGateway.sendEmail` recusa a chave nula com `IllegalArgumentException` e passa a
    usar `retrying`. O pedido é montado uma vez, e todas as tentativas mandam a mesma chave e o
    mesmo corpo.
  - O comentário do `422` explica por que o `422` de chave reaproveitada nunca chega ao `app`.
  - O Javadoc da classe e o do método trocaram "nunca repetido" pela repetição com chave.
  - `EmailServiceEmailSender` gera a chave numa variável própria, com Javadoc dizendo que ela é
    única por e-mail e fica fora das repetições do gateway.
- Verificação (mesmo ambiente da fase vermelha): `mvn -pl app -am verify` → `Tests run: 308,
  Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`. A classe `EmailServiceClientIntegrationTest`
  passou inteira (39 testes), inclusive o teste novo e o da T003.

### T007 (2026-11-30)

- `specs/05-034-fronteira-sincrona-app-email-service/contracts/feign-client.md`: na tabela
  "Operações usadas", o `POST /emails` passa a ser idempotente com o header e repetido pelo `app`
  com a mesma chave. Um parágrafo novo explica quem gera a chave e por que a repetição não manda
  dois e-mails.
- `README.md`, seção "Envio de e-mail pelo Serviço de E-mail": o `curl` de exemplo ganhou o header
  `Idempotency-Key`. O parágrafo que dizia "idempotência fica para a Etapa 4" deu lugar às regras da
  chave: obrigatória, repetição com o mesmo `id`, `422` com outro corpo, `400` sem a chave ou com ela
  inválida, pedido recusado não guarda a chave, escopo por cliente.
- Exemplo conferido contra o `email-service` de pé (imagem da T005), com o template `welcome`
  cadastrado como no próprio README:

  ```
  {"id":"0a279a55-625a-43f7-864b-5c89feff9b57","status":"PENDING"} [202]
  {"id":"0a279a55-625a-43f7-864b-5c89feff9b57","status":"PENDING"} [202]   (mesmo curl de novo)
  {"message":"Idempotency-Key already used with a different request"} [422]   (mesma chave, "Bia")
  {"message":"Missing Idempotency-Key header"} [400]   (sem o header)
  ```

- Fora desta spec, corrigido a pedido da Leila: o README ainda dizia que a resposta é
  `{"status": "QUEUED"}` e que a falha ao publicar na fila dá `503`. Desde a spec 05-046 a
  resposta é `PENDING` e a publicação é feita em segundo plano. Os dois parágrafos da seção foram
  ajustados (a resposta conferida acima já mostra `PENDING`).

### T008 (2026-11-30)

Critério de aceite de exceções, caminho por caminho:

| Caminho | Teste |
|---|---|
| `IdempotencyKeyReusedException` lançada (classe conferida) | `theServiceRefusesTheSameKeyWithAnotherBodyWithItsOwnException` (T011) |
| `IdempotencyKeyReusedException` → `422` | `theSameKeyWithAnotherBodyIsRejectedAndRecordsNothing` (T002) |
| Violação do índice único traduzida em repetição | `simultaneousRequestsWithTheSameKeyRecordOneSend` (T002) |
| Outra violação de `email_send` relançada | `aViolationOfAnotherConstraintIsNotTakenForARepeat` (novo) |
| `MissingRequestHeaderException` → `400` | `withoutTheHeaderTheRequestIsMalformedAndRecordsNothing` (T002) |
| `ConstraintViolationException` → `400`, nome do header | chave longa (T002), vazia e só com espaços (T011) |
| `ConstraintViolationException` → `400`, parâmetro que não é header | `ApiExceptionHandlerTest` (novo) |
| `sendEmail` com chave nula → `IllegalArgumentException` | `sendingWithoutAnIdempotencyKeyIsRejectedBeforeCallingEmailService` (T006) |
| `retrying` em `sendEmail` | `sendingIsRetriedWhileEmailServiceIsUnreachable` (novo) |
| `422` de domínio dentro do `retrying` | `aRecipientDomainEmailServiceRejectsBecomesItsOwnException` (já existia) |

- Testes novos, num commit `test:` próprio. Os três passaram de primeira, porque cobrem código que
  entrou na T005 e na T006. A T008 confere a cobertura depois do código, como o próprio `tasks.md`
  previa. Cada um prova o caminho que cobre:
  - `sendingIsRetriedWhileEmailServiceIsUnreachable` monta um gateway com
    `FeignClientBuilder` apontado para `http://localhost:9/api`. A T008 pedia o `email-service`
    parado; um endereço onde nada escuta é o que o gateway vê nesse caso, sem parar o serviço para o
    resto da classe (mesmo recurso do `appFailsFastWhenEmailServiceIsUnreachable`). Cada tentativa
    falha na hora, então o tempo vem só das esperas: levou 0,457 s, acima dos 0,4 s mínimos para três
    tentativas. Sem `retrying`, levaria alguns milissegundos e o teste falharia.
  - `aViolationOfAnotherConstraintIsNotTakenForARepeat` chama `EmailSendService.send` com um
    destinatário de 332 caracteres (`recipient_email` é `VARCHAR(320)`) e confere que o
    `DataIntegrityViolationException` (`value too long`) é relançado, sem linha gravada. Por HTTP, o
    `format: email` barra esse endereço antes (64 caracteres no máximo antes do `@`).
  - `ApiExceptionHandlerTest` roda o Bean Validation de verdade num método de teste com `@Size` e
    confere `name size must be between 1 and 10`.
- Código: o ternário `name()`/`value()` do `@RequestHeader` no `ApiExceptionHandler` saiu, porque
  um dos lados nunca era usado. O Spring já entrega a anotação sintetizada, com `name()` resolvendo
  o alias `value()`. Os testes da chave longa e da vazia continuam vendo `Idempotency-Key` na
  mensagem.
- Sem teste, com justificativa no `plan.md` ("Caminhos de erro sem teste"): `NoSuchAlgorithmException`
  do SHA-256, `method == null` e nós que não são `PARAMETER` no `ApiExceptionHandler`. **Avisar no
  chat ao abrir a PR.**
- Fora desta spec: o JaCoCo mostra sem teste os tratadores `TemplateRejectedBySesException`,
  `TemplateRenderFailedException` e `HttpMessageNotReadableException` do `ApiExceptionHandler`, que
  vêm de specs anteriores.
- Verificação:
  - `mvn -pl email-service -am verify`, sem o container do `email-service` → `Tests run: 185,
    Failures: 0, Errors: 0, Skipped: 2`;
  - `mvn -pl app -am test -Dtest=EmailServiceClientIntegrationTest
    -Dsurefire.failIfNoSpecifiedTests=false`, com o `email-service` de pé e a chave restaurada →
    `Tests run: 40, Failures: 0, Errors: 0`.

### T009 (2026-11-30)

Suítes no WSL, na ordem do README ("Como rodar os testes"), com o código do commit `f659f82`:

1. **`app`** (etapa 1): `db`, `db-email-service`, `localstack`, `dns`, `config-server`, `restore`,
   `email-service` (imagem reconstruída), `restore`. Comando: `mvn -pl app -am verify` → `Tests
   run: 309, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`.
   - A primeira tentativa não compilou os testes: `bad class file ... NoSuchFileException:
     app/target/classes/.../LoginEmailTemplates.class`. A extensão Java do VS Code (jdtls), aberta
     no WSL, recompilou `app/target/classes` (22:11:17) no meio do build do Maven. Rodado de novo
     sem mudar nada, passou.
2. **`email-service` e `email-lambda`** (etapa 2): `docker compose down -v` (rodado pela Leila; o
   modo automático da sessão bloqueia o comando), depois `docker compose up -d --wait
   db-email-service localstack dns config-server` e `./scripts/test-api-key.sh restore`.
   - `mvn -pl email-service -am verify` → `Tests run: 185, Failures: 0, Errors: 0, Skipped: 2`,
     `BUILD SUCCESS`. Os 2 pulados são os cenários do `RunCucumberTest` de sempre.
   - `mvn -pl email-lambda -am verify` → `Tests run: 12, Failures: 0, Errors: 0, Skipped: 0`,
     `BUILD SUCCESS`.
3. **`blackbox-tests/`**: `./scripts/docker-up.sh` (modelo `docker-up.conf.example`: overlay
   `blackbox`, `BUILD=true`, `TOOLS=true`), e a suíte preparada como no `blackbox-tests/README.md`.
   O venv foi criado com `python3.11`: o `python3` do WSL é 3.10, e o projeto pede `>=3.11`.
   - `behave` → `2 features passed, 0 failed, 0 skipped`, `11 steps passed`;
   - `pytest -q` → `29 passed`.

Todas as suítes rodaram no WSL; nenhuma ficou para o CI.

### T010 (2026-12-01)

- Verificação manual feita pela Leila no WSL, com o roteiro "Verificação manual (T010)" acima
  (`down -v`, `docker-up.sh` com o overlay `blackbox`, passos 1 a 5). Todos os resultados esperados
  conferiram.
