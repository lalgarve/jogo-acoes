# Issues: detalhe

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). O princípio está na constitution,
seção "Rastreamento de trabalho via Issues".

## Label `iteration-N` e GitHub Project

O label `iteration-N` (não o número no título — retirado de lá na Iteração 5, ver
`docs/context/iteracao-5.md`) é a fonte da verdade para popular o campo numérico "Iteration"
de um GitHub Project, via script, ao adicionar a issue ao Project — sincronização ainda não
automatizada (decisão em aberto registrada em `docs/context/iteracao-5.md`).

## Label `react`

Marca uma Issue cujo trabalho só pode (ou só faz sentido) ser retomado
quando existir um front-end React — hoje o projeto é só back-end. Usado, por exemplo, pra
registrar uma limitação técnica do lado do servidor cuja mitigação de verdade depende de código
rodando no browser (ex.: negociação de User-Agent Client Hints, que se beneficia de o front-end
garantir uma segunda visita à mesma origem, ou de coletar hints via `navigator.userAgentData`
direto em JavaScript). Não é um label de tipo (`feat`/`fix`/...) nem de iteração — pode conviver
com qualquer um dos dois quando o trabalho entrar de fato numa iteração; enquanto isso não
acontece, a Issue fica sem label de iteração, já que não pertence a nenhuma ainda.
