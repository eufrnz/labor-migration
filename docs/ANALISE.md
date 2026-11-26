# Labor: análise do sistema Laravel (Fase 0)

- **Repositório original:** github.com/devmarcolino/labor (clonado em `projects/labor-original`, commit `3d9ce40`, 76 commits)
- **Stack original:** Laravel 10, PHP 8.1+, MySQL, Blade + Alpine.js + Tailwind 3 + Flowbite + Preline, Vite, PWA
- **Data da análise:** 2026-11-26

**O que é o sistema.** Labor é um app mobile-first (PWA) de vagas freelance no estilo "Tinder". O **trabalhador** (worker) desliza cards de vagas próximas e dá duplo toque para se candidatar. A **empresa** desliza cards com o melhor candidato de cada vaga, aprova ou rejeita, conversa por chat, escala o trabalhador, confirma o dia trabalhado (o que gera um gasto) e avalia o trabalhador.

Convenção usada nas referências: `arquivo:linha` é relativo à raiz do repositório original.

---

## 1. Rotas

### 1.1 `routes/web.php`

Todas as rotas passam pelo grupo `web` (sessão, CSRF, cookies e `PWAMiddleware`).

#### Públicas

| Método | URI | Ação | Linha |
|---|---|---|---|
| GET | `/` | view `index` (carrossel de boas-vindas) | 30 |
| GET | `/choose` | view `choose` (Trabalhador / Empresa) | 31 |
| GET | `/sw.js` | arquivo `public/sw.js` com headers de SW | 34 |
| GET | `/manifest.webmanifest` | manifest PWA | 42 |

#### Worker visitante (`guest`)

| Método | URI | Ação | Linha |
|---|---|---|---|
| GET | `/workers/auth` | view `workers.auth` | 56 |
| GET/POST | `/workers/login` | `AuthenticatedSessionController@create/store` | 59-60 |
| GET/POST | `/workers/register` | `RegisteredUserController@create/store` | 62-63 |

#### Worker logado (`auth:web`)

| Método | URI | Ação | Linha |
|---|---|---|---|
| GET | `/workers/chat/{empresa}/mensagens` | closure: mensagens JSON worker↔empresa | 69 |
| GET/POST | `/workers/chat/{empresa}` | `WorkerChatController@chatWithEmpresa` | 87 |
| GET | `/workers/responder-perguntas` | closure: view `workers.responder-perguntas` | 89 |
| POST | `/workers/salvar-respostas` | `WorkerRespostaController@salvarRespostas` | 95 |
| GET | `/workers/settings` | closure: view (**duplicada** na linha 127) | 97 |
| GET | `/workers/rating` | `ProfileController@rating` | 101 |
| POST | `/workers/perguntas-habilidade` | `ProfileController@perguntasPorHabilidade` | 103 |
| POST | `/workers/salvar-respostas-perguntas` | `ProfileController@salvarRespostasPerguntas` | 105 |
| GET | `/workers/dashboard` | closure: view + `Skill::with('perguntas.opcoes')` | 108 |
| GET | `/workers/chat` | closure: view `workers.chat` | 116 |
| GET | `/workers/account` | `ProfileController@edit` | 119 |
| PATCH | `/workers/account` | `ProfileController@update` (onboarding) | 120 |
| POST | `/workers/account/photo` | `ProfileController@updatePhoto` | 121 |
| POST | `/workers/logout` | `AuthenticatedSessionController@destroy` | 125 |
| GET | `/workers/settings` | `ProfileController@settings` | 127 |
| GET | `/workers/address` | `ProfileController@editAddress` | 129 |
| PATCH | `/workers/update-address` | `ProfileController@updateAddress` | 130 |
| GET | `/workers/empresa-info/{empresa}` | `WorkerScheduleController@empresaInfo` | 132 |
| GET | `/workers/schedule` | `WorkerScheduleController@index` | 134 |
| POST | `/workers/desistir-vaga` | `WorkerScheduleController@desistirVaga` (**sobrescrita** na linha 232) | 135 |
| GET | `/workers/skills` | `ProfileController@editSkills` | 137 |
| PATCH | `/workers/update-skills` | `ProfileController@updateSkills` | 142 |
| DELETE | `/workers/skills/{id}/remove` | `ProfileController@removeSkill` | 147 |
| POST | `/vagas/visualizar` | `VisualizacaoVagaController@registrar` | 156 |
| POST | `/vagas/curtir` | `CandidaturaController@store` (candidatura) | 162 |
| GET | `/workers/vagas-curtidas` | `VagaCurtidaController@index` (view inexistente) | 165 |
| GET/PATCH | `/workers/account/info` | `ProfileController@editInfo/updateInfo` | 167-171 |
| PUT | `/workers/password` | `ProfileController@updatePassword` | 175 |
| GET | `/workers/vagas-curtidas-json` | closure: `VagaCurtida` do usuário | 178 |
| POST | `/vagas/interagir` | `VagaCurtidaController@interagir` (grava no cache) | 184 |
| GET | `/workers/vagas-interacoes-json` | closure: interações do cache | 187 |

#### Empresa visitante (`guest`)

| Método | URI | Ação | Linha |
|---|---|---|---|
| GET | `/enterprises/auth` | view | 201 |
| GET/POST | `/enterprises/login` | `EnterpriseLoginController@create/store` | 204-205 |
| POST | `/enterprises/account/photo` | `EnterpriseProfileController@updatePhoto` (**dentro de `guest`**) | 207 |
| GET/POST | `/enterprises/register` | `RegisteredEnterpriseController@create/store` | 209-210 |

#### Empresa logada (`auth:empresa`)

