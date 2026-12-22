# Arquitetura — Retome

Versão: 1.0 — 2026-12-22

## Visão geral

Aplicativo Android nativo, pessoal e offline, com um único módulo de app. A arquitetura é organizada em apresentação, domínio, dados e integração com o sistema Android, sem backend, banco de dados relacional ou sincronização. O CSV `sessoes.csv` é a fonte de verdade das sessões; preferências pequenas ficam em armazenamento local de chaves e valores, e uma fila interna guarda temporariamente sessões que não puderam ser gravadas.

```
Interface (Boas-vindas, Início, Histórico, Configurações)
        │
        ├── Estado e casos de uso (iniciar/encerrar sessão, ler histórico, salvar preferências)
        │
        ├── Serviço de sessão em primeiro plano (tempo, avisos, monitoramento e notificações)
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
- **Início:** mostra o cartão do passatempo com o nome exibido (nome da atividade ou nome do app), chip do intervalo, lápis de edição, aviso de notificações negadas quando aplicável, cartão bloqueado sem Acesso ao uso e acessos a Histórico e Configurações.
- **Histórico:** lê o CSV atual, apresenta estados carregando/vazio/erro/com dados, filtro Dia/Semana/Mês do período corrente, resumo, agrupamento por atividade e lista de sessões; aciona a exportação.
- **Configurações:** intervalo dos blocos, pasta do CSV, status das permissões, ação de reabrir boas-vindas e estados de erro de escrita.
- **Diálogos:** edição do nome da atividade (na Início) e confirmação de substituição de arquivo no conflito de pasta.

A apresentação conversa com casos de uso e observa o estado do serviço de sessão por estado persistido localmente; não acessa diretamente o sistema de arquivos nem as APIs de uso do Android.

### 2. Casos de uso e domínio

- **Iniciar sessão:** valida a permissão de Acesso ao uso, captura a configuração vigente (pacote-alvo, nome do app, nome da atividade, intervalo), registra o início, inicia o serviço de sessão e solicita a abertura normal do app-alvo.
- **Encerrar sessão:** recebe o evento de saída ou bloqueio de tela, calcula fim e duração em segundos, encerra o serviço, grava a sessão e publica a notificação final ou de falha.
- **Editar nome da atividade:** valida texto de linha única (até 40 caracteres após `trim`, vazio permitido), salva a preferência e atualiza a exibição; sessões já gravadas não mudam.
- **Ler histórico:** carrega e interpreta o CSV, filtra o período corrente no fuso local e agrega totais.
- **Exportar:** disponibiliza o CSV atual para a folha de compartilhamento do Android.
- **Configurar:** valida o intervalo (5–120, passos de 5 e entrada direta), salva preferências e coordena a troca de pasta com cópia e confirmação de conflito.
- **Repetir pendências:** tenta regravar sessões pendentes ao abrir o app, ao tocar em “Tentar novamente” nas Configurações e ao iniciar a próxima sessão.

### 3. Serviço de sessão em primeiro plano

- **Ciclo de vida:** inicia em primeiro plano antes de abrir o app-alvo; mantém o monitoramento enquanto a sessão está ativa e para ao encerrar. Persiste um checkpoint da sessão ativa (início, pacote-alvo, nomes e intervalo) para sobreviver à recriação do processo; ao retomar, verifica se o app-alvo ainda está em primeiro plano e encerra ou continua de forma coerente.
- **Tempo e notificações:** atualiza a notificação persistente “Sessão ativa · X min” ao menos a cada minuto (minutos inteiros arredondados para baixo); dispara a notificação inicial com vibração leve e som padrão; agenda os avisos “Bloco de N min concluído” nos múltiplos do intervalo; ao encerrar, remove a persistente e mostra “Sessão registrada: X min” ou “Sessão registrada: menos de 1 min”.
- **Monitoramento do app-alvo:** consulta eventos de uso (`UsageStatsManager`) em intervalos curtos para saber qual pacote está em primeiro plano. Quando o pacote-alvo deixa de estar em primeiro plano — tela inicial, outro app ou bloqueio de tela (também observado por evento de tela desligada) — encerra a sessão. A permissão é verificada no início e a cada ciclo; revogação durante a sessão encerra a sessão com o último instante válido e informa o usuário.
- **Canais de notificação:** canal silencioso de baixa importância para a notificação persistente; canal de eventos com som padrão do sistema e vibração leve configurada para a notificação inicial. O app não cria sons próprios.
- **Abertura do app-alvo:** usa a intent de lançamento normal do pacote configurado (`ReadEra` no MVP), sem forçar nova tarefa/instância; o nome exibido do app é obtido do `PackageManager` em tempo de execução. Se o app-alvo não estiver instalado ou não abrir, a sessão é cancelada sem registro e o usuário é avisado.

### 4. Repositório de sessões em CSV

- **Fonte de verdade:** um único arquivo `sessoes.csv` na pasta escolhida pelo seletor do Android (URI de árvore com permissão persistente) ou no armazenamento interno do app quando não houver pasta escolhida.
- **Formato:** cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`; UTF-8; timestamps ISO 8601 com fuso local; duração inteira em segundos; escape RFC 4180 para vírgula, aspas e quebra de linha. `aplicativo` guarda sempre o nome do app; `atividade` guarda o nome personalizado ou fica vazia.
- **Escrita:** cada sessão encerrada é acrescentada como uma nova linha; a escrita é serializada para evitar concorrência entre encerramento de sessão e retentativa de pendências. O cabeçalho é criado ao criar o arquivo.
- **Leitura:** o histórico carrega o arquivo atual ao entrar/retomar a tela, tolera arquivo vazio com cabeçalho e sinaliza erro de leitura com as ações “Tentar novamente” e “Abrir Configurações”. Linhas inválidas são ignoradas com aviso não bloqueante, sem derrubar a tela.
- **Troca de pasta:** ao escolher uma pasta, se já existir `sessoes.csv` no destino, mostra diálogo com “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o existente, sem mesclar). A cópia lê o arquivo atual, grava no destino e só então atualiza a URI persistida; falha mantém a configuração anterior e aparece como erro inline.
- **Falha de escrita:** a sessão encerrada é gravada primeiro em uma fila interna de pendências (arquivo no armazenamento interno do app), o usuário recebe a notificação “Não foi possível registrar a sessão” e as Configurações exibem o erro inline com “Tentar novamente” e “Escolher outra pasta”. Cada pendência é removida da fila somente após a gravação confirmada no CSV.
- **Exportação:** copia o CSV atual para um arquivo temporário no cache do app e o compartilha via `FileProvider` com permissão temporária de leitura, garantindo que a folha de compartilhamento funcione tanto para o arquivo interno quanto para a pasta SAF.

