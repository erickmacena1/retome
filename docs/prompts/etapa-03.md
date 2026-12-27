# Etapa 03 — Núcleo de passatempos, migração e integrações Android

Esta é a Etapa 03 do Ciclo 01. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 03 — Núcleo de passatempos, migração e integrações Android" de `docs/06-plano-de-etapas.md`, `docs/adr/006-passatempos-configurados.md`, `docs/ddd.md`, as seções "2. Casos de uso e domínio", "5. Preferências e estado local", "6. Integrações Android", "Modelo de dados", "Fluxos de dados" (1–3 e 9), "Tratamento de dados sensíveis e privacidade" e "Decisões de simplicidade e riscos" de `docs/03-arquitetura.md`, `docs/04-tecnologias.md` e `docs/05-qualidade-e-testes.md`. Consulte só se precisar: `docs/01-especificacao.md` (RF-14, RF-17 a RF-20), `docs/02-interfaces.md` e o restante de `docs/03-arquitetura.md`.

Não há verificação visual de produção nesta etapa.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com DocumentsUI e KVM, scripts `adb` em `scripts/android/`, `dumpsys uri_grants`, JDK 17/SDK 36 e recursos para instalar/remover/desativar a fixture e variantes.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Implementar o modelo, as regras, a persistência versionada, a migração e as integrações Android que sustentam a lista de passatempos e o arquivo vinculado, sem ainda montar as telas de produção nem iniciar sessões: `Pastime`, `PastimeId`, `LinkedFile`, `PastimeRules`, `PastimeRepository`, `PastimeMigration`, `PastimeAvailability`, `PastimeIcon`, `InstalledAppCatalog`, `AppAvailabilityChecker`, `FileMimeResolver`, `AppFileAcceptanceChecker`, `LinkedFilePermissionManager`, `FileMetadataReader` e `TargetAppLauncher`.

## Requisitos cobertos

- RF-02 (intents/pacote), RF-14 (regras de nome), RF-17 (modelo/ordem), RF-18 (identidade, ícone e disponibilidade), RF-19 (metadados, MIME, aceite, permissões e abertura), RF-20 (migração), RNF-02, RNF-06 e RNF-08.

## Escopo

- Domínio em `domain/pastime/`: `Pastime` (`id`, `targetPackage`, `appLabel`, `customName`, `linkedFile`), `PastimeId` UUID local, `LinkedFile` (`uri`, `fileName`, `mimeType`), `PastimeRules` com trim, limite de 40 caracteres Unicode, vazio removendo personalização, `displayName` com fallback para `appLabel`, nome do arquivo sem a extensão final, proteção de nome digitado manualmente no formulário atual, atualização ao reabrir/trocar e limpeza ao desvincular. `NameOrigin` não é persistido.
- `PastimeRepository`: chave JSON versionada no DataStore Preferences (`schemaVersion: 1`, `pastimes` na ordem de criação), serialização com kotlinx.serialization, `observePastimes`/`get`/`create`/`update`/`delete`, mesmo pacote e nomes duplicados permitidos; JSON corrompido/inválido/versão desconhecida exposto como erro de leitura sem sobrescrita silenciosa; falha de gravação mantém dados anteriores.
- `PastimeMigration`: na ausência da chave de passatempos, se houver qualquer sinal v1 (boas-vindas concluídas, CSV/pasta escolhida ou nome salvo), criar um único passatempo sem arquivo com `BuildConfig.TARGET_PACKAGE` (padrão de build `org.readera`, apenas referência de migração), preservando `customName`; instalação nova começa vazia; idempotente; preserva intervalo, pasta e boas-vindas; nunca usa CSV/JSON de sessão como configuração.
- Integrações em `platform/package`, `platform/files` e `platform/launch`: catálogo de apps lançáveis com rótulo/ícone em runtime e fallback; `AppAvailabilityChecker` distinguindo não instalado, desativado e sem intent; `PastimeAvailability` derivada (prioridade app > arquivo > tipo) e nunca persistida; `PastimeIcon` derivado com fallback; resolução de MIME por provedor e tabela local para EPUB, MOBI, AZW3, PDF, TXT, CBZ e CBR tratando `null`, `*/*` e `application/octet-stream`; verificação de aceite no `PackageManager` (tipo conhecido não aceito bloqueia; desconhecido permite salvar com aviso); `LinkedFilePermissionManager` com permissão persistente de leitura, verificação, liberação apenas de URI não referenciada, preservação de URI compartilhada até o último vínculo, proteção da URI de árvore do CSV e reconciliação de órfãs; `FileMetadataReader` lendo `OpenableColumns.DISPLAY_NAME`/MIME com fallback do último segmento sem ler conteúdo; `TargetAppLauncher` montando intent normal ou `ACTION_VIEW` com URI/MIME/`setPackage`/`FLAG_GRANT_READ_URI_PERMISSION` e mapeando falhas de abertura.
- Ampliar `fixture-alvo` para receber `ACTION_VIEW` de tipos sintéticos e registrar/retornar URI, MIME e permissão; prever variante sem suporte a um tipo para testar não aceite. Não incluir a fixture no APK de produção.
- Confirmar no manifesto as `<queries>` restritas necessárias para catálogo e aceite de arquivo, sem `QUERY_ALL_PACKAGES`, internet ou acessibilidade.

