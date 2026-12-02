# Plan: repositório de skills

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Skills do Claude Code: uma pasta por skill com `SKILL.md` (frontmatter `name` e `description`;
  a `description` decide quando a skill é acionada). Um repositório pode ser um marketplace de
  plugins, instalado com `/plugin`.
- O `jogo-acoes` não tem nenhuma skill hoje; `.claude/settings.json` só tem `permissions.ask`
  para PR/Issue.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Repositório próprio ou pasta no `jogo-acoes`? | Repositório próprio | resolvida (Leila, 2026-12-01) | Serve a vários projetos |
| Idioma | Português principal, link no topo para o inglês | resolvida (Leila, 2026-12-01) | — |
| Nome das skills | Inglês (`open-pr`, `red-phase`...); só o conteúdo tem as duas línguas | resolvida (Leila, 2026-12-02) | O nome vira comando (`/<plugin>:<skill>`), e código é em inglês; nomes misturados não ficam padrão |
| Onde fica o check de given/when/then | Neste repositório | resolvida (Leila, 2026-12-01) | Ferramenta reutilizável, fora dos módulos de produção |
| Constitution agnóstica aqui | Sim | resolvida (Leila, 2026-12-01, aceitando a sugestão) | Fonte única para os projetos |
| Distribuição | Plugin/marketplace com versão | resolvida (Leila, 2026-12-01, aceitando a sugestão) | Cada projeto fixa a versão |
| Pares pt/en | Checagem na CI + mesma mudança no mesmo commit | resolvida (Leila, 2026-12-01, aceitando a sugestão) | Evita versões desencontradas |
| Nome e visibilidade do repositório | [`dev-process`](https://github.com/lalgarve/dev-process), público (criado em 2026-12-02) | resolvida (Leila, 2026-12-02) | Curto como prefixo das skills (`/dev-process:open-pr`); descreve o conteúdo inteiro (constitution, skills, check), sem amarrar a uma técnica. Público: funciona em sessões na nuvem sem dar acesso a cada uma, combina com a atribuição de fontes de licença aberta e com publicar o check no Maven Central |
| Publicação do check, nome do arquivo em inglês, constitution como skill ou arquivo, licença | Ver `spec.md` | em aberto | A licença depende das licenças das referências, na tabela abaixo |

## Análise das referências

| Repositório | Licença | Skill / trecho | Combina? | Decisão |
|---|---|---|---|---|
| ForceInjection/domain-driven-design-skills | <a conferir> | | | |
| rrezartprebreza/spring-boot-skills | <a conferir> | | | |
| AutomationPanda/gherkin-guidelines-for-ai | <a conferir> | `gherkin-guidelines.md` | | |
| addyosmani/agent-skills | <a conferir> | | | |

## Estrutura proposta

```
dev-process/
  .claude-plugin/marketplace.json
  constitution/constitution.md
  skills/<nome>/SKILL.md            # pt, com link para o en no topo
  skills/<nome>/SKILL.en.md          # en (nome a decidir)
  checkstyle-checks/                 # módulo Maven do check de given/when/then
  .github/workflows/ci.yml           # pares pt/en, build e testes do check
```

## Riscos e trade-offs

- **Skill não acionada** quando deveria: a obrigação continua na constitution, então o pior caso
  é a sessão seguir a regra sem o roteiro.
- **Licença incompatível** de alguma referência: descartar ou reescrever do zero, citando só a ideia.
- **Mais um repositório para manter.**
