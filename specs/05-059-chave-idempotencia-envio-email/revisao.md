# Revisão: problemas encontrados no código gerado

Problemas que a Leila encontrou ao analisar o código gerado nesta spec. O objetivo é melhorar o
processo: cada item diz o que foi encontrado, onde é corrigido e que lição fica para as próximas
specs.

Revisão feita depois da T004 (commits `df5821b`, `6eef36b`, `62ecdfb`).

**Situação (2026-11-30):** os testes dos itens 1 e 2 entraram na T011, vermelhos antes da T005
(registro em `tasks.md`). O item 2.3 foi decidido: a chave em branco é recusada (`plan.md`). O item 2.1
testa o remetente removido e o domínio descartável, porque o template não pode ser apagado. O item 3
entrou na T006 (2026-11-30), com teste vermelho antes.

## 1. Os testes conferem a mensagem e o código HTTP, mas não a classe da exceção

**Encontrado.** `EmailSendIdempotencyIntegrationTest` confere o status (`422`, `400`) e o
`message` do corpo `Error`. Em nenhum lugar o teste diz que foi `IdempotencyKeyReusedException`
que produziu a resposta.

**Por que acontece.** O teste fala com o serviço por HTTP, e a classe da exceção não aparece na
resposta. O critério de aceite da constitution ("toda classe de exceção criada tem um teste que a
lança") fica provado só de forma indireta: a mensagem é única daquela exceção, mas nada impede outra
exceção de devolver o mesmo texto.

**Encaminhamento (T005/T008).** Acrescentar um teste que chame `EmailSendService.send` direto,
contra o PostgreSQL real, e confira a classe com
`assertThatThrownBy(...).isInstanceOf(IdempotencyKeyReusedException.class)`. O teste HTTP continua
valendo para o contrato (status e corpo).

**Lição para o processo.** Para toda exceção nova, a T008 tem de citar o teste que confere a
**classe**, não só a resposta HTTP que ela vira.

## 2. Lacunas de cobertura da T002 em relação ao contrato e ao `plan.md`

A fase vermelha provou que os 8 testes falham pelo motivo certo, mas não que eles cobrem tudo o que
o contrato e o `plan.md` prometem. Reforçar antes ou junto da T005.

### 2.1 Ordem das checagens: repetir depois de uma mudança externa

**Encontrado.** O `plan.md` ("Ordem das checagens") e o `docs/openapi-email-service.yaml` dizem que
repetir uma chave já aceita responde `202` com o mesmo `id`, mesmo que o template tenha sido apagado
ou o domínio tenha deixado de valer. Nenhum teste cobre isso. Uma T005 que checasse a chave depois do
template e do domínio passaria nos 8 testes atuais.

**Encaminhamento.** Testes novos: aceitar um envio, apagar o template (e, num segundo caso, tirar o
domínio da lista ou torná-lo descartável), repetir com a mesma chave e o mesmo corpo, e conferir
`202`, o mesmo `id` e uma linha só.

### 2.2 Header presente, mas vazio

**Encontrado.** O contrato documenta `missing, empty or longer than 255 characters` (`minLength: 1`),
mas só há testes para o header ausente e para mais de 255 caracteres. Mandar `Idempotency-Key: ""`
não é testado.

**Encaminhamento.** Teste novo com o header vazio: `400`, corpo `Error` citando `Idempotency-Key`,
nenhuma linha gravada. O teste também mostra por qual caminho o Spring trata o header vazio (como
ausente ou como valor que falha no `@Size`), e a T005 precisa tratar esse caminho.

### 2.3 Chave só com espaços

**Encontrado.** `@Size(min = 1, max = 255)` aceita `" "`. Nem a `spec.md` nem o contrato dizem se
uma chave em branco vale.

**Encaminhamento.** É uma decisão, não só um teste: aceitar (e documentar no contrato) ou recusar
(`pattern` no contrato, por exemplo `.*\S.*`, e teste com `400`). Registrar no `plan.md` como
decisão (commit `decision:`) antes da T005.

### 2.4 `templateData` ausente e `{}` devem ser o mesmo pedido

**Encontrado.** `requestHash` trata `templateData` ausente como `{}`, o que é coerente com o
contrato. Mas nenhum teste garante que repetir com `{}` um pedido mandado sem `templateData` dê o
mesmo hash e o mesmo `id`.

**Encaminhamento.** Teste novo: primeiro pedido sem `templateData`, repetição com
`"templateData": {}` e a mesma chave → `202`, o mesmo `id`, uma linha só.

### Lição para o processo

A T002 foi escrita a partir da lista de casos da decisão "Testes do `email-service`" do `plan.md`, e
essa lista não incluía tudo o que outras decisões do próprio `plan.md` e o contrato prometem. Ao
escrever os testes da fase vermelha, conferir cada frase do contrato (cada `400`/`422` descrito, cada
`minLength`/`maxLength`/`pattern`) e cada decisão do `plan.md` contra a lista de testes. O que ficar
sem teste vira teste ou é justificado no `Registro`.

## 3. `EmailServiceGateway.sendEmail` não valida `idempotencyKey`

**Encontrado.** Em `app/.../email/client/EmailServiceGateway.java`, `sendEmail` valida
`templateName` com `requireName(...)`, mas não confere `idempotencyKey`. Um `null` daria
`NullPointerException` em `idempotencyKey.toString()`, fora da tradução de erros do gateway. Só o
`EmailServiceEmailSender` chama esse método em produção, então o risco é baixo, mas o resto da classe
valida os argumentos.

**Encaminhamento (T006).** `Objects.requireNonNull(idempotencyKey, ...)` (ou uma validação no mesmo
estilo do `requireName`) antes da chamada, com um teste que passe `null` e confira a exceção.

**Lição para o processo.** Quando a T001 muda só a assinatura ("sem lógica ainda"), um parâmetro
novo ainda precisa da mesma validação que os outros parâmetros do método já têm. Validar argumento
não é lógica nova, é seguir o estilo da classe.
