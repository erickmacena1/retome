# Qualidade, testes e segurança — Retome

Versão: 1.4 — 2026-12-31

Este documento define os gates e a estratégia de testes específicos do Retome. A política compartilhada está em `.agents/instrucoes/qualidade-testes-e-seguranca.md`; as ferramentas aprovadas e suas versões estão em `docs/04-tecnologias.md`.

## Quality gates

| Gate | Ferramenta/comando | O que verifica | Onde roda |
|---|---|---|---|
| Formatação | `ktlintCheck` (correção local com `ktlintFormat`) | Estilo e formatação de Kotlin | Gate rápido, pre-commit e CI |
| Lint Android | `lintDebug` | Boas práticas Android, recursos, manifesto e possíveis erros | Gate rápido, pre-commit e CI |
| Análise estática | `detekt` | Complexidade, padrões suspeitos e regras Kotlin | Gate rápido, pre-commit e CI |
| Checagem de tipos | `compileDebugKotlin` | Compilação e tipagem Kotlin | Gate rápido, pre-commit e CI |
| Testes unitários | `testDebugUnitTest` | Regras de domínio (passatempos e sessão), persistência/migração, CSV, checkpoint, histórico e formatação | Gate rápido, pre-commit e CI |
| Build | `assembleDebug` | Empacotamento do APK de debug | Gate completo e CI |
| Testes instrumentados/UI | `connectedDebugAndroidTest` | Integração Android, Compose UI, catálogo de apps/ícones, SAF de pasta e arquivo com permissões persistentes, armazenamento, notificações e fluxos de sessão | Gate completo e CI (emulador API 36) |
| Verificação visual | Capturas do emulador comparadas com `docs/design/telas/` e `docs/02-interfaces.md` | Layout, textos, estados, temas claro/escuro e tamanhos de 360 a 430 dp | Agente nas etapas com interface; fora dos checks obrigatórios do CI |
| Varredura de segredos | `gitleaks git . --redact --no-banner` (CI/gate completo) e `gitleaks git --staged --redact --no-banner` (pre-commit) | Tokens, senhas e segredos no repositório ou em arquivos staged | Pre-commit, gate completo e CI |
| Dependências vulneráveis | `osv-scanner scan source -r .` sobre `gradle.lockfile` gerado pelo Gradle dependency locking | Vulnerabilidades conhecidas nas dependências | Gate completo e CI |
| CI | GitHub Actions, jobs `gate-rapido` e `gate-completo` | Reproduz os gates em cada PR e push de verificação | GitHub |
| Pre-commit | Hook local `.githooks/pre-commit` instalado com `git config core.hooksPath .githooks` (configuração local do repo) | Gate rápido + gitleaks em staged | Máquina local |

### Comandos oficiais dos gates

Os comandos ficam encapsulados em scripts versionados em `scripts/` para que agente, pre-commit e CI executem exatamente a mesma sequência. Os scripts e o workflow são protegidos por CODEOWNERS na Fase 7.

**Gate rápido** — `./scripts/gate-rapido.sh`:

```bash
./gradlew ktlintCheck detekt lintDebug compileDebugKotlin testDebugUnitTest
```

**Gate completo** — `./scripts/gate-completo.sh` (exige emulador API 36 em execução; no CI o job sobe o emulador):

```bash
./scripts/gate-rapido.sh
./gradlew assembleDebug connectedDebugAndroidTest
gitleaks git . --redact --no-banner
osv-scanner scan source -r .
```

- O pre-commit executa `./scripts/gate-rapido.sh` e `gitleaks git --staged --redact --no-banner`; se o hook não estiver instalado, a Fase 7 orienta a instalação.
- O gate completo deve rodar antes de declarar uma etapa pronta e é reproduzido no CI, onde os checks obrigatórios do PR se chamam `gate-rapido` e `gate-completo`.
- O CI deve usar `fetch-depth: 0` no checkout para o gitleaks varrer o histórico, fixar as actions por SHA e rodar o job completo em runner Linux com JDK 17, Android SDK 36, emulador API 36 e virtualização.
- A verificação visual não é check obrigatório do CI: é feita pelo agente com modelo que vê imagens, usando capturas do emulador e comparação com as referências, e não substitui o roteiro humano de marco.
- O formatador não deve reformatar Markdown nem quebrar linhas de prosa; `ktlint` atua apenas em arquivos Kotlin.

