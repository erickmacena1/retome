# Plano de evolução — lista de atividades e arquivo vinculado

> Documento temporário de planejamento do ciclo 01. Deve ser descartado após a aprovação e a execução das etapas. Branch de planejamento: `ciclo-01`.

## 1. O que já existe e o que já cobre os itens acima

### Estado real do repositório

- A branch atual de trabalho é `etapa-01`, com dois commits da fundação visual (`e639c27` tema/tokens/tipografia e `e367437` ícone adaptativo e ícones vetoriais) e alterações não commitadas em `app/build.gradle.kts`, `gradle/libs.versions.toml` e `app/gradle.lockfile` adicionando `navigation-compose 2.10.2`.
- O código de produção tem apenas: `MainActivity` com um `Text("Retome")`, tema/tokens/tipografia em `ui/theme/`, recursos de fonte e ícones vetoriais, ícone adaptativo e o app de fixture `fixture-alvo`. Não há ainda telas de verdade, navegação implementada, ViewModel, camada de dados, persistência, serviço de sessão, CSV ou integração com `PackageManager`/SAF.
- A linha de base do gate rápido está **vermelha**: `./scripts/gate-rapido.sh` falha em `:app:checkDebugAarMetadata` porque `navigation-compose 2.10.2` (e as versões de `lifecycle` que ele traz) exige `compileSdk 37` e AGP `9.1.0`, enquanto o projeto está fixado em `compileSdk 36` e AGP `9.0.1`. O antigo `PROGRESS.md` registra o plano do ciclo anterior como aprovado, mas o código está na Etapa 01.
- A documentação v1 (`docs/01` a `docs/06`, ADRs e `docs/design/`) descreve o produto completo, mas o código ainda não a implementa.

### O que a documentação v1 já previa

- Um único passatempo preconfigurado, o ReadEra (`org.readera` no MVP), com nome do app obtido em tempo de execução e nome personalizado opcional de até 40 caracteres (`RF-01`, `RF-02`, `RF-14`). O ReadEra era apenas o app de teste/padrão de build da v1, não um aplicativo padrão do produto; na nova versão não deve haver ReadEra fixo como padrão.
- Nome exibido = nome personalizado quando preenchido; caso contrário, nome do app. No Histórico, o nome do app aparece como secundário quando há nome personalizado (`docs/02-interfaces.md`).
- Abertura normal do app associado com `getLaunchIntentForPackage`, sem forçar nova tarefa, e falha com app ausente/falha de abertura cancelando a sessão sem registro (`RF-02`, Etapa 04 do plano v1).
- Armazenamento das sessões em `sessoes.csv` com pasta configurável via SAF (`ACTION_OPEN_DOCUMENT_TREE`), preferências em DataStore Preferences e checkpoints/pendências em arquivos JSON individuais por sessão (`ADR-002`, `docs/03-arquitetura.md`, `docs/04-tecnologias.md`).
- Histórico, Configurações, boas-vindas/permissões, notificações e checkpoint definidos em `docs/01-especificacao.md` e `docs/02-interfaces.md`.
- A ideia de gerenciamento de múltiplos passatempos, seletor de apps e app indisponível está registrada em `docs/ideias.md` como fora do MVP, não implementada.

### Cobertura por item pedido