| Método | URI | Ação | Linha |
|---|---|---|---|
| GET | `/enterprises/vagas` | `EnterpriseVagaController@list` | 216 |
| GET | `/enterprises/analytics` | `EnterpriseAnalyticsController@index` | 219 |
| GET | `/enterprise/api/feed` | `CandidatoFeedController@feed` | 225 |
| GET | `/enterprise/api/vaga/{id}/candidatos` | `CandidatoFeedController@candidatosModal` | 226 |
| POST | `/escala/{id}/confirmar` | `EscalaController@confirmarEscala` | 229 |
| POST | `/enterprises/remover-escala` | `EscalaController@removerEscala` (sobrescrita na 295) | 230 |
| POST | `/enterprises/remover-usuario-escala` | `EscalaController@removerUsuarioEscala` (sobrescrita na 296) | 231 |
| POST | `/workers/desistir-vaga` | `EscalaController@desistirVaga` (**esta é a que vale**) | 232 |
| POST | `/avaliar-freelancers` | `EnterpriseScheduleController@salvarAvaliacao` | 234 |
| GET/POST | `/enterprises/chat/{user}/{vaga}` | `EnterpriseChatController@chatWithUser` | 236 |
| POST | `/enterprise/candidatos/curtir` | `CandidatoCurtidoController@store` | 239 |
| POST | `/enterprise/candidatos/rejeitar` | `CandidatoCurtidoController@rejeitar` | 240 |
| GET | `/enterprises/dashboard` | closure: view | 245 |
| GET | `/enterprises/vagas/create` | `EnterpriseVagaController@create` (view inexistente) | 249 |
| POST | `/enterprises/vagas` | `EnterpriseVagaController@store` | 252 |
| GET/PATCH | `/enterprises/account-info` | `EnterpriseProfileController@editInfo/updateInfo` | 256-260 |
| PUT | `/enterprises/password` | `EnterpriseProfileController@updatePassword` | 264 |
| DELETE | `/enterprises/vagas/delete/{id}` | `EnterpriseVagaController@destroy` | 267 |
| PATCH | `/enterprises/vagas/concluir/{id}` | `EnterpriseVagaController@concluir` | 270 |
| GET | `/enterprises/settings` | `EnterpriseProfileController@settings` | 273 |
| GET | `/enterprises/chat` | closure: view (lista de candidatos curtidos) | 276 |
| POST | `/enterprises/chat/scale` | `ChatController@scaleUser` (cria escala) | 278 |
| GET/PATCH | `/enterprises/account` | `EnterpriseProfileController@edit/update` (onboarding) | 280-281 |
| POST | `/enterprises/logout` | `EnterpriseLoginController@destroy` | 284 |
| GET/PATCH | `/address` | `EnterpriseProfileController@editAddress/updateAddress` (sem prefixo) | 287-291 |
| GET | `/enterprises/schedule` | `EnterpriseScheduleController@index` | 294 |
| POST | `/enterprises/remover-escala` | `EnterpriseScheduleController@removerEscala` | 295 |
| POST | `/enterprises/remover-usuario-escala` | `EnterpriseScheduleController@removerUsuarioEscala` | 296 |
| GET | `/enterprises/jobs` | view `enterprises.jobs` (inexistente) | 297 |

> **Atenção:** no Laravel, quando dois registros usam o mesmo método e a mesma URI, **o último registrado vence**. Por isso valem as linhas 232, 295 e 296.

### 1.2 `routes/api.php`

Prefixo `/api`, grupo `api` com throttle de 60/min.

| Método | URI | Middleware | Ação | Linha |
|---|---|---|---|---|
| GET | `/api/user` | `auth:sanctum` | retorna o usuário | 16 |
| POST | `/api/validate-field` | público | `ValidationController@check` (email/cpf/cnpj/telefone/username) | 21 |
| GET | `/api/vagas` | `web` + `auth` (guard web) | `Api\VagaController@index` (feed do worker) | 28 |
| GET | `/api/vagas/destaque` | `web` + `auth` | `Api\VagaController@destaque` (**método não existe**) | 29 |
| GET | `/api/vaga/{id}/melhor-candidato` | `web` + `auth` | `Api\VagaController@melhorCandidato` | 30 |
| GET | `/api/vaga/{id}/melhor-candidato-ia` | **público** | `melhorCandidatoIA` (**método não existe**) | 35 |

### 1.3 Outros arquivos de rotas
- `routes/auth.php` (Breeze: reset de senha, verificação de e-mail, confirm-password) **não é carregado** pelo `RouteServiceProvider` (`app/Providers/RouteServiceProvider.php:31-38`). Os controllers `ConfirmablePassword`, `EmailVerification*`, `NewPassword`, `Password`, `PasswordResetLink` e `VerifyEmail` são código morto.
- `routes/channels.php`: só define `App.Models.User.{id}`. O canal `chat.{a}.{b}` usado pelo chat **não tem autorização**.
- `routes/console.php`: só o `inspire` padrão. **Não há** Commands, Scheduler (`Console/Kernel.php` vazio), Jobs, Listeners, Mail nem Notifications.

---

## 2. Backend

### 2.1 Controllers: resumo do comportamento

