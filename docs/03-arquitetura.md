# Arquitetura — Retome

Versão: 1.4 — 2026-12-31

## Visão geral

Aplicativo Android nativo, pessoal e offline, com um único módulo de app. A arquitetura é organizada em apresentação, domínio, dados e integração com o sistema Android, sem backend, banco de dados relacional ou sincronização. O CSV `sessoes.csv` é a fonte de verdade das sessões; a lista de passatempos fica em uma chave versionada do DataStore Preferences; arquivos JSON individuais por sessão guardam o checkpoint da sessão ativa e as sessões completas que não puderam ser gravadas, sem um arquivo único com lista de registros.

```
Interface (Boas-vindas, Início, Passatempos, Adicionar/editar, Escolher app, Histórico, Configurações)
        │
        ├── Estado e casos de uso (passatempos, iniciar/encerrar sessão, ler histórico, salvar preferências)
        │
        ├── Serviço de sessão em primeiro plano (tempo, checkpoint, avisos, monitoramento e notificações)
        │
        ├── Repositório de sessões em CSV  ──►  pasta escolhida via SAF ou armazenamento interno
        │        └── arquivos JSON individuais por sessão (checkpoint ativo e pendências)
        │
        ├── Repositório de passatempos em DataStore Preferences (chave JSON versionada)
        │        └── PastimeMigration (preferências da v1 → passatempo do app antigo, uma vez)
        │
        └── Integrações Android: PackageManager (<queries>, catálogo de apps, ícones, aceite de tipo),
            SAF de leitura e escrita (ContentResolver, permissões persistentes), UsageStatsManager/AppOps,
            NotificationManager, FileProvider e folha de compartilhamento
```

## Componentes

### 1. Apresentação

- **Boas-vindas e permissões:** primeira abertura e reabertura por “Entender as permissões” em Configurações ou na Início; consulta e explica os status de Acesso ao uso e notificações, encaminha às telas do sistema e atualiza os status ao retomar o app.
- **Início:** lista os passatempos configurados com ícone do app, nome exibido e chip de problema quando indisponível; ação “Editar” abre Passatempos; estados vazio, bloqueado sem Acesso ao uso, carregando e erro de leitura das configurações; aviso de notificações negadas quando aplicável; toque em passatempo disponível inicia a sessão; toque longo em qualquer cartão abre “Editar passatempo” daquele item sem iniciar sessão; lista de cartões centralizada verticalmente no espaço disponível com o cartão agrupado de Histórico e Configurações alinhado ao rodapé (com rolagem, a lista alinha pelo topo). Problemas de gravação pendentes não bloqueiam a lista nem abrem popups.
- **Passatempos:** lista de gestão com “Editar” e “Remover” por item, botão “Adicionar passatempo” e estados vazio/carregando/erro; confirmação de remoção e atualização ao retornar.
- **Adicionar/editar passatempo:** formulário com app obrigatório, campo “Nome” opcional (até 60 caracteres após trim), arquivo vinculado opcional, validações e avisos de arquivo, ações Cancelar/Salvar, remoção no modo editar e diálogo de descartar alterações; falha de gravação mantém o formulário aberto com erro inline.
- **Escolher app:** lista rolável de apps lançáveis instalados, com seleção e check; sem busca nesta versão.
- **Histórico:** lê o CSV atual, apresenta estados carregando/vazio/erro/com dados, filtro Dia/Semana/Mês do período corrente com Dia selecionado ao abrir a tela, resumo, seção “Por passatempo” agrupada pelos nomes gravados em cada sessão e lista de sessões; aciona a exportação.
- **Configurações:** intervalo dos blocos, aparência (Sistema, Claro ou Escuro), pasta do CSV, status das permissões, ação de reabrir boas-vindas e cartão inline de erro de escrita com a quantidade de sessões pendentes, “Tentar novamente” e “Escolher outra pasta”.
- **Diálogos:** passatempo indisponível, falha ao abrir o passatempo, confirmação de remoção de passatempo, descarte de alterações e confirmação de substituição de arquivo no conflito de pasta. Não há popup para sessões pendentes.

A apresentação conversa com casos de uso e observa o estado do serviço de sessão por estado persistido localmente; não acessa diretamente o sistema de arquivos, o `PackageManager` nem as APIs de uso do Android.

### 2. Casos de uso e domínio

