# Especificação — Retome

Versão: 1.2 — 2026-12-22

## Problema

O hábito de abrir o celular e redes sociais (YouTube, Reddit, Instagram) ocupa blocos de 15 a 20 minutos, enquanto a leitura no ReadEra não tem um gatilho claro de início e fim. As macros atuais no MacroDroid resolvem parte disso, mas o aplicativo passou a exigir assinatura e limita a evolução do fluxo.

## Objetivo

Criar um aplicativo Android pessoal que substitua o hábito inconsciente de abrir redes sociais por passatempos conscientes pré-selecionados, começando pelo ReadEra, com início em no máximo dois toques, sessões de blocos de tempo ajustáveis, registro automático do tempo em CSV e visualização do histórico.

## Usuários e personas

Usuário único: Erick, no seu aparelho Samsung com Android 16. O app é pessoal, sem cadastro, login ou compartilhamento entre usuários.

## Critérios de sucesso mensuráveis

- Iniciar uma sessão no passatempo configurado (ReadEra) em no máximo dois toques a partir da tela inicial do Android (abrir o Retome e tocar no cartão do passatempo).
- Registrar 100% das sessões encerradas pelo app como uma linha válida no CSV, em condições normais de uso.
- Exibir a notificação final em até 5 segundos após o passatempo deixar de estar em primeiro plano.
- Manter o histórico coerente com o CSV: totais por dia, semana, mês e por atividade iguais à soma das sessões do arquivo.
- Exportar o mesmo CSV usado no armazenamento pelo compartilhamento do Android.
- Não registrar sessões com menos de 1 minuto e recuperar sessões interrompidas por desligamento até o último minuto completo salvo.
- Nunca bloquear o início de novas sessões por causa de sessões pendentes de gravação.

## Requisitos funcionais