| Controller | Responsabilidade | Observações principais |
|---|---|---|
| `Auth\AuthenticatedSessionController` | Login/logout do worker (guard `web`) | Usa `LoginRequest`, com rate limit de 5 tentativas |
| `Auth\EnterpriseLoginController` | Login/logout da empresa (guard `empresa`) | **Sem rate limit** |
| `Auth\RegisteredUserController` | Cadastro do worker: nome_real, username, email, cpf, telefone, datanasc (d/m/Y), senha | Loga automaticamente e vai para o dashboard |
| `Auth\RegisteredEnterpriseController` | Cadastro da empresa: nome_empresa, email, cnpj, telefone, ramo, senha | Idem |
| `Api\ValidationController` | Validação assíncrona de campo único (email/cpf/cnpj/telefone/username) usada no wizard | Pública |
| `Api\VagaController@index` | Feed do worker: vagas cuja `funcVaga` está nas skills do usuário, até 50, com distância Haversine ≤ 500 km, duração do horário e candidatos | Ver bugs |
| `Api\VagaController@melhorCandidato` | Ranking de candidatos (skills 30 + formulário 50 + perfil 20) e grava `nota_ia` | Não é chamado pelo front |
| `CandidaturaController@store` | Duplo toque do worker na vaga: cria a candidatura e calcula `nota_ia` = **média** dos pontos (1-5) | Escala diferente da anterior |
| `VagaCurtidaController` | `interagir` grava `{vaga_id: tipo}` no **cache** por 7 dias; `index` renderiza view inexistente | |
| `VisualizacaoVagaController` | Registra visualização (upsert user × vaga) | |
| `CandidatoFeedController` | `feed`: para cada vaga da empresa, o candidato não visto com maior `nota_ia`. `candidatosModal`: todos os não vistos | "Vistos" ficam no cache |
| `CandidatoCurtidoController` | `store` (aprovar → `candidatos_curtidos`) e `rejeitar` (candidatura `status=0`); ambos marcam "visto" no cache por 6 meses | |
| `ChatController@scaleUser` | Cria `escala_tb` a partir da vaga (data, horário, gasto) | `index`, `show` e `startConversation` sem rota (morto) |
| `EnterpriseChatController` / `WorkerChatController` | Chat 1:1 (GET renderiza, POST envia texto ou arquivo de até 20 MB), dispara `NovaMensagemEnviada` | Broadcast não funciona (ver §5) |
| `EscalaController` | `confirmarEscala` alterna pendente/confirmada e cria/apaga `gastos_empresas_tb` (snapshot de valor); `desistirVaga` | `criar` sem rota |
| `EnterpriseScheduleController` | Escalas agrupadas por vaga, remover escala/usuário, `salvarAvaliacao` (1-5 + comentário) | |
| `WorkerScheduleController` | Escalas do worker, desistir, info da empresa (modal) | |
| `EnterpriseVagaController` | Listar (com visualizações), criar (valor BR, data d/m/Y, horário "HH:mm - HH:mm", imagem), concluir (`status=0`, exige candidatos), excluir | |
| `EnterpriseAnalyticsController` | Total gasto e gasto por função (gráfico ApexCharts) | |
| `EnterpriseProfileController` / `ProfileController` | Perfil, onboarding (dados + endereço + foto + skills + respostas), endereço, info, senha, foto, skills | |
| `WorkerRespostaController` | Salva skills (`sync`) e respostas pergunta→opção com nota | |
| `ConversationController`, `NotificationController` | **Mortos** (sem rota; o model `Notification` não existe) | |

### 2.2 Form Requests e regras
- `Auth\LoginRequest`: email e password obrigatórios; rate limit de 5 por email+IP.
- `StoreUserRequest` e `ProfileUpdateRequest`: **não são usados** (colunas erradas, sobra do Breeze).
- `Rules\ValidaCpf` e `Rules\ValidaCnpj`: dígitos verificadores. **Serão portados** como `@Cpf`/`@Cnpj` (Bean Validation).

### 2.3 Models e relacionamentos

| Model | Tabela | Relações | Casts e extras |
|---|---|---|---|
| `User` (Authenticatable) | `user_tb` | `endereco` belongsTo End(`idEnd`); `respostas` hasMany UserHabilidadePergunta; `skills` belongsToMany Skill via `user_habilidades_tb` | `hidden: password` |
| `Empresa` (Authenticatable) | `empresa_tb` | `endereco` belongsTo End(`idEnd`) | `hidden: password` |
| `End` | `end_tb` | `user`, `empresa` hasOne | **Hook `saving`**: geocodifica no Nominatim quando o endereço muda |
| `Vaga` | `vagas_tb` | `candidaturas` hasMany; `empresa`, `skill` belongsTo | `dataVaga: date`, `valor_vaga: decimal:2` |
| `Candidatura` | `candidaturas_tb` | `user`, `vaga`; `respostas` (quebrado, ver bugs) | |
| `Skill` | `habilidades_tb` | `perguntas` hasMany | |
| `Pergunta` | `perguntas_tb` | `opcoes` hasMany | |
| `Opcao` | `opcoes_tb` | | `pontos` |
| `UserHabilidadePergunta` | `user_habilidade_perguntas_tb` | `opcao` belongsTo | |
| `CandidatoCurtido` | `candidatos_curtidos` | `user`, `empresa`, `vaga` | |
| `VagaCurtida` | `vaga_curtidas` | `vaga` | Nunca recebe insert (ver bugs) |
| `Escala` | `escala_tb` | `user`, `empresa`, `vaga` | |
| `Avaliacao` | `avaliacoes_tb` | `avaliador` (Empresa), `avaliado` (User), `escala` | |
| `GastosEmpresas` | `gastos_empresas_tb` | `escala`; `empresa` → **User (errado)** | |
| `Mensagem` | `mensagem_tb` | `remetente`/`destinatario` morphTo (sem morphMap, quebrado) | `horario: datetime` |
| `Conversation` | `conversations` | morto | |

Não existem Policies, Gates, Scopes, Mutators nem Accessors. A autorização é feita com `if` dentro dos controllers, de forma inconsistente.