### 5. Preferências e estado local

- **Preferências:** pacote-alvo (ReadEra no MVP, sem UI de gerenciamento), nome da atividade (opcional), intervalo dos blocos (padrão 15), URI da pasta do CSV (opcional) e status de boas-vindas.
- **Checkpoint da sessão ativa:** pacote-alvo, nome do app, nome da atividade, início e intervalo, para recuperação pelo serviço.
- **Fila de pendências:** sessões completas ainda não gravadas no CSV.
- **Privacidade:** não são armazenados conteúdo de leitura, páginas, títulos de livros, contatos ou identificadores de dispositivo. Nomes de app e de atividade são os únicos textos livres; logs de diagnóstico não devem imprimir linhas do CSV nem nomes de atividade em produção.

### 6. Integrações Android

- **Acesso ao uso:** `AppOpsManager`/`UsageStatsManager` para verificar a permissão especial e `UsageEvents` para detectar o pacote em primeiro plano. Sem a permissão, a Início bloqueia o início da sessão e mostra o atalho de concessão.
- **Notificações:** permissão `POST_NOTIFICATIONS` no Android 16; negada, a sessão continua sem os avisos e a Início mostra o aviso não dispensável com ação “Ativar”. O serviço em primeiro plano continua obrigatório.
- **Notificação persistente:** obrigatória para o serviço em primeiro plano; sem botões nesta versão.
- **SAF:** `ACTION_OPEN_DOCUMENT_TREE` para escolher a pasta, com permissão persistente de leitura/escrita; toda manipulação usa `ContentResolver`/documentos, sem permissões amplas de armazenamento.
- **Tela desligada:** evento do sistema que encerra a sessão imediatamente.
- **Compartilhamento:** `Intent.ACTION_SEND` com `FileProvider` e permissão temporária de leitura; a folha de compartilhamento é do sistema Android.

## Modelo de dados

### Sessão (linha do CSV)

| Campo | Tipo | Regra |
|---|---|---|
| `aplicativo` | texto | Nome do app obtido em tempo de execução; nunca vazio |
| `atividade` | texto | Nome personalizado (até 40 caracteres após trim) ou vazio |
| `inicio` | texto ISO 8601 | Data/hora local com fuso do início da sessão |
| `fim` | texto ISO 8601 | Data/hora local com fuso do encerramento |
| `duracao_segundos` | inteiro | Diferença entre fim e início em segundos, arredondada para baixo, maior ou igual a zero |

O nome exibido é `atividade` quando não vazio; caso contrário, `aplicativo`. O histórico agrupa por `(aplicativo, atividade)` gravados em cada linha e exibe o nome exibido como título e `aplicativo` como secundário quando houver nome personalizado.