- **RF-01 — Início em dois toques:** ao abrir o Retome, a tela inicial exibe o passatempo disponível em destaque, com o nome exibido (nome da atividade, se definido; caso contrário, nome do app), acesso a Histórico e Configurações e um ícone de lápis para editar o nome da atividade. Um toque no cartão do passatempo abre o app associado e inicia a sessão, sem confirmação; o lápis é um alvo separado e não inicia a sessão.
- **RF-02 — Abertura normal do app associado:** abrir o app associado (ReadEra no MVP) normalmente, retomando o estado anterior, sem forçar nova instância ou nova tarefa. O nome do app é obtido do Android em tempo de execução e não é fixado no código; a escolha de outros apps fica fora desta versão.
- **RF-03 — Sessão ativa e notificação persistente:** ao iniciar, registrar o horário de início, ativar o monitoramento da sessão e exibir uma notificação persistente “Sessão ativa · X min”, com X em minutos inteiros arredondados para baixo (0 min no primeiro minuto) e atualizada ao menos a cada minuto, sem botões de ação nesta versão.
- **RF-04 — Notificação inicial:** exibir a notificação “Sessão iniciada” com som padrão do sistema e vibração leve.
- **RF-05 — Avisos de bloco:** a cada bloco de N minutos concluídos (N configurável, padrão 15), exibir a notificação “Bloco de N min concluído” com som padrão do sistema, repetindo a cada bloco (N, 2N, 3N…) até a sessão encerrar. N é um inteiro entre 5 e 120 minutos, e a alteração vale para sessões iniciadas depois de salvar a configuração.
- **RF-06 — Encerramento automático e registro:** detectar quando o app associado deixa de estar em primeiro plano (voltar à tela inicial, abrir outro app ou bloquear a tela), encerrar a sessão e calcular a duração real. Se a duração for maior ou igual a 1 minuto (60 segundos), acrescentar uma linha ao CSV; se for menor que 1 minuto, descartar a sessão sem registro no CSV e sem notificação final.
- **RF-07 — Notificação final:** ao encerrar uma sessão com 1 minuto ou mais, remover a notificação persistente e exibir “Sessão registrada: X min” com som padrão do sistema; usar minutos inteiros arredondados para baixo. Sessões com menos de 1 minuto são descartadas e não geram notificação final.
- **RF-08 — Armazenamento em CSV com caminho configurável:** usar um único arquivo `sessoes.csv` como armazenamento das sessões. O usuário escolhe a pasta pelo seletor de pastas do Android; sem escolha, usar um arquivo no armazenamento interno do app. O CSV segue o formato internacional: codificação UTF-8, separador vírgula, cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`, escape RFC 4180 para vírgulas, aspas ou quebras de linha, duração inteira em segundos e timestamps em ISO 8601 UTC com milissegundos (`YYYY-MM-DDTHH:MM:SS.sssZ`). A coluna `aplicativo` guarda sempre o nome do app obtido em tempo de execução; a coluna `atividade` guarda o nome personalizado quando existir e fica vazia quando não houver. O campo `inicio` é o identificador natural do registro: é único porque só existe uma sessão ativa por vez, é imutável e não há coluna `id` adicional; em uma futura mesclagem de arquivos, registros com o mesmo `inicio` serão tratados como o mesmo registro. Ao trocar a pasta, copiar o arquivo atual para a nova pasta; se já existir `sessoes.csv` no destino, exibir diálogo com “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o existente), sem mesclar arquivos. Ao ler o CSV, linhas com `duracao_segundos` menor que 60 são ignoradas.
- **RF-09 — Exportação do CSV:** o botão “Exportar” na tela de histórico compartilha o arquivo `sessoes.csv` atual pela folha de compartilhamento do Android e fica habilitado apenas quando há dados carregados.
- **RF-10 — Histórico de tempo gasto:** exibir resumo do período corrente (hoje, semana atual de segunda a domingo e mês atual), com tempo total e quantidade de sessões; seção “Por atividade” agrupada pelos nomes de aplicativo e atividade registrados em cada sessão; lista de sessões agrupada por dia com horário de início, nome exibido e duração. Não há navegação para períodos passados nem gráficos nesta versão. Incluir estados vazio, carregando e erro de leitura do CSV.
- **RF-11 — Configurações:** permitir alterar o intervalo dos blocos (inteiro de 5 a 120, com botões − e + em passos de 5 e entrada direta de valor; validação inline; aplicado ao sair do campo, sem botão “Salvar”) e a pasta do CSV; mostrar o status das permissões de Acesso ao uso e de notificações com ações para gerenciá-las ou concedê-las; oferecer o acesso “Entender as permissões” à tela de boas-vindas.
- **RF-12 — Permissões e boas-vindas:** exibir uma tela de boas-vindas na primeira abertura e reabri-la por “Entender as permissões” em Configurações, explicando as permissões de Acesso ao uso e de notificações e encaminhando às telas do sistema. A permissão de Acesso ao uso é obrigatória: sem ela, o cartão da Início fica bloqueado, nenhuma sessão inicia e o app mostra aviso e atalho para conceder. A permissão de notificações é recomendada, mas não bloqueia a sessão; se negada, exibir aviso não dispensável na Início com ação “Ativar” e manter os avisos em Configurações. Atualizar os status ao retomar o app.
- **RF-13 — Sessão única:** permitir apenas uma sessão ativa por vez.
- **RF-14 — Nome da atividade:** o lápis no cartão da Início abre um diálogo modal com o app associado somente leitura e um campo de linha única para o nome da atividade. O texto é livre, tem até 40 caracteres após remover espaços das pontas, sem bloqueio de duplicidade; campo vazio remove a personalização e volta a exibir o nome do app. “Salvar” atualiza a exibição atual e as sessões seguintes; “Cancelar” ou voltar não altera. Sessões já registradas no CSV mantêm os nomes gravados.
- **RF-15 — Falha de escrita do CSV:** se a gravação de uma sessão com 1 minuto ou mais falhar, manter a sessão completa (início, fim e duração) em um registro interno isolado no armazenamento do app, exibir a notificação “Não foi possível registrar a sessão” com som padrão do sistema e mostrar o erro inline em Configurações com a quantidade de sessões pendentes, “Tentar novamente” e “Escolher outra pasta”. A pendência nunca deve bloquear o início de novas sessões nem exibir popups intrusivos; o app tenta regravar automaticamente ao abrir o Retome, ao iniciar uma nova sessão e ao tocar em “Tentar novamente”. O CSV é somente acrescentado (append-only) e nunca é reordenado: antes de gravar a sessão atual, o app processa as pendências válidas em ordem de `inicio`; se alguma pendência válida anterior não puder ser gravada, a sessão atual também fica pendente. Um registro interno inválido é isolado e não impede os demais; cada pendência é removida somente após a gravação confirmada no CSV.

- **RF-16 — Checkpoint por minuto e recuperação:** durante a sessão ativa, a cada minuto completo (na mesma rotina de atualização da notificação persistente), salvar no armazenamento interno do app um checkpoint individual da sessão com `inicio`, último minuto completo e duração acumulada, sem gravar no CSV; cada checkpoint fica em um registro próprio, de modo que um erro em um registro não afeta os demais. Se o aparelho desligar, o processo for encerrado ou a sessão não for finalizada normalmente, ao abrir o Retome ou recuperar o serviço encerrar a sessão usando o último checkpoint como `fim` e registrar a duração em múltiplos de 60 segundos, se ela for maior ou igual a 1 minuto; se o último checkpoint tiver menos de 1 minuto, descartar sem registro. Remover o checkpoint após o encerramento normal, recuperação ou descarte.

## Requisitos não funcionais

- **RNF-01 — Plataforma:** aplicativo nativo para Android, alvo Android 16 no aparelho Samsung do usuário; interface em português do Brasil; uso pessoal em um único aparelho.
- **RNF-02 — Privacidade e dados:** registrar apenas metadados de atividade (aplicativo, nome da atividade, início, fim e duração); não ler nem armazenar conteúdo de livros, páginas ou do app associado; não enviar telemetria; os registros de atividade não devem ser commitados no repositório.
- **RNF-03 — Offline e local:** funcionar sem internet, sem backend, sem login e sem contas; os dados ficam no aparelho e no arquivo CSV escolhido.
- **RNF-04 — Desempenho e bateria:** abrir o app associado em até 2 segundos após o toque no passatempo e manter baixo o consumo de bateria durante o monitoramento da sessão.
- **RNF-05 — Confiabilidade dos dados:** acrescentar registros ao CSV sem corromper o arquivo; falha de escrita deve ser informada ao usuário e não descartar silenciosamente a sessão, conforme RF-15.
- **RNF-06 — Permissões mínimas:** usar apenas as permissões necessárias (Acesso ao uso e notificações), sem serviço de acessibilidade e sem armazenar segredos.
- **RNF-07 — Acessibilidade:** respeitar as diretrizes do Android para tamanhos de alvos de toque, contraste e legibilidade, conforme tokens e regras em `docs/02-interfaces.md`.
- **RNF-08 — Simplicidade e manutenibilidade:** manter a solução local e simples, com quality gates definidos na Fase 5.

## Restrições

- Plataforma Android 16, aparelho Samsung do usuário; outras plataformas e aparelhos fora de escopo.
- Depende das permissões de Acesso ao uso e de notificações e exige uma notificação persistente durante a sessão.
- Custo recorrente zero, sem serviços pagos; prazo não definido nesta fase.
- LGPD e privacidade: apenas dados de atividade do próprio usuário; nenhum dado sensível será tratado.
- Nome do projeto: Retome.

## Premissas

- O MVP terá somente um passatempo configurado, o ReadEra, com o nome do app obtido em tempo de execução e estrutura preparada para outros aplicativos no futuro; o gerenciamento de múltiplos passatempos fica fora das telas desta versão.
- O app começará com histórico vazio, sem importar dados do MacroDroid.
- O intervalo dos blocos será configurável entre 5 e 120 minutos, com padrão 15.
- A sessão encerra quando o app associado deixa de estar em primeiro plano, inclusive com bloqueio de tela.
- Os sons serão os padrões do sistema; somente a notificação inicial terá vibração leve.
- O histórico exibirá apenas o período corrente (hoje, semana atual e mês atual).
- O app não bloqueará nem limitará outras redes sociais; apenas reduz a fricção para os passatempos escolhidos.

## Riscos

- Otimizações de bateria do Android/Samsung podem interromper o serviço ou atrasar notificações; mitigar com serviço em primeiro plano e testar no aparelho real.
- A permissão de Acesso ao uso pode ser negada ou revogada, impedindo o encerramento automático; o app deve mostrar o status claramente.
- O comportamento de detecção de saída do app associado pode diferir do gatilho do MacroDroid; validar no aparelho real.
- Acesso à pasta escolhida pode ser revogado ou o arquivo pode ser editado externamente; tratar erros de leitura e escrita sem bloquear novas sessões.
- Mudanças manuais no relógio do aparelho podem afetar a ordem de `inicio` e `fim`; o app usa o relógio do sistema e valida a duração.
- Sons e vibração dependem das configurações do sistema e do modo Não perturbe; validar no aparelho.
- Nomes de atividade com vírgulas, aspas ou caracteres especiais exigem escape correto no CSV; validar leitura e escrita.

## Fora de escopo

- Bloqueio, limite ou controle de tempo de redes sociais.
- Outros passatempos, como leitor de mangás e leitura de páginas na internet (ver `docs/ideias.md`).
- Gerenciamento de múltiplos passatempos (adicionar/remover itens, escolher apps, seletor de apps) (ver `docs/ideias.md`).
- Ações de pausar, retomar ou finalizar na notificação persistente e tela própria de sessão ativa (ver `docs/ideias.md`).
- Importação do histórico do MacroDroid (ver `docs/ideias.md`).
- Mesclagem de arquivos `sessoes.csv` no conflito de pasta (ver `docs/ideias.md`).
- Gráficos, metas, recompensas, sequências de dias e navegação por períodos passados (ver `docs/ideias.md`).
- iOS, web, desktop, multiusuário, sincronização em nuvem, login e backend.
- Logo com o nome “Retome” e formatos de ícone para outras plataformas (ver `docs/ideias.md`).

## Dúvidas em aberto

- Nenhuma no momento; decisões visuais estão consolidadas em `docs/02-interfaces.md`.