### Deltas do ciclo 01

- Os comandos oficiais dos gates rápido e completo e os checks obrigatórios do CI (`gate-rapido` e `gate-completo`) permanecem os mesmos; a mudança não exige gate novo nem ferramenta nova.
- Os novos testes unitários de domínio, persistência, migração, MIME, intents e permissões entram em `testDebugUnitTest` (gate rápido). Os testes instrumentados de catálogo de apps, SAF/OpenDocument, permissões persistentes e fixture `ACTION_VIEW` entram em `connectedDebugAndroidTest` (gate completo, emulador API 36).
- `ktlintCheck`, `detekt`, `lintDebug` e `compileDebugKotlin` passam a cobrir também os novos arquivos, o manifesto com `<queries>` e as dependências do ciclo; `osv-scanner` continua lendo os lockfiles regenerados e `gitleaks` continua varrendo segredos sem mudança.
- A suíte existente deve continuar passando sem remoção, desativação ou enfraquecimento; nenhum teste atual depende do cartão único nem do diálogo de nome, e `MainActivitySmokeTest` continua válido porque o título “Retome” permanece na nova Início.

### Deltas do ajuste do Marco 01 (Etapa 06a)

- Os comandos oficiais dos gates rápido e completo e os checks obrigatórios do CI (`gate-rapido` e `gate-completo`) permanecem os mesmos; sem ferramenta nem dependência nova.
- Testes novos/ajustados cobrem: preferência de aparência (`sistema` padrão, `claro`, `escuro`) com persistência, aplicação global e controle segmentado em Configurações; limite de 60 caracteres Unicode após trim, contador “N/60” e preenchimento pelo nome do arquivo; toque longo em cartão da Início (disponível, indisponível e bloqueado) abrindo “Editar passatempo” sem iniciar sessão e ação de acessibilidade “Editar [nome exibido]”; Histórico abrindo com Dia selecionado; vibração leve e som padrão da notificação inicial; transição estável ao abrir Configurações nos testes instrumentados (o flicker perceptível no aparelho real permanece pendente).
- Verificação visual do alinhamento vertical da lista de passatempos e do cartão agrupado no rodapé em claro/escuro e 360–430 dp; as imagens `07`, `08`, `10` e `12` são referências anteriores aos ajustes e vale o contrato textual.
- O roteiro `docs/testes/marco-01.md` foi atualizado com as novas verificações, sem remover ou enfraquecer as existentes, e revalidado por Erick em aparelho real com apontamentos não bloqueantes; permanece como referência de regressão.

## Skills externas para agentes

O projeto usa skills externas apenas como apoio opcional aos agentes; elas não substituem workflows do toolkit, este documento nem os gates. O conteúdo de `.agents/` é exclusivo do toolkit e não deve ser editado nem misturado com skills externas.

- **Fontes e versões fixadas:** `android/skills` (Google LLC, Apache-2.0), release `v1.0.28`, commit `8e780adf75c24cefcd8d0f239c4b9cd0a4227724` — https://github.com/android/skills/releases/tag/v1.0.28; e `gradle/gradle-skills` (Gradle, Apache-2.0), release `1.1.0`, commit `00b7790139dff32063976f98334b2a2301b50a9d` — https://github.com/gradle/gradle-skills/releases/tag/1.1.0.
- **Skills selecionadas (mínimo aprovado):** `security/android-permissions-security`, `security/android-intent-security`, `testing/testing-setup` e `system/edge-to-edge` (do `android/skills`), mais `gradle-best-practices` (do `gradle/gradle-skills`, versão `1.0.1`), preservando os nomes originais. Não instalar as demais skills desses repositórios sem nova aprovação.
- **Local no repositório:** `skills-externas/android/` com o layout relativo das skills Android, `skills-externas/gradle/gradle-best-practices/`, os respectivos `LICENSE.txt` e `skills-externas/README.md` registrando origem, versão, licença, data de atualização, skills instaladas e verificação de nomes.
- **Descoberta pelo agente:** `.pi/settings.json` com `"skills": ["../skills-externas/android", "../skills-externas/gradle"]`; os caminhos são relativos à pasta `.pi/` e as skills do toolkit em `.agents/skills/` continuam sendo carregadas normalmente. Tudo fica no repositório atual; não instalar em `~/.agents/`, `~/.pi/` nem em diretórios globais.
- **Instalação e atualização:** instalar e verificar na Fase 7; atualizar somente por substituição explícita do conjunto fixado em um commit, após revisar diff, licença e nomes; não usar `android skills add --all`, `npx skills add`, plugins globais, atualização automática, submódulo, symlink nem cópia do `main`.
- **Conflitos e precedência:** antes de instalar ou atualizar, conferir os nomes contra `designer`, `evolucao`, `executar-etapa`, `fechamento`, `projeto-novo` e `revisao`; em caso de colisão, não instalar a skill externa ou manter fork local renomeado e registrado no README. Em qualquer divergência, prevalecem workflows, instruções e gates do toolkit; skills externas não alteram `AGENTS.md` nem a definição de pronto.
- **Referências oficiais:** https://developer.android.com/tools/agents/android-skills, https://developer.android.com/tools/agents/android-cli, https://github.com/gradle/gradle-skills e https://blog.gradle.org/introducing-gradle-skills.

