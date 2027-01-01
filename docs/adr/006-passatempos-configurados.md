# 006 — Passatempos configurados e arquivo vinculado opcional

- **Data:** 2026-12-27
- **Status:** Substituído por 007

## Contexto

A v1 previa um único passatempo fixo no build (`org.readera` como app de teste/padrão de build), com pacote-alvo e nome personalizado tratados como configuração única. O ciclo 01 substitui essa premissa por uma lista de passatempos configurados pelo usuário, podendo repetir o mesmo app, cada um com ícone e rótulo do app obtidos em runtime, nome personalizado opcional e no máximo um arquivo de leitura vinculado. O CSV de sessões precisa continuar compatível (`aplicativo,atividade,inicio,fim,duracao_segundos`) e não pode receber `PastimeId`, URI ou nome de arquivo. O arquivo vinculado pertence ao usuário e o Retome nunca copia nem lê seu conteúdo; a permissão persistente de leitura fica no sistema Android e há limite de URIs persistidas. Instalações existentes podem ter sinais da configuração v1 (boas-vindas concluídas, CSV ou pasta escolhida, ou nome salvo).

## Decisão

- Manter o CSV como fonte de verdade das sessões, sem alterar schema, colunas ou agrupamento; cada sessão grava um snapshot do rótulo do app (`appLabel`) em `aplicativo` e do nome personalizado (`customName`) em `atividade` no início. `PastimeId` não vai para o CSV.
- Estender o DataStore Preferences, em chave própria da lista de passatempos, com um JSON versionado `{ "schemaVersion": 1, "pastimes": [...] }` serializado com kotlinx.serialization; a ordem da lista é a ordem de criação. Cada `Pastime` guarda `id` (UUID estável local), `targetPackage`, `appLabel` (último rótulo conhecido, atualizado do `PackageManager` quando o app está disponível), `customName` opcional e `linkedFile` opcional (`uri`, `fileName`, `mimeType`). A origem do nome (`NameOrigin`) não é persistida.
- Regras de nome em domínio puro (`PastimeRules`): até 40 caracteres após remover espaços das pontas, texto vazio remove a personalização, duplicados são permitidos; selecionar/trocar arquivo preenche o nome com o nome do arquivo sem a extensão final, sem sobrescrever nome digitado manualmente no formulário atual; reabrir e trocar o arquivo atualiza o nome; desvincular limpa o nome personalizado. `displayName` é `customName` quando preenchido e `appLabel` caso contrário.
- Vincular arquivo com SAF de leitura (`ActivityResultContracts.OpenDocument`, `takePersistableUriPermission`), obter nome via `OpenableColumns.DISPLAY_NAME` (fallback último segmento), MIME via `ContentResolver.getType` + tabela local para EPUB, MOBI, AZW3, PDF, TXT, CBZ e CBR; nunca copiar, abrir o conteúdo ou gravar URI/nome em log ou CSV. Verificar aceitação do tipo no `PackageManager` ao configurar e ao abrir; tipo conhecido não aceito mostra erro e bloqueia salvar o vínculo; tipo desconhecido permite salvar com aviso. Abrir o arquivo com `ACTION_VIEW` + URI + MIME + `setPackage` + `FLAG_GRANT_READ_URI_PERMISSION`, sem seletor; capturar falhas sem iniciar ou registrar sessão.
- Permissões persistentes de URI são reconciliadas pelo app: liberar somente URI que não esteja referenciada por nenhum passatempo; nunca liberar a URI de árvore da pasta do CSV; se o provedor não conceder permissão persistente, não salvar o vínculo; ao remover, trocar ou desvincular, verificar referências antes de liberar e reconciliar órfãs no início.
- Disponibilidade é derivada em runtime (`PastimeAvailability`) e não persistida: app instalado/habilitado/com intent de abertura; arquivo acessível com permissão; tipo aceito pelo app. Prioridade de problema: app indisponível, depois arquivo indisponível, depois tipo não aceito.
- Migração idempotente em `PastimeMigration`: havendo qualquer sinal de uso/configuração v1 (boas-vindas concluídas, CSV ou pasta escolhida, ou nome salvo), criar um único passatempo sem arquivo para o app-alvo antigo (`BuildConfig.TARGET_PACKAGE`, padrão de build `org.readera`, usado apenas como referência da v1), preservando `customName`; instalação nova começa com a lista vazia. Não migrar na ausência desses sinais nem duplicar em execuções seguintes. As preferências existentes (intervalo, pasta do CSV e boas-vindas) são preservadas.
- JSON corrompido ou versão desconhecida não é sobrescrito silenciosamente: o repositório expõe erro de leitura e a interface mostra “Não foi possível ler seus passatempos” com “Tentar novamente”. Falha de gravação mantém o formulário aberto com os dados preenchidos e erro inline, sem aplicar a alteração.
- O manifesto declara `<queries>` para `MAIN`/`LAUNCHER` e para `VIEW` de `content`, permitindo listar apps lançáveis e verificar aceite de tipo no Android 16 sem permissão ampla; nomes e ícones dos apps são obtidos em runtime e app indisponível usa fallback visual e o último `appLabel`.
- Dependências fixadas para o ciclo: `androidx.navigation:navigation-compose:2.9.8`, `androidx.datastore:datastore-preferences:1.2.1`, `org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0` com o plugin de serialização Kotlin `2.2.10` e `org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0`; nenhuma biblioteca nova além das já aprovadas nos ADRs 001, 002 e 004 (sem Room, sem biblioteca de carregamento de imagens e sem permissões amplas de armazenamento).

