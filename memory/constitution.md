# Como desenvolvemos software

Princípios de processo que toda `spec.md`/`plan.md` respeita: o que precisa ser verdade e por quê.
Este arquivo é agnóstico de projeto. O detalhe deste projeto (nomes, valores, comandos) fica em
[`memory/processo/`](processo/), e os procedimentos passo a passo em
[`memory/processo/procedimentos.md`](processo/procedimentos.md), até virarem skills. Origem e
história deste arquivo: [`processo/sdd.md`](processo/sdd.md).

## Idioma

| O quê | Idioma |
|---|---|
| Código: identificadores, comentários, nomes de arquivo de código | Inglês |
| Nomes de skill, de plugin e de repositório | Inglês |
| Mensagens de commit | Inglês |
| Especificações de comportamento (Gherkin, `.feature`) | Inglês |
| Issues e Pull Requests (título e descrição) | Inglês |
| Documentação de projeto (`README.md`, `docs/*.md`, `specs/**/*.md`) | Português |

Código em inglês porque é o padrão do ecossistema (bibliotecas, mensagens de erro,
convenções da linguagem). Nome de skill, de plugin e de repositório segue o código: vira comando
(`/<plugin>:<skill>`) e identificador, mesmo quando o conteúdo da skill é em português. Documentação em português porque é o idioma da equipe — não faz
sentido traduzir decisões e raciocínio para um idioma que não é o nativo de quem escreve e
lê.

## Status do sistema: pré-produção

O status do sistema (pré-produção ou produção) é declarado por escrito e decide como as specs
tratam dado e contrato existentes. Em pré-produção, sem usuário real nem dado em produção, não há
migração de dado existente, compatibilidade retroativa de contrato nem rollback que preserve
dado; a suíte verde e o TDD/API-first continuam valendo. No primeiro deploy com usuário real, o
status muda, e as specs que tocam schema ou contrato voltam a tratar esses riscos. Status atual e
consequências: [`processo/projeto.md`](processo/projeto.md).

## Nunca desviar de uma diretiva sem perguntar

Se um passo escrito em `tasks.md`, `plan.md` ou nesta constitution parecer impossível,
inadequado ou mais caro do que vale, a sessão **para antes de desviar**: mostra o obstáculo
concreto (o que tentou, o que impede) e pergunta como seguir. Enquanto espera, não passa para a
próxima task nem para a próxima spec. Anotar o desvio no `Registro` do `tasks.md` depois do fato
**não** é permissão. Vale também quando a sessão não enxerga nenhuma alternativa: quem pediu pode
querer algo diferente, mesmo que a sessão não saiba como. Antes de concluir que um passo é
impossível, conferir de verdade: o obstáculo costuma ser menor do que parece.

**Por quê**: um desvio anotado depois do fato tira de quem pediu a chance de escolher outro
caminho, e o obstáculo muitas vezes nem era real.

## Adoção do spec-kit (Spec-Driven Development) — a partir da Iteração 5

Cada feature não trivial tem uma pasta `specs/NN-NNN-slug/` com `spec.md`, `plan.md` e
`tasks.md`, criada a partir de `templates/`: `NN` é a iteração e `NNN` a sequência dentro dela.
Os `.feature` Gherkin são o contrato de aceite executável; o `spec.md` os referencia em vez de
repetir os cenários em prosa. Como isso convive com os documentos de iteração neste projeto:
[`processo/sdd.md`](processo/sdd.md).

## Nunca começar a implementar sem pedido explícito