## Estratégia de testes

### Pirâmide adotada

1. **Testes unitários JVM (maioria):** regras puras, com relógio/ID e destinos de arquivo injetados e fakes; incluem `PastimeRules`, `PastimeMigration`, repositório/migração de preferências, MIME, montagem de intents, aceite de tipo, disponibilidade, reconciliação de permissões e `TargetAppLauncher`; rodam sem Android e dão feedback rápido.
2. **Testes instrumentados e de UI (emulador API 36):** integrações reais com Android — `ContentResolver`/SAF de pasta e de arquivo, armazenamento interno, `PackageManager`/catálogo de apps/ícones, `OpenDocument` e permissões persistentes, `NotificationManager`, serviço em primeiro plano, UsageStats/Acesso ao uso, abertura do app-alvo e da fixture com `ACTION_VIEW`, tela desligada, `FileProvider` e telas Compose com estados.
3. **Verificação visual pelo agente:** capturas reais do emulador em claro e escuro, nas larguras de 360–430 dp, comparadas com as referências atuais de `docs/design/telas/` (`01`, `05`, `06`, `07`, `08`, `09`, `10`, `11`, `12`) e com o contrato `docs/02-interfaces.md`; a imagem é referência visual e o texto é o contrato.
4. **Testes humanos de marco:** roteiros em `docs/testes/marco-NN.md`, executados por Erick no aparelho Samsung real com Android 16 e ReadEra, com checklists de segurança, visual e regressão; só o marco é concluído com o “aprovado”. O agente só pode atualizar o roteiro para refletir o que mudou, sem remover ou enfraquecer verificações.

Não há meta arbitrária de cobertura percentual: a exigência é cobrir os comportamentos críticos e os requisitos abaixo com testes significativos e determinísticos.

### O que testar por área

