# Spec: só dados permitidos nos logs

**Status:** rascunho
**Issue:** — (relacionada: [#245](https://github.com/lalgarve/jogo-acoes/issues/245))
**Iteração:** iteration-5

Cada requisito diz de onde veio: **[Leila]** é decisão dela, em 2026-12-28 ou na data indicada;
**[proposta]** é sugestão ainda não confirmada. As propostas que mudam o resultado estão em
"Decisões em aberto", com o número indicado. Código conferido em `6bdbef1` (`development`).

## Resumo

Os logs de execução do `app` passam a mostrar só o que foi marcado para aparecer. A classe diz que
pode ser registrada (`Loggable`), e cada campo que aparece é anotado (`@LogField`), com ordem e
formato. O que não foi marcado é omitido.

O e-mail inteiro também sai de dois lugares no banco: as mensagens novas da auditoria e o log do
servidor PostgreSQL.

## Motivação

Os aspectos da spec [05-011](../05-011-logging-aspectos/spec.md) registram tudo o que entra e sai
de controllers e repositórios. Aquela spec deixou o mascaramento fora do escopo por supor que não
havia dado sensível nesses métodos. Havia: o token do link de login vale como senha.

O achado APP-004 corrigiu os casos conhecidos dentro do `LogFormatter`, de duas formas:

- uma lista de nomes escondidos: `token`, `httpSessionId`, `captchaToken` e `link`;
- uma expressão regular que procura e-mails no texto já montado.

As duas dependem de adivinhar. Um campo novo com outro nome, ou um token dentro de um `Map`,
aparece inteiro, e a expressão regular erra para os dois lados (Issue #245). A Leila rejeitou
ampliar a lista, porque isso não resolve a causa. Aqui a regra se inverte: **esquecer de marcar
esconde o dado, em vez de mostrar.**

O Micrometer Observation foi considerado e descartado pela Leila, por ser complicado para este
caso.

## Como fica

Os nomes são propostas (decisão 8).

```java
public interface Loggable {
    default String toLogString() {
        return LogFormatter.format(this); // lê os campos com @LogField
    }
}

public class LinkRecord implements Loggable {
    @LogField(order = 1) private Long id;
    @LogField(order = 2) private String serviceKey;
    @LogField(order = 3, format = LogFormat.EMAIL_WITHOUT_DOMAIN) private String email;
    private String token; // sem anotação: não aparece
}
```

| Situação | Hoje | Com esta spec |
|---|---|---|
| `LinkRecordRepository.save(link)` | JSON com todos os campos, menos `token` | `save(LinkRecord(id=2, serviceKey=login, email=joao@***))` |
| `findByToken(token)` | `findByToken([omitted])`, porque o nome está na lista | `findByToken()` |
| `findById(12)` | `findById(12)` | `findById(12)` (decisão 1) |
| `createCompetition(pedido)` | JSON do pedido | `createCompetition()` |
| Lista de 10 participações | JSON da primeira, seguido de `+[9]` | `Participation(id=39, …)+[9]` |
| Lista de 5 itens não marcados | JSON do primeiro, seguido de `+[4]` | `+[5]` (decisão 12) |
| Retorno não marcado | JSON | `<-- … returned`, sem valor (decisão 12) |
| Exceção | mensagem e pilha inteiras | `threw DataIntegrityViolationException` (decisão 3) |

O método não pode se chamar `toString()`: o Java não aceita `toString()` como método padrão de
interface (erro de compilação, conferido). Os aspectos do Spring também não interceptam o
`toString()` desses objetos, porque não é o Spring que os cria.

## Cenários (comportamento esperado)

Não aplicável: infraestrutura transversal, sem `.feature`, como na spec 05-011. O aceite é por
testes de unidade do formatador, testes de integração que leem a saída do log e testes de
arquitetura, a planejar no `tests.md`.

## Requisitos funcionais

### Marcação

1. **[Leila] Classe.** Só um objeto cuja classe implementa `Loggable` tem o conteúdo registrado. A
   interface traz o método padrão `toLogString()`, então a classe não escreve código de log.
2. **[Leila] Campo.** Só aparece o campo anotado, na ordem e no formato da anotação. Um campo sem
   anotação não aparece, nem o nome dele.
3. **[Leila] Formatos.** A spec começa com dois, e outros podem ser criados quando forem necessários
   (2026-12-30). Os dois iniciais são **[proposta]**:
   - `PLAIN`, o padrão: o valor como ele é;
   - `EMAIL_WITHOUT_DOMAIN`: tudo antes do último `@`, seguido de `@***`. Um valor sem `@` sai como
     `***`.

   Esconder o domínio é decisão da Leila (2026-12-23). O formato vem da anotação, nunca do
   conteúdo do texto.

### O que aparece para cada valor

4. **[proposta] Objeto `Loggable`:** `Classe(campo=valor, campo=valor)`, com o nome da classe na
   frente (decisão 13).
5. **[proposta] `Loggable` dentro de outro:** só o primeiro campo dele, em geral o `id`. Ex.:
   `Participation(id=39, competition=Competition(id=13), …)`. Se esse primeiro campo for outro
   `Loggable`, o campo é omitido (decisão 5).
6. **[Leila] Listas e mapas** seguem as mesmas regras, item por item, e nunca usam o `toString()`
   da coleção.
7. **[proposta] Corte das coleções.** Continua a regra da 05-011: o primeiro item, seguido de
   `+[N]`. Ela passa a valer também para coleções dentro de um objeto (decisão 4). Se os
   itens não podem aparecer, sai só a quantidade: `+[5]` quer dizer cinco itens omitidos. Uma coleção
   vazia sai como `[]` (decisão 12).
8. **[proposta] Embalagens.** `Optional` e `ResponseEntity` mostram o conteúdo; um `Optional` vazio
   e um valor ausente saem como `null`. `Page` segue a regra das listas. Hoje uma `Page` não é
   cortada, porque não é uma `Collection`: a busca de jogadores registra a página inteira.
9. **[proposta] Números, booleanos, enums, datas e horas** soltos mostram o valor (decisão 1).
10. **[Leila] O que não foi marcado é omitido**, sem o nome do tipo no lugar, porque o tipo não traz
    informação (2026-12-30). A regra vale para campos, `String` e `UUID` soltos, classes geradas pelo
    OpenAPI e classes de bibliotecas, como `PageRequest`:
    - **argumento:** some da lista, e os demais mantêm a ordem. `findByCompetition_IdAndUser_Id(13, 7)`
      sai inteiro; `existsByCompetition_IdAndIdNotAndEmailIgnoreCase` sai com `(13, 41)` se o
      parâmetro `email` não estiver anotado;
    - **retorno [proposta]:** a linha termina em `returned`, sem valor. Um retorno `null` ou vazio
      continua aparecendo como `null`: é o que mostra que uma busca não achou nada (decisão 12).
11. **[proposta] Parâmetro anotado.** Um valor solto pode ser liberado por anotação no parâmetro.
    Ex.: `findByEmail(@LogParam(format = EMAIL_WITHOUT_DOMAIN) String email)`. Entram os parâmetros
    `email` dos repositórios e o de `PlayerDirectoryController.findPlayerByEmail`. Sem isso, a linha
    seria `findByEmail()`.
12. **[proposta] Exceções.** Os aspectos registram só o tipo, sem mensagem nem pilha (decisão 3).
    Hoje a linha sai com um defeito: `threw {}`, com as chaves literais, seguido da mensagem e da
    pilha. O Logback trata a exceção à parte e não preenche o `{}` (conferido com a versão 1.5.34,
    fora do `app`).

### Linhas escritas à mão

13. **[proposta] E-mail nas linhas que não são DEBUG** (decisão 7). Elas não passam pelos campos
    anotados:

    | Linha | Hoje | Proposta |
    |---|---|---|
    | `EmailServiceLoggingAspect`, envio (DEBUG) | `joao@***`, pela expressão regular | igual, com o formato pedido no código |
    | `EmailServiceLoggingAspect`, domínio recusado (WARN) | e-mail inteiro | só o domínio, que é a informação da linha |
    | `AdministratorBootstrap`, administrador criado (INFO) | e-mail inteiro | `joao@***` |
    | `AdministratorBootstrap`, `ADMIN_EMAIL` inválido (ERROR) | valor inteiro | sem o valor, só o nome da variável |

14. **[proposta] Records.** O `toString()` que o Java gera para um `record` mostra todos os campos.
    Os quatro que levam token, link ou e-mail viram `Loggable` e ganham um `toString()` que chama
    `toLogString()`: `LinkCreationResult`, `LinkPayload`, `CompetitionEmail` e `LoginLinkEmail`. Os
    aspectos não os registram hoje; a proteção é para um log escrito à mão.

### Banco

A Leila decidiu incluir a auditoria e o servidor PostgreSQL nesta spec (2026-12-30). A forma de
fazer, nos requisitos 15 e 17, é proposta.

15. **[proposta] Auditoria sem o e-mail inteiro** (decisão 10). Seis mensagens de `Log.message`
    mudam:

    | Onde | Hoje | Proposta |
    |---|---|---|
    | `CompetitionService.create` | `Participation for <e-mail> created with status EMAIL_NOT_SENT` | `Participation created with status EMAIL_NOT_SENT` |
    | `CompetitionService.decideInviteEmailTiming` | `Invite login link issued to <e-mail>` | `Invite login link issued` |
    | `PlayerManagementService`, envio de convite | `Invite login link issued to <e-mail>` | `Invite login link issued` |
    | `PlayerManagementService.removePlayer` | `Participation for <e-mail> removed from competition` | `Participation for joao@*** removed from competition` |
    | `EntryRequestService`, pedido de entrada | `Entry request login link issued to <e-mail>` | `Entry request login link issued` |
    | `LoginLinkRequestService` | `Login link issued to <e-mail>` | `Login link issued` |

    O `related_object_id` já aponta para o `link_record` ou a `participation`, que guardam o e-mail.
    A remoção é diferente: a participação é apagada, e a mensagem mantém a parte antes do `@`.
16. **[Leila] Registros antigos** não recebem tratamento, nem migration de dados (2026-12-30). O
    sistema não está em produção, e todos os e-mails usados até aqui são inventados, de teste.
17. **[proposta] Servidor PostgreSQL** com `log_error_verbosity=terse`, nos bancos do `app` e do
    `email-service` (decisão 11). A linha `DETAIL` deixa de ser escrita. Onde configurar em cada
    ambiente fica para o `plan.md`.

    Testado em 2026-12-30 num PostgreSQL 16.16 descartável, fora do projeto, com um e-mail repetido:

    | Onde | Padrão | `terse` |
    |---|---|---|
    | Log do servidor, e-mail como parâmetro da consulta | aparece em `DETAIL` | não aparece |
    | Log do servidor, e-mail escrito no próprio SQL | aparece em `DETAIL` e `STATEMENT` | aparece em `STATEMENT` |
    | Erro que o cliente recebe | aparece | **aparece** |

    Por isso, a configuração não resolve a linha ERROR do Spring, que usa o erro recebido pelo
    cliente.

### Proteções

18. **[proposta] Testes de arquitetura** recusam:
    - uma classe que sobrescreve `toLogString()`;
    - um `record` `Loggable` cujo `toString()` não chama `toLogString()`;
    - dois campos da mesma classe com a mesma ordem.
19. **[proposta] O que sai do código.** A lista de nomes, a expressão regular e a conversão para
    JSON deixam o `LogFormatter`. Também sai o recurso ao `toString()` quando a conversão falha: ele
    mostraria o que não foi marcado.

## Classes marcadas (proposta)

As nove entidades e o `record` `PlayerSummaryView` passam pelos aspectos. Os quatro `record`s do
requisito 14 completam a lista (decisão 6).

| Classe | Aparece, nesta ordem | Fica de fora |
|---|---|---|
| `User` | `id`, `email` (sem domínio), `registered` | `name` |
| `Role` | `id`, `name` | — |
| `UserRole` | `user`, `role`, `assignedAt` | `id` (repete os dois primeiros) |
| `Competition` | `id`, `name`, `type`, `status`, `startDate`, `durationDays`, `recurring`, `buyFee`, `sellFee`, `creator` | — |
| `Participation` | `id`, `competition`, `user`, `email` (sem domínio), `status`, `requestType`, `firstEmailSentDate`, `joinedAt` | — |
| `LinkRecord` | `id`, `serviceKey`, `userId`, `email` (sem domínio), `emailSentAt`, `expiresAt`, `usedAt`, `invalidatedAt` | `token`, `extraJson` |
| `LoginSession` | `id`, `userId`, `linkRecord`, `createdAt`, `endedAt` | `httpSessionId`, `deviceId` (pode ser o `User-Agent` inteiro) |
| `SentEmail` | `id`, `template`, `email` (sem domínio), `user`, `sentAt`, `emailServiceId` | `link` |
| `Log` | `id`, `logType`, `relatedObjectId`, `user`, `createdAt` | `message` (texto livre: uma mensagem futura poderia trazer um dado que ninguém marcou) |
| `PlayerSummaryView` | `userId`, `email` (sem domínio), `ownedCount`, `publicCount`, `privateCount` | `name` |
| `LinkCreationResult` | `id` | `token`, `url` |
| `LinkPayload` | `userId`, `email` (sem domínio) | `extra` |
| `CompetitionEmail`, `LoginLinkEmail` | `userId`, `recipient` (sem domínio) | os demais, inclusive `link` |

Um `UUID` num campo anotado, como `emailServiceId`, mostra o valor: a anotação é a permissão.

## Requisitos não-funcionais

- **O log nunca interfere na chamada.** Uma falha ao formatar resulta na omissão do
  valor.
- **O log nunca consulta o banco.** Uma referência preguiçosa do Hibernate ainda não carregada é
  omitida. Hoje não há nenhuma: todas as relações usam a carga imediata padrão.
- **Ciclos não travam.** Hoje nenhuma entidade aponta de volta para outra. Com o requisito 5, um
  ciclo futuro também não causa problema.
- **Uma linha por registro.** Quebras de linha e outros caracteres de controle nos textos são
  escapados. Hoje o JSON faz isso; sem ele, o nome de uma competição poderia forjar uma linha de
  log.
- **Sem ciclo entre módulos.** `common` depende de `competition`, `email`, `link` e outros. Se
  `Loggable` ficasse em `common`, as entidades passariam a depender dele, e o teste
  `modulesHaveNoDependencyCycles` falharia. A interface, as anotações e o formatador ficam num
  módulo que não depende de nenhum outro. O nome dele fica para o `plan.md`.
- **Níveis iguais aos de hoje.** Os aspectos registram em DEBUG, que fica desligado em staging e
  produção.
- **A auditoria continua imutável.** A aplicação segue sem permissão para alterar ou apagar
  registros da tabela `log`.
- **Fase vermelha.** O conteúdo do log e da auditoria muda, então os testes vêm antes do código.

## O que esta spec não garante

A proteção vale para o que passa pelos aspectos. Uma linha escrita à mão que receba um texto solto
(`log.info("{}", email)`) mostra o texto, e um `record` que ninguém marcou mostra todos os campos.
Essas linhas continuam dependendo da revisão.

## Relação com outras specs, achados e Issues

- **05-011:** continuam os aspectos, os níveis e o corte `+[N]`. Mudam o conteúdo das linhas (não é
  mais JSON), o que se mostra dos argumentos e das exceções, e o item "mascarar dados sensíveis",
  que estava fora do escopo.
- **APP-004:** o objetivo continua, e o mecanismo é substituído. `LogFormatterTest` e
  `SensitiveDataLoggingIT` mudam, porque esperam JSON e `[omitted]`. As verificações de que token, id de sessão e captcha não aparecem
  ficam.
- **05-072 (rascunho, só no branch `claude/project-thread-qdqfit`):** o requisito 7 daqui cobre o
  requisito 11 de lá, sobre listas internas. O limite de 2.000 caracteres por linha continua lá.
- **05-043:** o RF4 cita a busca pelo e-mail do jogador ou pelo token de um link. O token já não
  aparece desde o APP-004. O e-mail é achado pela parte antes do `@`.
- **LBD-001** (`email-lambda`): continua um achado separado.

Problemas da Issue #245:

| Problema | Com esta spec |
|---|---|
| 1. Erro do banco mostra o e-mail | Resolvido nas linhas DEBUG dos aspectos. **Continua** nas linhas ERROR do próprio Spring, também em produção |
| 2. E-mails válidos escapam da máscara | Resolvido: a expressão regular sai |
| 3. Texto que não é e-mail é escondido | Resolvido, pelo mesmo motivo |
| 4. Texto muito longo estoura a pilha | Resolvido, pelo mesmo motivo |
| 5. Mensagens fora do DEBUG | Resolvido se a decisão 7 for aprovada |
| 6. Mensagens de auditoria com e-mail | Resolvido no log e nos registros novos do banco, se a decisão 10 for aprovada |

## Impacto no caderno de testes

O caderno (`docs/disciplina/caderno-de-testes.md`) **não é alterado por esta spec**; ele muda só
quando a Leila pedir. Nenhum passo tira do log um dado para usar no passo seguinte: o link vem do
visualizador de e-mails. O que muda é a comparação dos trechos de log:

- **Todos os trechos com objeto em JSON** ficam com outro formato. Alguns já estão desatualizados
  desde o APP-004, com token e e-mail inteiros.
- **As linhas de controller** deixam de mostrar o pedido e a resposta. Em quase todos os roteiros,
  as linhas de repositório trazem os dados. O trecho da troca de e-mail de um convidado só tem
  linhas de controller: para mostrar o e-mail novo, precisará da linha de
  `ParticipationRepository.save`. Três valores somem do log:
  - `"timing":"later"`, ao adiar os convites;
  - `"participationIds":[39,40,41]`, ao reenviar convites (as linhas de envio continuam);
  - `"redirectTo"`, no login e no fim do cadastro.

  A resposta HTTP e o banco continuam comprovando cada passo.
- **As linhas de `LogRepository.save`** perdem a mensagem e mantêm `logType` e `relatedObjectId`.
- **A auditoria no banco** não afeta o caderno: nenhuma consulta dele lê a tabela `log`.

O caderno do `email-service` não muda: aquele serviço não tem esses aspectos.

## Fora de escopo

- **Logs do próprio Spring e do Hibernate**, como a linha ERROR de uma exceção não tratada. A Issue
  #245 sugere `logServerErrorDetail=false` na conexão com o PostgreSQL, ainda não testado.
- **O e-mail nas outras tabelas** (`app_user`, `participation`, `link_record`, `sent_email`): é dado
  do sistema, não log.
- **O código do `email-service` e da `email-lambda`.** Não têm esses aspectos e são serviços sem código Java em
  comum com o `app`.
- **A skill `sensitive-data`** do repositório `dev-process`. Só depois desta solução aprovada.

## Decisões em aberto

| # | Pergunta | Recomendação |
|---|---|---|
| 1 | O que fazer com valores soltos? | Mostrar números, booleanos, enums, datas e horas. Os demais são omitidos (Leila, 2026-12-30). Se os números também fossem, `findById(12)` viraria `findById()`, e não daria para saber qual registro foi lido. O token de hoje é `String`, então fica escondido. O risco é um código secreto numérico no futuro |
| ~~2~~ | ~~O que mostrar das classes geradas pelo OpenAPI?~~ | **Resolvida (Leila, 2026-12-30):** nada, como tudo que não foi marcado. A alternativa era anotá-las: o gerador aceita `x-implements` e `x-field-extra-annotation`, mas isso poria nomes de classes Java no contrato público |
| 3 | O que mostrar das exceções nos aspectos? | Só o tipo: aqui ele é a informação, porque diz qual foi o erro. A mensagem do banco traz o e-mail. O custo é perder a mensagem e a pilha no DEBUG; as exceções não tratadas ainda saem na linha ERROR do Spring |
| 4 | Manter o corte `+[N]`, também dentro dos objetos? | Sim. Sem ele, um convite com muitos jogadores enche o log |
| 5 | Quanto mostrar de um objeto dentro de outro? | Só o primeiro campo dele. Hoje uma participação traz junto a competição e o criador dela, inteiros |
| 6 | A lista de classes e campos marcados está certa? O nome do jogador aparece? | A tabela acima, sem o nome do jogador: o `id` e o e-mail sem domínio bastam para identificá-lo |
| 7 | Corrigir também as linhas WARN, INFO e ERROR com e-mail? | Sim, como no requisito 13. No domínio recusado, a linha deixa de dizer qual jogador ficou sem convite; ele continua com `EMAIL_NOT_SENT` ou com o status anterior no banco |
| 8 | Os nomes estão bons? | `Loggable`, `toLogString()`, `@LogField`, `@LogParam` e `LogFormat` (`PLAIN`, `EMAIL_WITHOUT_DOMAIN`) |
| 9 | Criar os testes de arquitetura e o `toString()` dos `record`s (requisitos 14 e 18)? | Sim. Sem eles, as regras dependem só da revisão |
| 10 | Os textos novos da auditoria estão bons? | Sim, os da tabela do requisito 15. A troca do e-mail de um convidado não gera registro de auditoria: a participação mostra só o e-mail atual, e o anterior fica apenas no `link_record` dos links já emitidos. Se nenhum link tiver sido emitido, o anterior se perde; hoje ele aparece na mensagem de criação, se o convidado entrou junto com a competição |
| 11 | Usar `terse` nos dois bancos? | Sim. O do `email-service` também guarda destinatários. O custo é perder no log do servidor as linhas `DETAIL`, `HINT` e `CONTEXT` de todos os erros, não só as que têm e-mail |
| 12 | Como mostrar um retorno ou uma lista que não pode aparecer? | O retorno termina em `returned`, sem valor, e a lista mostra só a quantidade, como `+[5]`. A quantidade não expõe dado e diz se a busca trouxe resultado |
| 13 | Manter o nome da classe antes dos campos, como em `LinkRecord(id=2)`? | Sim. Dentro de outro objeto e nas listas, ele diz a que o `id` se refere |
