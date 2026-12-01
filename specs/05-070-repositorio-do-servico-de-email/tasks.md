# Tasks: repositório próprio do serviço de e-mail

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Nenhuma task começa sem pedido explícito. Criar o repositório é pedido da Leila, não da sessão.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| T001 | Resolver as decisões em aberto da `spec.md` num commit `decision:` | — | | — |
| T002 | Criar o repositório (pela Leila) com o histórico dos diretórios do e-mail | T001 | | — |
| T003 | No repositório novo: reator Maven, `docker-compose`, CI nos dois níveis, constitution | T002 | | — |
| T004 | Publicar a imagem do `email-service` e o contrato com versão | T003 | | — |
| T005 | No `jogo-acoes`: `docker-compose` e CI usando a imagem fixada; cliente Feign do contrato fixado | T004 | | — |
| T006 | No `jogo-acoes`: remover `email-service` e `email-lambda` do reator, da CI e do README | T005 | | — |
| T007 | Conferir: suíte do `app` e black-box verdes contra a imagem; registrar abaixo | T006 | | — |

## Registro

<comandos rodados e resultados>