- **Regras e gerenciamento de passatempos:** `PastimeRules` com trim, limite de 60 caracteres Unicode, vazio removendo a personalização, `displayName` com fallback para `appLabel`, nomes duplicados e mesmo app em vários passatempos; extração do nome do arquivo sem a extensão final e com o mesmo limite; selecionar/trocar arquivo preenchendo o nome sem sobrescrever edição manual do formulário atual; reabrir e trocar atualizando o nome; desvincular limpando o nome; adicionar/editar/remover com ordem e identidade preservadas; remoção sem apagar arquivo do usuário, CSV ou histórico.
- **Persistência local de passatempos e migração:** chave JSON versionada no DataStore Preferences com `schemaVersion`, ordem de criação e round-trip de `Pastime`/`LinkedFile`; JSON corrompido, inválido ou com versão desconhecida exposto como erro de leitura sem sobrescrita silenciosa; falha de gravação mantendo os dados anteriores; migração de `PastimeMigration` com qualquer sinal v1 (boas-vindas, CSV/pasta ou nome salvo) gerando um passatempo sem arquivo do app antigo e preservando `customName`; instalação nova começando vazia; segunda execução idempotente; preferências existentes preservadas; configuração de passatempos nunca gravada no CSV nem no JSON de sessão.
- **Catálogo de apps, ícones e disponibilidade:** manifesto com `<queries>` para `MAIN`/`LAUNCHER` e `VIEW` de `content`; listagem de apps lançáveis instalados; rótulo e ícone obtidos em runtime com fallback genérico; app desinstalado, desativado ou sem intent de lançamento classificado corretamente e excluído da abertura; disponibilidade derivada com prioridade app > arquivo > tipo; `appLabel` atualizado quando disponível e usado como fallback quando indisponível; disponibilidade nunca persistida.
- **Arquivo vinculado, MIME, aceite e permissões:** `ACTION_OPEN_DOCUMENT` e nome via `OpenableColumns.DISPLAY_NAME` com fallback do último segmento; resolução de MIME pelo provedor e tabela local para EPUB, MOBI, AZW3, PDF, TXT, CBZ e CBR, tratando `null`, `*/*` e `application/octet-stream`; tipo conhecido não aceito mostrando erro e não salvando o vínculo; tipo desconhecido permitindo salvar com aviso; provedor sem permissão persistente não salvando o vínculo; permissão de leitura persistente obtida e sobrevivendo a reinício; troca, desvínculo e remoção liberando a URI quando não referenciada, mantendo URI compartilhada até o último vínculo e nunca liberando a URI de árvore da pasta do CSV; reconciliação de URIs órfãs; nunca copiar nem ler o conteúdo; não registrar URI, nome de arquivo ou nome personalizado em log, relatório ou CSV; abertura com `ACTION_VIEW` + URI + MIME + `setPackage` + `FLAG_GRANT_READ_URI_PERMISSION`, sem seletor, tratando `ActivityNotFoundException`, `SecurityException`, `FileNotFoundException` e falha do provedor sem iniciar sessão.
- **CSV e dados de sessão:** cabeçalho e ordem de colunas `aplicativo,atividade,inicio,fim,duracao_segundos` sem `PastimeId`, URI ou nome de arquivo; UTF-8; timestamps UTC ISO 8601 com milissegundos; escape RFC 4180 para vírgula, aspas e quebra de linha; duração inteira ≥ 60; `inicio` como identificador natural; `aplicativo` e `atividade` como snapshots de `appLabel` e `customName` capturados no início; leitura ignorando linhas inválidas ou com menos de 60 segundos; escrita append-only; serialização de escritas concorrentes; erro de leitura e de escrita.
- **Checkpoint e recuperação:** arquivo JSON por sessão em `filesDir/session-store/`, nome derivado de `inicio`, `estado=ativa|pendente`, escrita atômica; criação no início; atualização a cada minuto completo; conversão para pendente ao encerrar com ≥ 60 s; exclusão ao encerrar com < 60 s; recuperação de arquivo ativo órfão usando `ultimoCheckpointEm` como `fim`; isolamento de arquivo corrompido em quarentena sem afetar os demais.
- **Ordem e pendências:** pendências válidas processadas por `inicio` crescente; se uma pendência válida antiga falhar, a sessão atual também fica pendente e o CSV não recebe linha mais nova antes dela; arquivos independentes permitem criar novas sessões mesmo com pendências; nenhuma pendência bloqueia o uso nem exige popup; remoção do arquivo somente após gravação confirmada no CSV.
- **Sessão e tempo:** início no toque/registro antes de abrir o app-alvo, com ou sem arquivo vinculado; abertura normal de app ou `ACTION_VIEW` no app de destino; falha de abertura encerrando o serviço e removendo checkpoint sem CSV, pendência, histórico ou notificação final; serviço em primeiro plano monitorando o `targetPackage` capturado no início; notificação persistente “Sessão ativa · X min” com minutos arredondados para baixo e atualização ao menos a cada minuto; notificação inicial com som padrão/vibração leve; avisos “Bloco de N min concluído” nos múltiplos; encerramento ao sair do app-alvo, trocar de app, ir para a tela inicial ou bloquear a tela; encerramento sem notificação final abaixo de 60 s; notificação final “Sessão registrada: X min” a partir de 60 s; sessão única; dois passatempos do mesmo app continuam usando o mesmo monitoramento de pacote.
- **Permissões e boas-vindas:** primeira abertura; estado pendente/negado/concedido de Acesso ao uso e notificações; sem Acesso ao uso a Início fica bloqueada em vez de mostrar a lista e nenhuma sessão inicia; notificações negadas não bloqueiam a sessão e mostram o aviso com ação; status relidos ao retomar o app; abertura das telas do sistema; revogação de Acesso ao uso durante a sessão encerrando com o último instante válido.
- **Configurações, intervalo e nome:** intervalo de 5 a 120 com passos de 5 e entrada direta, validação inline, salvamento ao sair do campo e efeito nas sessões seguintes; campo “Nome” no formulário do passatempo (trim, limite de 60, vazio voltando ao `appLabel`, duplicados permitidos, sessões antigas preservando o nome gravado); escolha de pasta via SAF; conflito com “Cancelar”/“Substituir” sem mesclar; troca de pasta copiando o CSV; erro de escrita inline com quantidade de pendências e “Tentar novamente”/“Escolher outra pasta”; seção de permissões e reabertura das boas-vindas; controle de aparência “Sistema | Claro | Escuro” (padrão Sistema, persistência e aplicação imediata).
- **Histórico e exportação:** abertura com Dia selecionado por padrão e períodos correntes Dia/Semana/Mês no fuso local a partir de timestamps UTC; seção “Por passatempo” agrupando por `(aplicativo, atividade)` e nome exibido correto; dois passatempos do mesmo app com o mesmo nome agrupados conforme o CSV; totais e quantidade de sessões; estado vazio, carregando, erro de leitura e com dados; “Exportar” habilitado só com dados e compartilhamento via `FileProvider` sem alterar o CSV.
- **Visual e acessibilidade:** comparação das telas e estados atuais (`01`, `05`, `06`, `07`, `08`, `09`, `10`, `11`, `12`) com `docs/02-interfaces.md` em claro e escuro, nas larguras de 360–430 dp, com fonte ampliada, alvos de toque mínimos de 48 dp, contraste, rolagem, ausência de cortes/reticências, semântica de acessibilidade (incluindo toque longo “Editar [nome exibido]”) e foco visível; centralização vertical da lista de passatempos com cartão agrupado no rodapé.
- **Privacidade e segurança:** manifesto sem permissão de internet, sem serviço de acessibilidade e sem permissões amplas de armazenamento; `<queries>` apenas para `MAIN`/`LAUNCHER` e `VIEW` de `content`, sem `QUERY_ALL_PACKAGES`; permissões persistentes somente de leitura para arquivos e de leitura/escrita para a pasta do CSV; nenhum conteúdo de arquivo copiado, lido ou exposto; logs, relatórios, commits e capturas sem URI, nome de arquivo, nomes reais de passatempos/apps ou linhas reais do CSV; fixtures sintéticas; `sessoes.csv` fora do Git; gitleaks e OSV-Scanner sem achados; dependências travadas em `gradle.lockfile`.