- **Regras do passatempo (`PastimeRules`):** funções puras para validar e normalizar o nome personalizado (trim, até 60 caracteres, vazio permitido), calcular `displayName` (`customName` quando preenchido, senão `appLabel`), extrair o nome sem a extensão final do arquivo e limpar o nome personalizado ao desvincular. A origem do nome não é persistida; um nome digitado manualmente no formulário atual não é sobrescrito ao selecionar arquivo, e reabrir e trocar o arquivo atualiza o nome.
- **Repositório de passatempos (`PastimeRepository`):** observa, cria, atualiza, remove e consulta passatempos em uma chave própria e versionada do DataStore Preferences; preserva a ordem de criação e expõe erro de leitura quando o JSON está corrompido ou em versão desconhecida, sem sobrescrever os dados silenciosamente.
- **Migração de passatempos (`PastimeMigration`):** migração idempotente das preferências da v1. Havendo qualquer sinal de uso/configuração antiga (boas-vindas concluídas, CSV ou pasta escolhida, ou nome salvo), cria um único passatempo sem arquivo para o app-alvo antigo, preservando o nome personalizado; instalação nova começa com a lista vazia. As preferências existentes (intervalo, pasta do CSV e boas-vindas) são preservadas.
- **Gerenciar passatempos:** adicionar exige escolher um app de destino e aplica as regras de nome; editar carrega os dados atuais e permite alterar app, nome e arquivo; remover exige confirmação explícita e preserva arquivo do usuário, CSV e histórico, liberando a permissão persistente da URI quando não houver outra referência. O mesmo app pode ter vários passatempos e nomes duplicados são permitidos.
- **Verificar disponibilidade (`PastimeAvailability`):** estado derivado em runtime e não persistido. Verifica app instalado/habilitado/com intent de abertura e, havendo arquivo, permissão de leitura e tipo aceito pelo app; prioridade de problema: app indisponível, depois arquivo indisponível, depois tipo não aceito. O `appLabel` persistido é atualizado quando o app está disponível e serve de fallback quando indisponível.
- **Vincular arquivo:** abre o seletor com `ACTION_OPEN_DOCUMENT`, lê `OpenableColumns.DISPLAY_NAME` e MIME, solicita permissão persistente de leitura e valida o tipo no `PackageManager`. Tipo conhecido não aceito ou provedor sem permissão persistente bloqueiam o salvamento do vínculo; tipo desconhecido permite salvar com aviso. Nunca copia, lê ou apaga o conteúdo do arquivo; a seleção/troca atualiza o nome sem sobrescrever edição manual do formulário atual e o desvínculo limpa o nome personalizado.
- **Reconciliar permissões de URI:** libera permissões persistentes de URIs que não estão mais referenciadas por nenhum passatempo, nunca a URI de árvore da pasta do CSV; uma URI compartilhada por dois passatempos só é liberada quando o último vínculo sai. Reconcilia órfãs no início para respeitar o limite do sistema.
- **Executar passatempo (`StartSessionForPastime`):** valida Acesso ao uso e disponibilidade; captura o snapshot do passatempo (pacote-alvo, rótulo do app e nome personalizado) e o intervalo; registra o início e cria o checkpoint inicial; inicia o serviço em primeiro plano; solicita a abertura do app de destino via `TargetAppLauncher` (lançamento normal sem arquivo; `ACTION_VIEW` com URI, MIME, pacote e permissão de leitura com arquivo). Se a abertura falhar, encerra o serviço e remove o checkpoint sem CSV, pendência, histórico ou notificação final, informando o erro. Nunca é bloqueado por sessões pendentes anteriores e respeita a sessão única.
- **Encerrar sessão:** recebe o evento de saída ou bloqueio de tela, calcula fim e duração em segundos, encerra o serviço. Se a duração for menor que 60 segundos, descarta a sessão, remove seu arquivo de checkpoint sem CSV e sem notificação final; se for 60 segundos ou mais, atualiza o arquivo da sessão para pendente com `fim` e duração completos, tenta gravar no CSV (ou mantém o arquivo pendente) e publica a notificação final ou de falha.
- **Ler histórico:** carrega e interpreta o CSV, ignora linhas com menos de 60 segundos, filtra o período corrente no fuso local com Dia selecionado ao abrir a tela (convertendo os timestamps UTC), agrupa por `(aplicativo, atividade)` e agrega totais; sessões de passatempos diferentes do mesmo app com o mesmo nome continuam agrupadas, pois o CSV não recebe `PastimeId`.
- **Exportar:** disponibiliza o CSV atual para a folha de compartilhamento do Android.
- **Configurar:** valida o intervalo (5–120, passos de 5 e entrada direta), salva preferências e coordena a troca de pasta com cópia e confirmação de conflito.
- **Repetir pendências:** tenta regravar os arquivos de sessão pendentes ao abrir o app, ao tocar em “Tentar novamente” nas Configurações e ao iniciar a próxima sessão. Cada arquivo é lido e removido individualmente após sucesso; falha em um arquivo não impede os demais válidos e a tentativa é silenciosa para o uso.