### 2.4 Autenticação e autorização
- **Dois guards de sessão** (`config/auth.php:39-51`): `web` → `User` (worker) e `empresa` → `Empresa`. Os dois compartilham a mesma sessão/cookie, então o navegador pode estar logado como worker e como empresa ao mesmo tempo.
- Sanctum instalado, mas usado só em `/api/user`. Não há tokens.
- Papéis: apenas **WORKER** e **EMPRESA** (tabelas separadas). Não há admin.
- `Authenticate::redirectTo` manda para o login certo conforme o prefixo (`/enterprises/*` ou `/workers/*`).
- `RedirectIfAuthenticated` checa os dois guards.
- **Não existe**: reset de senha (o link "Esqueceu sua senha?" é `#`), verificação de e-mail, "lembrar de mim" funcional.

---

## 3. Banco de dados: schema final reconstruído

Depois de aplicar as 36 migrations em ordem (MySQL, InnoDB). Todas as tabelas têm `id BIGINT UNSIGNED PK` e `created_at`/`updated_at`, salvo indicação. **Nenhuma** usa soft delete.

| Tabela | Colunas (tipo, nulo, default) | Índices e FKs |
|---|---|---|
| `end_tb` | cep varchar(10)?, latitude decimal(10,8)?, longitude decimal(11,8)?, rua varchar(100)?, numero varchar(10)?, bairro varchar(50)?, cidade varchar(50)?, uf char(2)? | |
| `user_tb` | username varchar(50), email varchar(100), cpf varchar(14), datanasc date?, tel varchar(20)?, password varchar(255), fotoUser varchar(255)?, status tinyint=1, nome_real varchar(100)?, idEnd bigint? | UQ email, UQ cpf; FK idEnd→end_tb **ON DELETE CASCADE** |
| `empresa_tb` | nome_empresa varchar(100), email varchar(100), password, tel varchar(20), cnpj varchar(18), status tinyint=1, fotoEmpresa?, ramo varchar(100)?, desc_empresa text?, idEnd? | UQ email, UQ tel, UQ cnpj; FK idEnd→end_tb CASCADE |
| `vagas_tb` | idEmpresa?, tipoVaga varchar(100), valor_vaga decimal(10,2)?, dataVaga date?, horario varchar(50)? ("HH:mm - HH:mm"), status tinyint=1 (1 ativa, 0 concluída), descVaga text?, funcVaga **varchar(100)?** (guarda o id da habilidade), imgVaga varchar(255)? | FK idEmpresa→empresa_tb CASCADE |
| `candidaturas_tb` | idUser?, idVaga?, dataCandidatura date?, status varchar(50)? ("1" ativa, "0" rejeitada), nota_ia float? | FKs CASCADE; **sem UQ(idUser,idVaga)** |
| `habilidades_tb` | nomeHabilidade varchar(100) | |
| `user_habilidades_tb` | idUser?, idHabilidade? | FKs CASCADE; sem UQ |
| `perguntas_tb` | idHabilidade, texto varchar(255), tipo enum('cotidiano','socioemocional'), opcoes text? (legado) | FK CASCADE |
| `opcoes_tb` | idPergunta, texto varchar(255), pontos int | FK CASCADE |
| `user_habilidade_perguntas_tb` | idUser, idHabilidade, idPergunta, idOpcao (NOT NULL), nota int? | FKs CASCADE; **sem UQ(idUser,idPergunta)** |
| `visualizacao_vaga` | idUser?, idVaga?, status bool=1 | FKs CASCADE |
| `vaga_curtidas` | user_id, vaga_id | UQ(user_id, vaga_id); FKs CASCADE |
| `candidatos_curtidos` | empresa_id, user_id, vaga_id? | UQ(empresa_id,user_id,vaga_id); FKs CASCADE |
| `mensagem_tb` | remetente_id (idx), destinatario_id (idx), remetente_tipo enum('user','empresa'), destinatario_tipo enum, mensagem text?, arquivo varchar?, horario datetime=CURRENT, lida bool=0 | Sem FK (polimórfico) |
| `escala_tb` | idUser?, idEmpresa?, idVaga?, dataDiaria date, horario varchar(50)?, gastoTotal decimal(10,2)?, dataCriacao date?, status varchar=‘pendente’ (‘pendente’/‘confirmada’) | FKs CASCADE; **sem UQ(idUser,idVaga)** |
| `avaliacoes_tb` | id_avaliador (→empresa_tb, **sem cascade**), id_avaliado (→user_tb, sem cascade), escala_id? (CASCADE), nota tinyint (1-5), comentario text?, tipo_avaliacao enum('contratante','trabalhador')=‘contratante’ | |
| `gastos_empresas_tb` | empresa_id (→empresa_tb), vaga_id (→vagas_tb, **sem cascade**), escala_id (CASCADE), funcao varchar (id da skill como texto), valor decimal(10,2), data_confirmacao timestamp | IDX(empresa_id, data_confirmacao) |
| **Mortas** | `chat_tb`, `analise_ia_tb`, `formulario_tb`, `trabalhos_tb`, `conversations`, `mensagems` | Criadas e nunca usadas |
| Padrão Laravel | `users`? (não), `password_reset_tokens`, `failed_jobs`, `personal_access_tokens` | Não estão no repositório; o Breeze as criaria |

**Seeders** (`database/seeders/HabilidadesSeeder.php`):
- 3 habilidades: Comunicação, Resolução de Problemas, Trabalho em Equipe.
- 6 perguntas (2 por habilidade).
- 30 opções (5 por pergunta, de 5 a 1 pontos).

