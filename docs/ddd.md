# Linguagem ubíqua e regras de domínio — Retome

Versão: 0.1 (rascunho do ciclo 01) — 2026-12-27

Este documento define os termos do domínio e as regras da mudança de lista de atividades configuradas com arquivo vinculado opcional. Código e nomes de tipos ficam em inglês; textos de interface ficam em pt-BR.

> **Desambiguação obrigatória:** neste projeto, **atividade** (`ConfiguredActivity`) é o item configurado pelo usuário — app de destino + nome opcional + arquivo vinculado opcional — e **não** a `Activity` do Android (`android.app.Activity`). A coluna `atividade` do `sessoes.csv` representa apenas o **nome personalizado** (`customName`) gravado na sessão, não a entidade `ConfiguredActivity`.

## Termos

| Termo em português | Significado | Nome no código |
|---|---|---|
| Atividade | Item configurado pelo usuário que o Retome exibe na lista e executa. Tem identidade própria, mesmo quando dois itens usam o mesmo app. | `ConfiguredActivity` |
| Identificador da atividade | Identificador local estável de uma `ConfiguredActivity`; não depende do pacote do app. | `ActivityId` |
| App de destino | Aplicativo Android escolhido pelo usuário para ser aberto pela atividade. | `TargetApp` (valor derivado), campo `targetPackage` + `appLabel` persistido como snapshot |
| Pacote do app de destino | `packageName` Android do app escolhido, ex.: `org.readera`. | `targetPackage` |
| Rótulo do app | Nome do app de destino obtido do Android em tempo de execução; usado quando não há nome personalizado e como fallback quando o app fica indisponível. | `appLabel` (snapshot local do último rótulo resolvido) |
| Nome personalizado | Texto opcional digitado ou preenchido a partir do arquivo para exibir a atividade; não é o nome do pacote nem o nome da classe Android. | `customName` |
| Origem do nome | Como o `customName` atual foi definido; controla se a seleção/troca de arquivo pode sobrescrevê-lo. | `NameOrigin` |
| Nome exibido | Texto mostrado na lista, no histórico e nas sessões: `customName` quando preenchido; caso contrário, `appLabel`. | `displayName` (propriedade computada) |
| Arquivo vinculado | Arquivo de leitura opcional associado à atividade por URI de conteúdo com permissão persistente de leitura; o Retome não copia nem lê o conteúdo. | `LinkedFile` |
| URI do arquivo vinculado | URI `content://` devolvida pelo seletor do Android (`OpenDocument`) e persistida com permissão de leitura. | `LinkedFile.uri` |
| Nome do arquivo | Nome exibido pelo provedor (`OpenableColumns.DISPLAY_NAME`) ou último segmento da URI como fallback. | `LinkedFile.fileName` |
| Tipo do arquivo | Tipo MIME resolvido para abrir o arquivo no app de destino. | `LinkedFile.mimeType` |
| Ícone da atividade | Imagem exibida ao lado do nome da atividade na lista. Na V1 é sempre o ícone do app de destino obtido do Android; não é persistido. | `ActivityIcon` (derivado; imagem do app) |
| Disponibilidade do app | Se o app de destino está instalado, habilitado e com intent de abertura. | `AppAvailability` (`AVAILABLE`, `NOT_INSTALLED`, `DISABLED`, `NO_LAUNCH_INTENT`) |
| Disponibilidade do arquivo | Se o arquivo vinculado ainda pode ser aberto/entregue ao app de destino. | `FileAvailability` (`NOT_LINKED`, `ACCESSIBLE`, `PERMISSION_REVOKED`, `MISSING`, `PROVIDER_ERROR`, `TYPE_UNSUPPORTED`) |
| Disponibilidade da atividade | Estado derivado usado na lista e antes de iniciar a sessão, combinando app, arquivo e tipo. | `ActivityAvailability` (`READY`, `TARGET_APP_UNAVAILABLE`, `LINKED_FILE_UNAVAILABLE`, `FILE_TYPE_UNSUPPORTED`) |
| Vínculo | Relação entre uma `ConfiguredActivity` e um `LinkedFile`; pode ser criado, trocado ou desfeito. | `LinkedFile` dentro de `ConfiguredActivity` |
| Executar atividade | Ação de tocar no item da lista: validar disponibilidade, iniciar a sessão e abrir o app de destino — só com o app ou com `ACTION_VIEW` do arquivo vinculado. | caso de uso `StartSessionForActivity` + `ActivityLauncher` |
| Sessão | Período de uso monitorado pelo Retome; existe no máximo uma sessão ativa por vez. | `Session` |
| Registro de sessão | Linha acrescentada ao `sessoes.csv` ao encerrar uma sessão com 1 minuto ou mais; guarda snapshots de app e nome personalizado, sem referência à atividade nem ao arquivo. | `SessionRecord` |
| Gerenciar atividades | Fluxos de adicionar, editar e remover atividades configuradas. | `CreateActivity`, `UpdateActivity`, `DeleteActivity` (casos de uso) |
| Seletor de app | Tela/fluxo que lista os apps com atividade `MAIN`/`LAUNCHER` para escolha do app de destino. | `InstalledAppCatalog` / `AppPicker` |
| Seletor de arquivo | Tela do sistema Android (`ACTION_OPEN_DOCUMENT`) para escolher o arquivo vinculado; não é redesenhada pelo Retome. | contrato `OpenDocument` em `FilePicker` |
| Resolvedor de tipo | Componente que determina o MIME a partir do provedor e, se necessário, da extensão do arquivo. | `FileMimeResolver` |
| Verificador de aceite | Consulta no `PackageManager` que verifica se o app de destino declara aceitar o MIME do arquivo. | `AppFileAcceptanceChecker` |