### Preferências e estado

| Dado | Armazenamento | Observação |
|---|---|---|
| Intervalo dos blocos | chaves e valores local | Inteiro 5–120, padrão 15 |
| Nome da atividade | chaves e valores local | Texto opcional, linha única, até 40 caracteres |
| Pasta do CSV | chaves e valores local | URI SAF persistida ou nulo para armazenamento interno |
| Pacote-alvo | configuração do app | ReadEra no MVP; nome do app vem do sistema |
| Sessão ativa | checkpoint local | Recuperação pelo serviço em primeiro plano |
| Pendências de gravação | arquivo interno | Sessões que falharam ao escrever no CSV |

## Fluxos de dados

1. **Primeira abertura:** o app verifica permissões; a tela de boas-vindas encaminha para Acesso ao uso e notificações; com Acesso ao uso concedido, “Começar” leva à Início; aberta por Configurações, “Concluir” volta para Configurações.
2. **Iniciar sessão:** toque no cartão → valida Acesso ao uso → captura configuração e salva checkpoint → inicia serviço em primeiro plano e exibe notificação inicial e persistente → abre o app-alvo normalmente. A sessão começa no instante do toque/registro do início, antes da abertura do app-alvo.
3. **Durante a sessão:** o serviço atualiza o tempo decorrido na notificação persistente, agenda avisos nos múltiplos do intervalo e monitora o pacote em primeiro plano e a tela; o Retome não tem tela própria durante a sessão.
4. **Encerramento:** ao sair do app-alvo ou bloquear a tela, o serviço calcula fim e duração, tenta acrescentar a linha ao CSV, remove a notificação persistente e publica a notificação final; se a escrita falhar, enfileira a sessão, publica a notificação de falha e registra o erro em Configurações.
5. **Histórico:** ao abrir/retomar, lê o CSV atual, mostra carregando e então vazio/dados/erro; o filtro Dia/Semana/Mês ocorre em memória sobre os dados lidos; “Exportar” copia o CSV para o cache e abre o compartilhamento.
6. **Configurações:** alterações de intervalo são validadas e salvas ao sair do campo; troca de pasta usa seletor do sistema, trata conflito e cópia; permissões são relidas ao retomar o app; “Entender as permissões” abre a tela de boas-vindas.
7. **Pendências:** ao abrir o app, ao tocar “Tentar novamente” ou ao iniciar nova sessão, o repositório tenta gravar as sessões pendentes em ordem e remove cada uma após sucesso.

## Tratamento de dados sensíveis e privacidade

- Coleta apenas aplicativo, nome da atividade, início, fim e duração; não acessa conteúdo de apps, arquivos de livros, páginas, histórico de navegação ou tela.
- Não usa internet, telemetria, analytics, login ou serviços de terceiros; não declara permissão de internet se não houver necessidade.
- Armazena dados localmente no aparelho e no CSV escolhido pelo usuário; o arquivo de registros `sessoes.csv` não é versionado no repositório e fixtures de teste devem ser sintéticas.
- Permissões mínimas: Acesso ao uso e notificações; armazenamento apenas via SAF com permissão persistente do usuário; sem serviço de acessibilidade.
- Compartilhamento apenas sob ação explícita do usuário, com permissão temporária de leitura pelo `FileProvider`.
- Logs e relatórios não devem conter nomes de atividade reais nem linhas reais do CSV.

## Decisões de simplicidade e riscos

- **Simplicidade:** um único módulo, CSV como banco de dados, preferências simples, sem injeção de dependências pesada ou camadas cerimoniais; a fila de pendências cobre a confiabilidade necessária sem introduzir banco relacional.
- **Riscos e mitigações:**
  - Otimizações de bateria do Samsung podem atrasar o serviço ou notificações; usar serviço em primeiro plano, testar no aparelho real e validar atrasos/doze.
  - A detecção de primeiro plano via `UsageEvents` pode variar por fabricante; validar no aparelho e ajustar a consulta mantendo o requisito de encerrar ao sair/bloquear tela.
  - A permissão de Acesso ao uso pode ser revogada durante a sessão; verificar a cada ciclo e encerrar/informar.
  - O arquivo CSV pode ser editado externamente ou a pasta pode perder permissão; tratar leitura/escrita com erro visível, sem corromper o arquivo, e manter a fila de pendências.
  - Processo do app/serviço pode ser encerrado pelo sistema; usar checkpoint e serviço em primeiro plano com recuperação coerente, validando no aparelho.
  - `POST_NOTIFICATIONS` negada não impede a sessão, mas pode ocultar notificações; o serviço em primeiro plano continua e o app orienta a ativação.
