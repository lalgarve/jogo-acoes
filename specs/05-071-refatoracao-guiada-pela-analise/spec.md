# Spec: refatoração guiada pela análise

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

## Resumo

Aplica no `jogo-acoes` os achados marcados como **fazer** na análise da spec
[05-068](../05-068-analise-do-codigo-com-skills/spec.md). A análise é referência, não roteiro
obrigatório: um achado cuja mudança se mostre grande demais pode ser adiado, com motivo
registrado e Issue aberta.

## Motivação

Fechar o ciclo análise → mudança, com a rede de segurança das specs
[05-066](../05-066-processo-de-testes/spec.md) e [05-069](../05-069-ci-em-dois-niveis/spec.md)
(testes separados por categoria, PIT, cobertura de código novo).

## Cenários (comportamento esperado)

Refatoração não muda comportamento: os `.feature` existentes continuam verdes sem alteração. Um
achado que exija mudar comportamento sai desta spec e vira spec própria.

## Requisitos funcionais

1. **Uma task por achado "fazer"** de `app` e `config-server`, citando o identificador do
   `analise.md`.
2. **Achado adiado durante a refatoração** (mudança maior que o previsto): a sessão **para e
   pergunta** antes de adiar (constitution, "Nunca desviar de uma diretiva sem perguntar"); com
   o aval da Leila, o `analise.md` é atualizado com o motivo e vira Issue.
3. **Mudanças de teste adiadas pela spec [05-066](../05-066-processo-de-testes/spec.md)** que
   não são da CI (conversão dos testes existentes para given/when/then, Mockito trocado por
   dependência real, `ArchitectureTest` da `email-lambda`) entram aqui só se a análise as marcar
   como "fazer", como qualquer outro achado. Renomes e a separação no build ficam na spec
   [05-069](../05-069-ci-em-dois-niveis/spec.md).
4. **Achados do e-mail** ficam para o repositório do serviço de e-mail (spec
   [05-070](../05-070-repositorio-do-servico-de-email/spec.md)).

## Requisitos não-funcionais

- Suíte completa verde antes e depois de cada task; mutação do PIT não piora nas classes tocadas.
- Commits `refactor:` sem mudança de comportamento misturada.

## Fora de escopo

- Achados "adiar" e "não fazer".
- O código do e-mail.

## Decisões em aberto

1. **Limite de "grande demais"** para adiar (proposta: esforço G na análise, ou mais de um dia
   de trabalho na prática).
