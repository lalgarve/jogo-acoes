# Onde a documentação mora: detalhe

Detalhe deste projeto, movido de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). O princípio está na constitution,
seção "Onde a documentação mora".

A publicação é organizada à mão: o site deixou de publicar `docs/` automaticamente (decisão da
spec 05-065, 2026-12-02). A coluna abaixo diz o que **pode** ser publicado, não o que é
publicado sozinho.

| Caminho | Categoria | Pode ser publicado? |
|---|---|---|
| `docs/roadmap.md`, `docs/diagrams/der.md`, `docs/openapi.yaml` | Produto | Sim |
| `specs/NN-NNN-slug/*.md` | Especificação de feature | Não |
| `memory/constitution.md` | Convenção/processo | Não |
| `memory/processo/*.md` | Detalhe de processo deste projeto | Não |
| `docs/context/iteracao-N.md` | Diário de sessão | Não |

Um novo documento de retomada de contexto (ex. a próxima iteração) já nasce em
`docs/context/` — não é escrito na raiz de `docs/` pra ser movido depois.