**Migrations problemáticas:**
- `2025_11_30_015431_add_horario_to_vagas_table.php` e `2025_12_03_205006_add_nota_to_user_habilidade_perguntas_tb.php` estão vazias.
- `2025_12_01_112716_mod_horario_to_vagas copy.php` é uma cópia (o nome tem espaço).

---

## 4. Frontend

### 4.1 Tecnologias
- **Blade puro** (sem Livewire, Inertia, Vue ou React) com **Alpine.js 3** para estado, **Tailwind 3.4** (`darkMode: 'class'`, `@tailwindcss/forms`, plugin Flowbite) e **Flowbite 3** (carrossel, modais, datepicker pt-BR).
- Variantes CSS do **Preline 3**.
- **interact.js** (swipe), **IMask** (máscaras), **ApexCharts** (analytics) e **axios** (bootstrap, quase sem uso).
- Também importados: jQuery e jquery-mask (sem uso relevante).
- Fonte: **Inter** (Google Fonts em `resources/css/app.css:8`). O `tailwind.config.js` declara Figtree, mas o `body` usa Inter.
- **Tema:** claro/escuro e **tamanho de fonte** (4 níveis: 14, 16, 18 e 20 px) salvos no `localStorage` (`resources/js/app.js:907-962`).
- CSS próprio: `.shadow-labor`, `.bg-labor`, `.border-match`, `.border-btn`, `.match-bg`, `.box`, corações flutuantes, `.swipe-left`/`.swipe-right` e o datepicker em sky-600.
- Cor primária: **sky-600** (`#0284c7`). `theme-color`: `#0ea5e9`.
- **PWA:** `public/manifest.webmanifest`, `public/sw.js` (network-first com fallback para `offline.html`) e registro em `app.js:11-41`.

### 4.2 Telas (35 views)

| Tela | Arquivo | Conteúdo principal |
|---|---|---|
| Boas-vindas | `index.blade.php` | Carrossel Flowbite com 3 SVGs e títulos sincronizados, botão "Começar" |
| Escolha | `choose.blade.php` | "Um clique, uma oportunidade." Trabalhador / Empresa |
| Auth (worker/empresa) | `workers/auth`, `enterprises/auth` | Entrar / Criar conta |
| Login (worker/empresa) | `workers/login`, `enterprises/login` | E-mail, senha, "lembrar de mim", link de senha morto |
| Cadastro worker | `workers/register` | **Wizard de 5 passos** com barra de progresso e validação assíncrona (`registrationForm`) |
| Cadastro empresa | `enterprises/register` | Wizard de 5 passos (`enterpriseForm`) |
| Dashboard worker | `workers/dashboard` | Header com navegação, **pilha de cards de vagas** (`cardStack`: duplo toque = candidatar com corações; arrastar > 150 px = recusar), últimas 3 candidaturas, conversas com empresas, **modal de onboarding** (dados + CEP/ViaCEP + foto + skills + questionário) |
| Dashboard empresa | `enterprises/dashboard` | **Pilha de cards de candidatos** (`enterpriseFeed`: duplo toque ou arrastar à direita = aprovar, à esquerda = rejeitar), última vaga com visualizações, modal de candidatos da vaga, onboarding da empresa |
| Vagas (empresa) | `enterprises/vagas-list` | Lista de vagas com visualizações e candidatos, concluir, excluir (modal), **modal de criação** (`jobCreateForm`) |
| Chat (listas) | `workers/chat`, `enterprises/chat` | Busca, cards de conversas (`partials/chat-*-card`, `curtidos-list`) |
| Chat 1:1 | `workers/chat-empresa`, `enterprises/chat-user` | Mensagens, envio de mídia; a empresa tem o botão "Escalar" com modal de confirmação |
| Escalas | `workers/schedule`, `enterprises/schedule` | Escalas por data e vaga, desistir (worker), confirmar dia, remover e **modal de avaliação** com estrelas (empresa) |
| Analytics | `enterprises/analytics` | Total gasto e gráfico ApexCharts por função |
| Conta | `workers/account`, `enterprises/account` | Avatar com upload, média das avaliações, menu (info, endereço, skills, avaliações, configurações, sair) |
| Info da conta | `*/account-info` | Editar dados e trocar senha |
| Endereço | `*/address` + `partials/address-edit-modal` | CEP com ViaCEP e IMask |
| Habilidades | `workers/skills` + `partials/skills-edit-modal` | Lista de skills, remover, wizard skill → perguntas → opções |
| Avaliações | `workers/rating` (worker), `enterprises/rating` (sem rota) | Lista de avaliações recebidas |
| Configurações | `*/settings` | Tema claro/escuro e tamanho de fonte (`settingsManager`) |
| Responder perguntas | `workers/responder-perguntas` | Formulário sem layout (legado) |

- **Componentes Blade:** `btn-primary`, `btn-outline`, `btn-outline-account`, `btn-red`, `btn-back`, `btn-account`, `btn-theme`, `input` (com spinner, check e erro do Alpine), `warn`, `toast`, `flash-manager`, `loading` (page loader), `spinner`, `header-guest`, `header-labor` e `enterprise-conversations`.
- **Assets:** `public/img/*` tem 50 arquivos (SVGs de ícones como home, chat, flame, star, map-pin etc., logos `logo-h.svg`, `lb-blue.svg` e `laboria.svg`, e ilustrações `auth.svg`, `cellphone.svg`, `like.svg` e `message.svg`), além de `favicon.ico`.
- **Faltam** `img/default-avatar.png` e `img/default-job-bg.jpg`, que são referenciados 25 vezes.
- **Há lógica de negócio dentro das views:** consultas Eloquent e `DB::` em `workers/dashboard.blade.php`, `workers/chat.blade.php`, `enterprises/dashboard.blade.php`, `responder-perguntas` etc.