| Item pedido | Situação atual | Onde está ou falta |
|---|---|---|
| Substituir o botão/cartão único pela lista de atividades configuradas | **Não coberto** | A v1 define um cartão de destaque único (`02-interfaces.md`, seção 2). Múltiplos passatempos estão em `docs/ideias.md`. Não há tela nem modelo de lista. |
| Cada item com ícone e nome | **Parcial na documentação, não no código** | O contrato textual já define nome exibido e nome do app secundário; nos mockups o ícone é um placeholder genérico de app. Não há carregamento do ícone real do app. |
| Tocar no item executa a atividade | **Parcial na documentação, não no código** | `RF-01`/`RF-02` descrevem abrir o app único; não há lista, nem `PackageManager`, nem implementação. |
| Caminho claro para adicionar, editar e remover | **Não coberto** | A v1 só tem lápis para editar o nome do passatempo único. Não há adicionar, remover, tela de edição nem seletor de app. |
| Estado de lista vazia | **Não coberto** | Só existe estado vazio do Histórico (`05-historico-vazio-*`). Não há estado vazio de atividades. |
| Sem nome definido, exibir o nome do app | **Coberto na documentação** | `RF-14`, `02-interfaces.md` e `docs/03-arquitetura.md` definem o fallback para o nome do app; falta implementar. |
| V1: usar apenas o ícone do próprio app | **Não coberto** | Só existe ícone genérico de placeholder no design e o ícone do Retome. Não há `PackageManager.loadIcon`/ícone adaptativo por item. |
| Ícones predefinidos e imagem personalizada como evolução | **Anotar como evolução** | Registrado neste plano (seção 4) e em `docs/ideias.md`; não é requisito da V1. |
| Arquivo vinculado opcional | **Não coberto** | Não há `ACTION_OPEN_DOCUMENT`, `takePersistableUriPermission`, `OpenableColumns`, nem campo no modelo. A SAF existente na v1 é só para a pasta do CSV. |
| Preencher nome com o nome do arquivo sem extensão, editável, sem sobrescrever nome manual | **Não coberto** | Nenhuma regra de preenchimento automático ou limpeza ao desvincular existe hoje. |
| Trocar ou desvincular arquivo | **Não coberto** | Só existe troca da pasta do CSV (com conflito), não de arquivo por atividade. |
| O mesmo app pode ter várias atividades | **Não coberto** | A v1 trata um passatempo único; não há identidade de atividade nem chave de lista. |
| `<queries>` para `MAIN`/`LAUNCHER` e consulta de apps/ícones | **Não coberto** | `app/src/main/AndroidManifest.xml` não declara `<queries>`. |
| `getLaunchIntentForPackage` | **Parcial na documentação, não no código** | Citado em `docs/03-arquitetura.md`/`docs/04-tecnologias.md` e no plano v1; sem implementação. |
| Selecionar arquivo com Activity Result API + `OpenDocument` + `takePersistableUriPermission` | **Não coberto** | Nenhuma Activity Result API contratada; a v1 só prevê `ACTION_OPEN_DOCUMENT_TREE`. |
| Nome do arquivo via `OpenableColumns.DISPLAY_NAME` | **Não coberto** | Não previsto na v1. |
| Abrir com arquivo via `ACTION_VIEW` + MIME + `setPackage` + `FLAG_GRANT_READ_URI_PERMISSION` | **Não coberto** | Não previsto na v1. |
| Checar aceite do tipo ao configurar e tratar `ActivityNotFoundException` ao abrir | **Não coberto** | Nenhum dos dois está no código ou no plano v1. |
| MIME ausente ou genérico (EPUB/MOBI) | **Não coberto** | Não há resolução de MIME nem tabela de fallback. |
| App desinstalado ou desativado | **Parcial na documentação** | O plano v1 só menciona app ausente/falha de abertura na Etapa 04; não cobre app desativado nem status na lista. |
| Arquivo movido, apagado ou sem permissão (`SecurityException`) | **Não coberto** | A v1 só trata erro de leitura/escrita do CSV. |
| App aceita o arquivo mas importa/duplica/não abre na leitura | **Não coberto** | Não há teste manual nem tratamento; precisa validar no ReadEra. |
| Limite de permissões persistentes e liberação das não usadas | **Não coberto** | A v1 só guarda a URI de árvore do CSV; não há reconciliação de permissões de arquivos. |
| Atividades já salvas continuam funcionando | **Não há implementação para migrar** | O código ainda não persiste nada; `ADR-002` e `docs/03-arquitetura.md` definem preferências/CSV/JSON. A migração precisa ser definida e testada antes de existir dado salvo. |

### Persistência: o que o projeto usa hoje e recomendação

**Hoje no código:** não há persistência implementada. O projeto está na fundação visual (Etapa 01); `DataStore`, `kotlinx.serialization` e o repositório CSV ainda não foram adicionados como dependências nem há código de dados.

**Decisão já documentada para a v1:** `sessoes.csv` é a fonte de verdade das sessões (em pasta SAF ou armazenamento interno), DataStore Preferences guarda configurações pequenas e arquivos JSON individuais por sessão guardam checkpoint ativo e pendências (`docs/adr/002-persistencia-local.md`, `docs/03-arquitetura.md`).

**Recomendação para esta mudança:** manter a decisão e estender o DataStore Preferences para guardar a lista de atividades configuradas em uma chave própria versionada, serializada em JSON com `kotlinx.serialization` (um objeto com `schemaVersion` e a lista de `ConfiguredActivity`). O CSV continua só para sessões e não deve virar cadastro de atividades; os arquivos JSON de sessão continuam restritos a checkpoint/pendências. Cada `ConfiguredActivity` guarda `id`, `targetPackage`, `appLabel` (snapshot), `customName` e o `LinkedFile` opcional (`uri`, `fileName`, `mimeType`); a origem do nome não é persistida. Trocar o arquivo atualiza o nome pelo novo nome de arquivo e desvincular volta ao nome do app. As permissões persistentes de URI ficam no sistema Android, não no DataStore; o app guarda as URIs e reconcilia/libera as órfãs.

**Por que é a opção adequada:** a lista é pequena, local, pessoal e alterada por ação explícita do usuário; DataStore oferece escrita atômica e leitura reativa com Flow, já está na stack planejada e evita introduzir Room para uma única coleção pequena. Guardar em CSV misturaria configuração com histórico append-only e quebraria a exportação; SharedPreferences é menos reativo e menos adequado a concorrência.

