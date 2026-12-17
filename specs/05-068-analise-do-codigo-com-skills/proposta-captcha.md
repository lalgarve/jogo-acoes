# Proposta: captcha que um cliente de fora consegue resolver (APP-001)

Documento de apoio da T006 da spec [05-068](spec.md). Ele detalha a proposta para o
[APP-001](analise.md) (`AlwaysPassCaptchaVerifier` no código de produção). Junta também os dois
problemas que apareceram ao estudar o caso e que a análise ainda não registra.

**Status:** proposta da sessão, para a Leila decidir. Nada foi implementado. O `analise.md` já
registra a proposta (2026-12-17): APP-001 revisto e APP-031 a APP-033 novos, como na seção 8.

## 1. Resumo

Hoje o captcha da entrada pública só pode ser resolvido por código que roda dentro da JVM do
`app`. A suíte black-box contorna isso com um verificador que aceita qualquer token
(`AlwaysPassCaptchaVerifier`), ligado pelo perfil `blackbox`.

A proposta tem quatro partes:

1. **Segredo:** o `app` deixa de ter um segredo do ALTCHA padrão e público, e não sobe em
   staging nem em produção sem `ALTCHA_SECRET`.
2. **Endpoint:** a API ganha um endpoint que entrega o desafio. Ele falta para qualquer cliente
   real, não só para os testes.
3. **Suíte black-box:** ela resolve o desafio de verdade, em Python, como um navegador faria.
4. **Remoção:** o desvio sai da aplicação: a classe, o perfil `blackbox` e o teste do perfil.

O ALTCHA é uma prova de trabalho, não um teste de "você é humano?". O cliente gasta CPU até achar
a resposta, e um script resolve do mesmo jeito que o navegador. Por isso dá para testar
automaticamente sem nenhum desvio na aplicação.

## 2. Como funciona hoje

### 2.1 Quem passa pelo captcha

`POST /competitions/{id}/entry-requests` (`EntryRequestsController`) atende dois casos:

| Quem chama | O que manda | O que acontece | Captcha? |
|---|---|---|---|
| Jogador logado | nada | entra direto na competição (`200`) | não |
| Jogador sem sessão: novo, ou cadastrado mas deslogado | `email` + `captchaToken` | recebe um link por e-mail (`202`) | sim |

A proposta só mexe no segundo caso.

### 2.2 O ciclo do ALTCHA e o que falta

O ciclo esperado:

1. O cliente pede um desafio.
2. O servidor gera o desafio e o assina com um segredo (HMAC).
3. O cliente resolve o desafio.
4. O servidor confere a assinatura e a resposta.

A assinatura impede o cliente de inventar um desafio fácil.

| Passo | Hoje | Onde |
|---|---|---|
| 1. Pedir o desafio | **não existe** | nenhum endpoint chama `createChallenge()` |
| 2. Gerar e assinar | existe | `AltchaCaptchaVerifier.createChallenge()` |
| 3. Resolver | só dentro da JVM | `RequestCompetitionEntrySteps`, `EmailLinkUrlIntegrationTest` |
| 4. Conferir | existe | `AltchaCaptchaVerifier.verify()` |

O plano da 05-014 já registrava: "Não existe endpoint que emita o desafio pra um cliente real".

### 2.3 Três problemas

| # | Problema | Evidência | Severidade proposta |
|---|---|---|---|
| A | Nenhum cliente real consegue gerar um token válido: falta o passo 1 | `git grep createChallenge` só acha testes | alta (bug) |
| B | O segredo tem um valor padrão público, e nenhum ambiente o redefine dentro do repositório | `application.yml:56`, `${ALTCHA_SECRET:dev-only-altcha-secret-change-me}`; `ALTCHA_SECRET` não aparece no `config-repo/`, nos compose nem na CI | alta (segurança). Hoje nada está exposto, porque staging e produção ainda não existem; o risco vale a partir do primeiro deploy |
| C | Um verificador que aceita tudo está no código de produção | APP-001 | alta (constitution) |

A e B se combinam: um cliente honesto não passa pelo captcha, e quem lê o repositório consegue
assinar o próprio desafio com custo mínimo e passar.

## 3. Como fica

```
cliente                                   app
  │  GET /captcha/challenge  ───────────▶  createChallenge() + assinatura HMAC
  │  ◀───────────  desafio assinado (JSON)
  │  resolve a prova de trabalho
  │  POST /competitions/{id}/entry-requests
  │     { email, captchaToken }  ───────▶  verify(): assinatura, validade, resposta
  │  ◀───────────  202 (link enviado)  |  400 (captcha inválido)
```

O jogador logado continua sem corpo, sem e-mail e sem captcha.

