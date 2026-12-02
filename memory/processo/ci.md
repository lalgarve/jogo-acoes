# CI deste projeto

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). Os princípios estão na constitution,
seção "CI e cobertura de testes".

## Custo

Não executar testes no merge que gerem cobrança por uso de API de inteligência artifical (Gemini).

## Java

- A suíte roda contra o perfil `docker` (Postgres e LocalStack de verdade), sem nenhum teste
  pulado por falta de infraestrutura.
- Piso de cobertura via JaCoCo (`mvn verify`).
- Cobertura comentada na PR a cada push via `madrapps/jacoco-report`.

## Python

- Os testes do script Python devem rodar com sucesso antes do merge. Testes dependentes da
  API do Gemini não são executados para diminuir custos. Não há cobertura de testes
  definida.