### Riscos de segurança do ciclo 01

| Risco | Impacto | Mitigação e testes |
|---|---|---|
| Exposição de URI, nome de arquivo ou nome personalizado em logs, relatórios, capturas, testes ou CSV | Vazamento de dados de leitura do usuário | Nunca logar URI/nome/customName; CSV mantém apenas `aplicativo,atividade,inicio,fim,duracao_segundos`; fixtures sintéticas; testes de privacidade e checklist do roteiro humano |
| Permissão persistente ampla, órfã ou liberação acidental da pasta do CSV | Perda de acesso ou exposição de arquivos | Pedir somente leitura para arquivo (`OpenDocument`); `LinkedFilePermissionManager` libera apenas URI não referenciada, preserva URI compartilhada até o último vínculo, nunca libera a árvore do CSV e reconcilia órfãs; testes unitários e instrumentados com `dumpsys uri_grants` |
| Consulta ampla de pacotes ou permissões excessivas | Exposição desnecessária de apps instalados | `<queries>` restrito a `MAIN`/`LAUNCHER` e `VIEW` de `content`; sem `QUERY_ALL_PACKAGES`, internet ou acessibilidade; `lintDebug` e revisão do manifesto |
| Redirecionamento de intent ou vazamento de grant ao abrir o arquivo | Outro app recebe URI/dados ou o passatempo abre destino errado | `ACTION_VIEW` explícito com `setPackage` do app configurado, `FLAG_GRANT_READ_URI_PERMISSION` temporário, sem seletor e sem grant de escrita; testes de intent e instrumentado com fixture conferindo pacote, URI, MIME e grant |
| Cópia, leitura de conteúdo ou persistência de dados reais do arquivo | Violação de privacidade e armazenamento desnecessário | Acesso apenas a metadados (`DISPLAY_NAME`, MIME) e URI com permissão de leitura; nenhum stream de conteúdo ou cópia; testes com provedor fake e revisão de código |
| JSON/URI inválido, provedor hostil ou versão desconhecida | Crash, perda de configurações ou abertura indevida | Validar esquema `content://` e tratar exceções do provedor; JSON versionado não é sobrescrito silenciosamente; corrupção/versão desconhecida testadas; manter dados anteriores em falha |
| Migração duplicada ou perda de preferências na v1 | Passatempo duplicado ou configuração perdida | Migração idempotente por sinais de uso/configuração, preservando intervalo/pasta/boas-vindas; testes com e sem dados antigos e segunda execução |
| App desinstalado/desativado ou permissão revogada durante a abertura | Sessão fantasma ou crash | Revalidar disponibilidade e permissão antes de iniciar; capturar exceções; cancelar serviço/checkpoint sem CSV, pendência, histórico ou notificação final; testes unitários e instrumentados |
| Dependência nova vulnerável ou lockfile desatualizado | Vulnerabilidade conhecida ou build divergente | Fixar versões compatíveis no catálogo, regenerar lockfiles com `--write-locks`, rodar `osv-scanner` no gate completo e CI |

