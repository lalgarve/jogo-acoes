# Tasks: constitution enxuta

Quebra `plan.md` em tarefas pequenas, ordenadas, prontas para virar Issues (ver
"Rastreamento de trabalho via Issues" em `memory/constitution.md`).

Issue-épico: [#217](https://github.com/lalgarve/jogo-acoes/issues/217). As tarefas abaixo viram
checklist dela.

Nenhuma task começa sem pedido explícito (constitution, "Nunca começar a implementar sem pedido
explícito"). Esta spec não tem código, então não tem fase vermelha.

| ID | Descrição | Depende de | Paralelizável | Issue |
|---|---|---|---|---|
| ~~T001~~ | ~~Resolver as decisões em aberto da `spec.md` (local do detalhe; fronteira princípio × procedimento) num commit `decision:`~~ | — | | #217 |
| ~~T002~~ | ~~Tabela de rastreio abaixo: cada seção e subseção atual → destino (C/D/S/removida), revisada pela Leila antes de mover qualquer texto~~ | T001 | | #217 |
| ~~T003~~ | ~~Criar os arquivos de detalhe com o texto movido da constitution, sem reescrever regra~~ | T002 | | #217 |
| ~~T004~~ | ~~Reescrever a constitution: princípio + porquê + link, sem exemplos do projeto~~ | T003 | | #217 |
| ~~T005~~ | ~~Enxugar o `CLAUDE.md`: só o já violado, com links, e o mapa "onde procurar o quê"~~ | T004 | [P] | #217 |
| ~~T006~~ | ~~Templates (`templates/*.md`) citam a regra pelo nome, sem copiar o texto~~ | T004 | [P] | #217 |
| ~~T007~~ | ~~Conferir links: buscar `constitution` e cada título de seção citado em `specs/`, `docs/`, `templates/`, `README.md` e `CLAUDE.md`; corrigir os quebrados. Registrar o comando e o resultado abaixo~~ | T004–T006 | | #217 |
| ~~T008~~ | ~~Conferir a tabela da T002 de ponta a ponta: cada regra antiga encontrada no lugar novo. Registrar abaixo~~ | T007 | | #217 |

## Tabela de rastreio (T002)

Linhas de `memory/constitution.md` no commit `1b101c0` (`origin/development`). Destinos:
**C** = fica na constitution, resumida no formato princípio + porquê + link; **D** = vai para
`memory/processo/<arquivo>`; **S** = procedimento que vira skill na spec 05-067 (até lá fica em
`memory/processo/procedimentos.md`); **CLAUDE.md** = já está lá; **removido** = sai, com o
motivo.

Arquivos de `memory/processo/` usados: `sdd.md`, `projeto.md`, `documentacao.md`,
`ambientes.md`, `ambiente-de-teste.md`, `banco-de-dados.md`, `servicos.md`, `ci.md`,
`issues.md`, `procedimentos.md`. `projeto.md` é novo em relação à lista do `plan.md`: recebe o
estado atual deste projeto (status pré-produção e baseline Java), que não é princípio.

| # | Seção / trecho (linhas) | Destino | O que fica na constitution | O que vai para fora |
|---|---|---|---|---|
| R01 | Introdução (1–14) | C + D `sdd.md` | O que o documento é e que é agnóstico de projeto (2–3 linhas) | A história da consolidação com o template, citando os repositórios pelos nomes atuais (`template-java` e `api-key`, antes `deployo-template-java` e `deployo-api-key`) |
| R02 | Nota histórica (16–20) | D `sdd.md` | — | O texto inteiro |
| R03 | Idioma (22–35) | C | Tabela e porquê, como está | — |
| R04 | Status do sistema: pré-produção (37–58) | C + D `projeto.md` | Princípio: o status do sistema (pré-produção ou produção) é declarado, e ele decide se as specs precisam tratar migração de dado, compatibilidade de contrato e rollback | O status atual (pré-produção na Iteração 5), as quatro consequências com os exemplos (`NOT NULL`, `openapi.yaml`, Flyway) e o "quando isso muda" |
| R05 | Nunca desviar de uma diretiva sem perguntar, regra (60–70) | C | Regra e "conferir antes de concluir que é impossível" | — |
| R06 | Nunca desviar, "Por quê" (72–76) | C + CLAUDE.md | Porquê em uma frase | O caso das specs 05-057 a 05-060 (já está no `CLAUDE.md`) |
| R07 | Adoção do spec-kit, parágrafo 1 (80–86) | C | `specs/NN-NNN-slug/` com `spec.md`, `plan.md` e `tasks.md` a partir de `templates/` | O histórico "desde a Iteração 1" |
| R08 | Adoção do spec-kit, comparação com o template e tabela `iteracao-N` × `specs/` (88–100) | D `sdd.md` | — | O texto e a tabela, com `template-java` no lugar de `deployo-template-java` |
| R09 | Adoção do spec-kit, granularidade `NN-NNN` (102–108) | C + S `nova-spec` | Uma linha: `NN` = iteração, `NNN` = sequência dentro dela | Como numerar e criar a pasta (já está em `specs/README.md`) |
| R10 | Adoção do spec-kit, `.feature` como contrato de aceite (110–112) | C | Regra em uma linha | O caminho `app/src/test/resources/features` vai para `sdd.md` |
| R11 | Nunca começar a implementar sem pedido explícito, regra (116–121) | C | Regra | — |
| R12 | Nunca começar a implementar, "Por quê" (123–129) | C + CLAUDE.md | Porquê em uma frase | O caso que motivou a regra (já está no `CLAUDE.md`) |
| R13 | Baseline Java e upgrades de LTS (131–144) | C + D `projeto.md` | Princípio: mudar a baseline de linguagem/LTS só com pedido explícito; incompatibilidade é reportada com causa, componente e versão | Java/JDK 21, os módulos e onde a baseline aparece (POMs, CI, imagens) |
| R14 | Commits: formato e tabela de tipos (146–164) | C | Formato da primeira linha e tabela de tipos | — |
| R15 | Commits: tipo `decision` (166–170) | C | Duas linhas | O exemplo vai para `procedimentos.md` |
| R16 | Commits: tipos como labels de Issue (172–173) | C | Uma linha | — |
| R17 | Commits: corpo da mensagem e exemplo real (175–206) | S `commit` | — | O texto inteiro |
| R18 | Commits: pequenos e focados (208–209) | C | Uma linha | — |
| R19 | Commits: enforcement por hook (211–223) | S `commit` | — | O texto inteiro, sem o exemplo dos repositórios `deployo-website` e `deployo-infra`, que estão inativos (o `jogo-acoes` não tem `.githooks/`) |
| R20 | Branches e PRs: um branch por linha de trabalho, nunca direto no principal, uma PR por branch (227–231) | C | As três regras | — |
| R21 | Branches e PRs: título e descrição em inglês (232–237) | C | Regra e porquê (merge commit) em duas linhas | O erro das primeiras PRs da Iteração 4/5 (já está no `CLAUDE.md`) |
| R22 | Branches e PRs: reaproveitar o branch e continuidade entre sessões e ferramentas (238–248) | C | Regra em duas linhas | O detalhe de sessões e ferramentas vai para `procedimentos.md` |
| R23 | Branches e PRs: branch novo após deploy de páginas estáticas (249) | C | Uma linha | — |
| R24 | Issues: tabela nível SDD × GitHub (253–260) | C | A tabela | — |
| R25 | Issues: label `iteration-N` e campo do GitHub Project (262–265) | D `issues.md` | — | O texto inteiro |
| R26 | Issues: label `react` (267–274) | D `issues.md` | — | O texto inteiro |
| R27 | Issues: `Closes #N` (276–278) | C | Uma linha | — |
| R28 | Issues: marcar a task como feita na mesma PR (280–284) | C | Regra e porquê em duas linhas | — |
| R29 | Documentação viva por fase/iteração (286–302) | C | Os cinco itens, encurtados | — |
| R30 | Documentação viva por feature (304–319) | C + S `nova-spec` | Os papéis de `spec.md`, `plan.md`, `tasks.md` e `contracts/` | Copiar os templates e a lista de arquivos de `templates/` |
| R31 | Onde a documentação mora: as quatro categorias e o porquê (321–344) | C | As categorias e o porquê, encurtados, com `memory/processo/` acrescentado como lugar do detalhe de processo. A publicação é organizada à mão: a categoria diz o que pode ser publicado, não o que é publicado automaticamente | — |
| R32 | Onde a documentação mora: o site Hugo/Docsy, a tabela de caminhos e "novo documento nasce em `docs/context/`" (346–360) | D `documentacao.md` + removido | — | A tabela de caminhos, com a coluna "Publicado?" trocada por "Pode ser publicado?", e a regra do novo documento em `docs/context/`. O exemplo do site sai: ele não publica mais `docs/` automaticamente |
| R33 | Mermaid: validar a renderização de verdade (364–370) | C | Princípio | — |
| R34 | Mermaid: exemplo do `mermaid-cli` e do Puppeteer (372–381) | S `validar-mermaid` | — | O texto inteiro |
| R35 | Nomenclatura de ambientes: princípio (385–388) | C | Princípio | — |
| R36 | Nomenclatura de ambientes: tabela `docker`/`staging`/`production` (390–396) | D `ambientes.md` | — | A tabela |
| R37 | Nomenclatura de ambientes: arquivo de configuração autodescritivo (398–401) | C | Princípio | — |
| R38 | Nomenclatura de ambientes: `config-repo` e `config-server` (403–407) | D `ambientes.md` | — | O texto inteiro |
| R39 | Nomenclatura de ambientes: perfil padrão com infraestrutura completa (409–411) | C | Princípio | O nome `docker` vai para `ambientes.md` |
| R40 | Nomenclatura de ambientes: não criar ambiente sem infraestrutura (413–416) | C + D `ambientes.md` | Princípio | O caso do perfil `sandbox` (spec 05-035) |
| R41 | Banco: as quatro regras (420–430) | C | As quatro regras | — |
| R42 | Banco: "Por quê" (432–439) | C + D `banco-de-dados.md` | Porquê em duas linhas | Os casos da biblioteca com `V1` e do `baseline-on-migrate` |
| R43 | Banco: tabela de donos, propriedades do `application.yml` e `SchemaLayoutTest` (441–453) | D `banco-de-dados.md` | — | O texto e a tabela |
| R44 | Fronteira: módulo (459–469) | C + D `servicos.md` | As regras: só serviço Java, sem ciclo, camadas controller → service → repository | Exemplos de módulos do `app` e as specs 05-029, 05-061, 05-063 |
| R45 | Fronteira: serviço e os cinco itens (470–483) | C | As regras | — |
| R46 | Fronteira: retry só de operação idempotente (484–487) | C | Regra | — |
| R47 | Fronteira: "Por quê" (489–493) | C | Porquê em duas linhas | — |
| R48 | Fronteira: "Como é verificado" (495–499) | D `servicos.md` | — | O texto inteiro |
| R49 | Fronteira: exemplo da spec 05-034 (501–504) | D `servicos.md` | — | O texto inteiro |
| R50 | Testes: preferir real a fake (508–517) | C | Regra e porquê | — |
| R51 | Testes: não rodar no merge testes que cobram por API de IA (519) | D `ci.md` | — | A linha (a subseção "Python" de `ci.md` já diz o mesmo para o Gemini) |
| R52 | Fase vermelha: regra (523–529) | C | Regra e "parar e perguntar" | — |
| R53 | Fase vermelha: prova (531–539) | C + S `fase-vermelha` | A exigência da prova: commit `test:` antes do `feat:`/`fix:` e saída da falha no `Registro` | O formato da mensagem, que trecho da saída copiar e o caso do teste que já passava |
| R54 | Fase vermelha: "Por quê" (541–542) | C | Uma linha | — |
| R55 | Testes exigem a infraestrutura de pé: regras (546–559) | C + D `ambiente-de-teste.md` | As quatro regras, sem nomes do projeto | O que é a infraestrutura deste projeto (banco, LocalStack, DNS, `config-server`) e a spec 05-053 |
| R56 | Testes exigem a infraestrutura: "Por quê" (561–565) | C + D `ambiente-de-teste.md` | Porquê em duas linhas | O caso da spec 05-028 |
| R57 | Critério de exceções: regras e exceção explícita (569–585) | C | As regras e os dois passos da exceção | — |
| R58 | Critério de exceções: "Por quê" (587–591) | C + S `inventario-excecoes` | Porquê em duas linhas | A menção ao `tasks-template.md` sai: os templates passam a citar a regra pelo nome (T006) |
| R59 | Verificação manual: as quatro partes (595–619) | C + D `ambiente-de-teste.md` + S `verificacao-manual` | As quatro partes, sem os comandos | O bloco de subida do ambiente e o "nunca só `docker compose up`" vão para `ambiente-de-teste.md`; como escrever o roteiro vai para a skill |
| R60 | Verificação manual: bash (WSL) e registro do que não rodou (621–622) | C + D `ambiente-de-teste.md` | "Quem implementa roda o bloco antes de entregar e registra o que não conseguiu rodar" | "bash (WSL)" |
| R61 | Verificação manual: "Por quê" (624–627) | C | Porquê em uma linha | — |
| R62 | Código de teste/dev nunca dentro da aplicação (629–645) | C | Regra e porquê, encurtados | Os nomes dos módulos (`app/`, `email-lambda/`, `blackbox-tests/`) vão para `servicos.md` |
| R63 | Dados de teste: Object Mother + Test Data Builder (647–653) | C | Como está | — |
| R64 | CI e cobertura: os cinco princípios (655–673) | C | Os princípios | — |
| R65 | CI e cobertura: subseções "Java" e "Python" (675–688) | D `ci.md` | — | As duas subseções |
| R66 | Documentação viva por feature: `revisao.md` (entrou em `development` no commit `cb4ab9a`, depois da tabela) | C + D `sdd.md` | O papel do `revisao.md` e as regras, como estão | O exemplo da spec 05-059 |

Nenhuma regra é removida. Os únicos textos que saem sem ir para outro arquivo são:
- o caso que motivou "Nunca desviar" (R06), o de "Nunca começar a implementar" (R12) e o das PRs
  em português (R21), porque já estão no `CLAUDE.md`;
- a menção ao `tasks-template.md` (R58), que perde o sentido com a T006;
- o exemplo dos repositórios `deployo-website` e `deployo-infra` (R19), inativos;
- o exemplo do site que publicava `docs/` (R32), que não publica mais automaticamente.

## Registro

- **T002** (2026-12-02): tabela revisada pela Leila. Ajustes da revisão: nomes atuais dos
  repositórios (`template-java`, `api-key`), exemplo do hook sem os repositórios inativos
  `deployo-website` e `deployo-infra`, e o exemplo do site que publicava `docs/` retirado, porque
  a publicação passou a ser organizada à mão.
- **T003** (2026-12-02): criados os dez arquivos de `memory/processo/` (`sdd.md`, `projeto.md`,
  `documentacao.md`, `ambientes.md`, `ambiente-de-teste.md`, `banco-de-dados.md`, `servicos.md`,
  `ci.md`, `issues.md`, `procedimentos.md`), com o texto dos trechos D e S da tabela. Mudanças
  de redação só para o texto fazer sentido fora da constitution ("este arquivo" virou "a
  constitution", frases que começavam no meio, rótulos repetidos). Acréscimos: a linha
  `memory/processo/*.md` na tabela de `documentacao.md` e a nota de que a publicação é manual.
  A constitution ainda não mudou: até a T004, o texto existe nos dois lugares.
- **T004** (2026-12-02): `memory/constitution.md` reescrita com os trechos C da tabela: princípio,
  porquê e link para `memory/processo/*.md`. Passou de 688 para 320 linhas (`wc -l`), acima das
  ~200 previstas: as tabelas de idioma, commits e Issues e as listas de módulos/serviços ficaram
  inteiras, porque a regra não pode mudar. Os títulos de seção `##` são os mesmos de antes
  (`diff` dos títulos sem diferença); as subseções `### Corpo da mensagem`, `### Enforcement`,
  `### Java` e `### Python` saíram com o texto para `procedimentos.md` e `ci.md`, o que a T007
  confere nas referências. Todos os links para `processo/` apontam para arquivos existentes.
- **T005** (2026-12-02): `CLAUDE.md` passou de 141 para 77 linhas (`wc -l`). Ficaram as regras já
  violadas, cada uma com o caso que a motivou e o nome da seção da constitution: idioma, nunca
  implementar sem pedido, nunca desviar (com a fase vermelha), nunca abrir PR (com a exceção da
  Issue-épico e o `settings.json`) e código de teste fora da aplicação (Issues #84/#87). Ficaram
  também a seção da sessão de nuvem, que não existe na constitution, e o mapa "onde procurar o
  quê", agora com `memory/processo/`. Saíram, por repetirem a constitution sem caso de violação
  registrado: "Baseline Java e upgrades de LTS" e a lista "Lembretes rápidos de convenção"
  (commit, branch, Issue-épico, testes, exceções, verificação manual, banco, serviços).
- **T006** (2026-12-02): os cinco templates citam a seção da constitution pelo nome em vez de
  "(ver `memory/constitution.md`)" genérico ou de copiar a regra. `tasks-template.md` perdeu as
  cópias do critério de exceções, da verificação manual, da fase vermelha e dos labels de Issue
  (cada item agora é o nome da seção, mais o link para `memory/processo/` quando há detalhe do
  projeto) e ganhou a seção `## Registro`, que a fase vermelha e as tasks de verificação exigem e
  que o template não trazia.
- **T007** (2026-12-02): dois scripts Python. O primeiro procura, nos arquivos versionados que
  citam a constitution, cada título entre aspas e o compara com os títulos `##` atuais (198 citações
  conferidas). O segundo confere os links relativos de `memory/`, `templates/`, `CLAUDE.md`,
  `README.md` e das specs 05-065 a 05-071. Resultado:
  - **"Repetição de chamadas síncronas"** (spec 05-042, `plan.md`): o rótulo do item tinha virado
    "Retry" na T004; voltou ao rótulo original na constitution.
  - **"Como é verificado"** (spec 05-064, `tasks.md`, T012): o parágrafo foi para
    `memory/processo/servicos.md`; a T012 agora diz onde ele está.
  - **"Débito reconhecido, correção planejada"** (spec 05-026, `plan.md`): já estava quebrada antes
    desta spec (seção removida no commit `283dd75`, 2026-10-02); não mexi.
  - As subseções que saíram na T004 (`Corpo da mensagem`, `Enforcement`, `Java`, `Python`) não
    são citadas fora desta spec. Nenhum link aponta para âncora da constitution.
  - Links relativos: só os de `contracts-template.md` e `data-model-template.md` não resolvem a
    partir de `templates/`, de propósito: valem a partir de `specs/NN-NNN-slug/`, para onde o
    template é copiado.
- **T008** (2026-12-02): script Python que, para cada linha R01–R65, pega o trecho antigo
  (`git show 1b101c0:memory/constitution.md`, pelas linhas da tabela), quebra em frases e procura
  cada uma na constitution nova, em `memory/processo/*.md` e no `CLAUDE.md`. As frases que não
  apareceram foram lidas uma a uma. Quase todas são de linhas C, resumidas de propósito, ou rótulos
  como "Exemplo usado neste projeto:" e os nomes antigos dos repositórios. Mas a T004 tinha
  encurtado demais algumas regras, e o texto voltou:
  - R20: "toda mudança entra por PR";
  - R29: geração de código a partir do contrato, quando possível;
  - R42: o custo de memória de várias instâncias e "sem que um serviço dependa de ter um banco só
    para si";
  - R44: "no mesmo processo", "nem por um caminho mais longo" (ciclo transitivo) e "em vez de
    conhecer os clientes"; os tipos Spring que contam como acesso ao banco e a camada pela anotação
    foram para `servicos.md`;
  - R47: a tabela lida "só para consulta" e "o acoplamento só aparece quando um dos lados muda";
  - R55/R56: "pular quando um container não sobe" e "cada módulo acaba inventando um jeito" na
    constitution; Testcontainers, Dev Services do Quarkus, `@SpringBootTest`/`@QuarkusTest` e "não
    há caso legítimo para pular" em `ambiente-de-teste.md`;
  - R57: "nunca silenciosa";
  - R59: "prontos para colar, do zero até o resultado", "nada de marcador para completar" e
    "para comparar sem interpretar";
  - R62: a variável esquecida, a migration futura e "vale mesmo que precise duplicar código ou
    expor uma API".
  A constitution ficou com 331 linhas. Nenhuma outra regra faltando.
- **Conflito com `development`** (2026-12-02): o commit `cb4ab9a` (PR #216) acrescentou à
  constitution antiga o `revisao.md` por spec. No merge, a regra entrou inteira em "Documentação
  viva por feature", e o exemplo da spec 05-059 foi para `sdd.md` (linha R66 da tabela). A menção a
  `revisao.md` na lista de arquivos de `specs/NN-NNN-slug/` não se aplica mais: a seção "Onde a
  documentação mora" não lista os arquivos.
