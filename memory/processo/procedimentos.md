# Procedimentos

Procedimentos passo a passo movidos de `memory/constitution.md` (spec
[05-065](../../specs/05-065-constitution-enxuta/spec.md)). Cada seção vira uma skill no
repositório de skills (spec [05-067](../../specs/05-067-repositorio-de-skills/spec.md)); até lá,
o texto fica aqui. A obrigação de cada um continua na constitution: aqui está só o como.

## Nova spec (skill `new-spec`)

- Cada feature nasce a partir de `templates/` (`spec-template.md`, `plan-template.md`,
  `tests-template.md`, `tasks-template.md`, `data-model-template.md`,
  `contracts-template.md`) — copiar o template para `specs/NN-NNN-slug/` (`NN` = iteração,
  `NNN` = sequência dentro dela), não escrever do zero. O `tests.md` só existe se a spec tiver
  código testável.

A numeração `NN-NNN` e a estrutura de cada pasta estão em `specs/README.md`.

## Commit (skill `commit`)

Exemplo do tipo `decision`: "decision: session/auth via Spring Security".

### Corpo da mensagem

Uma mensagem de commit completa, para uma mudança não trivial, normalmente tem:

1. **Título**: `<tipo>: <resumo>`.
2. **Por quê** (parágrafo): o raciocínio/problema que motivou a mudança — não repetir o
   que o diff já mostra, explicar a razão por trás dele.
3. **O quê** (lista com marcadores, opcional): mudanças concretas relevantes, arquivo por
   arquivo ou tema por tema, quando o "por quê" sozinho não é suficiente para orientar quem
   revisa.
4. **Validação** (parágrafo, opcional): o que foi de fato testado/rodado nesta sessão de
   trabalho para confirmar que a mudança funciona (ex.: "Validado nesta sessão: migrations
   aplicadas de verdade contra H2, N/N testes passando").
5. **Referência cruzada** (linha final, opcional): se a mudança resolve uma decisão em
   aberto registrada em outro documento, apontar para ele (ex.: "Resolves the X open
   decision in docs/context/iteracao-3.md").

Exemplo real deste projeto:

```
feat: add ALTCHA for captcha, resolving the stub decision (Iteração 3)

Self-hosted proof-of-work captcha instead of a third-party service or a fake
stub — since the challenge/solution round-trip is entirely local, the
captcha pass/fail scenarios can be tested for real: solve the challenge
correctly to pass, submit a tampered solution to fail.

AltchaSmokeTest proves the create/solve/verify round-trip actually works
against this project's dependency versions (2/2 passing).

Resolves the captcha-stub open decision in docs/context/iteracao-3.md.
```

### Enforcement

Um hook `commit-msg` versionado em `.githooks/commit-msg` pode validar o formato da
primeira linha automaticamente (o `<tipo>: ` do título — idioma não é validado por hook).
Ativar uma vez por clone/sessão:

```
git config core.hooksPath .githooks
```

## Branch e PR (skill `open-pr`)

A regra de reaproveitar o branch não tem exceção por tipo de mudança nem por onde a sessão está
rodando: uma continuação pequena, só de documentação, ou uma correção de CI ainda pertence à
mesma linha de trabalho — não é motivo pra abrir um branch novo. E o mesmo vale trocando de
ferramenta (Claude Code no navegador numa sessão, Claude Code local na outra): a continuidade é
da linha de trabalho, não da sessão nem da ferramenta que a executa. Antes de criar um branch,
checar se já existe um branch/PR abordando a mesma iteração e reaproveitar esse em vez de abrir
outro.

## Fase vermelha (skill `red-phase`)

1. **Commit próprio dos testes, antes do código**: `test: <resumo> (spec NN-NNN)`, seguido do
   commit `feat:`/`fix:` com o código. Uma PR com `feat:` sem o `test:` antes dele denuncia que a
   fase vermelha não aconteceu.
2. **Saída da falha no `Registro` do `tasks.md`**: o comando rodado e o trecho da saída que
   mostra cada teste novo falhando pelo motivo esperado (asserção e valor obtido). Um teste novo
   que já passava antes do código também é registrado, com o porquê (ex.: protege um
   comportamento que já existia).
3. **Código que ainda não existe**: o stub vai no próprio commit `test:` (ou num segundo commit
   `test:` logo depois, antes do `feat:`/`fix:`).
   - Só a assinatura (classe, método, script com os argumentos) e um retorno neutro: zero, vazio,
     `null`, código de saída 0, nenhuma ação. Nenhuma lógica.
   - Nunca `UnsupportedOperationException`, `NotImplementedError` ou parecido: a falha viraria
     "exceção inesperada", que não conta.
   - Teste que já passa contra o stub (em geral os de "aceita") vai para o `Registro` com o
     porquê, como no item 2.
   - Exemplo: a checagem de pares pt/en do `dev-process` (spec
     [05-067](../../specs/05-067-repositorio-de-skills/spec.md), commits `fb5c34a`, `7fcfd13` e
     `88e52dd` daquele repositório; registro no `tasks.md` da spec).

## Verificação manual (skill `manual-verification`)

- Só os serviços que a verificação usa; `--build` sempre que o código mudou, para não testar a
  imagem antiga; `docker compose down -v` antes quando o estado anterior atrapalha.

A sequência de subida deste projeto está em `ambiente-de-teste.md`.

## Validar Mermaid (skill `validate-mermaid`)

Exemplo deste projeto: `npx @mermaid-js/mermaid-cli` (mesmo motor que o GitHub
embute pra renderizar blocos ```` ```mermaid ```` em Markdown) rodando localmente reproduziu,
com a mensagem de erro idêntica, um erro de renderização visto no GitHub — e foi bisseccionando
contra esse motor real, não adivinhando pela mensagem de erro, que a causa foi isolada (era um
`;` dentro do texto de uma `Note`, não a seta `->` que parecia mais óbvia à primeira vista). Em ambiente
rodando como root, precisa do Puppeteer com sandbox desabilitado
(`-p puppeteer.json` com `{"args": ["--no-sandbox", "--disable-setuid-sandbox"]}`), senão o
Chromium headless não sobe. Depois de escrever ou alterar um diagrama, vale extrair e
renderizar os blocos novos ou modificados antes de considerar a mudança pronta — o teste é
barato e pega esse tipo de erro antes de virar surpresa só visível depois de publicado.