**Alternativa avaliada (não recomendada agora):** Room/SQLite para atividades, com migração e DAO. Seria mais adequado se a lista crescer para dezenas de itens com consultas, ordenação, histórico por atividade ou relações N:N; o esforço de troca seria médio (nova dependência, schema, DAOs, migração e testes) e não traz ganho para o tamanho atual. Também haveria a tentação de duplicar dados de sessão no banco, contrariando o ADR-002. Portanto: **não trocar a persistência atual; não há decisão de troca pendente**. Se você preferir Room, a decisão precisa ser sua antes de qualquer implementação.

## 2. Ajustes necessários, por etapa e arquivo

Os IDs de requisito da mudança são propostas a consolidar na especificação: **alteração de RF-01** (Início vira lista de atividades), **alteração de RF-02** (abertura de app de destino com ou sem arquivo), **alteração de RF-14** (nome personalizado por atividade, com preenchimento a partir do arquivo e limpeza ao desvincular), e novos **RF-17** (gerenciamento de atividades: adicionar, editar e remover, incluindo o mesmo app), **RF-18** (identidade, ícone e disponibilidade da atividade), **RF-19** (arquivo vinculado opcional, nome automático, troca/desvínculo, MIME, abertura e permissões) e **RF-20** (migração e compatibilidade). Os demais requisitos e o schema do CSV permanecem.

### Etapa A — Desbloquear a linha de base e concluir a fundação necessária

**Objetivo:** deixar o gate verde antes de qualquer feature nova e preparar a navegação/estrutura de UI que a lista e a edição vão usar.

**Arquivos e ajustes:**

- `gradle/libs.versions.toml`: substituir `navigationCompose = "2.10.2"` por uma versão compatível com `compileSdk 36` e AGP `9.0.1` (ou manter a navegação manual até a versão correta ser validada), sem elevar `compileSdk`/AGP sem decisão.
- `app/build.gradle.kts` e `app/gradle.lockfile`: ajustar a dependência escolhida e regenerar o lockfile com `--write-locks`; verificar que `lifecycle` transitivo não puxa versão que exige SDK 37.
- `app/src/main/AndroidManifest.xml`: adicionar `<queries>` com o intent `MAIN`/`LAUNCHER` (e avaliar a consulta `VIEW`/`content` se a visibilidade de pacotes impedir o aceite de arquivo no Android 16).
- `app/src/main/java/com/erickmacena/retome/MainActivity.kt`, `ui/navigation/RetomeNavHost.kt` e `ui/screens/` (novos): concluir a navegação mínima da Etapa 01 com as rotas de Início, Histórico, Configurações e o novo fluxo de atividades.
- `app/src/main/res/values/strings.xml`: incluir os textos novos em pt-BR (lista, estado vazio, editor, seletores, erros e confirmações), com os mesmos tokens e tom de voz do contrato.
- `app/src/main/res/drawable/`: ícones funcionais que faltarem (por exemplo, adicionar vínculo/arquivo, mais opções, remover vínculo), seguindo `docs/02-interfaces.md`.

**Aceite:** `./scripts/gate-rapido.sh` verde com o build atual; app instala e abre no emulador; nenhuma tela ainda precisa da lógica de negócio desta evolução.

### Etapa B — Domínio de atividades, persistência e migração

**Objetivo:** modelar e persistir a lista de atividades antes da UI e da execução.

**Arquivos e ajustes:**

- `app/src/main/java/com/erickmacena/retome/domain/activity/ConfiguredActivity.kt` (novo): `ActivityId`, `ConfiguredActivity`, `LinkedFile`.
- `app/src/main/java/com/erickmacena/retome/domain/activity/ActivityRules.kt` (novo): validação de nome (trim, 40 caracteres Unicode), cálculo de `displayName`, preenchimento do nome a partir de `fileName`, limpeza do nome ao desvincular e normalização de `customName`.
- `app/src/main/java/com/erickmacena/retome/domain/availability/ActivityAvailability.kt` (novo): estados derivados de app/arquivo/tipo e prioridade de erro.
- `app/src/main/java/com/erickmacena/retome/data/preferences/RetomePreferences.kt` e `ActivityRepository.kt` (novos): chave versionada de atividades no DataStore Preferences, serialização JSON com `kotlinx.serialization`, operações `observeActivities`, `create`, `update`, `delete`, `get`.
- `app/src/main/java/com/erickmacena/retome/data/preferences/ActivityMigration.kt` (novo): migração idempotente de `targetPackage`/`customName` da v1 para uma `ConfiguredActivity` sem arquivo, preservando o nome; se houver qualquer sinal de uso/configuração antiga (boas-vindas concluídas, CSV ou pasta escolhida, ou nome salvo), cria uma atividade do app antigo; instalação nova começa com a lista vazia. O ReadEra não é padrão do produto, apenas o app de teste/padrão de build da v1.
- `app/src/test/java/com/erickmacena/retome/domain/activity/` e `data/preferences/` (novos): testes de regras de nome, troca de arquivo, desvínculo, limite de 40 caracteres, round-trip JSON, corrupção/versão desconhecida e migração (com e sem dados antigos).
- `docs/adr/006-atividades-configuradas.md` (novo, se a decisão de persistência/modelo for aprovada): registrar a extensão do DataStore e a não alteração do CSV; atualizar `docs/adr/README.md`.