## 4. Mudanças, peça por peça

Os caminhos dos arquivos são os de hoje. Cada linha diz o que muda e por quê.

### 4.1 Segredo do ALTCHA (problema B)

O projeto já tem um padrão para isso: em produção, o `config-repo/` usa `${VARIAVEL}` sem
valor padrão (como `SPRING_DATASOURCE_PASSWORD`), e o Spring não sobe sem a variável.

| Arquivo | Mudança |
|---|---|
| `app/src/main/resources/application.yml` | Tirar o bloco `altcha.secret` e o valor padrão |
| `config-repo/jogo-acoes-docker.yml` | `altcha.secret: ${ALTCHA_SECRET:<valor só de desenvolvimento>}` |
| `config-repo/jogo-acoes-staging.yml`, `config-repo/jogo-acoes-production.yml` | `altcha.secret: ${ALTCHA_SECRET}`, sem padrão |
| `app/src/test/resources/application.yml` | Já tem o próprio segredo; confirmar que continua |
| `README.md` e `memory/processo/ambientes.md` | Citar `ALTCHA_SECRET` entre as variáveis obrigatórias de staging e produção |

Teste: um teste de integração que sobe o contexto sem o segredo e espera a falha na subida. Ele
segue o modelo do `ProductionProfileSuppressesLoggingAspectsTest`.

### 4.2 Formato do token: usar o padrão do ALTCHA

Hoje o `encodeToken` monta um envelope próprio do projeto: `challenge`, `counter`, `derivedKey` e
`time`, todos no mesmo nível. As duas bibliotecas, Java 2.0.3 e Python 2.6.0, já têm um formato
padrão, `{"challenge": …, "solution": …}` em base64:
- **Java:** `Altcha.parsePayload` e `Altcha.verifySolution(String, …)`;
- **Python:** `Payload(...).to_base64()`.

O formato padrão traz três ganhos:
- o `verify()` encolhe, porque o `decodeChallenge` e o `encodeToken` saem;
- a suíte Python monta o token com a biblioteca, sem copiar o formato do projeto;
- um frontend futuro pode usar o widget oficial do ALTCHA sem adaptação.

O sistema está em pré-produção, então mudar o formato não quebra cliente nenhum.

| Arquivo | Mudança |
|---|---|
| `app/src/main/java/…/captcha/AltchaCaptchaVerifier.java` | `verify()` com `Altcha.verifySolution(token, secret, kdf)`; sair `encodeToken` e `decodeChallenge` |
| `RequestCompetitionEntrySteps.java`, `EmailLinkUrlIntegrationTest.java` | Montar o token no formato padrão |

### 4.3 Custo configurável

O custo está fixo no código (`COST = 50_000`). Medido nesta sessão, em Python, com o algoritmo
de hoje (SHA-256 iterado e prefixo `00`):

| Custo | Tempo por tentativa | Tempo médio para resolver (cerca de 256 tentativas) |
|---|---|---|
| 50 000 | ~42 ms | **~11 s** |
| 1 000 | ~0,8 ms | ~0,2 s |

Na suíte black-box, 11 segundos por entrada pesam. O gerador de dados (`blackbox-tests/seed/`)
chama `public_entry_new_player` várias vezes e levaria minutos.

O custo passa a ser a propriedade `altcha.cost`:
- **padrão 50 000**, o valor de hoje;
- **`docker`:** um valor baixo, por exemplo 1 000, no `config-repo/jogo-acoes-docker.yml` ou no
  `docker-compose.blackbox.yml`;
- **staging e produção:** o padrão.

A dificuldade do captcha é um parâmetro de operação, não código de teste: a aplicação faz a
mesma coisa em todo ambiente, só o número muda. Por isso, a meu ver, isso não fere a regra da
constitution.

| Arquivo | Mudança |
|---|---|
| `AltchaCaptchaVerifier.java` | Ler `altcha.cost` (`@Value` ou uma classe `@ConfigurationProperties`) |
| `config-repo/jogo-acoes-docker.yml` | `altcha.cost` baixo |

### 4.4 Endpoint do desafio (problema A)

O projeto é contract-first: primeiro o contrato, depois o código.

| Arquivo | Mudança |
|---|---|
| `docs/openapi.yaml` | `GET /captcha/challenge`, `x-roles: []` (público), resposta `200` com o desafio no formato do ALTCHA (`parameters` + `signature`), e a tag `captcha` |
| `app/src/main/java/…/captcha/CaptchaController.java` (novo) | Implementa a interface gerada e chama `createChallenge()` |
| `app/src/main/java/…/captcha/CaptchaSecurityConfigContributor.java` (novo) | `permitAll` na rota, como o `LoginSecurityConfigContributor` |
| `docs/openapi.yaml`, descrição de `requestOrConfirmEntry` | Dizer de onde vem o `captchaToken` |

