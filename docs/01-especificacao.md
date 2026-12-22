# Especificação — Retome

Versão: 1.0 — 2026-12-22

## Problema

O hábito de abrir o celular e redes sociais (YouTube, Reddit, Instagram) ocupa blocos de 15 a 20 minutos, enquanto a leitura no ReadEra não tem um gatilho claro de início e fim. As macros atuais no MacroDroid resolvem parte disso, mas o aplicativo passou a exigir assinatura e limita a evolução do fluxo.

## Objetivo

Criar um aplicativo Android pessoal que substitua o hábito inconsciente de abrir redes sociais por passatempos conscientes pré-selecionados, começando pelo ReadEra, com início em no máximo dois toques, sessões de blocos de tempo ajustáveis, registro automático do tempo em CSV e visualização do histórico.

## Usuários e personas

Usuário único: Erick, no seu aparelho Samsung com Android 16. O app é pessoal, sem cadastro, login ou compartilhamento entre usuários.

## Critérios de sucesso mensuráveis

- Iniciar uma sessão no ReadEra em no máximo dois toques a partir da tela inicial do Android (abrir o Retome e tocar no passatempo).
- Registrar 100% das sessões encerradas pelo app como uma linha válida no CSV, em condições normais de uso.
- Exibir a notificação final em até 5 segundos após o ReadEra deixar de estar em primeiro plano.
- Manter o histórico coerente com o CSV: totais por dia, semana, mês e por atividade iguais à soma das sessões do arquivo.
- Exportar o mesmo CSV usado no armazenamento pelo compartilhamento do Android.

## Requisitos funcionais

- **RF-01 — Início em dois toques:** ao abrir o Retome, a tela inicial exibe o passatempo disponível (ReadEra) em destaque, com acesso separado a Histórico e Configurações. Um toque no passatempo abre o ReadEra e inicia a sessão, sem confirmação.
- **RF-02 — Abertura normal do ReadEra:** abrir o ReadEra normalmente, retomando o estado anterior do aplicativo, sem forçar nova instância ou nova tarefa.
- **RF-03 — Sessão ativa e notificação persistente:** ao iniciar, registrar o horário de início, ativar o monitoramento da sessão e exibir uma notificação persistente com o tempo decorrido, sem botões de ação nesta versão.
- **RF-04 — Notificação inicial:** exibir a notificação “Sessão de leitura iniciada” com som padrão do sistema e vibração leve.
- **RF-05 — Avisos de bloco:** a cada bloco de N minutos concluídos (N configurável, padrão 15), exibir uma notificação com som padrão do sistema, repetindo a cada bloco (N, 2N, 3N…) até a sessão encerrar. Na primeira versão N é um inteiro entre 5 e 120 minutos, e a alteração vale para sessões iniciadas depois de salvar a configuração.
- **RF-06 — Encerramento automático e registro:** detectar quando o ReadEra deixa de estar em primeiro plano (voltar à tela inicial, abrir outro app ou bloquear a tela), encerrar a sessão, calcular a duração real e acrescentar uma linha ao CSV. Registrar sessões de qualquer duração, inclusive menores que o bloco configurado.
- **RF-07 — Notificação final:** ao encerrar, remover a notificação persistente e exibir “Leitura registrada: X min no ReadEra” com som padrão do sistema; usar minutos inteiros arredondados para baixo e mostrar “menos de 1 min” quando a duração for menor que 1 minuto.
- **RF-08 — Armazenamento em CSV com caminho configurável:** usar um único arquivo `sessoes.csv` como armazenamento das sessões. O usuário escolhe a pasta pelo seletor de pastas do Android; sem escolha, usar um arquivo no armazenamento interno do app. O CSV deve ter cabeçalho `atividade,inicio,fim,duracao_segundos`, codificação UTF-8, timestamps ISO 8601 com fuso local e duração em segundos. Ao trocar a pasta, copiar o arquivo atual para a nova pasta; se já existir `sessoes.csv` nela, pedir para manter o existente ou substituí-lo pelo atual.
- **RF-09 — Exportação do CSV:** o botão “Exportar” na tela de histórico compartilha o arquivo `sessoes.csv` atual pela folha de compartilhamento do Android.
- **RF-10 — Histórico de tempo gasto:** exibir resumo por dia, semana e mês, total por atividade e a lista de sessões registradas, calculados a partir do CSV atual.
- **RF-11 — Configurações:** permitir alterar o intervalo dos blocos e a pasta do CSV, além de mostrar o status da permissão de Acesso ao uso com atalho para concedê-la e o status da permissão de notificações.
- **RF-12 — Permissões:** explicar e solicitar a permissão de Acesso ao uso antes de iniciar sessões; se não for concedida, avisar que o encerramento automático não funcionará e não iniciar a sessão enquanto ela não estiver concedida. Solicitar também a permissão de notificações quando necessário.
- **RF-13 — Sessão única:** permitir apenas uma sessão ativa por vez.

