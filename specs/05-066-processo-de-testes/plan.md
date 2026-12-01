# Plan: processo de testes

Traduz `spec.md` em decisões técnicas. Valida contra `memory/constitution.md`.

## Contexto técnico

- Maven multi-módulo; parent do Spring Boot gerencia a versão do surefire e do failsafe, mas
  nenhum `pom.xml` os configura. O JaCoCo (`app/pom.xml`, `email-service/pom.xml`) faz
  `prepare-agent`, `report` na fase `test` e `check` na fase `verify`.
- Cucumber roda por `RunCucumberTest` (`@Suite`) em `app` e `email-service`.
- Testes JPA usam `@AutoConfigureTestDatabase(replace = NONE)` contra o Postgres real.
- A regra "Testes exigem a infraestrutura de pé" continua valendo: a separação não cria
  nenhum teste que se pula sozinho; ela só deixa rodar a parte que não precisa de infra.

## Decisões de arquitetura

| Pergunta | Decisão | Status | Raciocínio |
|---|---|---|---|
| Arquivo próprio ou seção no `plan.md`? | Arquivo próprio `tests.md`, com template | resolvida (Leila, 2026-12-01) | Acompanhado como o `tasks.md`: linha riscada quando o teste fica verde |
| Identificação do teste | `Classe#método`, conferido por script | resolvida (Leila, 2026-12-01; script proposto na conversa) | Sem a conferência, um rename deixa a tabela errada sem ninguém ver |
| Status do teste | `planejado` → `vermelho` → `verde`, riscado no verde | resolvida (proposta aceita em 2026-12-01) | Riscar é binário; a fase vermelha precisa aparecer |
| Given/when/then | Comentários no código, verificados por check de Checkstyle | resolvida (Leila, 2026-12-01) | O check vive no repositório de skills (05-068) e é ligado na CI (05-067) |
| Separação unidade × integração | `*IT` + failsafe (spec, decisão 1) | em aberto | Ver `spec.md` |
| Onde ficam os testes JPA | failsafe (`*IT`), junto da integração | proposta | Precisam do Postgres; a CI de `development` os roda (05-067) |
| Cobertura | `jacoco:merge` (ou `report-aggregate`) dos dois `.exec` antes do `check` | proposta | O piso atual continua valendo sobre o total |

## Estrutura de módulos/pacotes

```
templates/tests-template.md
specs/NN-NNN-slug/tests.md                # a partir desta spec
scripts/check-tests-md.sh                 # confere Classe#método
pom.xml / <módulo>/pom.xml                # surefire (*Test) + failsafe (*IT) + JaCoCo merge
<módulo>/src/test/java/.../ArchitectureTest.java   # regra do sufixo IT
```

Esqueleto do `tests-template.md`:

| Requisito / caminho de erro | Categoria | Teste (`Classe#método` ou `.feature` + cenário) | Status |
|---|---|---|---|
| R1: <requisito do spec.md> | integração | `FooIT#bar` | planejado |

Seções: "Caminhos de erro previstos", "O que não será testado, e por quê".

## Riscos e trade-offs

- **Rename em massa** gera um diff grande e pode quebrar referências em specs antigas. Mitigação:
  commit só de rename (`refactor: rename infrastructure tests to *IT`), sem outra mudança.
- **`@SpringBootTest` disfarçado de unidade**: se uma classe precisar de infra e escapar da regra,
  `mvn test` falha com erro de conexão; isso é desejado e aparece na hora.
- **Banco compartilhado entre JPA e Cucumber** continua; a separação não piora nem resolve.
