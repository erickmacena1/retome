# Arquitetura — Retome

Versão: 1.1 — 2026-12-22

## Visão geral

Aplicativo Android nativo, pessoal e offline, com um único módulo de app. A arquitetura é organizada em apresentação, domínio, dados e integração com o sistema Android, sem backend, banco de dados relacional ou sincronização. O CSV `sessoes.csv` é a fonte de verdade das sessões; preferências pequenas ficam em armazenamento local de chaves e valores, um checkpoint interno guarda o progresso da sessão ativa minuto a minuto e uma fila interna guarda sessões completas que não puderam ser gravadas.

```
Interface (Boas-vindas, Início, Histórico, Configurações)
        │
        ├── Estado e casos de uso (iniciar/encerrar sessão, ler histórico, salvar preferências)
        │
        ├── Serviço de sessão em primeiro plano (tempo, checkpoint, avisos, monitoramento e notificações)
        │
        ├── Repositório de sessões em CSV  ──►  pasta escolhida via SAF ou armazenamento interno
        │        └── fila interna de sessões pendentes em caso de falha de escrita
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
- **Encerrar sessão:** recebe o evento de saída ou bloqueio de tela, calcula fim e duração em segundos, encerra o serviço e remove o checkpoint. Se a duração for menor que 60 segundos, descarta a sessão sem CSV e sem notificação final; se for 60 segundos ou mais, grava no CSV (ou enfileira em pendências) e publica a notificação final ou de falha.
- **Editar nome da atividade:** valida texto de linha única (até 40 caracteres após `trim`, vazio permitido), salva a preferência e atualiza a exibição; sessões já gravadas não mudam.
- **Ler histórico:** carrega e interpreta o CSV, ignora linhas com menos de 60 segundos, filtra o período corrente no fuso local (convertendo os timestamps UTC) e agrega totais.
- **Exportar:** disponibiliza o CSV atual para a folha de compartilhamento do Android.
- **Configurar:** valida o intervalo (5–120, passos de 5 e entrada direta), salva preferências e coordena a troca de pasta com cópia e confirmação de conflito.
- **Repetir pendências:** tenta regravar sessões pendentes ao abrir o app, ao tocar em “Tentar novamente” nas Configurações e ao iniciar a próxima sessão. A tentativa é silenciosa quando falha e nunca impede o uso.

### 3. Serviço de sessão em primeiro plano

- **Ciclo de vida:** inicia em primeiro plano antes de abrir o app-alvo; mantém o monitoramento enquanto a sessão está ativa e para ao encerrar. Persiste um checkpoint da sessão ativa em armazenamento interno (início, pacote-alvo, nomes, intervalo, último minuto completo e duração acumulada) para sobreviver à recriação do processo e a desligamentos. Ao retomar o serviço ou abrir o app, se existir um checkpoint sem sessão ativa, encerra a sessão usando o último checkpoint como `fim`: se a duração acumulada for 60 segundos ou mais, registra em múltiplos de 60 segundos; se for menor, descarta. O checkpoint é removido após o encerramento normal ou recuperação.
- **Tempo, checkpoint e notificações:** a cada minuto completo, na mesma rotina, atualiza a notificação persistente “Sessão ativa · X min” (minutos inteiros arredondados para baixo) e grava o checkpoint com o tempo acumulado, sem tocar no CSV. Dispara a notificação inicial com vibração leve e som padrão; agenda os avisos “Bloco de N min concluído” nos múltiplos do intervalo; ao encerrar com 1 minuto ou mais, remove a persistente e mostra “Sessão registrada: X min”; abaixo de 1 minuto, remove a persistente sem notificação final.
- **Monitoramento do app-alvo:** consulta eventos de uso (`UsageStatsManager`) em intervalos curtos para saber qual pacote está em primeiro plano. Quando o pacote-alvo deixa de estar em primeiro plano — tela inicial, outro app ou bloqueio de tela (também observado por evento de tela desligada) — encerra a sessão. A permissão é verificada no início e a cada ciclo; revogação durante a sessão encerra a sessão com o último instante válido, aplicando a mesma regra de descarte abaixo de 1 minuto.
- **Canais de notificação:** canal silencioso de baixa importância para a notificação persistente; canal de eventos com som padrão do sistema e vibração leve configurada para a notificação inicial. O app não cria sons próprios.
- **Abertura do app-alvo:** usa a intent de lançamento normal do pacote configurado (`ReadEra` no MVP), sem forçar nova tarefa/instância; o nome exibido do app é obtido do `PackageManager` em tempo de execução. Se o app-alvo não estiver instalado ou não abrir, a sessão é cancelada sem registro e o usuário é avisado.

### 4. Repositório de sessões em CSV

- **Fonte de verdade:** um único arquivo `sessoes.csv` na pasta escolhida pelo seletor do Android (URI de árvore com permissão persistente) ou no armazenamento interno do app quando não houver pasta escolhida.
- **Formato internacional:** cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`; UTF-8; separador vírgula; timestamps ISO 8601 em UTC com milissegundos (`YYYY-MM-DDTHH:MM:SS.sssZ`); duração inteira em segundos; escape RFC 4180 para vírgula, aspas e quebra de linha. `aplicativo` guarda sempre o nome do app; `atividade` guarda o nome personalizado ou fica vazia. O campo `inicio` é o identificador natural e imutável do registro (único pela sessão única), sem coluna `id` adicional; em futura mesclagem, registros com o mesmo `inicio` serão tratados como o mesmo registro.
- **Escrita:** cada sessão com 60 segundos ou mais é acrescentada como uma nova linha; a escrita é serializada para evitar concorrência entre encerramento de sessão e retentativa de pendências. O cabeçalho é criado ao criar o arquivo. Antes de gravar a sessão atual, o repositório tenta gravar as pendências em ordem de `inicio`; se alguma pendência não puder ser gravada, a sessão atual também é enfileirada, preservando a ordem cronológica.
- **Leitura:** o histórico carrega o arquivo atual ao entrar/retomar a tela, tolera arquivo vazio com cabeçalho, ignora linhas inválidas ou com `duracao_segundos` menor que 60 e sinaliza erro de leitura com as ações “Tentar novamente” e “Abrir Configurações”. Linhas inválidas são ignoradas com aviso não bloqueante, sem derrubar a tela.
- **Troca de pasta:** ao escolher uma pasta, se já existir `sessoes.csv` no destino, mostra diálogo com “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o existente, sem mesclar). A cópia lê o arquivo atual, grava no destino e só então atualiza a URI persistida; falha mantém a configuração anterior e aparece como erro inline.
- **Falha de escrita:** a sessão completa (início, fim e duração maior ou igual a 60 segundos) é gravada primeiro em uma fila interna de pendências (arquivo no armazenamento interno do app), o usuário recebe a notificação não bloqueante “Não foi possível registrar a sessão” e as Configurações exibem o cartão inline com a quantidade pendente, “Tentar novamente” e “Escolher outra pasta”. Não há popup e novas sessões nunca são bloqueadas. Cada pendência é removida da fila somente após a gravação confirmada no CSV; pendências ainda não gravadas não aparecem no Histórico nem na exportação.
- **Exportação:** copia o CSV atual para um arquivo temporário no cache do app e o compartilha via `FileProvider` com permissão temporária de leitura, garantindo que a folha de compartilhamento funcione tanto para o arquivo interno quanto para a pasta SAF.