## Requisitos não funcionais

- **RNF-01 — Plataforma:** aplicativo nativo para Android, alvo Android 16 no aparelho Samsung do usuário; interface em português do Brasil; uso pessoal em um único aparelho.
- **RNF-02 — Privacidade e dados:** registrar apenas metadados de atividade (atividade, início, fim e duração); não ler nem armazenar conteúdo de livros, páginas ou do ReadEra; não enviar telemetria; os registros de atividade não devem ser commitados no repositório.
- **RNF-03 — Offline e local:** funcionar sem internet, sem backend, sem login e sem contas; os dados ficam no aparelho e no arquivo CSV escolhido.
- **RNF-04 — Desempenho e bateria:** abrir o ReadEra em até 2 segundos após o toque no passatempo e manter baixo o consumo de bateria durante o monitoramento da sessão.
- **RNF-05 — Confiabilidade dos dados:** acrescentar registros ao CSV sem corromper o arquivo; falha de escrita deve ser informada ao usuário e não descartar silenciosamente a sessão.
- **RNF-06 — Permissões mínimas:** usar apenas as permissões necessárias (Acesso ao uso e notificações), sem serviço de acessibilidade e sem armazenar segredos.
- **RNF-07 — Acessibilidade:** respeitar as diretrizes do Android para tamanho de alvos de toque, contraste e legibilidade; o tema e os tokens visuais serão definidos na Fase 2.
- **RNF-08 — Simplicidade e manutenibilidade:** manter a solução local e simples, com quality gates definidos na Fase 5.

## Restrições

- Plataforma Android 16, aparelho Samsung do usuário; outras plataformas e aparelhos fora de escopo.
- Depende das permissões de Acesso ao uso e de notificações e exige uma notificação persistente durante a sessão.
- Custo recorrente zero, sem serviços pagos; prazo não definido nesta fase.
- LGPD e privacidade: apenas dados de atividade do próprio usuário; nenhum dado sensível será tratado.
- Nome do projeto: Retome.

## Premissas

- O MVP terá somente o ReadEra como passatempo, com a estrutura preparada para outros aplicativos no futuro.
- O app começará com histórico vazio, sem importar dados do MacroDroid.
- O intervalo dos blocos será configurável entre 5 e 120 minutos, com padrão 15.
- A sessão encerra quando o ReadEra deixa de estar em primeiro plano, inclusive com bloqueio de tela.
- Os sons serão os padrões do sistema; somente a notificação inicial terá vibração leve.
- O app não bloqueará nem limitará outras redes sociais; apenas reduz a fricção para os passatempos escolhidos.

## Riscos

- Otimizações de bateria do Android/Samsung podem interromper o serviço ou atrasar notificações; mitigar com serviço em primeiro plano e testar no aparelho real.
- A permissão de Acesso ao uso pode ser negada ou revogada, impedindo o encerramento automático; o app deve mostrar o status claramente.
- O comportamento de detecção de saída do ReadEra pode diferir do gatilho do MacroDroid; validar no aparelho real.
- Acesso à pasta escolhida pode ser revogado ou o arquivo pode ser editado externamente; tratar erros de leitura e escrita.
- Sons e vibração dependem das configurações do sistema e do modo Não perturbe; validar no aparelho.

## Fora de escopo

- Bloqueio, limite ou controle de tempo de redes sociais.
- Outros passatempos, como leitor de mangás e leitura de páginas na internet (ver `docs/ideias.md`).
- Botões de pausar, retomar ou finalizar manualmente na notificação persistente (ver `docs/ideias.md`).
- Importação do histórico do MacroDroid (ver `docs/ideias.md`).
- iOS, web, desktop, multiusuário, sincronização em nuvem, login e backend.
- Metas, recompensas, sequências de dias e lembretes fora dos blocos da sessão.

## Dúvidas em aberto

- Nenhuma no momento; decisões visuais ficam para a Fase 2.