---

## 5. Integrações, uploads e configuração

| Item | Detalhe |
|---|---|
| **Nominatim (OpenStreetMap)** | Geocodificação síncrona no hook `End::saving`, sem timeout. O User-Agent tem e-mail de exemplo, o que viola a política de uso |
| **ViaCEP** | Chamado direto do navegador (onboarding e modal de endereço) |
| **Pusher + Laravel Echo** | Scripts de CDN nas views de chat. `.env.example` tem `BROADCAST_DRIVER=log` e chaves vazias, e o canal privado não está autorizado. **O tempo real nunca funcionou**: o chat só carrega as mensagens ao abrir a tela |
| **Uploads** (disco `public`) | `fotos_perfil/` (2 MB no onboarding, 5 MB na tela de conta), `fotos_empresa/`, `vagas_img/` (2 MB), `chat-midias/` (imagem ou vídeo de até 20 MB) |
| **Cache** (driver `file`) | "Vagas interagidas" do worker (7 dias) e "candidatos vistos" da empresa (6 meses). **Estado de negócio guardado em cache** |
| **"IA"** | Não há IA. A nota é calculada por fórmula de pontos (houve um script Python no histórico, já removido). O arquivo `.txt` descreve o objetivo: nota de 0 a 100% e foto do melhor candidato no dashboard da empresa |
| **Deploy** | Dockerfile PHP 8.3 + Apache (Railway), `frankenphp.json` |
| **`.env.example`** | APP_*, DB_* (mysql), BROADCAST/CACHE/QUEUE/SESSION (file/sync), REDIS_*, MAIL_* (mailpit), AWS_*, PUSHER_*, VITE_PUSHER_*. Nenhum segredo real foi encontrado no histórico do git |

---

## 6. Bugs e falhas de segurança encontrados

Severidade: 🔴 crítica · 🟠 alta · 🟡 média · ⚪ baixa. Todos serão corrigidos na migração e registrados em `docs/FIXES.md`.

### 6.1 Segurança

| # | Sev. | Arquivo:linha | Problema |
|---|---|---|---|
| S1 | 🔴 | `resources/views/workers/chat-empresa.blade.php:94,129`, `resources/views/enterprises/chat-user.blade.php:107,109` | **XSS armazenado**: o texto da mensagem é inserido com `innerHTML`/`insertAdjacentHTML` sem escape. Qualquer worker ou empresa executa JS na sessão do outro lado |
| S2 | 🔴 | `routes/web.php:207` + `app/Http/Controllers/EnterpriseProfileController.php:176-188` | Upload de foto da empresa fica **dentro do middleware `guest`**: só aceita requisições não autenticadas (que quebram com 500 em `auth()->user()` nulo), e a empresa logada nunca consegue trocar a foto |
| S3 | 🟠 | `app/Http/Controllers/CandidatoFeedController.php:79-117` | **IDOR**: qualquer empresa lista os candidatos (nome, idade, cidade, foto) de **qualquer** vaga; falta checar o `idEmpresa` |
| S4 | 🟠 | `app/Http/Controllers/CandidatoCurtidoController.php:63-81` | **IDOR**: qualquer empresa rejeita candidaturas de vagas de outra empresa (`UPDATE candidaturas_tb` sem checar o dono) |
| S5 | 🟠 | `app/Http/Controllers/CandidatoCurtidoController.php:24-35` | Aprovar candidato não verifica se a vaga é da empresa nem se o usuário se candidatou |
| S6 | 🟠 | `routes/api.php:30` + `app/Http/Controllers/Api/VagaController.php:14-105` | `melhor-candidato` é acessível a **qualquer worker** logado e expõe dados de outros candidatos; ainda reescreve `nota_ia` |
| S7 | 🟠 | `app/Http/Controllers/ChatController.php:53-95` | A empresa escala qualquer usuário em sua vaga, mesmo quem nunca se candidatou |
| S8 | 🟠 | `app/Http/Controllers/EnterpriseScheduleController.php:32-53` | `salvarAvaliacao` não tem validação nenhuma: nota sem limite (ex.: 1000), `user_id` e `escala_id` arbitrários, avaliação duplicada, e 500 se `avaliacoes` vier vazio |
| S9 | 🟠 | `app/Http/Controllers/WorkerRespostaController.php:28-48`, `app/Http/Controllers/ProfileController.php:150-160,225-249` | **Manipulação da nota**: a opção enviada não é checada contra a pergunta, então o worker escolhe o id da opção com mais pontos de qualquer pergunta. Não há validação de tipos |
| S10 | 🟠 | `app/Http/Controllers/Auth/EnterpriseLoginController.php:17-34` | Login da empresa **sem rate limit** (força bruta) |
| S11 | 🟠 | `app/Http/Middleware/PWAMiddleware.php:22` | `Cache-Control: public, max-age=3600` em **todas** as respostas, inclusive páginas logadas e JSON com dados pessoais: proxies e CDN podem servi-las a outro usuário |
| S12 | 🟡 | `public/sw.js` (handler `navigate`) | O service worker guarda em cache **todas as páginas navegadas** (dashboard, chat, conta), que continuam acessíveis offline depois do logout |
| S13 | 🟡 | `ProfileController.php:165,262-263`, `EnterpriseProfileController.php:170`, `EscalaController.php:85`, `CandidatoCurtidoController.php:57,102` | Mensagem de exceção ou SQL devolvida ao cliente (vazamento de informação) |
| S14 | 🟡 | `app/Http/Controllers/CandidatoCurtidoController.php:14-17` | Loga o objeto do usuário autenticado e a request inteira (dados pessoais em log) |
| S15 | 🟡 | `Dockerfile` (etapa build: `cp .env.example .env`, `key:generate`) | A imagem de produção sai com `APP_DEBUG=true` e uma `APP_KEY` gerada no build, que fica igual para todos os containers |
| S16 | 🟡 | `app/Http/Controllers/Api/ValidationController.php:13-71` | Endpoint público permite **enumerar** e-mails, CPFs, CNPJs e telefones cadastrados |
| S17 | 🟡 | `app/Http/Controllers/EnterpriseChatController.php:16-84`, `app/Http/Controllers/WorkerChatController.php:16-77` | Qualquer worker ou empresa pode mandar mensagem e arquivo para qualquer outro (spam) sem relação prévia (candidatura ou curtida) |
| S18 | 🟡 | `resources/views/enterprises/chat-user.blade.php:85-86`, `resources/views/workers/chat-empresa.blade.php:61-62`, `resources/views/enterprises/schedule.blade.php:14`, `*/address.blade.php:15` | Scripts de CDN sem SRI. Alpine com versão flutuante (`3.x.x`) e **carregado duas vezes** |
| S19 | ⚪ | `resources/js/app.js:1065-1079` | O toast global monta o HTML com `innerHTML` a partir da mensagem do servidor |
| S20 | ⚪ | `app/Http/Controllers/ProfileController.php:99`, `app/Http/Controllers/EnterpriseProfileController.php:124` | CPF e CNPJ podem ser alterados no perfil **sem validação de dígitos** |
| S21 | ⚪ | `app/Http/Controllers/WorkerScheduleController.php:69-96` | Qualquer worker consulta e-mail e telefone de qualquer empresa |
| S22 | ⚪ | `config/auth.php:39-51` | Os dois guards compartilham uma sessão: o logout de um invalida a sessão inteira, e é possível estar logado nos dois papéis ao mesmo tempo |