### 3. Serviço de sessão em primeiro plano

- **Ciclo de vida:** inicia em primeiro plano antes de abrir o app-alvo; mantém o monitoramento enquanto a sessão está ativa e para ao encerrar. Persiste um arquivo JSON individual da sessão ativa em `filesDir/session-store/<inicio>.json` (início, pacote-alvo, nomes, intervalo, último minuto completo e duração acumulada), atualizado atomicamente, para sobreviver à recriação do processo e a desligamentos. O pacote monitorado é o `targetPackage` capturado no início da sessão. Pode existir no máximo um arquivo com `estado=ativa` (sessão única). Ao retomar o serviço ou abrir o app, se existir um arquivo ativo sem serviço em execução, encerra a sessão usando o último checkpoint como `fim`: se a duração acumulada for 60 segundos ou mais, converte o arquivo em pendente e registra em múltiplos de 60 segundos; se for menor, remove o arquivo e descarta. O arquivo é removido após a gravação confirmada no CSV.
- **Tempo, checkpoint e notificações:** a cada minuto completo, na mesma rotina, atualiza a notificação persistente “Sessão ativa · X min” (minutos inteiros arredondados para baixo) e o arquivo JSON da sessão ativa com `ultimoCheckpointEm` e o tempo acumulado, sem tocar no CSV. Dispara a notificação inicial com vibração leve e som padrão; agenda os avisos “Bloco de N min concluído” nos múltiplos do intervalo; ao encerrar com 1 minuto ou mais, remove a persistente e mostra “Sessão registrada: X min”; abaixo de 1 minuto, remove a persistente sem notificação final.
- **Monitoramento do app-alvo:** consulta eventos de uso (`UsageStatsManager`) em intervalos curtos para saber qual pacote está em primeiro plano. Quando o pacote-alvo capturado deixa de estar em primeiro plano — tela inicial, outro app ou bloqueio de tela (também observado por evento de tela desligada) — encerra a sessão. A permissão é verificada no início e a cada ciclo; revogação durante a sessão encerra a sessão com o último instante válido, aplicando a mesma regra de descarte abaixo de 1 minuto.
- **Canais de notificação:** canal silencioso de baixa importância para a notificação persistente; canal de eventos com som padrão do sistema e vibração leve configurada para a notificação inicial. O app não cria sons próprios.
- **Abertura do app-alvo (`TargetAppLauncher`):** sem arquivo, usa a intent normal de lançamento do pacote (`getLaunchIntentForPackage`); com arquivo, usa `ACTION_VIEW` com URI, MIME, `setPackage` do app de destino e `FLAG_GRANT_READ_URI_PERMISSION`, sem seletor de apps. Não força nova instância/tarefa; captura `ActivityNotFoundException`, `SecurityException`, `FileNotFoundException` e falha do provedor. O nome e o ícone do app são obtidos do `PackageManager` em tempo de execução; app ausente, desativado ou falha de abertura cancelam a sessão sem registro e informam o usuário.

### 4. Repositório de sessões em CSV