## Modelo persistido

### `ConfiguredActivity`

| Campo | Tipo | Regra |
|---|---|---|
| `id` | `ActivityId` | Obrigatório, único na lista, estável durante edições. |
| `targetPackage` | `String` | Obrigatório, nome de pacote Android válido do app escolhido. |
| `appLabel` | `String` | Snapshot do rótulo do app resolvido no Android; usado no fallback de exibição quando o app fica indisponível. Nunca fixar nomes de apps no código. |
| `customName` | `String?` | Opcional; texto de linha única, até 40 caracteres após `trim`; vazio normalizado para `null`. |
| `nameOrigin` | `NameOrigin` | `APP` (sem nome personalizado), `FILE` (preenchido a partir do arquivo) ou `MANUAL` (digitado/editado pelo usuário). |
| `linkedFile` | `LinkedFile?` | Opcional; no máximo um arquivo por atividade. |

### `LinkedFile`

| Campo | Tipo | Regra |
|---|---|---|
| `uri` | `String` | URI `content://` persistida com permissão persistente de leitura; nunca `file://`. |
| `fileName` | `String` | Nome de exibição do arquivo obtido em `OpenableColumns.DISPLAY_NAME` ou último segmento da URI; pode conter nome de livro e é armazenado apenas localmente. |
| `mimeType` | `String?` | MIME resolvido no momento da seleção; `null` quando não foi possível determinar. Pode ser re-resolvido ao abrir. |

Não persistir conteúdo do arquivo, páginas, caminho de armazenamento além da URI nem tamanho do arquivo. O caminho e o nome do arquivo não vão para o CSV, para logs de produção nem para relatórios.

### Preferências existentes

As preferências de sessão continuam separadas: intervalo dos blocos (5–120), pasta do CSV (URI SAF de árvore opcional) e status de boas-vindas. A lista de atividades fica em chave própria versionada (`schemaVersion`), sem misturar com o CSV nem com os arquivos JSON de checkpoint/pendências da sessão.

## Regras de domínio

