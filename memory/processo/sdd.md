# SDD neste projeto

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). O princípio está na constitution,
seções "Adoção do spec-kit" e "Documentação viva por feature".

## Origem da constitution

A constitution foi pensada para ser copiada como ponto de partida para outro repositório sem
precisar reexplicar o processo do zero — foi, aliás, o que aconteceu no sentido inverso:
[`template-java`](https://github.com/lalgarve/template-java) (antes `deployo-template-java`)
consolidou a versão anterior da constitution (antes em `docs/context/desenvolvimento.md`) com a
de `api-key` (antes `deployo-api-key`) num template reutilizável, e esta versão migra
`jogo-acoes` para a localização e nomenclatura que esse template já usa — `memory/constitution.md`, vocabulário
do Spec-Driven Development (SDD): o conjunto de princípios que toda `spec.md`/`plan.md` deve
respeitar.

**Nota histórica:** até a Iteração 5, a constitution vivia em `docs/context/desenvolvimento.md`.
O conteúdo não mudou por causa da mudança de local — a partir de então passou a incluir as
seções novas da Iteração 5. O arquivo antigo foi removido (não deixado como redirecionamento)
e os links que apontavam pra ele em documentos de iteração anteriores foram atualizados para
apontar pra cá; ver `docs/context/iteracao-5.md` para o registro dessa decisão.

## Spec-kit ao lado dos documentos de iteração

O processo já seguido no projeto desde a Iteração 1 (specs em `.feature` antes do código,
decisões técnicas registradas em `docs/context/iteracao-N.md` antes de implementar, DER antes
das entidades) já era, na essência, SDD — só não usava a nomenclatura/estrutura de arquivo do
[spec-kit](https://github.com/github/spec-kit). A partir da Iteração 5, `specs/NN-NNN-slug/`
(`spec.md` + `plan.md` + `tasks.md`, com `templates/` fornecendo o ponto de partida de cada
arquivo — ver `templates/` e `specs/README.md`) passa a existir **ao lado** do mecanismo já
usado, não no lugar dele.

**Isso é diferente do `template-java` (antes `deployo-template-java`)**: aquele repositório
nasceu já usando só `specs/`, sem um equivalente a `docs/context/iteracao-N.md`, porque nasceu depois da adoção do
spec-kit, sem iteração nenhuma de história anterior para herdar. `jogo-acoes` é o caso
inverso — tem quatro iterações inteiras (`iteracao-2.md` a `iteracao-4.md`) de história
anterior ao spec-kit — por isso os dois mecanismos coexistem aqui, o que não existe no
template:

| | `docs/context/iteracao-N.md` | `specs/NN-NNN-slug/` |
|---|---|---|
| Escopo | Uma iteração inteira (várias features/decisões de processo) | Uma feature/funcionalidade específica |
| Ciclo de vida | Diário: atualizado incrementalmente, sessão a sessão, enquanto a iteração está em andamento | Escrito antes da implementação da feature; "fechado" quando ela é entregue — não é diário |
| Papel principal | Continuidade de contexto entre sessões de chat, ou quando uma sessão trava no meio (ver `iteracao-5.md`, seção "Diário desta iteração") | Contrato de requisito (`spec.md`) e decisão técnica (`plan.md`) de uma funcionalidade específica |
| Convertido retroativamente para o formato novo? | Não — `iteracao-2.md` a `iteracao-4.md` ficam como histórico, não reescritos | Não aplicável — só existe a partir daqui |

## Onde ficam os `.feature`

Os `.feature` Gherkin deste projeto vivem em `app/src/test/resources/features` (contrato de
aceite, executável).

## Exemplo de `revisao.md`

`specs/05-059-chave-idempotencia-envio-email/revisao.md`.