- **Fonte de verdade:** um único arquivo `sessoes.csv` na pasta escolhida pelo seletor do Android (URI de árvore com permissão persistente) ou no armazenamento interno do app quando não houver pasta escolhida. A configuração dos passatempos não entra no CSV.
- **Formato internacional:** cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`; UTF-8; separador vírgula; timestamps ISO 8601 em UTC com milissegundos (`YYYY-MM-DDTHH:MM:SS.sssZ`); duração inteira em segundos; escape RFC 4180 para vírgula, aspas e quebra de linha. `aplicativo` guarda o rótulo do app no início da sessão; `atividade` guarda o nome personalizado do passatempo ou fica vazia; não há `PastimeId`, URI nem nome de arquivo. O campo `inicio` é o identificador natural e imutável do registro (único pela sessão única), sem coluna `id` adicional; em futura mesclagem, registros com o mesmo `inicio` serão tratados como o mesmo registro.
- **Escrita append-only:** cada sessão com 60 segundos ou mais é acrescentada como uma nova linha ao final; o CSV nunca é reordenado. A escrita é serializada para evitar concorrência entre encerramento de sessão e retentativa de pendências. O cabeçalho é criado ao criar o arquivo. Antes de gravar a sessão atual, o repositório lê os arquivos pendentes válidos em ordem crescente de `inicio` e tenta gravá-los; se algum pendente válido anterior não puder ser gravado, a sessão atual também permanece como arquivo pendente. Assim, sessões mais novas nunca são anexadas antes de pendências válidas mais antigas e nunca é necessário reordenar o CSV.
- **Leitura:** o histórico carrega o arquivo atual ao entrar/retomar a tela, tolera arquivo vazio com cabeçalho, ignora linhas inválidas ou com `duracao_segundos` menor que 60 e sinaliza erro de leitura com as ações “Tentar novamente” e “Abrir Configurações”. Linhas inválidas são ignoradas com aviso não bloqueante, sem derrubar a tela.
- **Troca de pasta:** ao escolher uma pasta, se já existir `sessoes.csv` no destino, mostra diálogo com “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o existente, sem mesclar). A cópia lê o arquivo atual, grava no destino e só então atualiza a URI persistida; falha mantém a configuração anterior e aparece como erro inline.
- **Falha de escrita:** a sessão completa (início, fim e duração maior ou igual a 60 segundos) permanece em seu próprio arquivo JSON em `filesDir/session-store/`, com `estado=pendente`; o usuário recebe a notificação não bloqueante “Não foi possível registrar a sessão” e as Configurações exibem o cartão inline com a quantidade pendente, “Tentar novamente” e “Escolher outra pasta”. Não há popup e novas sessões nunca são bloqueadas: cada nova sessão pode criar seu próprio arquivo independentemente das pendências. Cada arquivo é removido somente após a gravação confirmada no CSV; pendências ainda não gravadas não aparecem no Histórico nem na exportação. Um arquivo JSON inválido/corrompido é movido para `filesDir/session-store/quarentena/` e ignorado no processamento, sem corromper nem bloquear os demais arquivos válidos.
- **Exportação:** copia o CSV atual para um arquivo temporário no cache do app e o compartilha via `FileProvider` com permissão temporária de leitura, garantindo que a folha de compartilhamento funcione tanto para o arquivo interno quanto para a pasta SAF.

### 5. Preferências e estado local

- **Preferências existentes:** intervalo dos blocos (padrão 15), URI da pasta do CSV (opcional) e status de boas-vindas continuam no DataStore Preferences, sem mudança de chave. A aparência manual usa a chave `aparencia` com os valores `sistema` (padrão), `claro` ou `escuro`, aplicada imediatamente em todo o app.
- **Passatempos:** em chave própria do DataStore Preferences, um JSON versionado no formato `{ "schemaVersion": 1, "pastimes": [ ... ] }`, serializado com kotlinx.serialization. Cada item segue o modelo `Pastime` de `docs/ddd.md`, com `linkedFile` opcional; a ordem da lista é a ordem de criação. `NameOrigin` não é persistido.
- **Migração:** ao abrir, `PastimeMigration` verifica sinais da v1 na ausência da chave de passatempos. Se houver qualquer sinal (boas-vindas concluídas, CSV ou pasta escolhida ou nome salvo), cria um único passatempo sem arquivo com `targetPackage` do app antigo (`BuildConfig.TARGET_PACKAGE`, padrão de build `org.readera`, usado apenas como referência de migração e override de fixture, não como padrão de novos passatempos), preservando o `customName`; se não houver sinal, a lista começa vazia. A migração é idempotente e nunca sobrescreve uma lista existente.
- **Arquivos de sessão:** `filesDir/session-store/<inicio>.json`, um objeto JSON por arquivo, com nome derivado do `inicio` sanitizado (por exemplo, `2026-12-22T15-04-05.123Z.json`) e `inicio` também dentro do objeto como identificador autoritativo. O objeto contém `schemaVersao`, `inicio`, `aplicativo`, `atividade`, `estado` (`ativa` ou `pendente`), `ultimoCheckpointEm` (quando ativo), `fim` (quando pendente) e `duracao_segundos`; `aplicativo` e `atividade` são os snapshots capturados no início. Pode haver no máximo um arquivo `estado=ativa` e vários `estado=pendente`.
- **Exemplo de chave de passatempos (dados sintéticos):**

```json
{
  "schemaVersion": 1,
  "pastimes": [
    {
      "id": "00000000-0000-4000-8000-000000000001",
      "targetPackage": "com.exemplo.app",
      "appLabel": "Nome do app",
      "customName": "Meu livro",
      "linkedFile": {
        "uri": "content://provedor-sintetico/documentos/meu-livro",
        "fileName": "Meu livro.epub",
        "mimeType": "application/epub+zip"
      }
    }
  ]
}
```

- **Exemplo de arquivo de sessão (pendente, dados sintéticos):**

```json
{
  "schemaVersao": 1,
  "inicio": "2026-12-22T15:04:05.123Z",
  "aplicativo": "Nome do app",
  "atividade": "Meu livro",
  "estado": "pendente",
  "fim": "2026-12-22T15:19:05.123Z",
  "duracao_segundos": 900
}
```

- **Privacidade:** não são armazenados conteúdo de leitura, páginas, títulos de livros, contatos ou identificadores de dispositivo. São guardados localmente apenas pacote, rótulo do app, nome personalizado, URI e nome do arquivo vinculado, MIME e metadados de sessão; logs de diagnóstico não devem imprimir linhas do CSV, URI, nome de arquivo nem nomes personalizados em produção.

### 6. Integrações Android

- **Acesso ao uso:** `AppOpsManager`/`UsageStatsManager` para verificar a permissão especial e `UsageEvents` para detectar o pacote em primeiro plano. Sem a permissão, a Início bloqueia o início da sessão e mostra o atalho de concessão.
- **Notificações:** permissão `POST_NOTIFICATIONS` no Android 16; negada, a sessão continua sem os avisos e a Início mostra o aviso não dispensável com ação “Ativar”. O serviço em primeiro plano continua obrigatório.
- **Notificação persistente:** obrigatória para o serviço em primeiro plano; sem botões nesta versão; atualizada ao menos a cada minuto.
- **Catálogo de apps e ícones:** `<queries>` no manifesto para `MAIN`/`LAUNCHER` e para `VIEW` de `content`; `PackageManager.queryIntentActivities` lista apps lançáveis instalados, obtém rótulo e ícone em runtime e usa ícone genérico de fallback quando o app está indisponível. `AppAvailabilityChecker` distingue não instalado, desativado e sem intent de lançamento.
- **Aceite de arquivo e MIME:** `ContentResolver.getType` + tabela local de extensões para EPUB, MOBI, AZW3, PDF, TXT, CBZ e CBR; `AppFileAcceptanceChecker` consulta `queryIntentActivities` com `ACTION_VIEW`, tipo e pacote do app para verificar aceitação. Provedores que devolvem tipo nulo/genérico são tratados pela extensão; tipo desconhecido permite salvar com aviso.
- **SAF da pasta do CSV:** `ACTION_OPEN_DOCUMENT_TREE` para escolher a pasta, com permissão persistente de leitura/escrita; toda manipulação usa `ContentResolver`/documentos, sem permissões amplas de armazenamento.
- **SAF de arquivos vinculados:** `ACTION_OPEN_DOCUMENT` com permissão persistente de leitura; metadados via `OpenableColumns.DISPLAY_NAME` e MIME; permissões gerenciadas por `LinkedFilePermissionManager`, que libera apenas URIs não referenciadas, protege a URI da pasta do CSV e reconcilia órfãs no início. O conteúdo do arquivo nunca é copiado nem lido pelo Retome.
- **Tela desligada:** evento do sistema que encerra a sessão imediatamente.
- **Compartilhamento:** `Intent.ACTION_SEND` com `FileProvider` e permissão temporária de leitura; a folha de compartilhamento é do sistema Android.
- **Fixture de teste:** `fixture-alvo` recebe `ACTION_VIEW` para tipos sintéticos e registra URI/MIME recebidos; uma variante sem suporte a um tipo permite testar o erro de tipo não aceito no emulador.

## Modelo de dados

### Sessão (linha do CSV)

| Campo | Tipo | Regra |
|---|---|---|
| `aplicativo` | texto | Rótulo do app capturado no início da sessão; nunca vazio |
| `atividade` | texto | Nome personalizado do passatempo (até 60 caracteres após trim) ou vazio |
| `inicio` | texto ISO 8601 UTC com milissegundos | Identificador natural e imutável do registro; `YYYY-MM-DDTHH:MM:SS.sssZ` |
| `fim` | texto ISO 8601 UTC com milissegundos | `YYYY-MM-DDTHH:MM:SS.sssZ`; em sessão recuperada de checkpoint, é o instante do último checkpoint |
| `duracao_segundos` | inteiro | Diferença entre fim e início em segundos, arredondada para baixo, maior ou igual a 60 no CSV; recuperações por checkpoint são múltiplos de 60 |

O nome exibido é `atividade` quando não vazio; caso contrário, `aplicativo`. O histórico agrupa por `(aplicativo, atividade)` gravados em cada linha, converte os horários UTC para o fuso local e exibe o nome exibido como título e `aplicativo` como secundário quando houver nome personalizado. Sessões com menos de 1 minuto não são gravadas nem exibidas.

### Passatempo configurado (chave JSON no DataStore)

| Campo | Tipo | Regra |
|---|---|---|
| `id` | texto UUID | `PastimeId` local e estável; gerado no app, não vai para o CSV |
| `targetPackage` | texto | Pacote Android do app de destino escolhido |
| `appLabel` | texto | Último rótulo conhecido do app, atualizado do `PackageManager` quando disponível; fallback quando indisponível |
| `customName` | texto opcional | Nome personalizado; vazio/ausente exibe o nome do app |
| `linkedFile` | objeto opcional | No máximo um arquivo vinculado por passatempo |
| `linkedFile.uri` | texto `content://` | URI com permissão persistente de leitura; nunca copiada para o CSV |
| `linkedFile.fileName` | texto | Nome exibido pelo provedor ou último segmento da URI como fallback |
| `linkedFile.mimeType` | texto opcional | MIME resolvido pelo provedor ou tabela local; pode ser desconhecido |