- **R-01 — Identidade e multiplicidade:** cada `ConfiguredActivity` tem `ActivityId` único. O mesmo app de destino pode ter várias atividades; não há unicidade por `targetPackage`, por `fileName`, por URI nem por nome. Nomes duplicados são permitidos.
- **R-02 — Campos obrigatórios:** só é possível salvar uma atividade com `targetPackage` de um app escolhido no seletor de apps; `customName` e `linkedFile` são opcionais.
- **R-03 — Nome personalizado:** é texto de linha única, validado como até 40 caracteres após `trim`, contando caracteres Unicode; `trim` é aplicado ao salvar; texto vazio vira `null`. O nome personalizado não altera sessões já gravadas no CSV.
- **R-04 — Nome exibido:** `displayName` é `customName` quando existir; caso contrário, é `appLabel`. Se `appLabel` estiver vazio por qualquer motivo, o fallback final é `targetPackage`. Quando há `customName`, a interface pode mostrar `appLabel` como informação secundária.
- **R-05 — Preenchimento automático do nome pelo arquivo:** ao selecionar ou trocar o arquivo, se `nameOrigin` for `APP` ou `FILE`, o campo de nome recebe o `fileName` sem a extensão final (remove o trecho após o último ponto, quando houver ponto depois do primeiro caractere), com `trim` e limitado a 40 caracteres, e `nameOrigin` passa a `FILE`. Se `nameOrigin` for `MANUAL`, o nome não é sobrescrito; apenas o arquivo é vinculado.
- **R-06 — Edição manual do nome:** qualquer edição do campo pelo usuário muda `nameOrigin` para `MANUAL`. Salvar o campo apagado grava `customName = null` e `nameOrigin = APP`. No formulário, a origem acompanha a edição daquele formulário; no item salvo, a origem persistida permite decidir se uma troca futura de arquivo pode preencher o nome.
- **R-07 — Trocar arquivo:** a atividade mantém no máximo um `linkedFile`; escolher outro arquivo aplica R-05 e substitui o vínculo. O vínculo antigo é liberado conforme R-14 depois que o novo vínculo é confirmado.
- **R-08 — Desvincular arquivo:** desvincular remove `linkedFile`, libera a permissão conforme R-14 e não apaga o arquivo do usuário. O `customName` atual é mantido; se `nameOrigin` era `FILE`, passa a `MANUAL` para que uma futura seleção de arquivo não sobrescreva um nome já exibido ao usuário.
- **R-09 — Ícone na V1:** o ícone da atividade é sempre o ícone do app de destino obtido do Android; não há ícones predefinidos nem imagem personalizada nesta versão. O ícone não é persistido e é recarregado quando a lista é atualizada; na indisponibilidade do app, usar ícone genérico de fallback mantendo o nome exibido.
- **R-10 — Disponibilidade:** a disponibilidade é derivada em tempo de execução, não persistida. O app é indisponível se não estiver instalado, desabilitado ou sem intent de abertura (`getLaunchIntentForPackage` nulo). O arquivo é indisponível se o vínculo existir e a permissão persistente de leitura não existir mais, se o provedor falhar (`SecurityException`, `FileNotFoundException`, `IllegalArgumentException`) ou se o provedor não devolver acesso de leitura.
- **R-11 — Pré-requisito de sessão:** executar uma atividade exige a permissão de Acesso ao uso concedida, conforme o contrato atual. Sem ela, nenhuma sessão inicia e a interface orienta a conceder.
- **R-12 — Execução sem arquivo:** ao tocar em uma atividade pronta sem `linkedFile`, o Retome inicia a sessão e abre o app de destino com a intent normal de lançamento (`getLaunchIntentForPackage`), sem forçar nova tarefa. Se a intent de lançamento não existir ou a abertura falhar, a sessão é cancelada sem registro e o erro é mostrado com caminho para editar a atividade.
- **R-13 — Execução com arquivo:** ao tocar em uma atividade pronta com `linkedFile`, o Retome valida que o app de destino aceita o tipo do arquivo, confirma que a URI pode ser lida, inicia a sessão e abre o app com `Intent.ACTION_VIEW`, `setDataAndType(uri, mimeType)`, `setPackage(targetPackage)` e `FLAG_GRANT_READ_URI_PERMISSION`, sem `CATEGORY_BROWSABLE` e sem seletor de apps. Em falha (`ActivityNotFoundException`, `SecurityException`, `FileNotFoundException`, falha do provedor), a sessão é cancelada sem registro e o erro é mostrado com ação de editar/revincular.
- **R-14 — Resolução de tipo e aceite do app:** o tipo do arquivo é resolvido primeiro por `ContentResolver.getType(uri)`; se ausente, genérico (`*/*` ou `application/octet-stream`) ou não utilizável, usa-se a extensão do `fileName` via `MimeTypeMap` e uma tabela de fallback local para formatos de leitura (por exemplo EPUB, MOBI, AZW3, PDF, TXT, CBZ, CBR). A verificação no `PackageManager` (`queryIntentActivities` com `ACTION_VIEW`, `setPackage` e o MIME resolvido) é feita ao configurar e novamente ao abrir. Se o tipo é conhecido e o app não declara aceitá-lo, o vínculo não é salvo como válido e a interface mostra erro; se o tipo é desconhecido, mostra-se aviso de tipo não verificável, o vínculo pode ser salvo e a abertura trata a falha. Um handler declarado não garante que o app abra o arquivo em modo de leitura: isso é validado manualmente nos apps-alvo, começando pelo ReadEra.
- **R-15 — Permissões persistentes de arquivo:** ao selecionar um arquivo, solicitar `takePersistableUriPermission(uri, FLAG_GRANT_READ_URI_PERMISSION)`. Se o provedor não conceder permissão persistente, não salvar o vínculo e mostrar erro. Liberar permissão de leitura com `releasePersistableUriPermission` quando o vínculo for trocado, desvinculado ou a atividade for removida, somente se a URI não estiver mais referenciada por outra atividade e nunca se for a URI da pasta do CSV. Ao abrir o app e periodicamente, reconciliar as permissões persistidas do Retome contra as URIs das atividades e do CSV, liberando órfãs próprias para respeitar o limite do sistema.
- **R-16 — Remover atividade:** remover uma atividade exige confirmação explícita; remove apenas a configuração e o vínculo/permissão do arquivo (conforme R-15), preservando o arquivo do usuário, o CSV e todas as sessões já registradas.
- **R-17 — Sessão e CSV:** sessões continuam com o schema atual (`aplicativo,atividade,inicio,fim,duracao_segundos`); `aplicativo` recebe o `appLabel` vigente no início e `atividade` recebe o `customName` vigente (ou vazio). O CSV não recebe `ActivityId`, URI nem nome do arquivo nesta versão; duas atividades com o mesmo app e o mesmo nome continuam agrupadas no Histórico. O mesmo app pode ter várias atividades sem alterar o formato do CSV.
- **R-18 — Migração:** dados já salvos da versão anterior (pacote-alvo único e nome personalizado único) devem virar uma única `ConfiguredActivity`, sem arquivo vinculado, preservando `targetPackage`, `customName` e a origem adequada (`MANUAL` se havia nome personalizado; `APP` caso contrário). A migração é idempotente, versionada e deve tolerar ausência de dados antigos; a lista vazia é o estado válido de uma instalação nova. Sessões já gravadas no CSV não são alteradas.
- **R-19 — Privacidade:** apenas metadados locais de configuração (`targetPackage`, rótulo, nome personalizado, URI e nome do arquivo) são armazenados; nunca ler, copiar, logar ou exibir conteúdo do arquivo ou do app de destino. A URI e o nome do arquivo não aparecem em logs, relatórios, testes com dados reais ou no CSV.