Os testes de consistência do OpenAPI (rotas e papéis) passam a cobrir a rota nova sem mudança.

Testes:
- **integração:** o endpoint responde sem login, com um desafio assinado que o `verify()` aceita
  depois de resolvido;
- **aceitação:** se a Leila preferir, os *steps* Cucumber passam a pedir o desafio pelo endpoint
  em vez de chamar o `createChallenge()` direto (decisão D5).

Gerar o desafio é barato: não há busca, só números aleatórios e um HMAC. Então o endpoint não
abre um caminho de abuso que precise de limite próprio.

### 4.5 A suíte black-box resolve o desafio

A biblioteca `altcha` 2.6.0 do PyPI tem o módulo `altcha.v2`, com `solve_challenge` e
`Payload.to_base64`. Pela leitura do código, ela deriva a chave do mesmo jeito que a biblioteca
Java: o contador vai como 4 bytes *big-endian* depois do nonce, e o SHA é iterado. Isso ainda
**precisa de prova** num teste: é a primeira coisa da fase vermelha.

| Arquivo | Mudança |
|---|---|
| `blackbox-tests/pyproject.toml` | Dependência `altcha` |
| `blackbox-tests/common/captcha.py` (novo) | `solved_captcha_token(client)`: pede o desafio pelo cliente gerado, resolve com `altcha.v2.solve_challenge` e devolve `Payload(...).to_base64()` |
| `blackbox-tests/seed/factories.py` | `entry_request` sem o `captcha_token=""` padrão |
| `blackbox-tests/seed/flows.py:126` | Usar o token resolvido |
| `blackbox-tests/features/steps/public_competition_entry_steps.py:63-71` | Idem |
| `blackbox-tests/features/steps/manage_active_sessions_steps.py:75` | Idem |
| `blackbox-tests/features/public_competition_entry.feature` | Descrição e passo: "after solving the CAPTCHA challenge" no lugar de "with an empty CAPTCHA token" (FEA-006); cenário novo: um token vazio é recusado |

### 4.6 Remover o desvio (problema C)

Depois da 4.5, nada mais depende do desvio. O perfil `blackbox` só existe para o captcha (o
`BlackboxDataSeeder` já saiu na 05-026), então ele some inteiro. O overlay
`docker-compose.blackbox.yml` continua, por causa do JaCoCo e do `ADMIN_EMAIL`.

| Arquivo | Mudança |
|---|---|
| `app/src/main/java/…/captcha/AlwaysPassCaptchaVerifier.java` | Apagar |
| `app/src/main/resources/application-blackbox.yml` | Apagar |
| `AltchaCaptchaVerifier.java` | Tirar o `@ConditionalOnProperty` |
| `app/src/test/java/…/blackbox/BlackboxProfileIntegrationTest.java` | Apagar (o pacote `blackbox/` de teste fica vazio) |
| `docker-compose.blackbox.yml` | `SPRING_PROFILES_ACTIVE: docker`; comentário do topo |
| `scripts/cloud-up.sh:264` | `SPRING_PROFILES_ACTIVE=docker` |
| `docker-up.conf.example`, `README.md` (seção "Ambiente de testes blackbox", tabela de perfis, linha 310) | Tirar "captcha sempre aceito". A linha 310 hoje fala em "pedido de login", mas o captcha é da entrada pública |
| `blackbox-tests/README.md:27-28` | Tirar o item do captcha |
| `docs/disciplina/caderno-de-testes.md` (seção 3 e roteiro 4) | O caderno também depende do captcha vazio e do perfil `blackbox`; muda junto, na revisão do caderno (TST-009) |

Sobre a interface `CaptchaVerifier`: com uma implementação só, ela poderia sair (skill
`code-simplification`). A proposta é **manter**, porque ela separa o serviço de competição da
biblioteca ALTCHA e custa pouco. Fica como decisão D6.

### 4.7 Teste de unidade do verificador (TST-007)

O `AltchaSmokeTest` sai, e entra um `AltchaCaptchaVerifierTest` de unidade, com given/when/then:

- desafio resolvido é aceito;
- token vazio ou nulo é recusado;
- desafio assinado com outro segredo é recusado;
- desafio expirado é recusado;
- resposta adulterada é recusada;

O caso "token reutilizado é recusado" depende do banco. Ele fica num teste de integração, na seção 4.8,
porque um mock do repositório só conferiria a chamada (constitution, "Critério para mock").

### 4.8 Bloqueio de reuso do token (APP-033, D3)