**Aceite:** a lista sobrevive a reinício do processo; nome vazio exibe `appLabel`; o mesmo pacote pode aparecer em duas atividades; dados v1 migram sem perda e sem duplicar na segunda execução; CSV e JSON de sessão não são usados para configuração.

### Etapa C — Integrações Android: catálogo de apps, ícones, MIME e permissões de arquivo

**Objetivo:** encapsular as APIs recomendadas em componentes testáveis, sem ainda montar a UI completa.

**Arquivos e ajustes:**

- `app/src/main/java/com/erickmacena/retome/platform/package/InstalledAppCatalog.kt` (novo): `PackageManager.queryIntentActivities` para `MAIN`/`LAUNCHER`, obtém `packageName`, `appLabel` e ícone (`loadIcon`/`getApplicationIcon`), com fallback genérico.
- `app/src/main/java/com/erickmacena/retome/platform/package/AppAvailabilityChecker.kt` (novo): distingue não instalado, desabilitado e sem intent de abertura via `getLaunchIntentForPackage`/`getApplicationInfo`, sem capturar `NameNotFoundException` como sucesso.
- `app/src/main/java/com/erickmacena/retome/platform/files/FileMimeResolver.kt` (novo): `ContentResolver.getType`, detecção de `null`/`*/*`/`application/octet-stream`, extensão via `MimeTypeMap` e tabela local para EPUB/MOBI/AZW3/PDF/TXT/CBZ/CBR; retorna tipo conhecido ou desconhecido.
- `app/src/main/java/com/erickmacena/retome/platform/files/AppFileAcceptanceChecker.kt` (novo): monta `Intent(ACTION_VIEW)` com `setDataAndType(uri, mimeType)` e `setPackage(targetPackage)`, consulta `queryIntentActivities` com `MATCH_DEFAULT_ONLY`; trata tipo desconhecido como não verificável.
- `app/src/main/java/com/erickmacena/retome/platform/files/LinkedFilePermissionManager.kt` (novo): `takePersistableUriPermission` de leitura, verificação de permissão persistida, `releasePersistableUriPermission`, proteção contra liberar a URI da pasta do CSV e reconciliação de URIs órfãs; compartilha URI entre atividades sem liberar enquanto houver referência.
- `app/src/main/java/com/erickmacena/retome/platform/files/FileMetadataReader.kt` (novo): lê `OpenableColumns.DISPLAY_NAME` e MIME via `ContentResolver`, com fallback para o último segmento da URI; confirma leitura sem copiar conteúdo.
- `app/src/main/java/com/erickmacena/retome/platform/launch/ActivityLauncher.kt` (novo): monta e resolve a intent de app somente (`getLaunchIntentForPackage`) ou com arquivo (`ACTION_VIEW` + `setDataAndType` + `setPackage` + `FLAG_GRANT_READ_URI_PERMISSION`), usa `PackageManager` para verificar antes e captura `ActivityNotFoundException`, `SecurityException`, `FileNotFoundException` e `IllegalArgumentException` como falha de abertura.
- `fixture-alvo/src/main/AndroidManifest.xml` e `fixture-alvo/src/main/java/com/erickmacena/retome/fixture/FixtureActivity.java`: adicionar intent-filter `ACTION_VIEW` para tipos de teste sintéticos e exibir/registrar URI e tipo recebidos; prever variante de fixture sem suporte a um tipo para testar indisponibilidade de handler.
- `app/src/test/java/com/erickmacena/retome/platform/` e `app/src/androidTest/java/com/erickmacena/retome/` (novos): testes com fakes para MIME, intents, aceite, permissões e disponibilidade; testes instrumentados no emulador API 36 para consulta de apps/ícones, `OpenDocument` e persistência de URI após recriar o processo; verificar `dumpsys uri_grants` (ou API equivalente do aparelho) para permissões órfãs.
- `app/src/main/res/drawable/ic_app_placeholder.xml` (novo, se o fallback de ícone não existir): ícone genérico de app apenas para app indisponível.

