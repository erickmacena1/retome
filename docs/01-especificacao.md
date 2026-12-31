# Especificação — Retome

Versão: 1.4 — 2026-12-31

## Problema

O hábito de abrir o celular e redes sociais (YouTube, Reddit, Instagram) ocupa blocos de 15 a 20 minutos, enquanto a leitura no ReadEra não tem um gatilho claro de início e fim. As macros atuais no MacroDroid resolvem parte disso, mas o aplicativo passou a exigir assinatura e limita a evolução do fluxo.

## Objetivo

Criar um aplicativo Android pessoal que substitua o hábito inconsciente de abrir redes sociais por passatempos conscientes configurados pelo usuário (app de destino e, opcionalmente, um arquivo de leitura vinculado), com início em no máximo dois toques, sessões de blocos de tempo ajustáveis, registro automático do tempo em CSV e visualização do histórico. O ReadEra é apenas um app de teste da versão inicial, não um aplicativo padrão do produto.

## Usuários e personas

Usuário único: Erick, no seu aparelho Samsung com Android 16. O app é pessoal, sem cadastro, login ou compartilhamento entre usuários.

## Critérios de sucesso mensuráveis

- Iniciar uma sessão em qualquer passatempo configurado em no máximo dois toques a partir da tela inicial do Android (abrir o Retome e tocar no item da lista).
- Gerenciar passatempos na própria lista: adicionar, editar e remover, incluindo o mesmo app com vários passatempos e arquivo vinculado opcional.
- Registrar 100% das sessões encerradas pelo app como uma linha válida no CSV, em condições normais de uso.
- Exibir a notificação final em até 5 segundos após o passatempo deixar de estar em primeiro plano.
- Manter o histórico coerente com o CSV: totais por dia, semana, mês e por passatempo iguais à soma das sessões do arquivo.
- Exportar o mesmo CSV usado no armazenamento pelo compartilhamento do Android.
- Não registrar sessões com menos de 1 minuto e recuperar sessões interrompidas por desligamento até o último minuto completo salvo.
- Nunca bloquear o início de novas sessões por causa de sessões pendentes de gravação.

## Requisitos funcionais