### Testes por etapa do ciclo 01

Os testes abaixo correspondem às Etapas 02–08 e aos marcos do Ciclo 01 definidos em `docs/06-plano-de-etapas.md`. Cada etapa deve entregar os testes indicados, manter a suíte existente passando e incluir a regressão dos fluxos críticos aplicável.

- **Fundação e linha de base:** suíte atual passando sem alteração; build com `navigation-compose 2.9.8` e lockfiles regenerados; teste/lint do manifesto com `<queries>`; verificação de que o app instala, abre e mantém o título “Retome”.
- **Domínio, persistência e migração:** testes unitários de `PastimeRules`, `Pastime`, repositório versionado (`observePastimes`/`create`/`update`/`delete`/`get`), round-trip JSON, corrupção/versão desconhecida, ordem, mesmo pacote/duplicados, `PastimeMigration` com e sem sinais v1 e idempotência; confirmar que CSV e JSON de sessão não recebem configuração de passatempo.
- **Integrações Android:** testes unitários com fakes de MIME (tabela, `null`, genérico, desconhecido), intents de lançamento/`ACTION_VIEW`, aceite de tipo, disponibilidade, `TargetAppLauncher` e reconciliação de permissões (URI compartilhada, pasta do CSV, órfãs); testes instrumentados de catálogo/ícone/rótulo, app desinstalado/desativado, `OpenDocument` com permissão persistente sobrevivendo a reinício, fixture recebendo URI/MIME/grant, tipo não suportado e `dumpsys uri_grants` antes/depois.
- **Telas e gerenciamento:** testes de ViewModel com fakes para carregando/vazio/lista/erro, adicionar/editar/remover, disponibilidade, falha de abertura e proteção de nome manual; testes Compose de lista, vazio, bloqueada, carregando, erro, seletor de app, formulário, vínculo/troca/desvínculo, confirmação de remoção, descarte, erros inline e semântica de acessibilidade; capturas em claro/escuro e 360–430 dp das telas `08` a `12` e das telas existentes afetadas.
- **Execução do passatempo e sessão:** testes unitários de ordem (sessão antes de abrir), cancelamento em falha sem CSV/pendência/histórico/notificação, snapshot `appLabel`/`customName`, flags e pacote da intent, monitoramento do `targetPackage` capturado e sessão única; instrumentados com fixture para app e arquivo, grant temporário, arquivo inválido, permissão revogada, app desativado/desinstalado e erros de provedor; regressão de sessão, notificações, CSV, checkpoint, pendências e recuperação.
- **Acabamento e regressão:** suíte completa (unitária e instrumentada); regressão de migração, mesmo app com vários passatempos, MIME genérico, troca/desvínculo/liberação de permissão, app indisponível e abertura com fixture; revisão de acessibilidade/temas/tamanhos; roteiro humano de marco com ReadEra e regressão dos fluxos de `marco-01.md`/`marco-02.md`; gate rápido e gate completo verdes.

### Dados de teste

