# Spec: constitution enxuta

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

## Resumo

Reduz `memory/constitution.md` aos princípios (o quê e por quê). O detalhe específico deste
projeto sai para arquivos de detalhe (proposta: `memory/processo/*.md`), e os procedimentos
passo a passo ficam marcados para virar skills na spec [05-067](../05-067-repositorio-de-skills/spec.md). O `CLAUDE.md` deixa de
repetir o texto da constitution.

## Motivação

A constitution tem 688 linhas e 24 seções (conferido em 2026-12-01 em `origin/development`).
Ela se apresenta como "agnóstica de projeto", mas mistura três tipos de conteúdo:

| Tipo | Exemplos |
|---|---|
| Princípio | "Preferir real a fake", "Fase vermelha", "Nunca começar a implementar sem pedido explícito" |
| Detalhe deste projeto | Sequência de `docker compose` com `test-api-key.sh`, schemas, nomes de ambientes, ferramentas da CI |
| Procedimento passo a passo | Formato e corpo do commit, como abrir Issue-épico, como montar a verificação manual |

As maiores seções são justamente detalhe ou procedimento:

| Seção | Linhas |
|---|---|
| Commits semânticos | 79 |
| Fronteira entre módulos e serviços | 51 |
| Onde a documentação mora | 41 |
| Banco de dados: um schema por serviço | 37 |
| Verificação manual: comandos prontos para copiar | 36 |
| Adoção do spec-kit | 36 |
| Rastreamento de trabalho via Issues | 35 |
| Nomenclatura de ambientes | 35 |
| CI e cobertura de testes | 34 |

Além disso, o `CLAUDE.md` (141 linhas) repete trechos inteiros da constitution, e o
`templates/tasks-template.md` copia regras dentro da tabela. Texto repetido em três lugares
desatualiza em três lugares.

## Cenários (comportamento esperado)

Mudança só de documentação de processo; não há `.feature`.

## Requisitos funcionais

1. **Constitution com só princípios.** Cada seção que fica tem o princípio, o porquê em uma ou
   duas frases e um link para o detalhe. Meta: **até cerca de 200 linhas**.
2. **Princípio separado do exemplo.** Os trechos "Exemplo usado neste projeto" saem da
   constitution. A constitution que sobra é agnóstica de verdade e pode ir para o repositório de
   skills (spec 05-067) sem edição.
3. **Detalhe do projeto em arquivos de detalhe.** Um arquivo por tema (ex.: `ambiente-de-teste.md`,
   `banco-de-dados.md`, `servicos.md`, `ci.md`, `documentacao.md`), em português, num diretório
   que o site não publica (decisão em aberto 1).
4. **Procedimentos marcados para virar skill.** Cada procedimento passo a passo é listado no
   `plan.md` com o nome da skill que vai recebê-lo. Até a 05-067 entregar a skill, o texto do
   procedimento fica nos arquivos de detalhe, para nada se perder no meio do caminho.
5. **Nenhuma regra perdida.** Uma tabela no `tasks.md` liga cada seção atual ao seu destino
   (constitution, arquivo de detalhe, skill futura ou removida com motivo). Uma regra só
   some se a Leila aprovar a remoção.
6. **`CLAUDE.md` sem repetição.** Fica só com o que já foi violado na prática (idioma, nunca
   implementar sem pedido, nunca abrir PR sem pedido), em poucas linhas cada, com link para a
   seção da constitution, e com o mapa "onde procurar o quê".
7. **Templates citam a regra pelo nome.** `templates/*.md` deixam de copiar o texto das regras.

## Requisitos não-funcionais

- Todo link interno que apontava para uma seção da constitution continua funcionando (specs,
  templates, `CLAUDE.md`, `docs/context/iteracao-5.md`, `README.md`). Seções renomeadas ou
  movidas têm os links atualizados no mesmo commit.
- O conteúdo das regras não muda nesta spec: só o lugar e a forma. Mudança de regra é outra spec.

## Fora de escopo

- Criar as skills e o repositório delas (spec 05-067).
- Regras novas de teste e de CI (specs 05-066 e 05-071).
- Reescrever `docs/context/iteracao-2.md` a `iteracao-5.md`.

## Decisões em aberto

1. **Local dos arquivos de detalhe.** O site varre `docs/` e publica todo `.md`, pulando só
   diretórios `uml`, `backlog` e `context`. Opções: (a) `docs/context/processo/`, que já é
   pulado; (b) `memory/processo/`, ao lado da constitution, fora de `docs/`; (c) manter
   `docs/processo/` e acrescentar a regra de exclusão no site. Proposta: (b).
2. **O que é "procedimento" e o que é "princípio"** em seções de fronteira, como "Fase vermelha"
   (o princípio fica; a prova com commit `test:` e saída no `Registro` é procedimento?).
   Proposta no `plan.md`, seção "Critério: princípio × procedimento × detalhe", para a Leila
   confirmar seção a seção.
