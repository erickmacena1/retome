# Arquitetura — Retome

Versão: 1.2 — 2026-12-22

## Visão geral

Aplicativo Android nativo, pessoal e offline, com um único módulo de app. A arquitetura é organizada em apresentação, domínio, dados e integração com o sistema Android, sem backend, banco de dados relacional ou sincronização. O CSV `sessoes.csv` é a fonte de verdade das sessões; preferências pequenas ficam em armazenamento local de chaves e valores; arquivos JSON individuais por sessão guardam o checkpoint da sessão ativa e as sessões completas que não puderam ser gravadas, sem um arquivo único com lista de registros.

```
Interface (Boas-vindas, Início, Histórico, Configurações)
        │
        ├── Estado e casos de uso (iniciar/encerrar sessão, ler histórico, salvar preferências)
        │
        ├── Serviço de sessão em primeiro plano (tempo, checkpoint, avisos, monitoramento e notificações)
        │
        ├── Repositório de sessões em CSV  ──►  pasta escolhida via SAF ou armazenamento interno
        │        └── arquivos JSON individuais por sessão (checkpoint ativo e pendências)
        │
        └── Integrações Android: PackageManager (abrir app e obter nome), UsageStatsManager/AppOps,
            NotificationManager, armazenamento via SAF, FileProvider e folha de compartilhamento
```

## Componentes

### 1. Apresentação

- **Boas-vindas e permissões:** primeira abertura e reabertura por “Entender as permissões”; consulta e explica os status de Acesso ao uso e notificações, encaminha às telas do sistema e atualiza os status ao retomar o app.
- **Início:** mostra o cartão do passatempo com o nome exibido (nome da atividade ou nome do app), chip do intervalo, lápis de edição, aviso de notificações negadas quando aplicável, cartão bloqueado sem Acesso ao uso e acessos a Histórico e Configurações. Problemas de gravação pendentes não bloqueiam o cartão nem abrem popups.
- **Histórico:** lê o CSV atual, apresenta estados carregando/vazio/erro/com dados, filtro Dia/Semana/Mês do período corrente, resumo, agrupamento por atividade e lista de sessões; aciona a exportação.
- **Configurações:** intervalo dos blocos, pasta do CSV, status das permissões, ação de reabrir boas-vindas e cartão inline de erro de escrita com a quantidade de sessões pendentes, “Tentar novamente” e “Escolher outra pasta”.
- **Diálogos:** edição do nome da atividade (na Início) e confirmação de substituição de arquivo no conflito de pasta. Não há popup para sessões pendentes.

A apresentação conversa com casos de uso e observa o estado do serviço de sessão por estado persistido localmente; não acessa diretamente o sistema de arquivos nem as APIs de uso do Android.

### 2. Casos de uso e domínio

- **Iniciar sessão:** valida a permissão de Acesso ao uso, captura a configuração vigente (pacote-alvo, nome do app, nome da atividade, intervalo), registra o início, cria o checkpoint inicial, inicia o serviço de sessão e solicita a abertura normal do app-alvo. Nunca é bloqueado por sessões pendentes anteriores.
- **Encerrar sessão:** recebe o evento de saída ou bloqueio de tela, calcula fim e duração em segundos, encerra o serviço. Se a duração for menor que 60 segundos, descarta a sessão, remove seu arquivo de checkpoint sem CSV e sem notificação final; se for 60 segundos ou mais, atualiza o arquivo da sessão para pendente com `fim` e duração completos, tenta gravar no CSV (ou mantém o arquivo pendente) e publica a notificação final ou de falha.
- **Editar nome da atividade:** valida texto de linha única (até 40 caracteres após `trim`, vazio permitido), salva a preferência e atualiza a exibição; sessões já gravadas não mudam.
- **Ler histórico:** carrega e interpreta o CSV, ignora linhas com menos de 60 segundos, filtra o período corrente no fuso local (convertendo os timestamps UTC) e agrega totais.
- **Exportar:** disponibiliza o CSV atual para a folha de compartilhamento do Android.
- **Configurar:** valida o intervalo (5–120, passos de 5 e entrada direta), salva preferências e coordena a troca de pasta com cópia e confirmação de conflito.
- **Repetir pendências:** tenta regravar os arquivos de sessão pendentes ao abrir o app, ao tocar em “Tentar novamente” nas Configurações e ao iniciar a próxima sessão. Cada arquivo é lido e removido individualmente após sucesso; falha em um arquivo não impede os demais válidos e a tentativa é silenciosa para o uso.

