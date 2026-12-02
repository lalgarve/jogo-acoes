# Spec: CI em dois níveis e verification loop

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

## Resumo

Última da sequência: vem depois da refatoração (spec
[05-069](../05-069-refatoracao-guiada-pela-analise/spec.md)), que já deixa os testes separados no
build, e monta a CI sobre o código já refatorado (decisão da Leila, 2026-12-02).

A CI passa a ter dois níveis. PRs para `development` rodam a verificação rápida: unidade em
todos os módulos, e JPA e integração só dos módulos tocados, com cobertura de código novo pelo
diff-cover. PRs para `master` rodam a verificação completa: todos os testes, black-box, PIT e
análise estática. O verification loop é a versão local das mesmas camadas, rodada ao fim de cada
task até tudo passar.

## Motivação

- Hoje há um único workflow (`.github/workflows/ci.yml`) que sobe toda a infraestrutura e roda
  `mvn verify` de `app`, `email-service`, `config-server` e `email-lambda`, para qualquer PR.
- A suíte black-box (`blackbox-tests/`, Python) não roda na CI.
- Não há teste de mutação nem análise estática.
- O piso de cobertura é global por módulo; código novo sem teste passa se a média do módulo
  continuar acima do piso.
- Não existe um roteiro fixo de verificação ao fim de uma task: cada sessão decide o que rodar.

## Cenários (comportamento esperado)

Mudança de CI e de processo; não há `.feature`.

## Requisitos funcionais

1. **Pipeline de `development`** (PR com base `development`):
   - compilação e `mvn test` (unidade, Mockito, ArchUnit) em todos os módulos;
   - JPA e integração (`*IT`, separados na spec 05-069) **só dos módulos tocados** pelo PR, com a infraestrutura que cada um precisa;
   - cobertura de código novo pelo `diff-cover` sobre o XML do JaCoCo, com piso próprio;
   - comentário de cobertura na PR, como hoje.
2. **Pipeline de `master`** (PR com base `master`):
   - todos os testes de todos os módulos;
   - suíte black-box (`behave` + `pytest`);
   - PIT com `withHistory`, sobre os testes de unidade;
   - Checkstyle, incluindo o check de given/when/then vindo do repositório de skills (spec
     [05-067](../05-067-repositorio-de-skills/spec.md));
   - `diff-cover`, como em `development`.
3. **Branch protection.** `development` e `master` já são protegidos; os checks obrigatórios de
   cada um passam a ser os nomes dos jobs novos.
4. **Verification loop**, em camadas, da mais barata para a mais cara:
   1. compilação + `mvn test` do módulo tocado;
   2. `*IT` do módulo tocado, com a infraestrutura de pé;
   3. conferência contra o plano: `check-tests-md.sh` (spec 05-069, se aprovado na análise),
      cada linha do `tests.md` verde, constitution respeitada (idioma, commit `test:` antes do `feat:`/`fix:`);
   4. autorrevisão do diff (`/code-review`);
   5. verificação manual, quando a spec tiver.

   Se a mesma falha se repetir duas vezes, a sessão **para e pergunta**, em vez de contornar
   (constitution, "Nunca desviar de uma diretiva sem perguntar"). O resultado de cada camada vai
   para o `Registro` do `tasks.md`.
5. **Script único** (`scripts/verify.sh` ou equivalente) com as camadas 1 a 3, usado pela sessão
   e pelas pipelines, para o loop e a CI não divergirem. A skill que guia o loop também é
   escrita nesta spec, no repositório de skills (spec
   [05-067](../05-067-repositorio-de-skills/spec.md)), em português e inglês, e chama esse
   script.

## Requisitos não-funcionais

- A pipeline de `development` de um PR que só toca documentação não sobe infraestrutura.
- A pipeline de `development` de um PR que toca um único módulo termina em tempo visivelmente
  menor que a CI atual (tempo antes e depois no `Registro`).
- O histórico do PIT sobrevive entre execuções (cache do GitHub Actions).

## Fora de escopo

- A CI do repositório do e-mail: adota o mesmo modelo, com spec no próprio repositório.
- O `tests.md` e as convenções de teste (spec 05-066).
- Renomes, separação de unidade e integração no build e demais mudanças de teste (refatoração,
  spec 05-069).
- O código do check de given/when/then (spec 05-067). Até ele existir, o Checkstyle roda só com
  as regras padrão escolhidas.
- Deploy.

## Decisões em aberto

1. **Piso do `diff-cover`** (proposta: 80% das linhas novas).
2. **Piso de mutação do PIT** e se ele quebra o build ou só reporta no começo (proposta: só
   reportar nas primeiras semanas).
3. **Regras padrão do Checkstyle** (Google, Sun ou um conjunto mínimo próprio) e se começa como
   aviso (proposta: conjunto mínimo, como aviso, virando erro depois).
4. **Dependência de serviço no "módulo tocado".** Depois da spec 05-070, os `*IT` do `app`
   precisam do `email-service` como imagem publicada. Proposta: o job do `app` sobe a imagem
   com versão fixa.
5. **Onde o histórico do PIT fica guardado** (cache do Actions por branch, ou artefato).
