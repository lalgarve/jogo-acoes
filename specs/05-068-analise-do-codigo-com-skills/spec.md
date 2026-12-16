# Spec: análise do código com as skills

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

## Resumo

Analisa o código do `jogo-acoes` com as skills que a spec
[05-067](../05-067-repositorio-de-skills/spec.md) marcou para esta análise:
- do `agent-skills`: revisão de código, segurança e simplificação;
- as de Spring Boot do `spring-boot-skills`;
- a `testing-pyramid`, como critério;
- a `gherkin` do `dev-process`.

O resultado é um documento de achados, com uma análise detalhada das classes de teste. Cada
achado sai com severidade, esforço e decisão. O documento é a referência da refatoração (spec [05-069](../05-069-refatoracao-guiada-pela-analise/spec.md)).

## Motivação

O código cresceu ao longo de cinco iterações, com regras acrescentadas spec a spec (camadas,
ciclos, isolamento de repositories, fronteira entre serviços). Falta uma leitura de conjunto,
com critérios explícitos, que diga o que vale mudar e o que não vale.

## Cenários (comportamento esperado)

Só análise; nenhum código muda. Não há `.feature`.

## Requisitos funcionais

1. **Critérios definidos antes da análise**, no `plan.md`: quais skills, quais módulos, quais
   perguntas cada skill responde.
2. **Escopo:** `app`, `email-service`, `email-lambda`, `config-server`, os `.feature` e os testes.
   O e-mail é analisado e refatorado (spec
   [05-069](../05-069-refatoracao-guiada-pela-analise/spec.md)) antes de ir para o repositório
   próprio (spec [05-070](../05-070-repositorio-do-servico-de-email/spec.md)).
3. **Documento de achados** (`analise.md` nesta pasta). Cada achado tem:
   - identificador, módulo, local (`Classe` ou arquivo);
   - descrição e qual skill/critério o aponta;
   - severidade (alta / média / baixa);
   - esforço (P / M / G);
   - decisão: **fazer**, **adiar** ou **não fazer**, com o motivo.
4. **Análise detalhada dos testes**, partindo do levantamento preliminar da spec
   [05-066](../05-066-processo-de-testes/spec.md) (seção "Motivação"). Esse levantamento é de
   2026-12-01 e serve só de ponto de partida: a contagem é refeita no começo da análise. Classe
   por classe:
   categoria real (o que ela usa de infraestrutura, não o que a anotação sugere), se o nome
   bate com a categoria, uso de mock diante do critério da 05-066, e estrutura given/when/then.
   Avalia também os pontos que a 05-066 deixou para depois:
   - renomear as classes fora da convenção;
   - separar unidade de integração no build (surefire/failsafe, `*IT`, JaCoCo juntando
     execuções), ou alternativa (`@Tag`);
   - regra ArchUnit sobre nome ou categoria de teste, incluindo o caso de teste sem anotação
     que usa infraestrutura (`DnsMailDomainLookupTest`);
   - script que confere as referências `Classe#método` dos `tests.md`;
   - conversão dos testes existentes para given/when/then;
   - `ArchitectureTest` da `email-lambda` como `@QuarkusTest`.
5. **Decisão da Leila.** A sessão propõe a decisão; a Leila confirma. Achado "adiar" vira Issue
   na spec 05-069.

## Requisitos não-funcionais

- Cada achado é verificável: aponta o código, não uma impressão geral.
- Achado que contradiz uma regra da constitution é marcado como tal; mudar a regra é outra spec.

## Fora de escopo

- Mudar código (spec 05-069).
- Analisar `blackbox-tests/` em profundidade (só o necessário para os `.feature`).

## Decisões em aberto

1. **Onde fica o documento.** Proposta: `specs/05-068-.../analise.md`, junto da spec.
   Alternativa: `docs/`, como material que pode ser publicado (por exemplo, para a disciplina).
   A publicação é organizada à mão, então o lugar não decide o que é publicado.
2. **Quais skills da 05-067 entram** (depende da análise das referências).
