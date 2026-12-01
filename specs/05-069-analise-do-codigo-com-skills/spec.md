# Spec: análise do código com as skills

**Status:** rascunho
**Issue:** —
**Iteração:** iteration-5

## Resumo

Analisa o código do `jogo-acoes` com as skills adotadas na spec
[05-068](../05-068-repositorio-de-skills/spec.md) (DDD, Spring Boot, Gherkin e as de processo) e
produz um documento de achados. Cada achado sai com severidade, esforço e decisão. O documento é
a referência da refatoração (spec [05-071](../05-071-refatoracao-guiada-pela-analise/spec.md)).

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
   O e-mail é analisado aqui, mas refatorado no repositório novo (spec
   [05-070](../05-070-repositorio-do-servico-de-email/spec.md)).
3. **Documento de achados** (`analise.md` nesta pasta). Cada achado tem:
   - identificador, módulo, local (`Classe` ou arquivo);
   - descrição e qual skill/critério o aponta;
   - severidade (alta / média / baixa);
   - esforço (P / M / G);
   - decisão: **fazer**, **adiar** ou **não fazer**, com o motivo.
4. **Decisão da Leila.** A sessão propõe a decisão; a Leila confirma. Achado "adiar" vira Issue
   na spec 05-071.

## Requisitos não-funcionais

- Cada achado é verificável: aponta o código, não uma impressão geral.
- Achado que contradiz uma regra da constitution é marcado como tal; mudar a regra é outra spec.

## Fora de escopo

- Mudar código (spec 05-071).
- Analisar `blackbox-tests/` em profundidade (só o necessário para os `.feature`).

## Decisões em aberto

1. **Onde fica o documento.** Proposta: `specs/05-069-.../analise.md`, fora da varredura do site.
   Alternativa: `docs/`, publicado como material da disciplina.
2. **Quais skills da 05-068 entram** (depende da análise das referências).
