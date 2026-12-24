# Spec: limites de entrada

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

Os números marcados **(proposta)** ainda não foram confirmados pela Leila. Estão reunidos em
"Decisões em aberto".

## Resumo

O `app` passa a ter limite de quantidade e de tamanho para tudo o que recebe: itens numa lista,
convidados numa competição privada, tamanho dos campos e do corpo da requisição. Quem passa do
limite recebe um erro claro, e nada é gravado. As linhas do log DEBUG também ganham um tamanho
máximo.

## Motivação

Pedido da Leila em 2026-12-24, com o exemplo de cadastrar 1 milhão de e-mails numa competição
privada. Hoje isso passa pela entrada do sistema (conferido pela leitura do código em `95413d2`,
sem rodar um teste com uma lista grande):

- **Contrato:** `CompetitionCreateRequest.emails`, `invitePlayers` e `resendPlayerInviteEmails`
  não têm `maxItems` em `docs/openapi.yaml`. O projeto não configura um limite para o corpo, e o
  `maxPostSize` do Tomcat [só vale para formulários](https://tomcat.apache.org/tomcat-11.0-doc/config/http.html),
  não para JSON.
- **Banco:** `CompetitionService.create` faz uma consulta e duas gravações por e-mail, numa
  transação só. O risco é faltar memória e perder tudo.
- **Log:** `LogFormatter` corta uma coleção só quando ela é o próprio argumento ou retorno. A lista
  que vem dentro do corpo da requisição sai inteira, numa linha.
- **Envio:** `decideInviteEmailTiming`, `invitePlayers` e `resendInviteEmails` fazem uma chamada ao
  `email-service` por convidado, também numa transação só. Nos logs da CI, cada chamada levou de 13
  a 35 ms: 1 milhão de convites levaria horas.

A análise da spec [05-068](../05-068-analise-do-codigo-com-skills/analise.md) não tem achado sobre
quantidade. Dois achados com decisão confirmada tratam da mesma validação e entram aqui:

- **APP-010:** o contrato não repete os limites do banco, e um campo grande demais vira `500`.
- **APP-011:** exceção sem tratamento vira `500` fora do formato `Error`.

## Cenários (comportamento esperado)

Cenários novos, a escrever nos `.feature` depois da aprovação desta spec e antes do código
(Gherkin em inglês, constitution, "Idioma"). O número do limite não aparece no cenário: fica no
contrato e nos testes de integração.

Em `app/src/test/resources/features/create_competition.feature`:

```gherkin
Scenario: Administrator tries to create a private competition with too many e-mails
  Given they choose the private competition option
  When they submit an e-mail list longer than the allowed limit
  Then the system rejects the competition and shows the allowed limit
  And no competition is created
```

Em `app/src/test/resources/features/manage_competition_players.feature`:

```gherkin
Scenario: Administrator invites more players than the competition can still take
  Given a private competition is one player short of the allowed limit
  When the administrator invites two new players
  Then the system rejects the invite and shows the allowed limit
  And no player is added to the competition
  And no invite e-mail is sent
```

Os demais limites (campos, corpo, reenvio, log) são cobertos por testes de integração e de unidade,
a planejar no `tests.md`.

## Requisitos funcionais

### Quantidade

1. **Lista por pedido.** Cada lista recebida aceita no máximo **500 itens (proposta)**:
   - `emails`, na criação de competição privada;
   - `emails`, em `invitePlayers`;
   - `participationIds`, em `resendPlayerInviteEmails`.
2. **Convidados por competição.** Uma competição privada tem no máximo **500 participações
   (proposta)**, somando todos os status. Uma participação removida deixa de contar. O limite vale
   para a criação e para `invitePlayers`, e também quando dois convites chegam ao mesmo tempo.
3. **Tudo ou nada.** Um pedido acima do limite responde `400` com corpo `Error`. A mensagem diz o
   limite. Nada é gravado, e nenhum e-mail sai, nem para os primeiros da lista.

### Tamanho

4. **Corpo da requisição.** O `app` recusa um corpo maior que **1 MB (proposta)** com `413` e corpo
   `Error`, sem ler o resto. Vale com ou sem `Content-Length` e para todas as rotas, inclusive as
   públicas. Uma lista de 500 e-mails de 255 caracteres ocupa cerca de 130 KB, então cabe com folga.
5. **Campos (APP-010).** O contrato passa a declarar os limites que o banco já tem, e passar deles
   responde `400` em vez de `500`:

   | Campo | Limite | Origem |
   |---|---|---|
   | Nome da competição e nome do jogador | 255 caracteres | `VARCHAR(255)` |
   | E-mails, sozinhos ou em lista | 255 caracteres | `VARCHAR(255)` |
   | `buyFee` e `sellFee` | de 0 a 999,99 | `NUMERIC(5, 2)` |

6. **Campos sem limite no banco.** `returnTo` e `captchaToken` também ganham um tamanho máximo:
   **2.048 e 4.096 caracteres (proposta)**. As duas rotas que os recebem são públicas. Um `returnTo`
   maior responde `400`; um `returnTo` inválido por outro motivo continua ignorado, como hoje
   (spec 05-005).

### Respostas de erro

7. **Mensagem certa.** Hoje `ApiExceptionHandler.handleValidation` responde "Invalid e-mail" para
   qualquer erro num campo cujo nome começa com `email`. Uma lista `emails` longa demais precisa
   responder com o limite, e não com essa mensagem.
8. **Formato único (APP-011).** Estes casos passam a responder com corpo `Error`:
   - JSON malformado: `400`;
   - método errado: `405`;
   - completar o cadastro com um link que não é de cadastro: `400`, como link inválido;
   - exceção não prevista: `500`, com uma mensagem genérica que não expõe o detalhe interno.
9. **Contrato.** `docs/openapi.yaml` documenta os limites e as respostas `400` e `413` novas, antes
   do código.

### Log

10. **Linha limitada.** O texto que `LogFormatter` produz para os argumentos ou para o retorno tem
    no máximo **2.000 caracteres (proposta)**. O que passa é cortado, com uma marca que diz quantos
    caracteres faltam.
11. **Listas internas.** A regra da spec 05-011 (primeiro item seguido de `+[N]`) passa a valer
    também para listas dentro de um objeto. Isso muda um requisito não funcional daquela spec, que
    só cortava o nível de cima.
12. **O corte não expõe dado.** As regras do APP-004 continuam valendo depois do corte: campos
    sensíveis omitidos e domínio do e-mail escondido.

## Requisitos não-funcionais

- Os limites de quantidade e de campo são iguais em todos os ambientes: fazem parte do contrato.
- Cada limite é testado no valor exato, que passa, e no primeiro valor acima, que é recusado.
- Um corpo grande demais é recusado sem ser carregado inteiro na memória.
- O sistema está em pré-produção: não há migração de competições que já passem do limite.

## Fora de escopo

- **Envio dentro da transação (APP-012).** O limite reduz o problema, mas não o resolve: 500
  convites a 13 a 35 ms cada seguram a transação por cerca de 7 a 18 segundos, e uma falha no meio
  ainda deixa envio parcial. O APP-012 já tem decisão de spec própria.
- **Frequência de pedidos (APP-009).** Adiado, na
  [Issue #226](https://github.com/lalgarve/jogo-acoes/issues/226). Os limites daqui valem por
  pedido e por competição, não por minuto.
- **Paginação das listagens (APP-026).** Tem spec própria.
- **E-mail repetido na mesma competição.** É a spec
  [05-057](../05-057-participacao-sem-duplicata/spec.md), que altera os mesmos métodos: as duas não
  devem ser implementadas ao mesmo tempo.
- **Jogadores numa competição pública.** Entram um a um, por pedido próprio, e não por lista.
- **Quais dados pessoais o log mostra.** O APP-004 já decidiu, e o LBD-001 trata da `email-lambda`.
  Esta spec só trata do tamanho. O texto das exceções e o `stack trace`, que não passam pelo
  `LogFormatter`, também ficam fora.
- **Limites da conta do SES e da fila.** São da Iteração 6 (`docs/roadmap.md`).

## Decisões em aberto

| # | Pergunta | Recomendação |
|---|---|---|
| 1 | Quantos convidados, no máximo, por competição privada? | 500. É um palpite: o maior cenário dos dados de teste tem 200 jogadores (spec 05-018) |
| 2 | Quantos itens por lista em cada pedido? | 500, igual ao limite da competição, para criar tudo num pedido só |
| 3 | Qual o tamanho máximo do corpo? | 1 MB |
| 4 | Qual o tamanho máximo do texto no log? | 2.000 caracteres. Uma página de busca de jogadores passa disso e sairia cortada |
| 5 | Qual o tamanho máximo de `returnTo` e `captchaToken`? | 2.048 e 4.096 caracteres. No `plan.md`, conferir o tamanho real de um token do ALTCHA |
| 6 | O número de competições por administrador entra na spec? | Não. Só administradores criam competições, e nenhum caso real mostrou a necessidade. Se entrar, falta decidir se as encerradas contam |
| 7 | O `email-service` entra na spec? | Não. Ele também não configura limite de corpo, mas a 05-064 já trata dos erros dele. O EMS-006, confirmado para ser feito junto com o APP-011 e depois da 05-064, ficaria para uma task própria depois das duas |
