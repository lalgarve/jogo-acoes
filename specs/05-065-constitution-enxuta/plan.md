# Plan: constitution enxuta

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- `memory/constitution.md`: 688 linhas, 24 seções (`origin/development`, 2026-12-01).
- `CLAUDE.md`: 141 linhas, sempre carregado pelo Claude Code; a constitution só é lida quando a
  sessão segue o link.
- Skills (spec 05-067) só são carregadas quando acionadas. Por isso **nenhuma obrigação pode
  existir só numa skill**: a obrigação fica na constitution, e a skill ensina a cumprir.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Duas estratégias (arquivos de detalhe e skills) ou uma só? | As duas, cada uma para um tipo de conteúdo: princípio na constitution, detalhe do projeto em arquivo, procedimento em skill | resolvida (Leila, 2026-12-01) | Detalhe e procedimento têm ciclos de vida diferentes; misturá-los foi o que inchou o arquivo |
| As skills nascem nesta spec? | Não. Esta spec só marca o destino; o texto fica nos arquivos de detalhe até a 05-067 | resolvida (Leila, 2026-12-01) | O repositório de skills ainda não existe; extrair antes deixaria o texto sem lugar |
| Onde mora o detalhe | `memory/processo/` | resolvida (Leila, 2026-12-02) | Junto da constitution, de onde o texto sai, sem misturar com o diário de `docs/context/`. O site não publica mais `docs/` automaticamente: a publicação é organizada à mão |
| Princípio × procedimento × detalhe | Critério e tabela da seção seguinte | resolvida (Leila, 2026-12-02) | A revisão consegue apontar a violação de um princípio; o resto é como fazer ou valor do projeto |
| Meta de tamanho | Cerca de 200 linhas | resolvida (proposta aceita em 2026-12-01) | Tamanho de leitura de uma sentada; é meta, não limite rígido |

## Critério: princípio × procedimento × detalhe

Decisão 2 da `spec.md`, resolvida pela Leila em 2026-12-02, aplicada seção a seção na tabela
seguinte:

- **Princípio (fica na constitution):** o que precisa ser verdade no fim, e por quê. Se for
  violado, a revisão consegue apontar a violação.
- **Procedimento (vira skill na 05-067):** como chegar lá, passo a passo: comandos, formatos,
  ordem das ações.
- **Detalhe (vai para os arquivos de detalhe):** os valores deste projeto: portas, nomes de
  serviço, sequência de `docker compose`.

Seções de fronteira:

| Seção | Princípio (constitution) | Procedimento (skill) |
|---|---|---|
| Fase vermelha | O teste falha numa asserção antes do código, e **a prova tem que existir**: commit `test:` antes do `feat:`/`fix:` e a saída da falha no `Registro` do `tasks.md` | Como rodar, que trecho da saída copiar, o formato `test: ... (spec NN-NNN)` |
| Critério de exceções | Toda exceção e todo ramo de erro têm teste; o que ficar sem teste é justificado no `plan.md` e avisado na PR | Como montar o inventário de exceções e ramos |
| Verificação manual | Comandos prontos para colar, com o resultado esperado de cada um | Como escrever o roteiro. A sequência de subida do ambiente é detalhe |
| Commits | Tipos, inglês, imperativo | Formato do corpo e detalhes do enforcement |
| Issues | Uma Issue-épico por spec, label `iteration-N` | Como criar e preencher a Issue |

Na "Fase vermelha", a prova fica como princípio: a exigência de que ela exista é verificável
na revisão; só a forma de produzi-la é procedimento.

## Destino proposto de cada seção

C = fica na constitution (resumida); D = detalhe vai para `memory/processo/`; S = procedimento
vira skill na 05-067 (até lá, fica em D).

| Seção atual | Destino | Arquivo / skill |
|---|---|---|
| Idioma | C | — |
| Status do sistema: pré-produção | C (resumida) | — |
| Nunca desviar de uma diretiva sem perguntar | C | — |
| Adoção do spec-kit | C (resumida) + D | `sdd.md` (história, tabela `iteracao-N` × `specs/`, granularidade) |
| Nunca começar a implementar sem pedido explícito | C | — |
| Baseline Java e upgrades de LTS | C (resumida) | — |
| Commits semânticos (formato, corpo, enforcement) | C (tipos, idioma) + S | skill `commit` |
| Branches e Pull Requests | C (resumida) + S | skill `abrir-pr` |
| Rastreamento de trabalho via Issues | C (resumida) + S + D | skill `issue-epico`; label `react` em `issues.md` |
| Documentação viva por fase/iteração | C | — |
| Documentação viva por feature (spec-kit) | C (resumida) + S | skill `nova-spec` |
| Onde a documentação mora | C (tabela curta) + D | `documentacao.md` (exemplo do site Hugo/Docsy) |
| Diagramas Mermaid | C (princípio) + S | skill `validar-mermaid` |
| Nomenclatura de ambientes | C (princípio) + D | `ambientes.md` (`docker`, `staging`, `production`, `config-repo`) |
| Banco de dados: um schema por serviço | C (princípio) + D | `banco-de-dados.md` |
| Fronteira entre módulos e serviços | C (princípio) + D | `servicos.md` |
| Testes: preferir real a fake | C | — |
| Fase vermelha | C (princípio) + S | skill `fase-vermelha` |
| Testes exigem a infraestrutura de pé | C (princípio) + D | `ambiente-de-teste.md` |
| Critério de aceite: exceções | C (princípio) + S | skill `inventario-excecoes` |
| Verificação manual: comandos prontos | C (princípio) + D + S | `ambiente-de-teste.md` (sequência de subida); skill `verificacao-manual` |
| Código de teste/dev nunca dentro da aplicação | C | — |
| Dados de teste: Object Mother + Test Data Builder | C | — |
| CI e cobertura de testes | C (princípio) + D | `ci.md` (Java, Python, JaCoCo, `madrapps/jacoco-report`) |

## Estrutura de arquivos

```
memory/constitution.md          # princípios, ~200 linhas, agnóstica
memory/processo/
  sdd.md
  documentacao.md
  ambientes.md
  ambiente-de-teste.md
  banco-de-dados.md
  servicos.md
  ci.md
  issues.md
  procedimentos.md              # texto dos procedimentos até a 05-067 virar skill
CLAUDE.md                       # só o já violado + mapa, com links
templates/*.md                  # citam a regra pelo nome
```

## Riscos e trade-offs

- **Regra que some na mudança.** Mitigação: tabela de rastreio no `tasks.md` (requisito 5) e
  revisão seção a seção pela Leila.
- **Link quebrado.** Muitas specs citam seções pelo título. Mitigação: busca por
  `constitution` em todo o repositório e checagem dos títulos citados (T007).
- **Menos contexto sempre carregado.** Com o `CLAUDE.md` menor, a sessão depende de seguir o
  link. Mitigação: manter no `CLAUDE.md` tudo o que já foi violado.