### 5. Preferências e estado local

- **Preferências:** pacote-alvo (ReadEra no MVP, sem UI de gerenciamento), nome da atividade (opcional), intervalo dos blocos (padrão 15), URI da pasta do CSV (opcional) e status de boas-vindas.
- **Checkpoint da sessão ativa:** pacote-alvo, nome do app, nome da atividade, início, intervalo, último minuto completo e duração acumulada em segundos, atualizado a cada minuto completo para recuperação após desligamento ou encerramento do processo.
- **Fila de pendências:** sessões completas com pelo menos 60 segundos ainda não gravadas no CSV, ordenadas por `inicio`, cada uma com `aplicativo`, `atividade`, `inicio`, `fim` e `duracao_segundos`.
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
| Sessão ativa | checkpoint local | Início, último minuto completo e duração acumulada; recuperação pelo serviço em primeiro plano |
| Pendências de gravação | arquivo interno | Sessões com pelo menos 60 segundos que falharam ao escrever no CSV, ordenadas por `inicio` |

## Fluxos de dados

1. **Primeira abertura:** o app verifica permissões; a tela de boas-vindas encaminha para Acesso ao uso e notificações; com Acesso ao uso concedido, “Começar” leva à Início; aberta por Configurações, “Concluir” volta para Configurações.
2. **Iniciar sessão:** toque no cartão → valida Acesso ao uso → captura configuração e cria o checkpoint inicial → inicia serviço em primeiro plano e exibe notificação inicial e persistente → abre o app-alvo normalmente. A sessão começa no instante do toque/registro do início, antes da abertura do app-alvo. Pendências anteriores não impedem este fluxo.
3. **Durante a sessão:** a cada minuto completo, o serviço atualiza “Sessão ativa · X min” e grava o checkpoint no armazenamento interno; agenda avisos nos múltiplos do intervalo e monitora o pacote em primeiro plano e a tela; o Retome não tem tela própria durante a sessão.
4. **Encerramento:** ao sair do app-alvo ou bloquear a tela, o serviço calcula fim e duração, remove o checkpoint e a notificação persistente. Com duração menor que 60 segundos, descarta sem CSV e sem notificação final. Com 60 segundos ou mais, tenta gravar pendências primeiro e depois a sessão atual no CSV; em sucesso, publica “Sessão registrada: X min”; se a escrita falhar, enfileira a sessão, publica a notificação não bloqueante de falha e registra o erro em Configurações.
5. **Recuperação após desligamento ou processo encerrado:** ao abrir o Retome ou recuperar o serviço, se houver checkpoint sem sessão ativa, usa o último checkpoint como fim e a duração acumulada em múltiplos de 60 segundos; se for menor que 60 segundos, descarta; se for maior ou igual, segue o fluxo de encerramento (CSV ou fila de pendências).
6. **Histórico:** ao abrir/retomar, lê o CSV atual, mostra carregando e então vazio/dados/erro; o filtro Dia/Semana/Mês ocorre em memória sobre os dados lidos e os horários UTC são exibidos no fuso local; “Exportar” copia o CSV para o cache e abre o compartilhamento.
7. **Configurações:** alterações de intervalo são validadas e salvas ao sair do campo; troca de pasta usa seletor do sistema, trata conflito e cópia; permissões são relidas ao retomar o app; “Entender as permissões” abre a tela de boas-vindas; o cartão de erro de escrita mostra pendências e ações de retentativa.
8. **Pendências:** ao abrir o app, ao tocar “Tentar novamente” ou ao iniciar nova sessão, o repositório tenta gravar as sessões pendentes em ordem de `inicio` e remove cada uma após sucesso. A falha é silenciosa para o uso e nunca bloqueia novas sessões.