## Alternativas avaliadas

- **Room/SQLite para passatempos:** seria mais adequado para listas grandes, consultas e relações N:N; para uma lista pequena local adiciona dependência, schema, DAO, migrações e risco de duplicar dados de sessão do ADR 002. Rejeitado agora; reavaliar se a lista crescer ou surgir histórico por passatempo/consultas.
- **Guardar passatempos no CSV de sessões:** misturaria configuração com histórico append-only/exportável e exporia URI/nome de arquivo no CSV. Rejeitado.
- **SharedPreferences:** funciona, mas é menos reativo e atômico para estado concorrente que o DataStore já adotado no ADR 002. Rejeitado.
- **Arquivo JSON separado para a lista:** adicionaria mais uma fonte de estado e reconciliação de atomicidade sem ganho sobre a chave versionada do DataStore. Rejeitado.
- **Copiar/importar o arquivo para dentro do app:** violaria a privacidade, duplicaria conteúdo do usuário e aumentaria o armazenamento; o vínculo deve ser uma referência URI com permissão de leitura. Rejeitado.
- **Abrir arquivo com `ACTION_VIEW` sem `setPackage`:** permitiria escolher outro app fora do configurado e quebraria o passatempo; rejeitado.
- **Fixar `org.readera` ou uma lista fixa de apps:** contraria RF-02/RF-18; o catálogo vem do `PackageManager` em runtime. Rejeitado.

## Consequências

- `PastimeRepository` passa a ser dono da lista e da orquestração da migração; as preferências existentes continuam no DataStore para intervalo, pasta do CSV, boas-vindas e demais configurações.
- O CSV e o Histórico permanecem compatíveis; dois passatempos do mesmo app com o mesmo nome continuam agrupados no Histórico, pois não há `PastimeId` no CSV.
- Permissões persistentes precisam de reconciliação e testes de limite/órfãs; provedores de arquivo podem variar em MIME e suporte a permissão persistente.
- O modelo guarda pacote, URI e nome de arquivo localmente; logs, relatórios, testes e capturas devem usar dados sintéticos e nunca expor URI, nome de arquivo ou nome personalizado real.
- Mudanças futuras de schema exigem `schemaVersion` e migração testada; `NameOrigin` continua ausente do modelo persistido.
- A dependência `navigation-compose` fica fixada em versão compatível com `compileSdk 36`/AGP 9.0.1 (`2.9.8`); versões 2.10.x exigem `compileSdk 37`/AGP 9.1 e não entram neste ciclo.