- **RF-01 — Início em dois toques e lista de passatempos (alteração):** ao abrir o Retome, a tela inicial exibe a lista de passatempos configurados, cada um com ícone do app de destino e nome exibido (nome personalizado, se definido; caso contrário, nome do app), além de acesso a Histórico e Configurações e caminho claro para adicionar, editar e remover. Um toque no item executa o passatempo e inicia a sessão, sem confirmação; sem Acesso ao uso, nenhum item inicia sessão e o aviso/atalho de concessão é exibido. Sem passatempos configurados, exibir estado vazio com orientação e ação para adicionar. Editar e remover são ações separadas e não iniciam sessão. O toque longo em um cartão da Início abre a edição daquele passatempo sem iniciar sessão, inclusive quando ele está indisponível ou bloqueado.
- **RF-02 — Abertura normal do app de destino (alteração):** abrir o app de destino normalmente, retomando o estado anterior, sem forçar nova instância ou nova tarefa. Sem arquivo vinculado, usar a intent normal de lançamento do pacote (`getLaunchIntentForPackage`). O nome do app é obtido do Android em tempo de execução e não é fixado no código; o app de destino é escolhido pelo usuário entre os apps lançáveis instalados. App desinstalado, desativado ou sem intent de lançamento não abre sessão e informa o erro.
- **RF-03 — Sessão ativa e notificação persistente:** ao iniciar, registrar o horário de início, ativar o monitoramento da sessão e exibir uma notificação persistente “Sessão ativa · X min”, com X em minutos inteiros arredondados para baixo (0 min no primeiro minuto) e atualizada ao menos a cada minuto, sem botões de ação nesta versão.
- **RF-04 — Notificação inicial:** exibir a notificação “Sessão iniciada” com som padrão do sistema e vibração leve.
- **RF-05 — Avisos de bloco:** a cada bloco de N minutos concluídos (N configurável, padrão 15), exibir a notificação “Bloco de N min concluído” com som padrão do sistema, repetindo a cada bloco (N, 2N, 3N…) até a sessão encerrar. N é um inteiro entre 5 e 120 minutos, e a alteração vale para sessões iniciadas depois de salvar a configuração.
- **RF-06 — Encerramento automático e registro:** detectar quando o app associado deixa de estar em primeiro plano (voltar à tela inicial, abrir outro app ou bloquear a tela), encerrar a sessão e calcular a duração real. Se a duração for maior ou igual a 1 minuto (60 segundos), acrescentar uma linha ao CSV; se for menor que 1 minuto, descartar a sessão sem registro no CSV e sem notificação final.
- **RF-07 — Notificação final:** ao encerrar uma sessão com 1 minuto ou mais, remover a notificação persistente e exibir “Sessão registrada: X min” com som padrão do sistema; usar minutos inteiros arredondados para baixo. Sessões com menos de 1 minuto são descartadas e não geram notificação final.
- **RF-08 — Armazenamento em CSV com caminho configurável:** usar um único arquivo `sessoes.csv` como armazenamento das sessões. O usuário escolhe a pasta pelo seletor de pastas do Android; sem escolha, usar um arquivo no armazenamento interno do app. O CSV segue o formato internacional: codificação UTF-8, separador vírgula, cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`, escape RFC 4180 para vírgulas, aspas ou quebras de linha, duração inteira em segundos e timestamps em ISO 8601 UTC com milissegundos (`YYYY-MM-DDTHH:MM:SS.sssZ`). A coluna `aplicativo` guarda sempre o nome do app obtido em tempo de execução; a coluna `atividade` mantém o nome histórico do schema e guarda o nome personalizado do passatempo quando existir, ficando vazia quando não houver. O campo `inicio` é o identificador natural do registro: é único porque só existe uma sessão ativa por vez, é imutável e não há coluna `id` adicional; em uma futura mesclagem de arquivos, registros com o mesmo `inicio` serão tratados como o mesmo registro. Ao trocar a pasta, copiar o arquivo atual para a nova pasta; se já existir `sessoes.csv` no destino, exibir diálogo com “Cancelar” (mantém a pasta atual) e “Substituir” (copia o arquivo atual sobre o existente), sem mesclar arquivos. Ao ler o CSV, linhas com `duracao_segundos` menor que 60 são ignoradas.
- **RF-09 — Exportação do CSV:** o botão “Exportar” na tela de histórico compartilha o arquivo `sessoes.csv` atual pela folha de compartilhamento do Android e fica habilitado apenas quando há dados carregados.
- **RF-10 — Histórico de tempo gasto:** exibir resumo do período corrente (hoje, semana atual de segunda a domingo e mês atual), com tempo total e quantidade de sessões; seção “Por passatempo” agrupada pelos nomes de aplicativo e passatempo registrados em cada sessão; lista de sessões agrupada por dia com horário de início, nome exibido e duração. Ao abrir a tela, o período inicial selecionado é Dia; Dia, Semana e Mês podem ser alternados. Não há navegação para períodos passados nem gráficos nesta versão. Incluir estados vazio, carregando e erro de leitura do CSV.
- **RF-11 — Configurações:** permitir alterar o intervalo dos blocos (inteiro de 5 a 120, com botões − e + em passos de 5 e entrada direta de valor; validação inline; aplicada ao sair do campo, sem botão “Salvar”) e a pasta do CSV; permitir escolher a aparência entre Sistema (padrão), Claro e Escuro, aplicada imediatamente e persistida; mostrar o status das permissões de Acesso ao uso e de notificações com ações para gerenciá-las ou concedê-las; oferecer o acesso “Entender as permissões” à tela de boas-vindas.
- **RF-12 — Permissões e boas-vindas:** exibir uma tela de boas-vindas na primeira abertura e reabri-la por “Entender as permissões” em Configurações, explicando as permissões de Acesso ao uso e de notificações e encaminhando às telas do sistema. A permissão de Acesso ao uso é obrigatória: sem ela, o cartão da Início fica bloqueado, nenhuma sessão inicia e o app mostra aviso e atalho para conceder. A permissão de notificações é recomendada, mas não bloqueia a sessão; se negada, exibir aviso não dispensável na Início com ação “Ativar” e manter os avisos em Configurações. Atualizar os status ao retomar o app.
- **RF-13 — Sessão única:** permitir apenas uma sessão ativa por vez.
- **RF-14 — Nome do passatempo (alteração):** o nome personalizado é editável no fluxo de adicionar/editar passatempo, em campo de linha única, texto livre, até 60 caracteres após remover espaços das pontas, sem bloqueio de duplicidade; campo vazio remove a personalização e volta a exibir o nome do app. Selecionar ou trocar o arquivo vinculado preenche o nome com o nome do arquivo sem a extensão final, mantendo-o editável; um nome digitado manualmente no formulário atual não é sobrescrito por essa seleção, e a origem do nome não é persistida — ao reabrir um passatempo e trocar o arquivo, o nome acompanha o novo arquivo. Desvincular o arquivo limpa o nome personalizado e volta ao nome do app. “Salvar” atualiza a exibição atual e as sessões seguintes; “Cancelar” ou voltar não altera. Sessões já registradas no CSV mantêm os nomes gravados.
- **RF-15 — Falha de escrita do CSV:** se a gravação de uma sessão com 1 minuto ou mais falhar, manter a sessão completa (início, fim e duração) em um registro interno isolado no armazenamento do app, exibir a notificação “Não foi possível registrar a sessão” com som padrão do sistema e mostrar o erro inline em Configurações com a quantidade de sessões pendentes, “Tentar novamente” e “Escolher outra pasta”. A pendência nunca deve bloquear o início de novas sessões nem exibir popups intrusivos; o app tenta regravar automaticamente ao abrir o Retome, ao iniciar uma nova sessão e ao tocar em “Tentar novamente”. O CSV é somente acrescentado (append-only) e nunca é reordenado: antes de gravar a sessão atual, o app processa as pendências válidas em ordem de `inicio`; se alguma pendência válida anterior não puder ser gravada, a sessão atual também fica pendente. Um registro interno inválido é isolado e não impede os demais; cada pendência é removida somente após a gravação confirmada no CSV.

- **RF-16 — Checkpoint por minuto e recuperação:** durante a sessão ativa, a cada minuto completo (na mesma rotina de atualização da notificação persistente), salvar no armazenamento interno do app um checkpoint individual da sessão com `inicio`, último minuto completo e duração acumulada, sem gravar no CSV; cada checkpoint fica em um registro próprio, de modo que um erro em um registro não afeta os demais. Se o aparelho desligar, o processo for encerrado ou a sessão não for finalizada normalmente, ao abrir o Retome ou recuperar o serviço encerrar a sessão usando o último checkpoint como `fim` e registrar a duração em múltiplos de 60 segundos, se ela for maior ou igual a 1 minuto; se o último checkpoint tiver menos de 1 minuto, descartar sem registro. Remover o checkpoint após o encerramento normal, recuperação ou descarte.
- **RF-17 — Gerenciamento de passatempos:** permitir adicionar, editar e remover passatempos; adicionar exige a escolha de um app de destino, com nome personalizado e arquivo vinculado opcionais; o mesmo app pode ter vários passatempos e nomes duplicados são permitidos. Editar carrega os dados atuais e permite alterar app, nome, arquivo (escolher, trocar ou desvincular). Remover exige confirmação explícita e preserva o arquivo do usuário, o CSV e as sessões já registradas.
- **RF-18 — Identidade, ícone e disponibilidade do passatempo:** cada passatempo é um item configurado pelo usuário com identidade própria, independente do pacote do app; na V1 o ícone é sempre o ícone do app de destino obtido do Android, com fallback visual quando o app está indisponível (ícones predefinidos e imagem personalizada ficam para versão futura). A disponibilidade é derivada em tempo de execução (app instalado/habilitado/com intent de abertura, arquivo acessível e tipo aceito) e não persistida; quando o app ou o arquivo estiver indisponível, o item não inicia sessão e oferece caminho para editar, revincular ou remover.
- **RF-19 — Arquivo vinculado opcional:** permitir vincular no máximo um arquivo de leitura por passatempo usando o seletor do Android (`ACTION_OPEN_DOCUMENT`), solicitando permissão persistente de leitura (`takePersistableUriPermission`), obtendo o nome via `OpenableColumns.DISPLAY_NAME` e nunca copiando nem lendo o conteúdo do arquivo. Resolver o tipo MIME a partir do provedor e, se ausente/genérico, pela extensão com tabela local para formatos de leitura (EPUB, MOBI, AZW3, PDF, TXT, CBZ, CBR); verificar no `PackageManager` se o app de destino aceita o tipo ao configurar e ao abrir. Se o tipo conhecido não for aceito pelo app, mostrar erro e não salvar o vínculo; se o tipo for desconhecido, permitir salvar com aviso e tratar falha ao abrir. Abrir com `ACTION_VIEW` usando URI, MIME, `setPackage` do app de destino e `FLAG_GRANT_READ_URI_PERMISSION`, sem seletor de apps; capturar `ActivityNotFoundException`, `SecurityException`, `FileNotFoundException` e falha do provedor sem iniciar sessão ou registrar sessão fantasma. Trocar ou desvincular o arquivo libera a permissão persistente quando a URI não estiver mais referenciada por outro passatempo e nunca libera a permissão da pasta do CSV; reconciliar permissões órfãs para respeitar o limite do sistema.
- **RF-20 — Migração e compatibilidade:** se houver qualquer sinal de uso/configuração da versão anterior (boas-vindas concluídas, CSV ou pasta escolhida, ou nome salvo), migrar para um único passatempo do app antigo, sem arquivo vinculado, preservando o nome personalizado; instalação nova começa com a lista de passatempos vazia. A migração é idempotente e tolera ausência de dados antigos. O CSV mantém o schema `aplicativo,atividade,inicio,fim,duracao_segundos`, sem `PastimeId`, URI ou nome do arquivo; sessões já gravadas não mudam e dois passatempos do mesmo app com o mesmo nome continuam agrupados no Histórico. O ReadEra era apenas app de teste/padrão de build da v1, não o aplicativo padrão do produto.

## Requisitos não funcionais

- **RNF-01 — Plataforma:** aplicativo nativo para Android, alvo Android 16 no aparelho Samsung do usuário; interface em português do Brasil; uso pessoal em um único aparelho.
- **RNF-02 — Privacidade e dados:** registrar apenas metadados de sessão (aplicativo, nome do passatempo, início, fim e duração) e guardar localmente apenas a configuração necessária dos passatempos (pacote, rótulo, nome personalizado, URI e nome do arquivo vinculado); não ler, copiar nem armazenar conteúdo de livros, páginas ou do app de destino; não expor URI/nome de arquivo em logs, relatórios ou no CSV; não enviar telemetria; os registros de sessão não devem ser commitados no repositório.
- **RNF-03 — Offline e local:** funcionar sem internet, sem backend, sem login e sem contas; os dados ficam no aparelho e no arquivo CSV escolhido.
- **RNF-04 — Desempenho e bateria:** abrir o app de destino (com ou sem arquivo vinculado) em até 2 segundos após o toque no passatempo e manter baixo o consumo de bateria durante o monitoramento da sessão.
- **RNF-05 — Confiabilidade dos dados:** acrescentar registros ao CSV sem corromper o arquivo; falha de escrita deve ser informada ao usuário e não descartar silenciosamente a sessão, conforme RF-15.
- **RNF-06 — Permissões mínimas:** usar apenas as permissões necessárias (Acesso ao uso e notificações, além de acesso a pasta e arquivos via SAF com permissão persistente concedida pelo usuário), sem serviço de acessibilidade e sem armazenar segredos.
- **RNF-07 — Acessibilidade:** respeitar as diretrizes do Android para tamanhos de alvos de toque, contraste e legibilidade, conforme tokens e regras em `docs/02-interfaces.md`.
- **RNF-08 — Simplicidade e manutenibilidade:** manter a solução local e simples, com quality gates definidos na Fase 5.

## Restrições

- Plataforma Android 16, aparelho Samsung do usuário; outras plataformas e aparelhos fora de escopo.
- Depende das permissões de Acesso ao uso e de notificações e exige uma notificação persistente durante a sessão; o arquivo vinculado depende de permissão persistente de leitura concedida pelo seletor do Android.
- Custo recorrente zero, sem serviços pagos; prazo não definido nesta fase.
- LGPD e privacidade: apenas dados de uso do próprio usuário; nenhum dado sensível será tratado.
- Nome do projeto: Retome.

## Premissas

- O app terá uma lista de passatempos configurados pelo usuário, podendo começar vazia e conter vários passatempos do mesmo app; cada passatempo tem app de destino, nome personalizado opcional e arquivo vinculado opcional.
- O ReadEra é apenas o app de teste/padrão de build da versão inicial, não um aplicativo padrão do produto; o nome do app é sempre obtido em tempo de execução.
- O arquivo vinculado é opcional, pertence ao usuário e nunca é copiado nem lido pelo Retome; o CSV não muda de schema e o Histórico continua agrupando por app e nome personalizado.
- O app começará com histórico vazio, sem importar dados do MacroDroid; havendo sinal de uso/configuração antiga, a migração cria um passatempo do app antigo sem arquivo, e instalação nova começa vazia.
- O intervalo dos blocos será configurável entre 5 e 120 minutos, com padrão 15.
- A aparência padrão seguirá o tema do sistema e poderá ser alterada em Configurações entre Sistema, Claro e Escuro.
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
- Nomes de passatempo com vírgulas, aspas ou caracteres especiais exigem escape correto no CSV; validar leitura e escrita.
- Provedores de arquivo podem devolver MIME ausente ou genérico (especialmente em EPUB/MOBI) ou não suportar permissão persistente; resolver por extensão quando possível e tratar falhas sem sessão fantasma.
- Apps podem desinstalar, desativar ou aceitar o tipo de arquivo apenas para importar/duplicar em vez de abrir na leitura; validar manualmente nos apps-alvo, começando pelo ReadEra.
- O sistema limita permissões persistentes de URI; liberar as que não forem mais usadas e reconciliar órfãs sem afetar a pasta do CSV.

## Fora de escopo

- Bloqueio, limite ou controle de tempo de redes sociais.
- Leitura de páginas da internet no navegador (ver `docs/ideias.md`).
- Ícones predefinidos por passatempo e imagem personalizada (ver `docs/ideias.md`).
- Registrar `PastimeId`, URI ou nome do arquivo no CSV ou distinguir no Histórico passatempos do mesmo app com o mesmo nome personalizado.
- Ações de pausar, retomar ou finalizar na notificação persistente e tela própria de sessão ativa (ver `docs/ideias.md`).
- Importação do histórico do MacroDroid (ver `docs/ideias.md`).
- Mesclagem de arquivos `sessoes.csv` no conflito de pasta (ver `docs/ideias.md`).
- Gráficos, metas, recompensas, sequências de dias e navegação por períodos passados (ver `docs/ideias.md`).
- iOS, web, desktop, multiusuário, sincronização em nuvem, login e backend.
- Logo com o nome “Retome” e formatos de ícone para outras plataformas (ver `docs/ideias.md`).

## Dúvidas em aberto

- Nenhuma no momento; decisões de escopo e de dados da evolução do ciclo 01 foram confirmadas em 2026-12-27, os ajustes do Marco 01 foram confirmados em 2026-12-31, e as decisões visuais vigentes estão em `docs/02-interfaces.md`.