O JSON da chave de passatempos tem `schemaVersion` e a lista `pastimes` na ordem de criação. Não há campo de origem do nome (`NameOrigin`); `displayName` é derivado em runtime. Disponibilidade (`PastimeAvailability`) e ícone (`PastimeIcon`) também são derivados e não são persistidos.

### Preferências e estado

| Dado | Armazenamento | Observação |
|---|---|---|
| Intervalo dos blocos | chaves e valores local | Inteiro 5–120, padrão 15 |
| Pasta do CSV | chaves e valores local | URI SAF persistida ou nulo para armazenamento interno |
| Boas-vindas | chaves e valores local | Status de primeira execução/conclusão |
| Aparência | chaves e valores local | `sistema` (padrão), `claro` ou `escuro`; aplicada imediatamente em todo o app |
| Passatempos | chaves e valores local | Chave própria com JSON versionado, ordem de criação e `Pastime` |
| Sessão ativa | `filesDir/session-store/<inicio>.json` com `estado=ativa` | Um objeto por arquivo; `inicio`, `targetPackage`, `aplicativo`, `atividade`, `ultimoCheckpointEm` e duração acumulada; escrita atômica a cada minuto |
| Pendências de gravação | arquivos `filesDir/session-store/<inicio>.json` com `estado=pendente` | Um arquivo por sessão com pelo menos 60 segundos ainda não gravada; ordenação por `inicio` na retentativa; arquivos inválidos vão para `quarentena/` |