O `verify()` passa a gravar o nonce de cada desafio aceito. Um nonce que já está gravado faz o token ser
recusado. A chave primária garante que, de dois pedidos simultâneos com o mesmo token, só um passa.

| Arquivo | Mudança |
|---|---|
| `app/src/main/resources/db/migration-jogo-acoes/V10__create_captcha_used_challenge.sql` (novo) | Tabela `captcha_used_challenge`: `nonce` (chave primária) e `expires_at` |
| `app/src/main/java/…/captcha/UsedChallenge.java` e `UsedChallengeRepository.java` (novos) | Entidade e repositório da tabela |
| `AltchaCaptchaVerifier.java` | Depois de conferir assinatura, validade e resposta: apagar os nonces expirados e gravar o nonce; se a chave já existir, recusar |

Efeito colateral aceito: o token é gasto mesmo quando o pedido falha depois da verificação, por
exemplo com 422 ou 503, e o cliente pede um desafio novo.

Testes:
- **integração:** o mesmo token, usado duas vezes, é aceito na primeira e recusado na segunda;
- **persistência** (`@DataJpaTest`): os nonces expirados são apagados na gravação, e os válidos ficam.

## 5. Decisões para a Leila

| # | Pergunta | Proposta da sessão |
|---|---|---|
| D1 | Uma spec só, ou o segredo (4.1) numa spec pequena antes? | O segredo antes: é segurança, é P e não depende do resto. **Resolvida** (Leila, 2026-12-17). |
| D2 | Nome da rota | `GET /captcha/challenge`. **Resolvida** (Leila, 2026-12-17). |
| D3 | **Reuso do token.** Hoje um token resolvido vale por 5 minutos e pode ser usado várias vezes: cada uso manda um e-mail. Guardar os desafios já usados até expirarem? | Incluir: uma tabela pequena com o nonce e a validade. O `app` não tem tarefa agendada, então os registros expirados são apagados na própria gravação, sem `@Scheduled` novo. Sem isso, o captcha não limita o envio de e-mails. **Resolvida** (Leila, 2026-12-17): incluir, como na seção 4.8 |
| D4 | Custo no ambiente `docker` | 1 000 (~0,2 s em Python). **Resolvida** (Leila, 2026-12-17). |
| D5 | Os *steps* Cucumber pedem o desafio pelo endpoint? | Sim: assim a aceitação passa pelo mesmo caminho do cliente real. **Resolvida** (Leila, 2026-12-17). |
| D6 | Manter a interface `CaptchaVerifier`? | Manter. **Resolvida** (Leila, 2026-12-17). |
| ~~D7~~ | ~~Staging e produção já definem `ALTCHA_SECRET` fora do repositório?~~ | **Resolvida** (Leila, 2026-12-17): staging e produção ainda não foram criados. B fica confirmado, como risco do primeiro deploy |

## 6. Fora desta proposta

- **Frontend com o widget do ALTCHA:** não há frontend. O formato padrão (4.2) só deixa o
  caminho aberto.
- **Limite de requisições por IP no endpoint de entrada:** outro tipo de proteção, que nenhum
  achado pede hoje.
- **Trocar o algoritmo** (por exemplo PBKDF2 ou Argon2): o SHA iterado serve.

## 7. Riscos

| Risco | Mitigação |
|---|---|
| As bibliotecas Python e Java não baterem | Primeiro teste da fase vermelha: a suíte resolve um desafio real do `app` e o `app` aceita |
| A suíte black-box ficar lenta | `altcha.cost` baixo no `docker` (4.3) |
| Esquecer `ALTCHA_SECRET` num deploy | É a intenção: o `app` não sobe, e o erro diz o nome da variável |

## 8. O que mudou no `analise.md` (2026-12-17)

| Achado | Mudança |
|---|---|
| APP-001 | "Muda comportamento?" passa a **sim**, por causa da rota nova, e a decisão vira "fazer (spec própria)". A descrição aponta para este documento |
| APP-031 (novo) | Sem endpoint de desafio: nenhum cliente real gera um `captchaToken` válido. Alta, M, sim, fazer (com APP-001) |
| APP-032 (novo) | Segredo do ALTCHA com valor padrão público. Alta, P, sim (o `app` deixa de subir sem a variável), fazer antes do primeiro deploy. Evidência confirmada (D7) |
| APP-033 (novo) | Um token resolvido serve para vários pedidos por 5 minutos. Média, P, sim, fazer (com APP-001) |
| FEA-006 | Aponta para a seção 4.5 |
| TST-007 | Aponta para a seção 4.7 |
| Contador da revisão | Passou de 69 para 72 achados |