### 6.2 Bugs funcionais

| # | Sev. | Arquivo:linha | Problema |
|---|---|---|---|
| B1 | 🔴 | `routes/web.php:135` vs `routes/web.php:232` | `POST /workers/desistir-vaga` é registrado de novo no grupo `auth:empresa`, e o último vence: **o worker não consegue desistir de escala** (cai no login) |
| B2 | 🔴 | `app/Http/Controllers/CandidaturaController.php:74` vs `app/Http/Controllers/Api/VagaController.php:66-67` | Dois algoritmos de nota: a candidatura grava a **média de 1 a 5** e o feed exibe como `match_percent`, então o card mostra "4% match" em vez de 0-100% |
| B3 | 🔴 | `app/Http/Controllers/ProfileController.php:6-7`, `app/Http/Controllers/EnterpriseProfileController.php:33,37` | `Password`/`Hash` com imports errados (ou sem import): **trocar senha dá 500** para worker e empresa |
| B4 | 🟠 | `app/Http/Controllers/Api/VagaController.php:186-190` | O feed do worker **não filtra `status=1`**: vagas concluídas e com data passada continuam aparecendo (contradiz a mensagem em `EnterpriseVagaController.php:124`) |
| B5 | 🟠 | `app/Http/Controllers/ProfileController.php:323`, `app/Http/Controllers/EnterpriseProfileController.php:93` | Grava em `idEndereco` (coluna inexistente e fora do `fillable`): endereço criado na tela de endereço **não é vinculado** e vira registro órfão a cada salvamento |
| B6 | 🟠 | `app/Http/Controllers/ProfileController.php:150-160` | Onboarding salva respostas sem `idHabilidade` (NOT NULL): insert falha, a transação desfaz **todo o onboarding** e o erro SQL aparece na tela |
| B7 | 🟠 | `app/Http/Controllers/ProfileController.php:40-59` | `salvarRespostasPerguntas` grava a coluna `resposta`, que foi removida, e não envia `idOpcao`: sempre falha |
| B8 | 🟠 | `routes/api.php:29,35` | `/api/vagas/destaque` e `/api/vaga/{id}/melhor-candidato-ia` apontam para métodos inexistentes (500). O `dashboardView` do front chama o primeiro |
| B9 | 🟠 | `app/Http/Controllers/Auth/RegisteredUserController.php:24` | Unicidade do e-mail do worker checada em `empresa_tb`: e-mail repetido de worker passa na validação e estoura 500 na constraint do banco |
| B10 | 🟠 | `app/Http/Controllers/EnterpriseVagaController.php:31-35`, `app/Http/Controllers/VagaCurtidaController.php:12-21`, `routes/web.php:297` | Views inexistentes (`enterprises.vagas-create`, `workers.vagas-curtidas`, `enterprises.jobs`): 500 |
| B11 | 🟠 | `app/Http/Controllers/CandidatoCurtidoController.php:90` | `Log` sem import no `catch`: o tratamento de erro lança outro erro |
| B12 | 🟠 | `VagaCurtidaController.php:23-36`, `CandidatoCurtidoController.php:28-40`, `CandidatoFeedController.php:33-34` | Interações e "vistos" ficam só no **cache em arquivo**. Ao limpar o cache ou depois de 7 dias, vagas recusadas e candidatos já avaliados voltam a aparecer. Não há histórico |
| B13 | 🟡 | `app/Http/Controllers/Api/VagaController.php:295` + `:272` | `number_format` usa vírgula de milhar ("1,234.5 km"), e `floatval` lê **1**: vagas a mais de 1000 km passam no filtro de 500 km |
| B14 | 🟡 | `app/Http/Controllers/Api/VagaController.php:195` | Usa `Skill->nome`, mas a coluna é `nomeHabilidade`: o título cai sempre no fallback. Também gera N+1 queries |
| B15 | 🟡 | `app/Http/Controllers/Api/VagaController.php:42-52` | `melhorCandidato` soma as respostas de **todas** as habilidades, não só da habilidade da vaga |
| B16 | 🟡 | `app/Http/Controllers/Api/VagaController.php:267-270` | Vaga sem coordenadas (geocodificação falhou) é descartada em silêncio: o worker pode ver o feed vazio |
| B17 | 🟡 | `app/Http/Controllers/WorkerScheduleController.php:92-93` | Lê `endereco->estado`, mas a coluna é `uf`: o estado sai sempre nulo no modal |
| B18 | 🟡 | `EnterpriseVagaController.php:99`, `ProfileController.php:357,373` + `resources/views/components/flash-manager.blade.php:13-18` | Flash com chave `sucess` (erro de digitação) e `danger`, que o flash-manager não exibe (só `success`/`error`): os toasts não aparecem |
| B19 | 🟡 | `resources/views/workers/login.blade.php:64`, `resources/views/enterprises/login.blade.php:62` | "Lembrar de mim" tem `value=""`, então `boolean('remember')` é sempre false. Se funcionasse, quebraria, porque não há coluna `remember_token` |
| B20 | 🟡 | `resources/js/app.js:1025` | Máscara de CNPJ errada (`00.000.0000/0000-00`, com 15 dígitos) |
| B21 | 🟡 | `resources/views/workers/responder-perguntas.blade.php:4,20` + `routes/web.php:90` | A rota passa `habilidade_id`, a view lê `idHabilidade` e o formulário envia o **texto** da opção como id |
| B22 | 🟡 | `public/img` | Faltam `default-avatar.png` e `default-job-bg.jpg` (25 referências): imagens quebradas |
| B23 | 🟡 | Pusher/Echo (§5) | Chat "em tempo real" não funciona: driver `log`, chaves vazias e canal sem autorização |
| B24 | 🟡 | `database/migrations/2025_11_03_145309_create_users_tb_table.php` (FK `idEnd`) | `ON DELETE CASCADE` no endereço: apagar um endereço **apaga o usuário ou a empresa** |
| B25 | 🟡 | Migrations de `candidaturas_tb`, `escala_tb`, `user_habilidade_perguntas_tb`, `user_habilidades_tb` | Faltam constraints de unicidade: condição de corrida gera duplicatas |
| B26 | 🟡 | `database/migrations/2025_12_04_090024_create_gasto_empresas_tb.php` (FK `vaga_id`) | FK sem cascade: provável erro ao excluir vaga com escala confirmada |
| B27 | ⚪ | `routes/web.php:97,127` | `/workers/settings` declarada duas vezes |
| B28 | ⚪ | `app/Models/GastosEmpresas.php:27` | `empresa()` aponta para `User` em vez de `Empresa` |
| B29 | ⚪ | `app/Models/Candidatura.php:28-35`, `app/Models/Mensagem.php:31-42` | Relações quebradas (`$this->vaga` dentro da definição; morphTo sem morphMap) |
| B30 | ⚪ | `app/Models/End.php:30-69` | Chamada HTTP síncrona e sem timeout dentro do `save` (o cadastro trava se o Nominatim estiver lento) |
| B31 | ⚪ | `app/Http/Controllers/VisualizacaoVagaController.php:12-30` | Não valida `vaga_id` (500 em FK) e sobrescreve `created_at` a cada visualização |
| B32 | ⚪ | Vários | Código morto: `ConversationController`, `NotificationController`, `ChatController@index/show/startConversation`, `EscalaController@criar`, `VagaController::calcularMelhoresCandidatos`, `routes/auth.php`, 6 tabelas mortas, 3 migrations vazias ou duplicadas, `StoreUserRequest`, `ProfileUpdateRequest`, `TestBroadcast`, `vite.config.js.timestamp-*` |
| B33 | ⚪ | `vite.config.js:17` | Host fixo `192.168.0.248` no servidor de dev |