### 3. Serviço de sessão em primeiro plano

- **Ciclo de vida:** inicia em primeiro plano antes de abrir o app-alvo; mantém o monitoramento enquanto a sessão está ativa e para ao encerrar. Persiste um arquivo JSON individual da sessão ativa em `filesDir/session-store/<inicio>.json` (início, pacote-alvo, nomes, intervalo, último minuto completo e duração acumulada), atualizado atomicamente, para sobreviver à recriação do processo e a desligamentos. Pode existir no máximo um arquivo com `estado=ativa` (sessão única). Ao retomar o serviço ou abrir o app, se existir um arquivo ativo sem serviço em execução, encerra a sessão usando o último checkpoint como `fim`: se a duração acumulada for 60 segundos ou mais, converte o arquivo em pendente e registra em múltiplos de 60 segundos; se for menor, remove o arquivo e descarta. O arquivo é removido após a gravação confirmada no CSV.
- **Tempo, checkpoint e notificações:** a cada minuto completo, na mesma rotina, atualiza a notificação persistente “Sessão ativa · X min” (minutos inteiros arredondados para baixo) e o arquivo JSON da sessão ativa com `ultimoCheckpointEm` e o tempo acumulado, sem tocar no CSV. Dispara a notificação inicial com vibração leve e som padrão; agenda os avisos “Bloco de N min concluído” nos múltiplos do intervalo; ao encerrar com 1 minuto ou mais, remove a persistente e mostra “Sessão registrada: X min”; abaixo de 1 minuto, remove a persistente sem notificação final.
- **Monitoramento do app-alvo:** consulta eventos de uso (`UsageStatsManager`) em intervalos curtos para saber qual pacote está em primeiro plano. Quando o pacote-alvo deixa de estar em primeiro plano — tela inicial, outro app ou bloqueio de tela (também observado por evento de tela desligada) — encerra a sessão. A permissão é verificada no início e a cada ciclo; revogação durante a sessão encerra a sessão com o último instante válido, aplicando a mesma regra de descarte abaixo de 1 minuto.
- **Canais de notificação:** canal silencioso de baixa importância para a notificação persistente; canal de eventos com som padrão do sistema e vibração leve configurada para a notificação inicial. O app não cria sons próprios.
- **Abertura do app-alvo:** usa a intent de lançamento normal do pacote configurado (`ReadEra` no MVP), sem forçar nova tarefa/instância; o nome exibido do app é obtido do `PackageManager` em tempo de execução. Se o app-alvo não estiver instalado ou não abrir, a sessão é cancelada sem registro e o usuário é avisado.

### 4. Repositório de sessões em CSV