**Aceite:** app de fixture aparece no catálogo com rótulo e ícone; app desinstalado/desabilitado é classificado corretamente; MIME de EPUB/MOBI/PDF é resolvido mesmo quando o provedor devolve genérico; o aceite no `PackageManager` coincide com o comportamento do fixture para tipos suportados e não suportados; permissão persistente sobrevive a reinício e é liberada ao trocar/desvincular sem afetar a pasta do CSV.

### Etapa D — Telas: lista inicial, estado vazio e adicionar/editar/remover

**Objetivo:** entregar a nova Início e o gerenciamento completo de atividades.

**Arquivos e ajustes:**

- `app/src/main/java/com/erickmacena/retome/ui/screens/home/HomeScreen.kt` e `HomeViewModel.kt` (novos): observar atividades do repositório; estados carregando/vazio/lista/erro; cabeçalho com Retome e acesso a Histórico e Configurações; ação de adicionar; itens com ícone do app, nome exibido, nome do app secundário quando há nome personalizado, indicador de disponibilidade; toque executa; ação separada de editar/remover; aviso de Acesso ao uso e de notificações conforme contrato existente.
- `app/src/main/java/com/erickmacena/retome/ui/screens/home/ActivityListItem.kt` e `ui/components/ActivityIcon.kt` (novos): item acessível com rótulo de ação, ícone do app com fallback e estado indisponível.
- `app/src/main/java/com/erickmacena/retome/ui/screens/activity/ActivityEditScreen.kt`, `ActivityEditViewModel.kt` e `AppPickerScreen.kt` (novos): formulário de adicionar/editar; seleção de app; campo de nome com limite de 40 caracteres e apoio de fallback; seção de arquivo vinculado com escolher/trocar/desvincular; preenchimento do nome pelo arquivo e proteção apenas da digitação manual feita no formulário atual; desvincular limpa o nome e volta ao nome do app; confirmação de remoção; erros inline.
- `app/src/main/java/com/erickmacena/retome/ui/screens/activity/FileLinkPicker.kt` (novo): contrato da Activity Result API com `OpenDocument`, seleção de arquivo, leitura de metadados e chamada de `takePersistableUriPermission`; cancelar não altera o formulário.
- `app/src/main/java/com/erickmacena/retome/ui/navigation/RetomeNavHost.kt`: rotas de Início, edição/adicionar atividade e seletor de app; argumentos de `ActivityId`.
- `app/src/test/java/com/erickmacena/retome/ui/` e `app/src/androidTest/java/com/erickmacena/retome/` (novos): testes Compose de lista, vazio, item com nome personalizado e fallback, seleção de app, edição de nome, vínculo/troca/desvínculo, confirmação de remoção, erros e semântica de acessibilidade; testes de ViewModel com fakes.
- `docs/02-interfaces.md` e `docs/design/briefing.md`: consolidar o contrato textual e as referências visuais depois do design (a fazer conforme Fase 3 do workflow de evolução).

**Aceite:** a Início lista as atividades configuradas; o estado vazio orienta a adicionar; adicionar, editar e remover funcionam com confirmação; o mesmo app pode gerar várias atividades; sem nome definido aparece o rótulo do app; a V1 mostra apenas o ícone do app; os fluxos de Histórico/Configurações continuam acessíveis.

### Etapa E — Execução da atividade com e sem arquivo, integração com a sessão

**Objetivo:** ligar o toque no item ao fluxo de sessão existente/planejado e tratar todas as falhas de abertura.

**Arquivos e ajustes:**

- `app/src/main/java/com/erickmacena/retome/domain/session/StartSessionForActivity.kt` (novo): caso de uso que valida Acesso ao uso, disponibilidade da atividade, intenção de abertura e arquivo; inicia a sessão antes de abrir o app; em falha, cancela sem registro; grava snapshot de `appLabel` e `customName` na sessão.
- `app/src/main/java/com/erickmacena/retome/platform/launch/ActivityLauncher.kt`: integrar a abertura somente-app e com arquivo ao caso de uso, mantendo o contrato de erros.
- Serviço de sessão/planejado na Etapa 04 do plano v1 (`SessionService`, notificações, monitoramento de pacote): ajustar o alvo monitorado para o `targetPackage` capturado no início, sem mudar a regra de encerramento ao sair do app; se o app abriu outro processo/atividade do mesmo pacote, continua sendo o mesmo app.
- `app/src/main/java/com/erickmacena/retome/ui/screens/home/HomeViewModel.kt`: ao tocar no item, chamar o caso de uso; tratar retorno de erro com mensagem e ação “Editar atividade”.
- `app/src/test/java/com/erickmacena/retome/domain/session/` e `app/src/androidTest/.../ActivityLaunchTest.kt` (novos): testes de ordem (sessão antes de abrir), cancelamento em falha, ausência de registro, `ActivityNotFoundException`, `SecurityException`, app sem intent de lançamento, abertura com `ACTION_VIEW` conferindo grant de leitura no fixture, e sessão gravando o nome do app e o nome personalizado corretos.
- `fixture-alvo`: registrar/verificar que recebeu a URI e o MIME corretos e que consegue abrir o conteúdo sintético com a permissão temporária.

