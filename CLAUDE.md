# CLAUDE.md

Antes de qualquer commit, Issue ou PR, leia **[`memory/constitution.md`](memory/constitution.md)**:
é a fonte da verdade para processo e convenções. O detalhe deste projeto e os procedimentos passo
a passo ficam em [`memory/processo/`](memory/processo/). Este arquivo só lembra as regras que já
foram violadas na prática, com o caso que motivou cada uma.

## Idioma — a regra mais violada até agora

Código, commits, `.feature`, Issues e PRs (título e descrição) em **inglês**; documentação de
projeto (`README.md`, `docs/*.md`, `specs/**/*.md`) em **português**. Tabela completa:
constitution, "Idioma".

Já aconteceu duas vezes: PRs da Iteração 4/5 antes da PR #17, e de novo na Iteração 5 (Issues
#74–#78, PRs #77/#79/#80). O GitHub usa o título da PR como corpo do merge commit em `master`:
uma PR em português vaza pro histórico como um commit em português. Antes de criar ou editar
Issue/PR, ou de `git commit`, escrever o texto já em inglês, não "traduzir depois".

## Nunca começar a implementar sem pedido explícito

Já aconteceu: uma sessão discutindo o desenho de uma correção, corrigida no meio da conversa,
julgou a solução simples e começou a implementar sem ninguém ter pedido. Só implementar quando
pedirem explicitamente ("pode implementar", "começa a implementação"). Regra: constitution,
"Nunca começar a implementar sem pedido explícito".

## Pergunta, relato ou pedido de comando não autorizam mudar arquivo

Já aconteceu duas vezes no mesmo dia (2026-12-17, spec 05-068). Na segunda, a Leila relatou um
problema conhecido (o `api-key` some do cache do build a cada 48 h) e pediu o comando para baixar
de novo. A sessão mudou a decisão da spec 05-062 e um achado do `analise.md`, e fez commit e push
antes de a confirmação chegar (`d655aca`, desfeito em `fb2406c`). Regra: quando a Leila relatar
um problema, fizer uma pergunta ou pedir um comando, responder com a informação ou o comando, e
só. Mudar arquivo só com pedido explícito ("registra", "pode mudar"). Uma resposta ambígua não é
confirmação: perguntar de novo e esperar antes de gravar.

## Nunca desviar de uma diretiva sem perguntar

Já aconteceu (specs 05-057 a 05-060, 2026-11-07): a sessão concluiu que a fase vermelha não dava
para rodar, seguiu sem ela e só anotou o desvio no `Registro` depois. O obstáculo nem era real.
Parar antes de desviar, mostrar o obstáculo e perguntar. Regras: constitution, "Nunca desviar de
uma diretiva sem perguntar" e "Fase vermelha: testes antes do código, com prova" (commit `test:`
antes do código, saída da falha no `Registro`).

## Nunca abrir PR sem pedido explícito

Já aconteceu: depois que a [PR #145](https://github.com/lalgarve/jogo-acoes/pull/145) foi
mesclada sem um commit que tinha ficado para trás, a sessão abriu sozinha a
[PR #146](https://github.com/lalgarve/jogo-acoes/pull/146), prematura. O fluxo padrão é
**commit e push no branch**; PR só quando pedirem ("abre a PR"). Recuperar algo que ficou fora de
um merge não é pedido de PR nova. O mesmo vale para editar, mesclar ou fechar PR e editar Issue.
Exceção: a Issue-épico de cada spec é criada e fechada sem depender de pedido.

`.claude/settings.json` põe as ferramentas de PR/Issue em `permissions.ask`. Não remover essas
regras para "destravar" uma sessão.

## Código de teste/dev nunca dentro da aplicação

Já aconteceu em `email-lambda/` (`EmailQueuePoller`, Issue #87) e em `app/` (pacote `blackbox/`,
[Issue #84](https://github.com/lalgarve/jogo-acoes/issues/84), specs 05-023/05-026); os dois já
foram corrigidos. Regra: constitution, "Código de teste/dev nunca dentro da aplicação".

## Rodar a aplicação numa sessão de nuvem

Numa sessão do Claude Code na nuvem, `docker compose up` e `scripts/docker-up.sh` não funcionam
(os containers da rede do Compose não alcançam o proxy da sessão). Usar `./scripts/cloud-up.sh`,
depois `./scripts/cloud-blackbox-tests.sh`, e `./scripts/cloud-down.sh` no fim (spec 05-052;
detalhes no `README.md`, "Numa sessão do Claude Code na nuvem"). Não tentar expor o proxy aos
containers com um relay: a segurança do ambiente bloqueia, com razão.

## Onde procurar o quê

Simulação de investimentos em bolsa por competição; back-end Java/Spring Boot, multi-módulo Maven.

| Módulo | Papel |
|---|---|
| `app/` | API principal (Spring Boot) |
| `email-lambda/` | Consumidor da fila de e-mail (AWS Lambda / Quarkus) |
| `blackbox-tests/` | Testes de caixa-preta em Python (`behave` + `pytest`), fora do reator Maven |

- **Princípios de processo** → `memory/constitution.md`.
- **Detalhe deste projeto e procedimentos** → `memory/processo/` (ambientes, banco, serviços,
  CI, Issues, procedimentos).
- **Requisito + decisão técnica de uma feature** → `specs/NN-NNN-slug/`
  (`spec.md`/`plan.md`/`tasks.md`).
- **Diário de sessão/iteração** → `docs/context/iteracao-N.md`.
- **Contrato de API** → `docs/openapi.yaml` (contract-first).
- **`docs/disciplina/CLAUDE.md`** → decisões escopadas só a `docs/disciplina/`.
