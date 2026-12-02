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

Fechar o ciclo análise → mudança. A rede de segurança é a suíte atual (unidade, integração,
Cucumber e black-box) com o piso de cobertura do JaCoCo. A CI em dois níveis, com PIT e
cobertura de código novo, vem depois, já sobre o código refatorado (spec
[05-071](../05-071-ci-em-dois-niveis/spec.md)).

## Cenários (comportamento esperado)

Refatoração não muda comportamento: os `.feature` existentes continuam verdes sem alteração. Um
achado que exija mudar comportamento sai desta spec e vira spec própria.

## Requisitos funcionais

1. **Uma task por achado "fazer"** de `app` e `config-server`, citando o identificador do
   `analise.md`.
2. **Achado adiado durante a refatoração** (mudança maior que o previsto): a sessão **para e
   pergunta** antes de adiar (constitution, "Nunca desviar de uma diretiva sem perguntar"); com
   o aval da Leila, o `analise.md` é atualizado com o motivo e vira Issue.
3. **Testes separados no build**, pré-requisito da CI em dois níveis (spec [05-071](../05-071-ci-em-dois-niveis/spec.md)), conforme o que a
   análise da 05-068 marcar como "fazer" (adiados pela spec
   [05-066](../05-066-processo-de-testes/spec.md)):
   - renomear as classes de teste fora da convenção, em commit só de rename;
   - unidade no surefire (`mvn test`, sem infraestrutura) e o resto no failsafe (`*IT`), ou a
     alternativa aprovada na análise, com o JaCoCo juntando as execuções;
   - regra ArchUnit sobre nome ou categoria de teste;
   - script que confere as referências `Classe#método` dos `tests.md` (`check-tests-md.sh`).

   O número de testes executados por `mvn verify` e a cobertura não diminuem com a separação
   (antes e depois no `Registro`).
4. **Demais mudanças de teste adiadas pela spec 05-066** (conversão dos testes existentes para
   given/when/then, Mockito trocado por dependência real) entram aqui só se a análise as marcar
   como "fazer", como qualquer outro achado.
5. **Achados do e-mail** ficam para o repositório do serviço de e-mail (spec
   [05-069](../05-069-repositorio-do-servico-de-email/spec.md)).

## Requisitos não-funcionais

- Suíte completa verde antes e depois de cada task; cobertura do JaCoCo não cai.
- Commits `refactor:` sem mudança de comportamento misturada.

## Fora de escopo

- Achados "adiar" e "não fazer".
- O código do e-mail.

## Decisões em aberto

1. **Limite de "grande demais"** para adiar (proposta: esforço G na análise, ou mais de um dia
   de trabalho na prática).