## Tratamento de dados sensíveis e privacidade

- Coleta apenas aplicativo, nome da atividade, início, fim e duração; não acessa conteúdo de apps, arquivos de livros, páginas, histórico de navegação ou tela.
- Não usa internet, telemetria, analytics, login ou serviços de terceiros; não declara permissão de internet se não houver necessidade.
- Armazena dados localmente no aparelho e no CSV escolhido pelo usuário; o arquivo de registros `sessoes.csv` não é versionado no repositório e fixtures de teste devem ser sintéticas.
- Permissões mínimas: Acesso ao uso e notificações; armazenamento apenas via SAF com permissão persistente do usuário; sem serviço de acessibilidade.
- Compartilhamento apenas sob ação explícita do usuário, com permissão temporária de leitura pelo `FileProvider`.
- Logs e relatórios não devem conter nomes de atividade reais nem linhas reais do CSV.

## Decisões de simplicidade e riscos

- **Simplicidade:** um único módulo, CSV como banco de dados, preferências simples, checkpoint em arquivo interno e fila de pendências em arquivo interno, sem injeção de dependências pesada, banco relacional ou camadas cerimoniais.
- **Invariante de ordem:** com sessão única, cada nova sessão começa depois do fim da anterior; pendências guardam `inicio` e `fim` completos e são gravadas em ordem de `inicio`, mantendo `inicio` da nova sessão maior que o `fim` da pendência anterior.
- **Riscos e mitigações:**
  - Otimizações de bateria do Samsung podem atrasar o serviço ou notificações; usar serviço em primeiro plano, testar no aparelho real e validar atrasos/doze.
  - A detecção de primeiro plano via `UsageEvents` pode variar por fabricante; validar no aparelho e ajustar a consulta mantendo o requisito de encerrar ao sair/bloquear tela.
  - A permissão de Acesso ao uso pode ser revogada durante a sessão; verificar a cada ciclo e encerrar/informar.
  - O arquivo CSV pode ser editado externamente ou a pasta pode perder permissão; tratar leitura/escrita com erro inline e fila de pendências, sem bloquear novas sessões.
  - Processo do app/serviço ou aparelho pode desligar; usar checkpoint por minuto, recuperar até o último minuto completo e validar no aparelho.
  - Mudanças manuais no relógio do aparelho podem afetar a ordem de `inicio` e `fim` e a unicidade de `inicio`; usar relógio do sistema, validar durações e tratar o caso como limite conhecido.
  - `POST_NOTIFICATIONS` negada não impede a sessão, mas pode ocultar notificações; o serviço em primeiro plano continua e o app orienta a ativação.