**Aceite:** tocar em uma atividade pronta inicia a sessão e abre só o app ou o arquivo no app; nenhuma sessão é criada quando app/arquivo/tipo falha; arquivo movido/apagado/permissão revogada mostra erro sem abrir; `SecurityException`/`ActivityNotFoundException` são tratados; o CSV continua com o schema atual e grava o snapshot correto.

### Etapa F — Acabamento, acessibilidade, visual e validação humana

**Objetivo:** fechar a evolução com qualidade e evidência de testes.

**Arquivos e ajustes:**

- `app/src/main/res/values/strings.xml`, componentes e temas: revisar textos pt-BR, estados, acessibilidade, contraste, alvos de toque, leitura com fonte ampliada e redução de movimento.
- `app/src/test/` e `app/src/androidTest/`: completar regressão de migração, lista vazia, múltiplas atividades do mesmo app, troca/desvínculo/liberação de URI, MIME genérico, app desinstalado/desativado e abertura com fixture.
- `docs/testes/marco-03.md` (ou roteiro do marco aplicável, se esta evolução for tratada como marco): passos manuais no Samsung real com ReadEra, EPUB/MOBI/PDF, app desinstalado/desativado, arquivo movido/apagado/permissão revogada, import/duplicação do ReadEra, limite de permissões e regressão de sessão/CSV/Histórico.
- `docs/01-especificacao.md`, `docs/02-interfaces.md`, `docs/03-arquitetura.md`, `docs/04-tecnologias.md`, `docs/06-plano-de-etapas.md` e `PROGRESS.md`: consolidar deltas aprovados; `docs/05-qualidade-e-testes.md` se os testes/gates mudarem; `docs/ideias.md` para evoluções podadas.
- `app/src/main/res/drawable/` e `docs/design/telas/`: substituir imagens de referência antigas de Início por novas capturas/design quando aprovados, mantendo `docs/design/icones/` atual (a marca não muda).

**Aceite:** gate rápido e gate completo verdes; verificação visual em claro/escuro e 360–430 dp feita pelo agente com modelo com visão de imagens; roteiro humano aprovado no aparelho real; nenhuma regressão nos fluxos de sessão, CSV, Histórico e Configurações.

## 3. Riscos, dúvidas e como testar

### Riscos

| Risco | Impacto | Mitigação |
|---|---|---|
| `navigation-compose` incompatível já quebra o gate | Nenhuma etapa avança | Corrigir a versão/lockfile na Etapa A; não elevar `compileSdk`/AGP sem decisão e sem revisar o resto da stack. |
| Visibilidade de pacotes no Android 16 | Catálogo vazio ou aceite de arquivo falso-negativo | `<queries>` para `MAIN`/`LAUNCHER`; validar `ACTION_VIEW`/`content` no emulador e em aparelho real; testes instrumentados. |
| `queryIntentActivities` diz que aceita, mas o app não abre/importa/duplica | Falsa sensação de sucesso no ReadEra | Validar manualmente no ReadEra com EPUB, MOBI, PDF e tipos usuais; não automatizar promessa que o Android não garante; documentar o comportamento observado. |
| MIME ausente/genérico do provedor | App não reconhece o arquivo | Resolver por `getType`, extensão e tabela local; avisar quando não verificável; tratar falha ao abrir. |
| `takePersistableUriPermission` falha ou limite de permissões do sistema | Vínculo não sobrevive ao reinício ou novas permissões são recusadas | Não salvar vínculo sem permissão persistente; liberar URIs órfãs/não referenciadas; nunca liberar a pasta do CSV. |
| App desinstalado/desativado entre configurar e abrir | Crash ou sessão fantasma | Revalidar antes de abrir; capturar exceções; cancelar sessão sem registro; mostrar erro e caminho de edição. |
| Arquivo movido/apagado/permissão revogada | `SecurityException`/`FileNotFoundException` | Verificar permissão e leitura antes de iniciar; tratar falha ao abrir; oferecer revincular. |
| Atividades com mesmo app/nome agrupando juntas no Histórico | Sessões de itens diferentes se misturam visualmente | Decisão desta versão manter CSV compatível; documentar; avaliar coluna de id em versão futura. |
| Corrupção do JSON de atividades ou migração duplicada | Perda de configurações | Escrita atômica do DataStore, `schemaVersion`, migração idempotente e testes de corrupção/versão. |
| Privacidade do nome do arquivo | Nome de livro pode aparecer em logs/testes | Armazenar apenas localmente; nunca logar URI/nome; fixtures e testes usam nomes sintéticos; CSV não recebe arquivo. |
| Dependência excessiva do design/visual | Retrabalho de UI | Briefing da seção 5 e reaproveitamento dos tokens/componentes; design novo apenas nas telas afetadas. |