- **Fonte de verdade:** um único arquivo `sessoes.csv` na pasta escolhida pelo seletor do Android (URI de árvore com permissão persistente) ou no armazenamento interno do app quando não houver pasta escolhida.
- **Formato internacional:** cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`; UTF-8; separador vírgula; timestamps ISO 8601 em UTC com milissegundos (`YYYY-MM-DDTHH:MM:SS.sssZ`); duração inteira em segundos; escape RFC 4180 para vírgula, aspas e quebra de linha. `aplicativo` guarda sempre o nome do app; `atividade` guarda o nome personalizado ou fica vazia. O campo `inicio` é o identificador natural e imutável do registro (único pela sessão única), sem coluna `id` adicional; em futura mesclagem, registros com o mesmo `inicio` serão tratados como o mesmo registro.
- **Escrita append-only:** cada sessão com 60 segundos ou mais é acrescentada como uma nova linha ao final; o CSV nunca é reordenado. A escrita é serializada para evitar concorrência entre encerramento de sessão e retentativa de pendências. O cabeçalho é criado ao criar o arquivo. Antes de gravar a sessão atual, o repositório lê os arquivos pendentes válidos em ordem crescente de `inicio` e tenta gravá-los; se algum pendente válido anterior não puder ser gravado, a sessão atual também permanece como arquivo pendente. Assim, sessões mais novas nunca são anexadas antes de pendências válidas mais antigas e nunca é necessário reordenar o CSV.
- **Leitura:** o histórico carrega o arquivo atual ao entrar/retomar a tela, tolera arquivo vazio com cabeçalho, ignora linhas inválidas ou com `duracao_segundos` menor que 60 e sinaliza erro de leitura com as ações “Tentar novamente” e “Abrir Configurações”. Linhas inválidas são ignoradas com aviso não bloqueante, sem derrubar a tela.
- **Troca de pasta:** ao escolher uma pasta, se já existir `sessoes.csv` no destino, mostra diálogo com “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o existente, sem mesclar). A cópia lê o arquivo atual, grava no destino e só então atualiza a URI persistida; falha mantém a configuração anterior e aparece como erro inline.
- **Falha de escrita:** a sessão completa (início, fim e duração maior ou igual a 60 segundos) permanece em seu próprio arquivo JSON em `filesDir/session-store/`, com `estado=pendente`; o usuário recebe a notificação não bloqueante “Não foi possível registrar a sessão” e as Configurações exibem o cartão inline com a quantidade pendente, “Tentar novamente” e “Escolher outra pasta”. Não há popup e novas sessões nunca são bloqueadas: cada nova sessão pode criar seu próprio arquivo independentemente das pendências. Cada arquivo é removido somente após a gravação confirmada no CSV; pendências ainda não gravadas não aparecem no Histórico nem na exportação. Um arquivo JSON inválido/corrompido é movido para `filesDir/session-store/quarentena/` e ignorado no processamento, sem corromper nem bloquear os demais arquivos válidos.
- **Exportação:** copia o CSV atual para um arquivo temporário no cache do app e o compartilha via `FileProvider` com permissão temporária de leitura, garantindo que a folha de compartilhamento funcione tanto para o arquivo interno quanto para a pasta SAF.

### 5. Preferências e estado local

- **Preferências:** pacote-alvo (ReadEra no MVP, sem UI de gerenciamento), nome da atividade (opcional), intervalo dos blocos (padrão 15), URI da pasta do CSV (opcional) e status de boas-vindas.
- **Arquivos de sessão:** `filesDir/session-store/<inicio>.json`, um objeto JSON por arquivo, com nome derivado do `inicio` sanitizado (por exemplo, `2026-12-22T15-04-05.123Z.json`) e `inicio` também dentro do objeto como identificador autoritativo. O objeto contém `schemaVersao`, `inicio`, `aplicativo`, `atividade`, `estado` (`ativa` ou `pendente`), `ultimoCheckpointEm` (quando ativo), `fim` (quando pendente) e `duracao_segundos`. Pode haver no máximo um arquivo `estado=ativa` e vários `estado=pendente`.
- **Exemplo de arquivo de sessão (pendente):**

```json
{
  "schemaVersao": 1,
  "inicio": "2026-12-22T15:04:05.123Z",
  "aplicativo": "ReadEra",
  "atividade": "Meu livro",
  "estado": "pendente",
  "fim": "2026-12-22T15:19:05.123Z",
  "duracao_segundos": 900
}
```

- **Privacidade:** não são armazenados conteúdo de leitura, páginas, títulos de livros, contatos ou identificadores de dispositivo. Nomes de app e de atividade são os únicos textos livres; logs de diagnóstico não devem imprimir linhas do CSV nem nomes de atividade em produção.

### 6. Integrações Android

- **Acesso ao uso:** `AppOpsManager`/`UsageStatsManager` para verificar a permissão especial e `UsageEvents` para detectar o pacote em primeiro plano. Sem a permissão, a Início bloqueia o início da sessão e mostra o atalho de concessão.
- **Notificações:** permissão `POST_NOTIFICATIONS` no Android 16; negada, a sessão continua sem os avisos e a Início mostra o aviso não dispensável com ação “Ativar”. O serviço em primeiro plano continua obrigatório.
- **Notificação persistente:** obrigatória para o serviço em primeiro plano; sem botões nesta versão; atualizada ao menos a cada minuto.
- **SAF:** `ACTION_OPEN_DOCUMENT_TREE` para escolher a pasta, com permissão persistente de leitura/escrita; toda manipulação usa `ContentResolver`/documentos, sem permissões amplas de armazenamento.
- **Tela desligada:** evento do sistema que encerra a sessão imediatamente.
- **Compartilhamento:** `Intent.ACTION_SEND` com `FileProvider` e permissão temporária de leitura; a folha de compartilhamento é do sistema Android.

## Modelo de dados

### Sessão (linha do CSV)

| Campo | Tipo | Regra |
|---|---|---|
| `aplicativo` | texto | Nome do app obtido em tempo de execução; nunca vazio |
| `atividade` | texto | Nome personalizado (até 40 caracteres após trim) ou vazio |
| `inicio` | texto ISO 8601 UTC com milissegundos | Identificador natural e imutável do registro; `YYYY-MM-DDTHH:MM:SS.sssZ` |
| `fim` | texto ISO 8601 UTC com milissegundos | `YYYY-MM-DDTHH:MM:SS.sssZ`; em sessão recuperada de checkpoint, é o instante do último checkpoint |
| `duracao_segundos` | inteiro | Diferença entre fim e início em segundos, arredondada para baixo, maior ou igual a 60 no CSV; recuperações por checkpoint são múltiplos de 60 |

O nome exibido é `atividade` quando não vazio; caso contrário, `aplicativo`. O histórico agrupa por `(aplicativo, atividade)` gravados em cada linha, converte os horários UTC para o fuso local e exibe o nome exibido como título e `aplicativo` como secundário quando houver nome personalizado. Sessões com menos de 1 minuto não são gravadas nem exibidas.

### Preferências e estado

| Dado | Armazenamento | Observação |
|---|---|---|
| Intervalo dos blocos | chaves e valores local | Inteiro 5–120, padrão 15 |
| Nome da atividade | chaves e valores local | Texto opcional, linha única, até 40 caracteres |
| Pasta do CSV | chaves e valores local | URI SAF persistida ou nulo para armazenamento interno |
| Pacote-alvo | configuração do app | ReadEra no MVP; nome do app vem do sistema |
| Sessão ativa | `filesDir/session-store/<inicio>.json` com `estado=ativa` | Um objeto por arquivo; `inicio`, `ultimoCheckpointEm` e duração acumulada; escrita atômica a cada minuto |
| Pendências de gravação | arquivos `filesDir/session-store/<inicio>.json` com `estado=pendente` | Um arquivo por sessão com pelo menos 60 segundos ainda não gravada; ordenação por `inicio` na retentativa; arquivos inválidos vão para `quarentena/` |

## Fluxos de dados

1. **Primeira abertura:** o app verifica permissões; a tela de boas-vindas encaminha para Acesso ao uso e notificações; com Acesso ao uso concedido, “Começar” leva à Início; aberta por Configurações, “Concluir” volta para Configurações.
2. **Iniciar sessão:** toque no cartão → valida Acesso ao uso → captura configuração e cria o checkpoint inicial → inicia serviço em primeiro plano e exibe notificação inicial e persistente → abre o app-alvo normalmente. A sessão começa no instante do toque/registro do início, antes da abertura do app-alvo. Pendências anteriores não impedem este fluxo.
3. **Durante a sessão:** a cada minuto completo, o serviço atualiza “Sessão ativa · X min” e grava o checkpoint no armazenamento interno; agenda avisos nos múltiplos do intervalo e monitora o pacote em primeiro plano e a tela; o Retome não tem tela própria durante a sessão.
4. **Encerramento:** ao sair do app-alvo ou bloquear a tela, o serviço calcula fim e duração e remove a notificação persistente. Com duração menor que 60 segundos, remove o arquivo da sessão e descarta sem CSV e sem notificação final. Com 60 segundos ou mais, atualiza o arquivo da sessão para `estado=pendente` com `fim`/duração completos e pede ao repositório que grave primeiro os pendentes válidos em ordem de `inicio` e depois a sessão atual; em sucesso, remove o arquivo e publica “Sessão registrada: X min”; se a escrita falhar, mantém o arquivo, publica a notificação não bloqueante de falha e registra o erro em Configurações. Arquivo corrompido é isolado em quarentena e não bloqueia os demais.
5. **Recuperação após desligamento ou processo encerrado:** ao abrir o Retome ou recuperar o serviço, se houver arquivo `estado=ativa` sem sessão em execução, usa `ultimoCheckpointEm` como fim e a duração acumulada em múltiplos de 60 segundos; se for menor que 60 segundos, remove o arquivo e descarta; se for maior ou igual, converte o arquivo em pendente e segue o fluxo de encerramento (CSV ou manutenção do arquivo pendente).
6. **Histórico:** ao abrir/retomar, lê o CSV atual, mostra carregando e então vazio/dados/erro; o filtro Dia/Semana/Mês ocorre em memória sobre os dados lidos e os horários UTC são exibidos no fuso local; “Exportar” copia o CSV para o cache e abre o compartilhamento.
7. **Configurações:** alterações de intervalo são validadas e salvas ao sair do campo; troca de pasta usa seletor do sistema, trata conflito e cópia; permissões são relidas ao retomar o app; “Entender as permissões” abre a tela de boas-vindas; o cartão de erro de escrita mostra pendências e ações de retentativa.
8. **Pendências:** ao abrir o app, ao tocar “Tentar novamente” ou ao iniciar nova sessão, o repositório lista os arquivos pendentes válidos, ordena por `inicio`, tenta gravar cada um e remove o arquivo após sucesso; se um pendente válido antigo falhar, os próximos não são anexados e permanecem como arquivos pendentes. Arquivos inválidos vão para quarentena. A falha é silenciosa para o uso e nunca bloqueia novas sessões.

## Tratamento de dados sensíveis e privacidade

- Coleta apenas aplicativo, nome da atividade, início, fim e duração; não acessa conteúdo de apps, arquivos de livros, páginas, histórico de navegação ou tela.
- Não usa internet, telemetria, analytics, login ou serviços de terceiros; não declara permissão de internet se não houver necessidade.
- Armazena dados localmente no aparelho e no CSV escolhido pelo usuário; o arquivo de registros `sessoes.csv` não é versionado no repositório e fixtures de teste devem ser sintéticas.
- Permissões mínimas: Acesso ao uso e notificações; armazenamento apenas via SAF com permissão persistente do usuário; sem serviço de acessibilidade.
- Compartilhamento apenas sob ação explícita do usuário, com permissão temporária de leitura pelo `FileProvider`.
- Logs e relatórios não devem conter nomes de atividade reais nem linhas reais do CSV.

## Decisões de simplicidade e riscos

- **Simplicidade:** um único módulo, CSV como banco de dados, preferências simples e arquivos JSON individuais por sessão para checkpoint/pendências, sem injeção de dependências pesada, banco relacional ou camadas cerimoniais.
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
