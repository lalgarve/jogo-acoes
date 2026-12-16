# Tests: <nome da feature>

Plano de testes da feature: cada requisito do `spec.md` e cada caminho de erro do `plan.md`
ligado ao teste que o prova. Escrito depois do `plan.md` e antes do `tasks.md`, e acompanhado até
todos os testes ficarem verdes.

Spec sem código testável (só documentação, processo ou CI) não tem `tests.md`: apagar este
arquivo e dizer isso no `tasks.md`.

## Testes planejados

| Requisito / caminho de erro | Categoria | Teste | Status |
|---|---|---|---|
| R1: <requisito do `spec.md`> | <unidade / persistência / integração / aceitação / black-box> | `<Classe>#<método>` | planejado |
| R2: <requisito do `spec.md`> | aceitação | `<arquivo>.feature`: "<nome do cenário>" | planejado |
| E1: <caminho de erro, da seção abaixo> | <categoria> | `<Classe>#<método>` | planejado |

- **Requisito / caminho de erro:** `R<n>` é o requisito funcional `n` do `spec.md`; `E<n>` é um
  item de "Caminhos de erro previstos". Um requisito pode ter mais de uma linha.
- **Categoria:** constitution, "Categorias de teste" (o que cada uma pode usar de
  infraestrutura). Teste com mock segue "Critério para mock"; a estrutura dentro do teste segue
  "Estrutura do teste: given/when/then".
- **Teste:** `Classe#método` para JUnit; arquivo `.feature` e nome do cenário para Cucumber e
  black-box.
- **Status:** `planejado` → `vermelho` → `verde`.
  - `vermelho`: o teste existe, roda e falha pelo motivo certo. O commit `test:` e a saída da
    falha ficam no `Registro` do `tasks.md` (constitution, "Fase vermelha: testes antes do
    código, com prova").
  - `verde`: o teste passa. A linha inteira é riscada (`~~...~~`) no mesmo commit.

## Caminhos de erro previstos

As classes de exceção e os ramos de erro previstos no `plan.md`, cada um com o teste que vai
exercitá-lo (constitution, "Critério de aceite: exceções e caminhos de erro exercitados por
teste").

| ID | Exceção ou ramo de erro | Onde nasce | Teste |
|---|---|---|---|
| E1 | <`FooException` quando ...> | `<Classe>#<método>` | `<Classe>#<método>` |

## O que não será testado, e por quê

Decidido antes da implementação. Um item por linha, com o motivo.

- <o que fica sem teste> — <por quê>