### Decisões confirmadas

Confirmado: manter o CSV sem `ActivityId`/arquivo; não persistir origem do nome — trocar o arquivo atualiza o nome pelo novo arquivo, preservando apenas nome digitado manualmente no formulário atual; desvincular o arquivo limpa o nome e volta ao nome do app; permitir salvar vínculo com MIME desconhecido mediante aviso; não impor limite próprio de atividades; validar manualmente o comportamento do ReadEra com EPUB/MOBI/PDF; e na migração, se houver qualquer sinal de uso/configuração antiga (boas-vindas concluídas, CSV ou pasta escolhida, ou nome salvo), criar uma atividade do app antigo sem arquivo — instalação nova começa com a lista vazia. O ReadEra era apenas o app de teste/padrão de build da v1, não o aplicativo padrão do produto. A persistência recomendada continua DataStore Preferences (não trocar por Room sem necessidade).

### Como testar

- **Unitários JVM:** regras de nome e preenchimento pelo arquivo, cálculo de exibição, normalização e limite de 40 caracteres; nome sem extensão; migração idempotente; serialização/corrupção do JSON; resolução de MIME (conhecido, ausente, genérico, extensão desconhecida); seleção de intents e flags; matriz de disponibilidade; escolha de URIs a liberar (incluindo URI compartilhada e URI da pasta do CSV); cancelamento de sessão em falha de abertura.
- **Instrumentados no emulador API 36:** `PackageManager` vendo o `fixture-alvo` e outro app de fixture; ícone carregado/fallback; `OpenDocument` real no DocumentsUI e permissão persistente sobrevivendo a kill/restart; `ACTION_VIEW` entregue ao fixture com URI/MIME e grant temporário; `adb shell pm disable-user`/desinstalação do fixture e classificação de indisponibilidade; provedor sem suporte de tipo; `dumpsys uri_grants` antes/depois de trocar, desvincular e remover; lista/edição/erros em Compose com dados sintéticos; migração a partir de preferências v1 semeadas em teste; regressão de sessão/CSV/Histórico existente.
- **Manual no Samsung real com ReadEra:** adicionar ReadEra sem nome e com nome; adicionar duas atividades do ReadEra com arquivos sintéticos diferentes (EPUB, MOBI, PDF); verificar se o seletor mostra o arquivo, se o nome é preenchido sem extensão, se um nome digitado manualmente no formulário não é sobrescrito ao escolher o arquivo, se reabrir e trocar o arquivo atualiza o nome, se desvincular limpa o nome e volta ao nome do app e libera a permissão; abrir e confirmar se o ReadEra realmente abre na leitura e se não importa/duplica sem aviso; desinstalar/desativar o ReadEra; mover/apagar o arquivo e revogar acesso; testar limite de permissões com várias atividades; conferir se o CSV/Histórico não mudaram de schema e se sessões de atividades diferentes aparecem conforme o contrato; rodar gates rápido/completo e comparar capturas com o design em claro/escuro e 360–430 dp.

## 4. Evoluções para versões futuras

- **Ícones predefinidos e imagem personalizada por atividade:** permitir escolher um ícone predefinido (independente do ícone do app) ou uma imagem própria por atividade, armazenada localmente e exibida na lista; manter o ícone do app como padrão e prever migração dos itens existentes. Fora da V1, que usa apenas o ícone do próprio app.
- **Distinção de atividades do mesmo app no CSV/Histórico:** avaliar coluna ou metadado de `ActivityId` (ou outro identificador) caso o agrupamento por app/nome personalizado se mostre insuficiente, sem quebrar leitores do CSV atual.
- **Outros ajustes possíveis:** reordenar/fixar atividades, duplicar uma atividade existente, escolher o arquivo também a partir de um catálogo recente, lembrar o último arquivo aberto por app e exibir o vínculo/arquivo no Histórico — somente após avaliação e registro em `docs/ideias.md`.
- **Persistência:** se a lista crescer ou surgir histórico por atividade/consultas, reavaliar Room/SQLite com migração a partir do DataStore; não trocar antes de necessidade real.

## 5. Briefing para o designer

**Modo:** evolução — **Ciclo:** 01. **Ferramenta para as telas:** Google Stitch, reaproveitando o projeto já existente; o designer deve entregar um prompt de ajustes para ser usado na mesma sessão de criação, não recriar as telas do zero. **Marca:** não se aplica nesta mudança; manter o ícone adaptativo e a identidade atuais.

