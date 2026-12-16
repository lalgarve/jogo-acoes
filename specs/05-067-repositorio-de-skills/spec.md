# Spec: repositório de skills

**Status:** aprovada (Leila, 2026-12-02)
**Issue:** [#221](https://github.com/lalgarve/jogo-acoes/issues/221)
**Iteração:** iteration-5

## Resumo

Cria um repositório próprio e público, [`dev-process`](https://github.com/lalgarve/dev-process),
reutilizável entre projetos, com: a constitution agnóstica, as skills do processo, e o check de
Checkstyle de given/when/then. As skills ficam em português, com um link no topo para a versão em
inglês. O conteúdo parte da análise de repositórios públicos de skills, adaptando o que combina com
as regras deste processo.

## Motivação

- A constitution sempre quis ser agnóstica e já foi copiada entre `jogo-acoes`,
  `template-java` e `api-key`. Cópia diverge; um repositório único com versão
  resolve.
- A spec [05-065](../05-065-constitution-enxuta/spec.md) marca os procedimentos que viram skill,
  mas eles precisam de um lugar que sirva a vários projetos.
- O check de given/when/then (spec [05-066](../05-066-processo-de-testes/spec.md)) é ferramenta
  de build, não código de produção: não pode ficar em `app/` nem em `email-service/`
  (constitution, "Código de teste/dev nunca dentro da aplicação").

## Cenários (comportamento esperado)

Novo repositório; não há `.feature` neste.

## Requisitos funcionais

1. **Análise das referências**, registrada no `plan.md`, uma linha por skill relevante:
   licença, o que faz, se combina com as regras daqui, decisão (adotar / adaptar / descartar).
   Referências:
   - <https://github.com/ForceInjection/domain-driven-design-skills>
   - <https://github.com/rrezartprebreza/spring-boot-skills>
   - <https://github.com/AutomationPanda/gherkin-guidelines-for-ai/blob/main/gherkin-guidelines.md>
   - <https://github.com/addyosmani/agent-skills>

   Pontos de conflito a conferir: "Testes: preferir real a fake" e "nenhum teste sobe
   container" (skills de Spring Boot costumam recomendar Testcontainers), Gherkin em inglês,
   contract-first.
2. **Skills do processo**, vindas da tabela de destino da spec 05-065, com nome em inglês
   (constitution, "Idioma"): `commit`, `open-pr`, `epic-issue`, `new-spec`, `red-phase`,
   `exception-inventory`, `manual-verification`, `validate-mermaid`. Na tabela da 05-065 elas
   aparecem com o nome antigo em português (`abrir-pr`, `issue-epico`, `nova-spec`,
   `fase-vermelha`, `inventario-excecoes`, `verificacao-manual`, `validar-mermaid`). A skill do
   verification loop entra no mesmo repositório, mas é escrita na spec
   [05-071](../05-071-ci-em-dois-niveis/spec.md), junto do script que ela chama.
3. **Constitution agnóstica** no repositório de skills. O `jogo-acoes` passa a referenciar a
   versão dela e manter só o que é deste projeto na spec
   [05-069](../05-069-refatoracao-guiada-pela-analise/spec.md), depois da análise: esta spec não
   modifica o `jogo-acoes`.
4. **Duas línguas.** Cada skill tem a versão em português (principal) com um link no topo para a
   versão em inglês. Uma checagem na CI do repositório falha se uma skill não tem o par, e toda
   mudança atualiza as duas no mesmo commit.
5. **Check de Checkstyle de given/when/then**, como módulo Java com testes próprios, publicado
   no Maven Central como artefato que o `jogo-acoes` consome (spec 05-071).
6. **Distribuição como plugin/marketplace do Claude Code**, com versão; cada projeto fixa a
   versão que usa.
7. **Atribuição** das fontes adaptadas, conforme a licença de cada uma.
8. **Fase vermelha de código novo** (pedido da Leila, 2026-12-03). Hoje a regra diz que o teste
   roda "contra o código como está" e que falha de compilação ou de ambiente não conta; para
   código que ainda não existe, essa é a única falha possível, e a regra trava (aconteceu na
   checagem de pares desta spec, T003). Na constitution agnóstica, seção "Fase vermelha: testes
   antes do código, com prova", entra: quando o teste cobre código que ainda não existe, o commit
   `test:` traz junto o mínimo para o teste rodar (a assinatura, com resposta neutra: zero, vazio,
   `null`, nenhuma ação), e a falha é a asserção sobre o comportamento que falta. Na skill
   `red-phase`, o detalhe:
   - o stub só tem assinatura e retorno neutro, sem lógica;
   - o stub não lança `UnsupportedOperationException` nem exceção parecida, que cairia em
     "exceção inesperada";
   - teste que já passa contra o stub (em geral o de "aceita") vai para o `Registro` com o
     porquê;
   - exemplo: a checagem de pares desta spec (`dev-process`, commits `fb5c34a`, `7fcfd13`,
     `88e52dd`).

   Vale também no `jogo-acoes` desde já (decisão da Leila, 2026-12-04): a constitution e o
   `memory/processo/procedimentos.md` daqui recebem o mesmo texto, exceção explícita ao "esta
   spec não modifica o `jogo-acoes`" do requisito 3.
9. **Skill `gherkin`** (pedido da Leila, 2026-12-04): adaptada do guia da AutomationPanda, como
   na análise das referências do `plan.md`; os `.feature` atuais que divergem vão para a análise
   da spec 05-068.

## Requisitos não-funcionais

- Uma skill não cria obrigação nova: a obrigação está na constitution, e a skill ensina a
  cumprir (spec 05-065, `plan.md`).
- Funciona em sessões na nuvem (repositório acessível na sessão).

## Fora de escopo

- O artigo sobre o check de Checkstyle (Issue no repositório do site, criada pela Leila).
- Adotar as skills no `template-java` (fica para depois; esta spec só deixa possível).
- Analisar o código do `jogo-acoes` com as skills (spec 05-068).

## Decisões em aberto

Nenhuma.

Resolvidas pela Leila em 2026-12-02 e registradas no `plan.md`:

- **Repositório:** `dev-process`, público. Criado pela Leila em 2026-12-02:
  <https://github.com/lalgarve/dev-process> (só `README.md` e `.gitignore`).
- **Publicação do check de Checkstyle:** Maven Central, como a lib `api-key` (spec 05-062).
- **Nome do arquivo em inglês:** `SKILL.en.md`, na mesma pasta do `SKILL.md`.
- **Constitution agnóstica:** entra como arquivo referenciado e como skill.
- **Licença do `dev-process`:** Apache-2.0, com um `NOTICE` listando as fontes adaptadas (decidida
  na T002, depois da análise das referências).

Resolvidas pela Leila em 2026-12-03, levantadas ao escrever o `tests.md` (T006):

- **Mudança só de um lado do par:** passa quando o commit traz o trailer
  `Skill-Pair-Exempt: <skill>: <motivo>`; sem ele, a checagem falha.
- **Marcador com maiúscula** (`// Given`): é violação.
- **Linguagem da checagem de pares:** Python 3 com pytest.