## Fluxos de dados

1. **Abertura e migração:** ao abrir o Retome, o app verifica permissões, executa a migração idempotente dos passatempos da v1, reconcilia permissões persistentes de URIs não referenciadas (sem tocar na pasta do CSV) e observa a lista de passatempos e as preferências.
2. **Adicionar/editar passatempo:** “Adicionar passatempo”, toque longo em um cartão da Início ou “Editar” em Passatempos → escolher app no catálogo → preencher “Nome” opcional → escolher/trocar/desvincular arquivo (se houver) → “Salvar” valida app, nome e erros bloqueantes de arquivo → persiste no DataStore e solicita a permissão persistente de leitura quando há arquivo → retorna à origem atualizada. Falha de gravação mantém o formulário aberto com erro inline.
3. **Remover passatempo:** “Remover” → confirmação → remove da lista e libera a URI quando não há outra referência, sem apagar arquivo do usuário, CSV ou histórico; a tela de origem é atualizada.
4. **Iniciar sessão:** toque em passatempo disponível → valida Acesso ao uso e disponibilidade → captura o snapshot do passatempo e o intervalo → registra o início e cria o checkpoint inicial → inicia serviço em primeiro plano e exibe notificação inicial e persistente → abre o app de destino normalmente ou com o arquivo via `ACTION_VIEW`. A sessão começa no instante do toque/registro, antes da abertura do app-alvo; se a abertura falhar, a sessão é cancelada sem CSV, pendência, histórico ou notificação final. Pendências anteriores não impedem este fluxo.
5. **Durante a sessão:** a cada minuto completo, o serviço atualiza “Sessão ativa · X min” e grava o checkpoint no armazenamento interno; agenda avisos nos múltiplos do intervalo e monitora o pacote-alvo capturado em primeiro plano e a tela; o Retome não tem tela própria durante a sessão.
6. **Encerramento:** ao sair do app-alvo ou bloquear a tela, o serviço calcula fim e duração e remove a notificação persistente. Com duração menor que 60 segundos, remove o arquivo da sessão e descarta sem CSV e sem notificação final. Com 60 segundos ou mais, atualiza o arquivo da sessão para `estado=pendente` com `fim`/duração completos e pede ao repositório que grave primeiro os pendentes válidos em ordem de `inicio` e depois a sessão atual; em sucesso, remove o arquivo e publica “Sessão registrada: X min”; se a escrita falhar, mantém o arquivo, publica a notificação não bloqueante de falha e registra o erro em Configurações. Arquivo corrompido é isolado em quarentena e não bloqueia os demais.
7. **Recuperação após desligamento ou processo encerrado:** ao abrir o Retome ou recuperar o serviço, se houver arquivo `estado=ativa` sem sessão em execução, usa `ultimoCheckpointEm` como fim e a duração acumulada em múltiplos de 60 segundos; se for menor que 60 segundos, remove o arquivo e descarta; se for maior ou igual, converte o arquivo em pendente e segue o fluxo de encerramento (CSV ou manutenção do arquivo pendente).
8. **Histórico:** ao abrir/retomar, lê o CSV atual, mostra carregando e então vazio/dados/erro; o período inicial é Dia e o filtro Dia/Semana/Mês ocorre em memória sobre os dados lidos e os horários UTC são exibidos no fuso local; a seção “Por passatempo” agrupa por `(aplicativo, atividade)` e “Exportar” copia o CSV para o cache e abre o compartilhamento.
9. **Configurações:** alterações de intervalo são validadas e salvas ao sair do campo; a aparência é aplicada e persistida imediatamente; troca de pasta usa seletor do sistema, trata conflito e cópia; permissões são relidas ao retomar o app; “Entender as permissões” abre a tela de boas-vindas; o cartão de erro de escrita mostra pendências e ações de retentativa.
10. **Pendências:** ao abrir o app, ao tocar “Tentar novamente” ou ao iniciar nova sessão, o repositório lista os arquivos pendentes válidos, ordena por `inicio`, tenta gravar cada um e remove o arquivo após sucesso; se um pendente válido antigo falhar, os próximos não são anexados e permanecem como arquivos pendentes. Arquivos inválidos vão para quarentena. A falha é silenciosa para o uso e nunca bloqueia novas sessões.