## Estados possíveis

### Lista inicial (estado derivado da tela)

| Estado | Significado | Ação disponível |
|---|---|---|
| `Loading` | Carregando as atividades persistidas. | Indicador de carregamento. |
| `Empty` | Nenhuma `ConfiguredActivity` configurada. | Adicionar atividade; acesso a Histórico e Configurações. |
| `Content` | Lista com uma ou mais atividades; cada item tem `ActivityAvailability` e ícone derivados. | Tocar para executar; adicionar; editar; remover. |
| `PermissionBlocked` | Acesso ao uso pendente/negado, aplicável sobre a lista. | Conceder acesso/entender permissões; itens não iniciam sessão. |
| `ReadError` | Falha ao ler as configurações locais. | Tentar novamente; não apagar dados silenciosamente. |

### Disponibilidade de uma atividade

| Estado | Causa | Comportamento ao tocar |
|---|---|---|
| `READY` | App disponível e, se houver arquivo, vínculo acessível e tipo aceito/desconhecido. | Inicia a sessão e abre o app (ou o arquivo no app). |
| `TARGET_APP_UNAVAILABLE` | App desinstalado, desabilitado ou sem intent de abertura. | Não inicia; mostra erro e oferece editar ou remover. |
| `LINKED_FILE_UNAVAILABLE` | Arquivo movido/apagado, permissão revogada ou provedor indisponível. | Não inicia; mostra erro e oferece editar/revincular. |
| `FILE_TYPE_UNSUPPORTED` | Tipo conhecido sem handler no app de destino. | Não inicia; mostra erro e oferece editar/trocar arquivo. |