- Fixtures e massas 100% sintéticas (`App de teste`, `Meu livro`, `Meu exercício`, `Meu arquivo.pdf`, timestamps fixos UTC); nunca usar nomes reais de passatempos, livros, arquivos ou linhas reais do `sessoes.csv` em testes, capturas, logs ou relatórios.
- Arquivos vinculados nos testes usam nomes sintéticos como `Meu livro.epub`, `Meu livro.mobi`, `Meu livro.pdf` e `Meu arquivo.txt`, com conteúdo sintético; pacotes e URIs de teste usam a fixture (`com.erickmacena.retome.fixture`, variante/segunda fixture quando necessário) e provedores sintéticos (`content://provedor-sintetico/...`).
- O ReadEra real é usado apenas na validação manual do roteiro humano, com arquivos EPUB/MOBI/PDF sintéticos; a automação no emulador usa a fixture, nunca o app real.
- Testes de arquivo usam diretórios temporários isolados por teste; testes de dispositivo usam armazenamento interno do app/emulador.
- Datas e relógio são injetados nos testes unitários para evitar dependência do horário real.

### Roteiros humanos e rastreabilidade

- Cada marco terá roteiro em `docs/testes/marco-NN.md` (criado na Fase 6) com passos, dados sintéticos, resultado esperado, checklist de segurança, checklist visual, checklist de regressão e tabela de resultado por execução.
- Os roteiros `docs/testes/marco-01.md` e `docs/testes/marco-02.md` foram atualizados na Fase 6 do Ciclo 01 para a nova Início, o gerenciamento de passatempos, o campo “Nome”, o arquivo vinculado, a seção “Por passatempo” e a regressão, sem remover ou enfraquecer verificações. Eles permanecem como referência dos fluxos críticos de regressão (permissões/boas-vindas, intervalo/pasta do CSV, sessão/notificações, recuperação/pendências, Histórico/exportação).
- `docs/testes/regressao.md` ainda não existe (é criado após o primeiro fechamento); quando existir, deve ser lido e mantido como referência dos fluxos críticos.
- A verificação final em aparelho Samsung real com Android 16 valida o que o emulador não garante: detecção de primeiro plano via UsageStats, notificações e canais, otimizações de bateria do fabricante, tela desligada, abertura do ReadEra com EPUB/MOBI/PDF e comportamento de sons/vibração.
- A validação manual do ciclo também deve cobrir: adicionar ReadEra com e sem nome; dois passatempos do ReadEra com arquivos sintéticos diferentes; nome preenchido pelo arquivo e nome manual preservado no formulário; reabrir e trocar arquivo; desvincular limpando o nome e liberando a permissão; comportamento de importação/duplicação do ReadEra; app desinstalado/desativado; arquivo movido/apagado/permissão revogada; limite de permissões persistentes com vários passatempos; e regressão de CSV/Histórico/Configurações/sessão atual.
- O agente não pode remover, desativar ou enfraquecer testes ou gates para fazer uma etapa passar; mudanças em testes existentes só ocorrem quando o requisito correspondente mudou, com justificativa no relatório e aprovação.

## Definição de pronto (específica do projeto)

- Gate rápido passando no pre-commit e no CI, e gate completo passando antes de declarar a etapa pronta (ou pendência registrada quando o emulador não estiver disponível, sem declarar a etapa pronta).
- Testes novos/ajustados cobrindo o comportamento entregue e os requisitos da etapa; nenhum teste ou gate enfraquecido.
- Verificação visual feita pelo agente em etapas com interface, comparando capturas com as imagens e o contrato; se não for possível verificar, registrar “visual não verificado pelo agente”, gerar checklist visual e não substituir por inspeção de código.
- Sem segredos, dados reais de passatempo, URI/nome de arquivo real ou `sessoes.csv` versionados; privacidade e permissões mínimas respeitadas, incluindo `<queries>` restrito e permissões persistentes só de leitura para arquivos.
- Relatório curto da etapa, atualização de `PROGRESS.md` e `docs/historico.md`; em etapa de marco, roteiro `docs/testes/marco-NN.md` conferido/atualizado e validação humana aguardada antes da integração.
- No ciclo 01, a validação humana de marco deve registrar o resultado do ReadEra real com EPUB/MOBI/PDF e o comportamento observado (abrir na leitura ou importar/duplicar) antes de declarar o ciclo pronto.