## Tratamento de dados sensíveis e privacidade

- Coleta apenas aplicativo, nome personalizado do passatempo, início, fim e duração para as sessões; guarda localmente a configuração necessária dos passatempos (pacote, rótulo do app, nome personalizado, URI, nome e tipo do arquivo vinculado). Não acessa nem copia conteúdo de apps, arquivos de livros, páginas, histórico de navegação ou tela.
- Não usa internet, telemetria, analytics, login ou serviços de terceiros; não declara permissão de internet se não houver necessidade.
- Armazena dados localmente no aparelho e no CSV escolhido pelo usuário; o arquivo de registros `sessoes.csv` não é versionado no repositório e fixtures de teste devem ser sintéticas.
- Permissões mínimas: Acesso ao uso e notificações; armazenamento e arquivos apenas via SAF com permissão persistente do usuário; sem serviço de acessibilidade e sem permissões amplas de armazenamento.
- Compartilhamento apenas sob ação explícita do usuário, com permissão temporária de leitura pelo `FileProvider`.
- Logs e relatórios não devem conter nomes reais de passatempos ou apps, URI, nome de arquivo, linhas reais do CSV ou dados de teste reais; testes e capturas usam apenas dados sintéticos.

## Decisões de simplicidade e riscos

- **Simplicidade:** um único módulo, CSV como banco de dados de sessões, lista de passatempos em chave JSON versionada no DataStore Preferences, preferências pequenas e arquivos JSON individuais por sessão para checkpoint/pendências, sem injeção de dependências pesada, banco relacional ou camadas cerimoniais.
- **Invariante de ordem:** o CSV é append-only e nunca reordenado; com sessão única, cada nova sessão começa depois do fim da anterior; pendências válidas guardam `inicio` e `fim` completos e são gravadas em ordem de `inicio` antes de qualquer sessão mais nova; se uma pendência válida antiga falhar, a sessão atual também fica pendente. Arquivos corrompidos são isolados em quarentena.
- **Riscos e mitigações:**
  - Otimizações de bateria do Samsung podem atrasar o serviço ou notificações; usar serviço em primeiro plano, testar no aparelho real e validar atrasos/doze.
  - A detecção de primeiro plano via `UsageEvents` pode variar por fabricante; validar no aparelho e ajustar a consulta mantendo o requisito de encerrar ao sair/bloquear tela.
  - A permissão de Acesso ao uso pode ser revogada durante a sessão; verificar a cada ciclo e encerrar/informar.
  - O arquivo CSV pode ser editado externamente ou a pasta pode perder permissão; tratar leitura/escrita com erro inline e arquivos de sessão pendentes independentes, sem bloquear novas sessões.
  - Um arquivo JSON de sessão pode corromper; cada sessão fica em arquivo próprio e escrita atômica, e arquivos inválidos são isolados em quarentena sem afetar os demais.
  - Processo do app/serviço ou aparelho pode desligar; usar checkpoint por minuto, recuperar até o último minuto completo e validar no aparelho.
  - Mudanças manuais no relógio do aparelho podem afetar a ordem de `inicio` e `fim` e a unicidade de `inicio`; usar relógio do sistema, validar durações e tratar o caso como limite conhecido.
  - `POST_NOTIFICATIONS` negada não impede a sessão, mas pode ocultar notificações; o serviço em primeiro plano continua e o app orienta a ativação.
  - A visibilidade de pacotes no Android 16 pode ocultar apps ou aceite de arquivo se `<queries>` faltar; declarar as consultas necessárias e validar no emulador API 36 e no aparelho real.
  - App de destino desinstalado ou desativado entre configurar e abrir pode causar falha; revalidar disponibilidade antes de abrir, capturar exceções e cancelar a sessão sem registro.
  - Arquivo movido, apagado ou com permissão revogada pode causar `SecurityException`/`FileNotFoundException`; verificar permissão e leitura antes de abrir, tratar falha e oferecer editar/revincular.
  - Provedores de arquivo podem devolver MIME ausente/genérico ou não conceder permissão persistente; resolver por extensão quando possível, bloquear o vínculo sem permissão persistente e avisar no tipo desconhecido.
  - Limite de permissões persistentes do sistema pode ser atingido; liberar URIs órfãs e não referenciadas, nunca a pasta do CSV, e validar com muitos vínculos.
  - Apps como o ReadEra podem aceitar o tipo de arquivo apenas para importar/duplicar em vez de abrir na leitura; validar manualmente com EPUB/MOBI/PDF e registrar o comportamento observado.
  - JSON de passatempos corrompido ou versão desconhecida pode impedir a leitura; não sobrescrever silenciosamente, expor erro com “Tentar novamente” e testar corrupção/migração idempotente.
  - Migração da v1 pode duplicar o passatempo se não for idempotente; executar uma vez ao criar a chave e testar repetição sem dados antigos e com dados antigos.
  - Nome de arquivo ou nome personalizado pode aparecer em logs/testes; usar somente dados sintéticos, não logar URI/nome de arquivo e nunca gravar esses dados no CSV.
  - O Android 14+ não permite que apps comuns encerrem processos de outros apps; o Retome não fecha o app-alvo após a notificação final e não usa acessibilidade nem device owner. Abrir o app-alvo diretamente depois de encerrada a sessão não retoma a contagem; limitação aceita e pesquisa de outro modelo em `docs/ideias.md`.