### 6.3 Comportamentos estranhos, mas intencionais (serão mantidos)
- **Worker:** arrastar o card para **qualquer lado** recusa a vaga. Só o **duplo toque** candidata (`resources/js/app.js:229-288`, com o comentário "Sempre recusar vaga, independente do lado").
- **Empresa:** arrastar à direita ou dar duplo toque aprova; arrastar à esquerda rejeita.
- **Concluir vaga** exige pelo menos 1 candidato.
- **Confirmar escala** funciona como toggle (confirmar e desfazer), criando ou apagando o gasto.

---

## 7. Perguntas que dependem de você
1. **Chat em tempo real:** implemento de verdade (WebSocket/STOMP no Spring), que era a intenção original, ou mantenho o comportamento atual (carregar ao abrir)?
2. **"IA" do ranking:** mantenho a fórmula determinística (unificada em 0-100%, como pede o `.txt`) ou integro um modelo de IA real?
3. **Tabelas mortas** (`chat_tb`, `analise_ia_tb`, `formulario_tb`, `trabalhos_tb`, `conversations`, `mensagems`): o V1 do Flyway as reproduz fielmente; um V2 deve removê-las?
4. **Funcionalidades que existem só pela metade no original:** recuperação de senha, "lembrar de mim", página de vagas curtidas, `/enterprises/jobs`, `/enterprises/vagas/create`, vaga em destaque, avaliações da empresa. Implemento ou removo?
