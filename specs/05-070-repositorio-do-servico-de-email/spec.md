# Spec: repositório próprio do serviço de e-mail

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

## Resumo

Move o `email-service` e a `email-lambda` para um repositório próprio. O `jogo-acoes` passa a
usar o serviço de e-mail só como imagem publicada e contrato versionado.

## Motivação

- O `email-service` já é um serviço independente: fala com o `app` só por HTTP e contrato
  (spec 05-034, "Fronteira entre módulos e serviços"), tem schema próprio (spec 05-032) e
  nenhuma dependência Java com o `app`.
- O serviço não é específico do jogo: pode servir outros projetos.
- Manter os dois no mesmo repositório faz toda PR do `app` passar pelo build e pela CI do e-mail.

## Cenários (comportamento esperado)

Nenhum comportamento muda. Os `.feature` do `email-service` vão com ele; os do `app` continuam
passando contra a imagem publicada.

## Requisitos funcionais

1. **Repositório novo** com `email-service` e `email-lambda`, preservando o histórico do git
   desses diretórios.
2. **Imagem publicada** do `email-service` (proposta: GHCR), com versão. O `docker-compose` e a
   CI do `jogo-acoes` usam a imagem com versão fixa, sem build local.
3. **Contrato `docs/openapi-email-service.yaml`** passa a ser do repositório novo. O `app` gera o
   cliente Feign a partir de uma versão fixa dele (decisão em aberto 2).
4. **Infraestrutura de cada lado:** o repositório novo tem o próprio `docker-compose`, a própria
   CI (a atual, replicada; os dois níveis da spec
   [05-071](../05-071-ci-em-dois-niveis/spec.md) chegam depois) e a própria
   constitution (a do repositório de skills, spec
   [05-067](../05-067-repositorio-de-skills/spec.md)).
5. **Nada do e-mail fica para trás no `jogo-acoes`:** módulos removidos do reator Maven, CI sem
   job do e-mail, README atualizado.
6. **Specs antigas do e-mail** ficam no `jogo-acoes` como histórico; o repositório novo aponta
   para elas.

## Requisitos não-funcionais

- A suíte do `app` e a black-box continuam verdes contra a imagem publicada.
- Pré-produção (constitution, "Status do sistema"): sem migração de dado, os schemas já são
  separados.

## Fora de escopo

- Refatorar o código do e-mail: já feito antes, na spec
  [05-069](../05-069-refatoracao-guiada-pela-analise/spec.md); esta spec move o código já
  refatorado, com os testes separados no build.
- Mudar o contrato.

## Decisões em aberto

1. **Nome do repositório.**
2. **Versionamento do contrato no `app`:** cópia fixada no `jogo-acoes`, download de um release,
   ou artefato Maven com o YAML.
3. **`config-server` e `config-repo`:** ficam no `jogo-acoes` servindo os dois, vão para um
   terceiro repositório, ou cada serviço tem o seu.
4. **Lib `api-key`** (`scripts/install-api-key-lib.sh`): continua via release do GitHub ou passa
   a vir do Maven Central (spec 05-062), e quem mantém o script.
5. **Black-box:** os testes que tocam o e-mail ficam no `jogo-acoes` (ponta a ponta) ou vão para
   o repositório novo.
6. **Scripts compartilhados** (`test-api-key.sh`, `check-localstack.sh`, `set-email-sender.sh`,
   overlay `blackbox`): de qual lado cada um fica.