Discutir como resolver uma Issue/problema — mesmo que a sessão tenha entendido errado o pedido
inicial e sido corrigida no meio da conversa, e mesmo que, depois da correção, julgue a solução
óbvia ou pequena — não é sinal verde pra escrever código. Só começa a implementação quando a
pessoa pedir isso explicitamente (ex.: "pode implementar", "começa a implementação", "pode
codar"). Vale mesmo com um desenho técnico já claro na conversa, e não importa quão simples a
mudança pareça — "simples" é julgamento da sessão, não permissão de quem pediu.

**Por quê**: decisão e implementação são passos distintos de propósito; pular direto pro código
tira da pessoa a chance de corrigir o rumo antes que vire trabalho a desfazer.

## Baseline Java e upgrades de LTS

A baseline de linguagem/JDK é uma decisão explícita. Uma tarefa que não peça mudança de versão
não sugere nem inicia um upgrade para outro LTS; um upgrade só é discutido ou executado após um
pedido explícito. Se uma dependência, framework, ferramenta ou ambiente exigir outra versão, a
incompatibilidade é reportada com a causa, o componente afetado e a versão exigida, e isso não
autoriza o upgrade: a mudança é avaliada (build, testes, CI, imagens, dependências) e decidida.
Baseline atual: [`processo/projeto.md`](processo/projeto.md).

## Commits semânticos

Primeira linha: `<tipo>: <resumo curto, no imperativo>`.

| Tipo | Quando usar |
|---|---|
| `feat` | Nova funcionalidade ou comportamento observável |
| `fix` | Correção de bug |
| `refactor` | Mudança estrutural que não altera comportamento (renomear, mover, reorganizar) |
| `test` | Adição/alteração de testes ou especificações (`.feature`) |
| `docs` | Mudança só de documentação |
| `chore` | Manutenção sem impacto em código de produção (dependências, config de build) |
| `decision` | Registra uma decisão de arquitetura/design tomada, antes ou junto da implementação que ela habilita |

`decision` é um commit próprio quando uma pergunta em aberto (registrada antes como pendente) é
resolvida, mesmo sem mudar código: o histórico vira uma trilha de decisões. Os mesmos tipos são
os labels de Issue. Commits pequenos e focados em uma mudança revisável de cada vez. Corpo da
mensagem e hook de validação: [`processo/procedimentos.md`](processo/procedimentos.md).

## Branches e Pull Requests

- Um branch por linha de trabalho revisável, com nome descritivo; nunca commitar direto no branch
  principal (`main`/`master`): toda mudança entra por PR; uma PR corresponde a um branch, sem
  empilhar trabalhos sem relação.
- Título e descrição de PR em inglês, porque o GitHub usa o título como corpo do merge commit: uma
  PR em português vaza pro histórico como um commit em português.
- Quando o trabalho de uma PR já mesclada continua, reaproveitar o mesmo branch (recriado a partir
  do principal) em vez de abrir outro, sem exceção por tipo de mudança, sessão ou ferramenta.
- Projetos com páginas estáticas e deploy têm um branch novo após cada deploy com sucesso em
  produção.

## Rastreamento de trabalho via Issues

| Nível SDD | GitHub |
|---|---|
| Uma feature (`specs/NN-NNN-slug/`, quando existir) | 1 Issue "guarda-chuva" (épico), corpo linkando `spec.md`/`plan.md` |
| Cada tarefa de `tasks.md` | Item de checklist da Issue-épico, ou Issue própria quando grande o suficiente para PR isolada |
| Tipo do commit (`feat`/`fix`/`refactor`/...) | Label da Issue — mesma taxonomia da tabela de commits acima |
| Iteração (`docs/context/iteracao-N.md`) | Label `iteration-N` da Issue — mesmo `NN` do prefixo de `specs/NN-NNN-slug/` |

Commits e PRs fecham a Issue correspondente com `Closes #N`. A PR que resolve uma task de
`tasks.md` já traz a linha riscada e o registro da verificação: o merge torna as duas coisas
verdadeiras ao mesmo tempo, e "marcar depois do merge" na prática não acontece. Labels próprios
deste projeto: [`processo/issues.md`](processo/issues.md).

## Documentação viva por fase/iteração - Projetos de Software

- Antes de implementar uma fase não trivial, registrar as decisões em aberto num documento de
  planejamento da fase; ele sobrevive a troca de contexto.
- Decisões são marcadas como resolvidas no próprio texto, preservando o raciocínio e as
  alternativas, não só a conclusão.
- Specs de comportamento (Gherkin/BDD) são escritas **antes** do código: contrato de aceite, não
  documentação a posteriori.
- Contratos de API (ex.: OpenAPI) são escritos **antes** do controller, e o build quebra se
  implementação e contrato saírem de sincronia (geração de código a partir do contrato, quando
  possível).
- O modelo de dados (diagrama entidade-relacionamento) é desenhado antes das entidades.

## Documentação viva por feature (spec-kit) — a partir da Iteração 5

- `spec.md`: requisitos e critérios de aceite, o quê e por quê.
- `plan.md`: traduz o `spec.md` em decisões técnicas, validadas contra esta constitution.
- `tests.md`: o plano de testes, escrito depois do `plan.md` e antes do `tasks.md`. Liga cada
  requisito do `spec.md` e cada caminho de erro previsto no `plan.md` ao teste que o prova, com a
  categoria e o status (`planejado` → `vermelho` → `verde`; a linha é riscada no verde), e diz o
  que não terá teste e por quê, decidido antes da implementação. Spec sem código testável (só
  documentação, processo ou CI) não tem `tests.md`. **Por quê**: teste decidido antes do código
  é planejado, não conferido no fim, e cada requisito fica com uma prova que dá para achar.
- `tasks.md`: quebra o `plan.md` em tarefas pequenas, espelhadas como Issues.
- `contracts/`: só para interfaces não-REST ou o consumo de um serviço externo; contrato REST
  fica no OpenAPI, contract-first.
- `revisao.md`: os problemas que quem revisa encontrou no código gerado para a spec. Nasce na
  primeira revisão com achados e recebe um item por problema, com três partes: o que foi
  encontrado, o encaminhamento (correção e task que a recebe) e a lição para o processo. O
  objetivo é melhorar o processo, não só o código. Escrever o achado não autoriza corrigi-lo
  ("Nunca começar a implementar sem pedido explícito"). Uma decisão em aberto vira commit
  `decision:` no `plan.md`, e uma lição que muda uma regra passa a valer só quando entra nesta
  constitution.

Como criar a pasta: [`processo/procedimentos.md`](processo/procedimentos.md).

## Onde a documentação mora

Cada audiência tem seu lugar:

- **`memory/constitution.md`**: princípios de processo, agnósticos de projeto.
- **`memory/processo/`**: o detalhe de processo deste projeto e os procedimentos.
- **`specs/NN-NNN-slug/`**: a especificação viva de cada feature, para quem a desenvolve.
- **Documentação de produto/arquitetura** (roadmap, diagramas, contratos de API): para quem
  avalia ou usa o projeto de fora; é o que pode ser publicado.
- **`docs/context/`**: diário de desenvolvimento por iteração; não é para publicar.

Documentação de produto e de feature é escrita pra durar e ser lida por terceiros; o diário é
escrito no calor do trabalho, pra sobreviver a uma troca de sessão. Misturar os dois confunde as
audiências. A publicação é organizada à mão. Caminhos e o que pode ser publicado:
[`processo/documentacao.md`](processo/documentacao.md).

## Diagramas Mermaid: validar a renderização de verdade

Um diagrama com sintaxe que "parece certa" pode falhar ao renderizar: a gramática tem armadilhas
que só aparecem no parser de verdade. Antes de considerar um diagrama pronto, renderizar os
blocos novos ou alterados contra um motor Mermaid real, não só validar a sintaxe de cabeça. Como:
[`processo/procedimentos.md`](processo/procedimentos.md).

## Nomenclatura de ambientes

- Nomear ambientes pela **característica real da infraestrutura**, não por rótulos genéricos
  ("dev", "qa", "test") que mudam de significado de projeto pra projeto.
- Cada ambiente tem seu próprio arquivo de configuração autodescritivo: um comentário no topo diz
  por que ele existe, quem o opera e que restrições impõe.
- O perfil padrão é o mesmo em todos os serviços e vale para os testes rodados à mão: o ambiente
  com a infraestrutura completa. Rodar os testes na mão exige a linha de comando mais simples
  possível.
- Não criar um ambiente "sem infraestrutura" (com substitutos do banco ou da fila) enquanto
  nenhum lugar onde o projeto roda precisar dele.

Ambientes deste projeto: [`processo/ambientes.md`](processo/ambientes.md).

## Banco de dados: um schema por serviço

Todo serviço ou biblioteca dono de tabelas usa nomes que dizem de quem elas são:

- **Schema próprio**, com o nome do serviço, e **nunca o `public`**.
- **Pasta de migrations própria**, `db/migration-<serviço>`, fora da pasta padrão (a varredura do
  Flyway é recursiva, então nem um subdiretório dela serve).
- **Tabela de histórico própria**, `<schema>_schema_history`, dentro do próprio schema.
- **O schema é definido pela aplicação**, não pela URL de conexão, que muda por ambiente.

**Por quê**: poder juntar os serviços numa única instância, ou num único banco, quando for
conveniente (no início, o custo de memória de várias instâncias pesa), sem colisão de nomes e sem
que um serviço dependa de ter um banco só para si; juntar ou separar vira só uma troca de URL. Casos e schemas deste projeto:
[`processo/banco-de-dados.md`](processo/banco-de-dados.md).

## Fronteira entre módulos e serviços

- **Módulo** (pacote de primeiro nível dentro de um serviço, no mesmo processo): fala com outro
  módulo **só por serviço Java**; repositório, entidade interna e persistência ficam no módulo
  dono. **Não há ciclo de dependência entre módulos**: se `A` depende de `B`, nada em `B` depende
  de `A`, nem por um caminho mais longo. Um módulo usado por vários publica interfaces que os
  clientes implementam, em vez de conhecer os clientes. Dentro do módulo, **controller → service → repository**, sem atalho:
  controller nunca chama repository, nada depende de controller, repository não depende de
  service, e **só repository acessa o banco**. A camada vem do papel da classe, não do pacote.
- **Serviço** (artefato com deploy próprio): fala com outro **só por contrato** (HTTP documentado
  em OpenAPI, ou mensagem com contrato próprio em `specs/NN-NNN-slug/contracts/`), mesmo no mesmo
  repositório:
  - nenhuma dependência Java entre eles, nem transitiva, nem para "reaproveitar um DTO";
  - nenhuma persistência compartilhada: um serviço nunca lê nem escreve o banco do outro;
  - exceção interna não atravessa a fronteira: o cliente traduz status e corpo de erro do
    contrato para as próprias exceções num único ponto (o *gateway*);
  - os DTOs do cliente são gerados a partir do contrato, não importados do servidor;
  - cada lado documenta, na spec da integração, quais dados e responsabilidades são dele.
- **Repetição de chamadas síncronas**: retry automático só de operação idempotente pelo contrato; a que não é idempotente só é
  repetida depois de ganhar idempotência própria, decidida na spec dela.

**Por quê**: separar serviços serve para implantar, escalar e trocar cada lado sem mexer no outro;
uma dependência "pequena" ou uma tabela lida "só para consulta" amarra os dois sem que build ou
contrato mostrem, e o acoplamento só aparece quando um dos lados muda. Retry de operação não
idempotente transforma falha de rede em efeito em dobro. Como é verificado neste projeto:
[`processo/servicos.md`](processo/servicos.md).

## Categorias de teste

Todo teste pertence a uma categoria, que diz o que ele pode usar de infraestrutura:

- **Unidade**: uma classe ou função, sem infraestrutura e sem subir a aplicação. Inclui teste com
  mock (ver "Critério para mock") e regras de arquitetura sobre o código.
- **Persistência (JPA)**: só a camada de acesso ao banco, contra o banco real do ambiente, sem o
  resto da aplicação.
- **Integração**: a aplicação de pé dentro do teste, com a infraestrutura real do ambiente (banco,
  fila, outros serviços).
- **Aceitação**: os cenários Gherkin executáveis, com a mesma infraestrutura da integração, dentro
  do build.
- **Black-box**: fora do build, contra a aplicação rodando como no deploy, só pela interface
  pública; não conhece o código.

**Por quê**: sem categorias escritas, cada spec decide sozinha o que é "unidade" e o que é
"integração", e o nome do teste não diz o que ele precisa para rodar nem o que uma falha
significa. Como cada categoria aparece neste projeto:
[`processo/ambiente-de-teste.md`](processo/ambiente-de-teste.md).

## Estrutura do teste: given/when/then

Cada teste marca as suas partes com os comentários `// given`, `// when` e `// then`, nessa
ordem, com um único `// when`. O `// given` pode faltar quando não há preparação. Não se aplica a
regras de arquitetura nem a steps do Cucumber, que já têm estrutura própria. Vale para todos os
testes, inclusive os escritos antes da spec 05-066: eles são convertidos na refatoração (spec
05-068, TST-005), para não haver dois estilos nem lista de exceção no check.

**Por quê**: quem lê acha de cara a ação sob teste e o que é preparação, e um único `// when`
obriga o teste a provar uma coisa só. A verificação automática é um check de Checkstyle (spec
05-067), ligado na CI (spec 05-071).

## Testes: preferir real a fake sempre que der

Sempre que uma dependência externa puder rodar de verdade no teste automatizado, preferir isso a
um mock/stub: um teste que passa contra uma simulação que não bate com o sistema real dá falsa
confiança. Stub/fake só quando a alternativa real não existe ou não é viável (ex.: envio de
e-mail de verdade), e mesmo assim o stub registra o que faria (ex.: grava numa tabela) para o
teste checar por asserção, em vez de só confiar que o método foi chamado.

## Critério para mock

Mock (Mockito ou equivalente) só em teste de unidade, e só quando:

- **o que se testa é a lógica da própria classe** (decisão, tradução de erro, retry, ordem de
  chamadas), e não a conversa com a dependência; ou
- **o caminho de erro é difícil de provocar com a dependência real** (timeout, falha de rede,
  resposta inválida de um serviço externo).

Nunca:

- **em teste de persistência, integração ou aceitação**: nessas categorias a dependência é real;
- **no lugar da integração que precisa ser provada**: mockar o repositório ou o cliente HTTP não
  prova que a consulta ou a chamada funcionam; essa prova é um teste de outra categoria;
- **só para conferir que um método foi chamado**, quando existe um efeito observável que dá para
  checar por asserção.

O comportamento do mock reproduz o da dependência real (o contrato dela), não o que o teste
gostaria que ela fizesse. **Por quê**: mock que diverge do real dá a falsa confiança de "Testes:
preferir real a fake"; usado dentro dessas condições, isola a lógica sem fingir que a integração
foi testada. As classes de teste que já usam mock são avaliadas na análise da spec 05-068.

## Fase vermelha: testes antes do código, com prova

Os testes de uma task são escritos e **rodados contra o código como está**, antes de qualquer
mudança de produção, e falham pelo motivo esperado: uma asserção sobre o comportamento que ainda
não existe. Falha de compilação, de ambiente ou exceção inesperada não conta. Se o teste não roda
contra o código atual, ou falha por outro motivo, a sessão **para e pergunta**, sem contornar
(nem mudando o teste, nem adiantando código de produção).

Quando o teste cobre código que ainda não existe, o commit `test:` traz junto o mínimo para o
teste rodar: a assinatura, com resposta neutra (zero, vazio, `null`, nenhuma ação), sem lógica e
sem lançar exceção. A falha conta quando é a asserção sobre o comportamento que falta.

A prova tem que existir: um commit `test:` com os testes **antes** do commit `feat:`/`fix:` do
código, e a saída da falha no `Registro` do `tasks.md`. Formato:
[`processo/procedimentos.md`](processo/procedimentos.md).

**Por quê**: um teste que nunca foi visto falhando pode estar passando por outro motivo, e não
proteger nada.

## Testes exigem a infraestrutura de pé

Os testes rodam contra a infraestrutura real do ambiente, que precisa estar de pé antes:

- **Infraestrutura fora do ar é erro**: o teste falha com o erro de conexão, não aparece como
  pulado.
- **Nenhum teste decide em tempo de execução se roda** (ex.: `assumeTrue(reachable(...))`, pular quando um container não sobe); um
  teste de arquitetura impede esse padrão.
- **Nenhum teste sobe container**, por nenhum meio; tudo é levantado antes, fora do build. Iniciar
  o próprio serviço dentro da JVM continua permitido.
- **Como subir a infraestrutura** fica documentado no `README.md`, junto do comando de teste.

**Por quê**: um teste que se pula sozinho esconde exatamente o problema que deveria acusar, cada
módulo acaba inventando um jeito diferente de lidar com a falta de infraestrutura, e um
container que a suíte sobe sozinha não é o mesmo ambiente dos outros testes. Infraestrutura deste
projeto: [`processo/ambiente-de-teste.md`](processo/ambiente-de-teste.md).

## Critério de aceite: exceções e caminhos de erro exercitados por teste

Nenhuma task que cria ou altera código é aceita sem:

- **Toda classe de exceção criada tem pelo menos um teste que a faz ser lançada** pelo caminho
  real do código, não um `new XException()` solto no teste.
- **Todo branch de exceção é exercitado ao menos uma vez**: `catch`, `@ExceptionHandler`,
  tradução de erro de um cliente, retry, fallback.

Os caminhos de erro são planejados no `tests.md` da spec, cada um com o seu teste, antes da
implementação. Quando for muito difícil exercitar um caso, a exceção à regra é explícita, nunca
silenciosa: (1) justificar por escrito no `plan.md` (ou no registro do `tasks.md`) qual
exceção/branch ficou sem teste e por quê; (2) avisar no chat, ao abrir a PR, listando esses casos, para que a decisão seja de quem
revisa.

**Por quê**: os caminhos de erro são os que menos aparecem no uso normal e os que mais custam em
produção, e cobertura de linha não os garante.

## Verificação manual: comandos prontos para copiar

Toda verificação manual (task, critério de aceite, item de PR) traz os comandos prontos para
colar no terminal, do zero até o resultado, sem que quem verifica precise procurar nada em outro
documento. Ela tem, nesta ordem:

1. **Subir o ambiente**, num bloco de comandos a partir da raiz do repositório, com o ambiente
   explícito.
2. **Os comandos da verificação** (requisição, consulta, script), com os valores reais já
   preenchidos: portas, chaves, corpo. Nada de marcador para completar.
3. **O resultado esperado de cada comando** (status, trecho da resposta, linhas da consulta), logo
   abaixo dele, para comparar sem interpretar.
4. **Como derrubar o ambiente**, quando a verificação deixa estado.

Quem implementa roda o bloco antes de entregar, quando o ambiente permite, e registra no
`tasks.md` o que não conseguiu rodar. **Por quê**: comando pronto torna a verificação repetível,
e erros no roteiro aparecem para quem escreve, não para quem verifica. Sequência de subida deste
projeto: [`processo/ambiente-de-teste.md`](processo/ambiente-de-teste.md).

## Código de teste/dev nunca dentro da aplicação

Nenhum código que existe só para testar ou simular (endpoint de teste, seed de dados, poller de
desenvolvimento, verificador que sempre aceita) entra nos módulos de produção, nem atrás de
profile/flag, nem se funcionar, nem se a alternativa exigir mais código: sempre um
módulo/aplicação à parte.

**Por quê**: misturar parece inofensivo no começo, mas com o tempo fica confuso separar produto de
andaime de teste, e um flag mal configurado, uma variável de ambiente esquecida ou uma migration
futura deixam código de teste ativo em produção. Vale mesmo que o módulo separado precise
duplicar código ou expor uma API só para receber configuração. Só o isolamento físico (artefato de deploy
diferente) garante que não vaza. Módulos deste projeto: [`processo/servicos.md`](processo/servicos.md).

## Dados de teste: Object Mother + Test Data Builder - Projetos de Software

Fábricas de dados de teste ("Mother") retornam um objeto/builder já pré-preenchido com
dados **válidos** por padrão — o ponto de partida de qualquer cenário. Cenários que testam
uma variação **inválida** de um campo específico partem desse builder válido e sobrescrevem
só o campo sob teste, mantendo os demais válidos. Isso espelha a estrutura de uma tabela de
`Examples` do Gherkin, onde cada linha varia um campo por vez.

## CI e cobertura de testes

- **A suíte roda em CI contra infraestrutura o mais real possível**, não contra atalhos do dia a
  dia local.
- **Cobertura de linha tem um piso obrigatório**, quando a stack tiver ferramenta: é condição de
  build, não número informativo. Código gerado fica de fora da contagem.
- **O check de CI é obrigatório antes de mesclar** (branch protection): quebrar a suíte ou cair
  abaixo do piso bloqueia o merge.
- **A cobertura aparece como comentário na PR**, quando a ferramenta suportar, a cada push, mesmo
  quando o build falha por causa dela.
- Cada stack documenta as ferramentas concretas (executor, cobertura, gate de merge).

Ferramentas deste projeto: [`processo/ci.md`](processo/ci.md).