## Fora de escopo

- Telas de Início, Passatempos, formulário, escolher app e diálogos (Etapa 04); seleção real de arquivo via Activity Result na UI (Etapa 04); CSV/pasta/Histórico/exportação (Etapa 05); serviço de sessão, notificações e abertura do passatempo no fluxo real (Etapa 06); checkpoint/pendências/recuperação (Etapa 07).
- Predefinir ícones próprios ou imagem personalizada por passatempo; copiar, ler ou apagar o arquivo do usuário; alterar o schema do CSV ou gravar configuração de passatempo no CSV/JSON de sessão.

## Compatibilidade (evolução)

- Preserve as preferências existentes (intervalo, pasta do CSV e boas-vindas), o tema, a navegação, o ícone adaptativo, a suíte existente e o `fixture-alvo` existente; a migração deve tolerar ausência de dados antigos e rodar mais de uma vez sem duplicar.
- O CSV continua `aplicativo,atividade,inicio,fim,duracao_segundos`, sem `PastimeId`, URI ou nome de arquivo; não implemente ainda persistência de sessões.

## Critérios de aceite e definição de pronto

- Regras puras cobrem trim, limite de 40 caracteres Unicode, vazio removendo personalização, `displayName`, nome do arquivo sem extensão final, proteção do nome manual no formulário atual, atualização ao reabrir/trocar e limpeza ao desvincular.
- Repositório preserva ordem, permite mesmo pacote e nomes duplicados, faz round-trip do JSON versionado e expõe corrupção/versão desconhecida sem sobrescrever; falha de gravação mantém dados anteriores.
- Migração cria um único passatempo sem arquivo do app antigo quando há sinal v1, preserva `customName` e preferências, não cria nada em instalação nova e é idempotente.
- Catálogo lista apps lançáveis com rótulo/ícone e fallback; disponibilidade distingue não instalado, desativado e sem intent com prioridade app > arquivo > tipo; `appLabel` é atualizado quando disponível e usado como fallback.
- MIME resolve provedor + tabela local; tipo conhecido não aceito e provedor sem permissão persistente bloqueiam o vínculo; tipo desconhecido é sinalizado; liberação de URI respeita referência compartilhada, URI da pasta do CSV e órfãs; metadados nunca leem conteúdo.
- `TargetAppLauncher` monta intents corretas e mapeia falhas; fixture recebe URI/MIME/grant e variante sem suporte permite verificar não aceite.
- Testes unitários e instrumentados previstos na etapa passam; gates rápido e completo verdes; verificação visual não se aplica (sem telas de produção novas) e isso é registrado no relatório.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Nunca copie, leia ou apague conteúdo do arquivo do usuário; use apenas metadados (`DISPLAY_NAME`/MIME) e URI com permissão de leitura.
- Não registre em log, relatório, commit ou CSV URI, nome de arquivo, `customName` ou nomes reais de apps; use dados 100% sintéticos (`Meu livro.epub`, `content://provedor-sintetico/...`, fixture `com.erickmacena.retome.fixture`).
- Não altere `.agents/` nem os gates; não adicione permissões além das mínimas; sem internet, acessibilidade ou `QUERY_ALL_PACKAGES`.
- Gates, proibições, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-03` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01` quando o fluxo de PR estiver ativo), checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