### Estados transitórios do formulário de adicionar/editar

- `EditingNew`: nenhum app selecionado; nome vazio; sem arquivo.
- `EditingExisting`: dados carregados de uma `ConfiguredActivity`; permite remover.
- `SelectingApp`: seletor aberto; ao escolher, atualiza `appLabel` e revalida vínculo/tipo, se existir.
- `SelectingFile`: seletor do sistema aberto; ao retornar, resolve `fileName`, `mimeType`, permissão persistente e aplica R-05/R-14.
- `Validating` / `Saving`: operação em andamento; evita duplicidade de cliques.
- `ValidationError`: campos inválidos ou vínculo recusado; permanece no formulário sem perder o que foi digitado.
- `Deleting`: confirmação de remoção pendente.

## Dúvidas em aberto

1. **CSV:** manter o schema atual sem `ActivityId`/arquivo (recomendado para compatibilidade e privacidade) ou adicionar uma coluna para distinguir atividades do mesmo app no Histórico? Recomendação: manter o schema atual nesta versão.
2. **Origem do nome persistida:** persistir `NameOrigin` para permitir que uma troca futura de arquivo preencha o nome só quando ele veio de arquivo (recomendado) ou tratar qualquer nome já salvo como manual?
3. **Desvincular arquivo:** manter o `customName` existente e convertê-lo em `MANUAL` (recomendado) ou limpar o nome preenchido automaticamente?
4. **Migração de instalação antiga sem preferência explícita:** se a versão anterior usava o ReadEra apenas pelo padrão de build, migrar esse padrão para uma atividade ou começar vazio? Recomendação: migrar apenas configuração efetivamente salva; instalação nova começa vazia.
5. **Tipo MIME desconhecido:** permitir salvar o vínculo com aviso e tratar falha ao abrir (recomendado) ou bloquear o vínculo até o tipo ser identificável?
6. **Limite de atividades:** não impor limite próprio nesta versão, apenas respeitar o limite de permissões persistentes do sistema liberando URIs órfãs; confirmar se é aceitável.
7. **ReadEra:** validar manualmente em aparelho real se EPUB, MOBI, PDF e formatos usuais abrem na leitura, são importados ou duplicados conforme o tipo MIME enviado; o resultado pode exigir ajuste da tabela de MIME ou do fluxo de abertura.
