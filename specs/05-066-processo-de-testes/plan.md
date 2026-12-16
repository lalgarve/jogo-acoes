# Plan: processo de testes

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Templates em `templates/`: `spec-template.md`, `plan-template.md`, `tasks-template.md`,
  `data-model-template.md`, `contracts-template.md`. Nenhum trata de testes; o
  `tasks-template.md` traz o critério de exceções como task no fim.
- A constitution está sendo enxugada (spec 05-065): o texto novo desta spec entra já no formato
  "princípio + porquê + link para o detalhe".

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Arquivo próprio ou seção no `plan.md`? | Arquivo próprio `tests.md`, com template | resolvida (Leila, 2026-12-01) | Acompanhado como o `tasks.md`: linha riscada quando o teste fica verde |
| Identificação do teste | `Classe#método` | resolvida (Leila, 2026-12-01) | Fácil de achar |
| Status do teste | `planejado` → `vermelho` → `verde`, riscado no verde | resolvida (proposta aceita em 2026-12-01) | Riscar é binário; a fase vermelha precisa aparecer |
| Given/when/then | Comentários no código; check de Checkstyle no repositório de skills | resolvida (Leila, 2026-12-01) | — |
| `tests.md` em spec sem código testável | Dispensado | resolvida (Leila, 2026-12-02) | Sem código testável não há o que planejar; esta spec, só de processo, não tem `tests.md` |
| Mudança de código nesta spec | Nenhuma; renomear, separar no build, regras e scripts só depois da análise da 05-068 | resolvida (Leila, 2026-12-02) | A análise detalhada decide o que muda, com o quadro inteiro |

## Estrutura

```
templates/tests-template.md        # novo
templates/plan-template.md         # aponta para o tests.md
templates/tasks-template.md        # aponta para o tests.md
specs/README.md                    # lista o tests.md
memory/constitution.md             # categorias, given/when/then, critério para mock
```

Esqueleto do `tests-template.md`:

| Requisito / caminho de erro | Categoria | Teste (`Classe#método` ou `.feature` + cenário) | Status |
|---|---|---|---|
| R1: <requisito do spec.md> | integração | `FooIntegrationTest#bar` | planejado |

Seções: "Caminhos de erro previstos", "O que não será testado, e por quê".

## Riscos e trade-offs

- **Referência `Classe#método` desatualizada** depois de um rename: sem o script de conferência
  (adiado para depois da 05-068), só a revisão pega. Aceito até lá.
- **Convenção sem verificação automática** até o check da 05-067 estar na CI.