**Produto e objetivo:** o Retome passa a ter várias atividades configuradas na tela inicial. Cada atividade associa um app de destino (por exemplo ReadEra, Firefox) a um nome opcional e, opcionalmente, a um arquivo de leitura. Na V1 o ícone de cada item é apenas o ícone do próprio app; ícones predefinidos e imagem personalizada ficam para o futuro.

**Telas atuais afetadas (referências em `docs/design/telas/` e `docs/02-interfaces.md`):** `02-inicio-padrao-*`, `03-inicio-bloqueado-*` e `04-inicio-editar-nome-*`; a seção “2. Início” do contrato textual. Manter a identidade “Papel e tinta”, tokens, tipografia Plus Jakarta Sans, Caco, componentes recorrentes, temas claro/escuro, larguras de 360–430 dp e acessibilidade já definidos; não redesenhar Histórico, Configurações, boas-vindas/permissões, seletor de arquivos do sistema nem notificações.

**Telas, fluxos e estados a criar/alterar:**

- **Lista inicial (Início):** substituir o cartão de destaque único por uma lista de atividades configuradas; cada item mostra o ícone do app e o nome exibido; se houver nome personalizado, mostrar o nome do app como informação secundária (padrão já existente). O item inteiro é o alvo de toque para executar a atividade, com ação separada e acessível para editar/remover; manter um caminho claro e sempre visível para adicionar atividade e o acesso a Histórico e Configurações. Se a lista crescer, prever rolagem. Estado vazio quando não há nenhuma atividade configurada: mensagem acolhedora no tom do produto e ação principal para adicionar; manter Histórico/Configurações acessíveis. Considerar estados de carregamento e erro de leitura das configurações, e o aviso/bloqueio de permissão de Acesso ao uso já previsto no contrato.
- **Item da lista:** ícone do app (V1) com fallback visual quando o app está indisponível; nome exibido; opcionalmente nome do app secundário; indicador discreto e não dependente só de cor quando o app estiver desinstalado/desativado, o arquivo vinculado estiver indisponível/sem permissão ou o tipo não for aceito pelo app; rótulos de acessibilidade para executar, editar e remover.
- **Adicionar/editar atividade:** formulário/rota com seleção obrigatória do app de destino; campo de nome opcional (linha única, até 40 caracteres) com apoio de que, em branco, o nome do app será exibido; seção de arquivo vinculado opcional com estados sem arquivo, arquivo selecionado (nome do arquivo e possibilidade de trocar/desvincular) e ações claras de escolher/trocar/desvincular; comportamento de preenchimento automático do nome pelo arquivo sem extensão, mantendo-o editável e sem sobrescrever nome digitado manualmente no formulário atual; ao reabrir e trocar o arquivo o nome acompanha o novo arquivo; desvincular limpa o nome e volta ao nome do app; ações de salvar e cancelar; na edição, ação de remover com confirmação; prever alterações não salvas ao voltar, se o padrão do produto exigir.
- **Seleção de app:** lista de apps instalados com ícone e nome; seleção única; prever carregamento, estado vazio (sem apps lançáveis) e erro; não permitir salvar sem app selecionado; exibir o app escolhido no formulário com opção de trocar.
- **Seleção de arquivo:** o seletor do Android (DocumentsUI/OpenDocument) é tela do sistema e não é redesenhada; após a escolha, mostrar o arquivo vinculado e os estados de validação. Prever arquivo sem tipo MIME conhecido (aviso de que não foi possível verificar o tipo), tipo não aceito pelo app escolhido (erro com orientação para trocar o arquivo ou o app), provedor sem permissão persistente (erro sem salvar vínculo) e cancelamento do seletor sem alterar o formulário.
- **Estados de erro e indisponibilidade:** app desinstalado/desativado (item marcado, toque não inicia sessão, erro com ação de editar/remover); arquivo movido/apagado/sem permissão (item marcado, ação de revincular/editar); tipo não aceito; falha ao abrir o app/arquivo (`ActivityNotFoundException`/`SecurityException`) com mensagem não bloqueante e caminho de correção; falta de Acesso ao uso bloqueando a execução conforme contrato atual; confirmação antes de remover atividade explicando que o arquivo do usuário e o histórico não são apagados. Erros devem usar os padrões inline/painel já definidos, com texto em pt-BR e sem depender só de cor.

**Entregáveis esperados do designer:** prompt de ajustes para o projeto existente no Google Stitch, cobrindo as telas/estados acima em claro e escuro na base 360×800 dp (com indicação de comportamento em 360–430 dp), textos de interface em pt-BR e anotações de comportamento/acessibilidade; manter a marca atual sem alterações. As imagens geradas e aprovadas devem ser salvas em `docs/design/telas/` com nomes no padrão do projeto e as referências antigas das telas alteradas marcadas como substituídas no contrato textual.
