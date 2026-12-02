# Plan: <nome da feature>

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

<stack, dependências relevantes, restrições do ambiente>

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| <ex.: qual algoritmo de hash usar?> | <ex.: Argon2id> | resolvida / em aberto | <por quê, alternativas consideradas> |

Decisões marcadas "em aberto" seguem a constitution, "Commits semânticos" (tipo `decision`),
atualizando esta tabela no mesmo commit.

## Estrutura de módulos/pacotes

<como o código desta feature se organiza dentro do projeto — ver a reorganização por
domínio/funcionalidade da Etapa 1 em `docs/context/iteracao-5.md`>

## Testes

O plano de testes fica no `tests.md` (template `tests-template.md`), escrito depois deste
arquivo e antes do `tasks.md`: cada requisito do `spec.md` e cada caminho de erro previsto aqui,
com o teste que o prova. Spec sem código testável não tem `tests.md`.

## Riscos e trade-offs

<o que pode dar errado, o que foi conscientemente deixado de fora>
