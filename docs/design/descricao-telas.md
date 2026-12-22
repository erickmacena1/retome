# Descrição das telas — Retome

Contrato visual das telas de referência de `docs/design/prompts-telas.md`, seguindo os fundamentos de `docs/design/estilo-base.md`. São 4 áreas funcionais e 7 telas de referência no tema claro (`01`–`07`), na base de 360 × 800 dp, fluídas de 360 a 430 dp, em português do Brasil. As 14 imagens finais (7 claras + 7 escuras derivadas pela troca dos tokens de `estilo-base.md`, sem mudar estrutura nem layout) estão em `docs/design/telas/` e os HTMLs adaptados em `docs/design/telas/html/`; os estados não gerados como imagem estão especificados abaixo e usam os componentes recorrentes.

## Modelo de passatempo, nome exibido e CSV

- Cada item de passatempo tem um **nome do app** (rótulo do aplicativo em tempo de execução, exibido por padrão; nunca fixado no código) e um **nome da atividade** opcional, digitado pelo usuário.
- **Nome exibido:** é o nome da atividade quando preenchido; caso contrário, é o nome do app. Quando há nome de atividade personalizado, o nome do app aparece como informação secundária (no cartão da Início e no Histórico). Sem nome personalizado, aparece apenas o nome do app.
- **Nesta versão** existe um único passatempo configurado no app; o cartão e o Histórico já são desenhados para repetir o padrão para outros itens no futuro, mas o gerenciamento de vários apps fica fora das telas.
- **Nome do app nos mockups:** os prompts usam literalmente “Nome do app” como placeholder do nome real e um ícone genérico de app (quadrado arredondado com glifo abstrato); nenhuma marca real é exibida. **“Meu livro”** é exemplo de nome de atividade digitado pelo usuário.
- **CSV:** cada sessão deve registrar o nome do app e o nome da atividade em colunas separadas; a interface não edita o CSV. O schema exato depende da alteração de especificação pendente (ver “Lacunas nos requisitos”).

## 1. Boas-vindas e permissões

**Arquivo de referência:** `01-boas-vindas-permissoes-claro-360x800` (o arquivo escuro derivado será `01-boas-vindas-permissoes-escuro-360x800`).

**Entrada e objetivo:** tela dedicada exibida na primeira abertura e reaberta por “Entender as permissões” em Configurações. Explica por que o Retome precisa do Acesso ao uso e das notificações e encaminha para as telas do sistema, sem redesenhá-las.

**Layout:** sem barra de navegação; no primeiro acesso, sem seta de voltar; quando aberta por Configurações, seta de voltar no topo à esquerda. No topo, wordmark “Retome” à esquerda; ilustração do Caco em tinta ao centro (meio corpo ou busto acolhedor, sem moldura); título e subtítulo; dois cartões de permissão empilhados; nota de privacidade; botão principal fixo na parte inferior acima da área segura, com texto de apoio quando desabilitado. Os dois cartões têm título, descrição, chip de status (ícone + texto) e ação. “Acesso ao uso” traz o rótulo pequeno “OBRIGATÓRIA”; “Notificações” não bloqueia a sessão.

**Textos e estados:**
- **Pendente (01):** título “Vamos preparar suas sessões”; subtítulo “O Retome registra suas sessões e precisa de duas permissões do Android.”.
  - Acesso ao uso: descrição “Permite perceber quando você sai do passatempo para encerrar a sessão e registrar o tempo real.”; chip “Pendente” (tom de atenção); botão “Conceder acesso”.
  - Notificações: descrição “Mostra o tempo decorrido durante a sessão, os avisos de bloco e a confirmação ao final.”; chip “Pendente”; botão “Ativar notificações”.
  - Rodapé: “O Retome registra apenas atividade e duração — nunca o conteúdo dos apps.”.
  - Botão principal desabilitado “Continuar”, com apoio “Conceda o Acesso ao uso para continuar.”.
- **Negada (não gerada):** mesmo layout; Acesso ao uso com chip “Negada” (tom de erro) e apoio “Sem o Acesso ao uso, a sessão não pode ser iniciada.”; Notificações com chip “Negada” e apoio “Você pode continuar, mas não verá o tempo decorrido nem os avisos.”; ações “Conceder acesso” e “Ativar notificações” mantidas; “Continuar” continua desabilitado se o Acesso ao uso não estiver concedido.
- **Concedida (não gerada):** título “Tudo pronto”; subtítulo “As permissões estão concedidas. Você já pode começar.”; ambos os cartões com chip “Concedida” (tom de destaque, ícone de check) e sem botão de ação; botão principal habilitado “Começar” (na abertura via Configurações, “Concluir”); Caco sorridente; nota de privacidade mantida.
- **Variação combinada:** Acesso ao uso concedido e notificações pendentes/negadas mantêm os cartões com seus status individuais e habilitam o botão principal, pois notificações não bloqueiam a sessão; o apoio de notificações negadas permanece visível.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; rolagem vertical quando o conteúdo ou a fonte ampliada não couber; botão principal acompanha o fluxo ou fica fixo acima da área segura sem cobrir os cartões; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md` (o escuro é derivado do HTML da tela clara); Caco e wordmark em tinta `#171717` no claro e `#F5F2EB` no escuro; cartões em `surface` com borda de 1 dp; chips usam fundo tingido + texto e ícone de alto contraste.

**Comportamentos e interações:** “Conceder acesso” abre a tela do sistema de Acesso ao uso; “Ativar notificações” abre a solicitação/configuração de notificações do Android; ao retornar ao app, os status são relidos e a tela atualiza (sem avanço automático). Sem Acesso ao uso, o botão “Continuar” fica desabilitado e não inicia sessão. Notificações negadas não impedem “Continuar”. “Começar” leva à Início; “Concluir” volta para Configurações quando a tela foi aberta por lá. A ilustração do Caco é decorativa para leitores de tela; rótulos e estados são anunciados pelos cartões.

**Requisitos atendidos:** RF-12, RF-11 (acesso pela Configurações), RF-01 (destino do botão principal), RNF-01, RNF-02, RNF-07.

## 2. Início

**Arquivos de referência:** `02-inicio-padrao-claro-360x800`, `03-inicio-bloqueado-claro-360x800`, `04-inicio-editar-nome-claro-360x800` (os arquivos escuros derivados usarão `escuro` no lugar de `claro`).

**Layout:** cabeçalho com símbolo pequeno e simplificado do Caco em tinta à esquerda e wordmark “Retome”; sem barra inferior de navegação. Cartão de destaque do passatempo ocupando o centro, com rótulo “PASSATEMPO”, título com o nome exibido, botão de ícone de lápis no canto superior direito (alvo de 48 dp, sem texto), texto “Toque para iniciar a sessão.”, chip informativo “Blocos de N min” com ícone de relógio e indicação visual de toque (seta). Quando há nome de atividade personalizado, uma linha secundária logo abaixo do título mostra o nome do app em `textMuted`. Abaixo, um cartão agrupado com duas linhas separadas: “Histórico” (ícone de relógio, subtítulo “Sessões e totais”, seta) e “Configurações” (ícone de ajustes, subtítulo “Blocos, CSV e permissões”, seta). O valor dos blocos acompanha o intervalo configurado.

**Textos e estados:**
- **Padrão (02):** Acesso ao uso e notificações concedidos; o cartão da Início é o alvo de toque que abre o app associado e inicia a sessão, sem confirmação nem escolha de duração; o lápis é um alvo separado que abre o diálogo de edição e não inicia a sessão. No mockup não há nome personalizado, então o título é o placeholder “Nome do app”; com nome personalizado, o título passa a ser o nome da atividade e o nome do app aparece como linha secundária.
- **Bloqueado (03):** Acesso ao uso pendente ou negado. O cartão mantém o título exibido, ganha borda de 1,5 dp em tom de atenção e chip “Acesso ao uso pendente” (ou “Acesso ao uso negado”); corpo “Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo.”; botão principal “Conceder acesso” e link “Entender as permissões”. O corpo do cartão não é acionável e nenhuma sessão começa; o lápis continua habilitado para editar o nome. As linhas de Histórico e Configurações continuam ativas.
- **Diálogo de edição de nome (04):** Home padrão escurecida por scrim de 32%, com diálogo modal centralizado de raio 24 dp. Título “Nome da atividade”; linha somente leitura com ícone genérico do app, rótulo “Aplicativo” e o nome do app; campo de texto de linha única rotulado “Nome da atividade”, preenchido com o nome personalizado atual (exemplo “Meu livro”; vazio quando não há nome personalizado) e texto de apoio “Se ficar em branco, mostramos o nome do app.”; ações alinhadas à direita: “Cancelar” (botão de texto) e “Salvar” (botão primário preenchido em tinta). Sem teclado visível no mockup.
- **Aviso de notificações (não gerado):** Acesso ao uso concedido e notificações pendentes ou negadas. O cartão da Início permanece ativo; acima dele aparece um aviso inline não bloqueante, em tom de atenção, com ícone de sino desligado, texto “Notificações desativadas. O tempo decorrido e os avisos de bloco não serão exibidos.” e ação “Ativar”. O aviso não tem fechar e permanece enquanto a permissão não for concedida.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; o cartão de destaque se expande na largura disponível; o diálogo se adapta à largura com margem mínima de 24 dp e não estoura em 360 dp; rolagem vertical apenas quando necessário por fonte ampliada; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; Caco do cabeçalho em `#171717` no claro e `#F5F2EB` no escuro; fundo `bg`, cartões `surface`; o cartão bloqueado usa `warning` na borda/chip; o aviso de notificações usa `warningTint`/`onWarningTint`; o diálogo usa `surface` com scrim de 32% preto.

**Comportamentos e interações:** toque no cartão ativo inicia imediatamente a abertura do app associado e a sessão (sem confirmação); só existe uma sessão por vez e, como voltar ao Retome encerra a sessão pelo RF-06, não há tela de sessão ativa no app. O lápis abre o diálogo de nome; a linha do app é somente informativa e não editável nesta versão. “Salvar” com texto aplica o nome exibido na Início, no Histórico e nas próximas sessões; salvar em branco remove o nome personalizado e volta ao nome do app; “Cancelar” ou voltar do sistema fecha sem alterar. Sessões já registradas mantêm o nome gravado no CSV. “Conceder acesso” abre a tela do sistema de Acesso ao uso; “Entender as permissões” abre a tela de boas-vindas/permissões; “Ativar” abre a permissão/configuração de notificações do Android. Ao retomar o app, os status de permissão são atualizados. As linhas “Histórico” e “Configurações” navegam para as respectivas telas. O cartão é um botão acessível com rótulo “Iniciar sessão de [nome exibido da atividade]”; o lápis é anunciado como “Editar nome da atividade”; quando bloqueado, o cartão é anunciado como indisponível e o botão “Conceder acesso” conduz a ação. O diálogo prende o foco e pode ser fechado por “Cancelar” ou pelo botão de voltar.

**Requisitos atendidos:** RF-01, RF-06 (retorno ao app encerra a sessão antes de mostrar a Início), RF-12, RF-13, RNF-01, RNF-07.

## 3. Histórico

**Arquivos de referência:** `05-historico-vazio-claro-360x800`, `06-historico-dados-claro-360x800` (os arquivos escuros derivados usarão `escuro` no lugar de `claro`). `06` usa o período Semana como imagem de referência de “com dados”; Dia, Mês, carregando e erro não têm arquivo próprio e são especificados abaixo.

**Layout:** top app bar com seta de voltar, título “Histórico” e ação textual “Exportar” com ícone de compartilhar à direita (habilitada apenas quando há dados). Em “com dados”: controle segmentado “Dia | Semana | Mês” com segmento selecionado preenchido em tinta; cartão de resumo com rótulo do período e intervalo de datas, tempo total em destaque com números tabulares e legenda de quantidade de sessões; seção “Por atividade” com uma linha por atividade do período, exibindo o nome da atividade como título principal ou, na ausência dele, o nome do app, o nome do app como texto secundário quando houver nome personalizado, e o total do período à direita; seção “Sessões” com lista agrupada por dia, cada sessão mostrando horário de início, nome exibido e duração. Sem gráficos.

**Textos e estados:**
- **Carregando (não gerado):** top app bar com “Exportar” desabilitado; indicador circular em `accent` e legenda “Carregando sessões...” no centro; sem controle segmentado nem cartões.
- **Vazio (05):** top app bar com “Exportar” desabilitado; ilustração do Caco em tinta ao centro (expressão calma; placeholder permitido); título “Nenhuma sessão registrada ainda”; corpo “Quando você iniciar um passatempo pelo Retome, suas sessões aparecem aqui.”; botão secundário “Ir para o Início”; sem controle segmentado nem resumo.
- **Com dados (06):** o arquivo de referência usa o período Semana. Períodos do calendário local: Dia = hoje (“Hoje · 20 dez”, exemplo “50 min”, “2 sessões”, linha de atividade “Meu livro” com secundário “Nome do app” e total “50 min”); Semana = segunda a domingo (“Esta semana · 14–20 dez”, exemplo “2 h 10 min”, “8 sessões”, linha de atividade “Meu livro” / “Nome do app” com total “2 h 10 min”, sessões agrupadas em “Hoje, 20 dez” e “Ontem, 19 dez”); Mês = mês atual (“Este mês · dezembro”, exemplo “9 h 25 min”, “34 sessões”, linha de atividade “Meu livro” / “Nome do app” com total “9 h 25 min”, lista agrupada por dia). Dia usa “Hoje · [data]”, Semana usa “Esta semana · [início]–[fim]” e Mês usa “Este mês · [mês]”. Sessões com menos de 1 minuto aparecem como “menos de 1 min”; totais são exibidos em horas e minutos inteiros arredondados para baixo. “Exportar” habilitado.
- **Erro de leitura (não gerado):** top app bar com “Exportar” desabilitado; painel de erro com ícone em tom de erro, título “Não foi possível ler o arquivo de sessões”, corpo “Não conseguimos abrir o sessoes.csv na pasta atual. Verifique se o arquivo existe ou escolha outra pasta.”; botão principal “Tentar novamente” e botão secundário “Abrir Configurações”; sem controle segmentado.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; em “com dados”, o conteúdo rola verticalmente (resumo, atividade e lista) e a top app bar permanece no topo; a lista cresce conforme o número de sessões; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; nenhum Caco em carregando/erro; no vazio, Caco em `#171717` no claro e `#F5F2EB` no escuro; cartões em `surface`; painel de erro em `dangerTint`/`onDangerTint`; segmento ativo em `primary`/`onPrimary`.

**Comportamentos e interações:** a leitura do CSV atual acontece ao entrar na tela e ao retomar o app; o estado “Carregando” aparece enquanto a leitura não termina. “Tentar novamente” relê o CSV e sai do erro; “Abrir Configurações” navega para Configurações. Alternar Dia/Semana/Mês filtra os dados já lidos, sem nova leitura do arquivo; os três períodos reutilizam o mesmo componente de resumo, atividade e lista. A seção “Por atividade” agrupa pelo nome do app e pelo nome da atividade registrado em cada sessão; quando o nome da atividade existe, ele é o texto principal e o nome do app fica como secundário; sem nome personalizado, o nome do app é o texto principal. Sessões e totais refletem os nomes gravados em cada registro. “Exportar” compartilha o `sessoes.csv` atual pela folha de compartilhamento do Android (tela do sistema, não redesenhada); fica desabilitado em vazio, carregando e erro. “Ir para o Início” volta à Início; a seta de voltar também retorna à Início. A lista é rolável e cada sessão é legível linearmente por leitor de tela.

**Requisitos atendidos:** RF-08 (leitura do CSV), RF-09, RF-10, RF-07 (padrão de exibição de duração e “menos de 1 min”), RF-01 (navegação), RNF-01, RNF-07.

## 4. Configurações

**Arquivo de referência:** `07-configuracoes-padrao-claro-360x800` (o arquivo escuro derivado será `07-configuracoes-padrao-escuro-360x800`). Os estados de pendências, erro de escrita do CSV e conflito de arquivo não têm arquivo próprio e são especificados abaixo.

**Layout:** top app bar com seta de voltar e título “Configurações”; seções com rótulo em caixa alta e cartões: “SESSÃO” com “Intervalo dos blocos” (descrição, campo numérico com sufixo “min” e botões − e +); “ARMAZENAMENTO” com “Pasta do CSV” (valor, legenda “sessoes.csv”, botão de escolher/alterar pasta); “PERMISSÕES” com duas linhas, “Acesso ao uso” e “Notificações”, cada uma com descrição, chip de status, apoio condicional e ação; abaixo do cartão de permissões, botão de texto “Entender as permissões”. Rola verticalmente.

**Textos e estados:**
- **Padrão (07):** intervalo “15 min”; pasta “Armazenamento interno do app” (pasta não escolhida) com botão “Escolher pasta”; Acesso ao uso “Concedida” com descrição “Encerra a sessão quando você sai do passatempo.” e ação “Gerenciar”; Notificações “Concedida” com descrição “Mostra o tempo decorrido durante a sessão, os avisos de bloco e a confirmação final.” e ação “Gerenciar”.
- **Pendências (não gerado):** pasta escolhida “Downloads/Retome” com botão “Alterar pasta”; Acesso ao uso com chip “Pendente” (tom de atenção), apoio “Sem esta permissão, a sessão não pode ser iniciada.” e ação “Conceder”; Notificações com chip “Negada” (tom de erro), apoio “Você pode continuar, mas não verá o tempo decorrido nem os avisos.” e ação “Ativar”. Intervalo permanece “15 min”.
- **Erro de escrita do CSV (não gerado):** mesmo layout com pasta escolhida, permissões concedidas e intervalo “15 min”; abaixo da linha de pasta, cartão inline de erro em `dangerTint`: ícone de erro, título “Não foi possível salvar o sessoes.csv”, corpo “A pasta escolhida está indisponível ou sem permissão de escrita.”, botão pequeno “Tentar novamente” e botão secundário/texto “Escolher outra pasta”.
- **Conflito de arquivo (não gerado):** tela de Configurações (pasta “Downloads/Retome”, permissões concedidas, intervalo “15 min”) escurecida por scrim de 32% com diálogo modal centralizado: título “Já existe um sessoes.csv”; corpo “A pasta escolhida já contém um arquivo de sessões. Substituir o arquivo existente pelo atual?”; ações “Cancelar” (texto) e “Substituir” (botão destrutivo preenchido). Não há opção de mesclar.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; rolagem vertical; o diálogo se adapta à largura com margem mínima de 24 dp e não deve estourar em 360 dp; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; sem Caco; cartões em `surface`; chips de status com ícone + texto; erro em `dangerTint`/`onDangerTint`; diálogo em `surface` com botão destrutivo em `danger`/`onDanger`.

**Comportamentos e interações:** o campo “Intervalo dos blocos” aceita inteiros de 5 a 120; os botões − e + alteram em passos de 5 e o toque no valor permite digitar o número exato; valor fora do intervalo mostra erro inline “Use um valor entre 5 e 120 minutos.” e não é salvo; valor válido é aplicado ao confirmar/sair do campo, sem botão “Salvar”. “Escolher pasta”/“Alterar pasta” abre o seletor de pastas do Android (tela do sistema, não redesenhada); se a pasta de destino já contiver `sessoes.csv`, abre o diálogo de conflito; “Cancelar” fecha o diálogo e mantém a pasta atual; “Substituir” copia o arquivo atual sobre o do destino e atualiza a pasta; se a cópia falhar, exibe o erro inline; cancelar o seletor do sistema não altera nada. As ações “Conceder”/“Ativar”/“Gerenciar” abrem as telas do sistema correspondentes (Acesso ao uso ou notificações) e os status são relidos ao retomar o app. “Entender as permissões” abre a tela de boas-vindas/permissões. “Tentar novamente” no erro de escrita repete a gravação e remove o cartão de erro se funcionar; “Escolher outra pasta” abre o seletor. O diálogo prende o foco e pode ser fechado por “Cancelar” ou botão de voltar do sistema, sem substituir o arquivo.

**Requisitos atendidos:** RF-08, RF-11, RF-12, RF-01 (acesso pela Início), RNF-01, RNF-07.

## 5. Notificações e telas do sistema (não desenhadas)

- **Notificação persistente (RF-03):** exibida pelo Android durante a sessão ativa, com o tempo decorrido e sem botões de ação; o Retome não tem tela de sessão ativa. O formato exato do tempo decorrido permanece uma lacuna dos requisitos; sugestão de conteúdo: “Sessão ativa · 12 min”.
- **Notificação inicial (RF-04):** “Sessão iniciada”, com som padrão do sistema e vibração leve.
- **Avisos de bloco (RF-05):** notificação do sistema a cada bloco de N minutos concluído, com som padrão; a redação exata não está definida nos requisitos; sugestão: “Bloco de 15 min concluído” (com N dinâmico).
- **Notificação final (RF-07):** “Sessão registrada: X min”, com X em minutos inteiros arredondados para baixo; abaixo de 1 minuto, “Sessão registrada: menos de 1 min”; som padrão do sistema.
- **Folha de compartilhamento (RF-09) e seletor de pastas (RF-08):** telas do sistema Android acionadas por “Exportar” e “Escolher pasta”/“Alterar pasta”; não redesenhadas.
- **Telas de permissão do Android (RF-11, RF-12):** Acesso ao uso e notificações são concedidos nas telas do sistema Android; o app apenas explica, mostra status e encaminha.

## Premissas de design

- Foram geradas 7 telas de referência no tema claro no Stitch; as versões escuras foram derivadas dos HTMLs exportados pela troca dos tokens de `estilo-base.md`, sem novo prompt de geração e sem mudar layout ou componentes. As imagens finais estão em `docs/design/telas/`.
- O nome exibido do passatempo é o nome da atividade quando preenchido e o nome do app quando vazio; o nome do app nunca é fixado no app e os mockups usam o placeholder “Nome do app”.
- O diálogo de edição de nome fica na Início, aberto pelo lápis do cartão de destaque. O nome do app associado é somente leitura nesta versão; a escolha/gestão de apps fica fora do escopo atual.
- Alterar o nome da atividade atualiza a exibição atual e as sessões seguintes; sessões já gravadas mantêm o nome registrado no CSV. A coluna de aplicativo recebe sempre o nome do app e a coluna de atividade recebe o nome personalizado quando existir (ver “Lacunas nos requisitos” para o schema).
- O lápis de editar nome permanece habilitado também no estado bloqueado por Acesso ao uso, pois editar o nome não inicia sessão.
- “Exportar” fica visível, porém desabilitado, em Histórico vazio, carregando e com erro; habilita apenas quando há dados carregados.
- O Histórico mostra apenas o período corrente (hoje, semana atual de segunda a domingo e mês atual), sem navegação para períodos passados; a lista é agrupada por dia no fuso local; os dados de exemplo do arquivo 06 são ilustrativos e dinâmicos na implementação.
- Totais do Histórico são arredondados para baixo em minutos inteiros e formatados como “X h Y min” ou “Y min”; sessões individuais abaixo de 1 minuto mostram “menos de 1 min”.
- O intervalo dos blocos aceita qualquer inteiro entre 5 e 120; −/+ passam de 5 em 5 e o valor pode ser digitado diretamente; a alteração é aplicada ao confirmar, sem botão “Salvar”.
- Na primeira execução, a tela de boas-vindas não tem seta de voltar; aberta por Configurações, tem seta de voltar e o botão principal vira “Concluir”.
- O aviso de notificações na Início não é dispensável e aparece sempre que a permissão de notificações não estiver concedida e a sessão puder iniciar.
- As ilustrações do Caco nas telas são referências/placeholders gerados na ferramenta; o fundo bege gerado pelo Stitch foi removido e substituído por transparência (tinta `#171717` no claro e `#F5F2EB` no escuro), sem moldura. A arte final deve usar a ficha V2 tratada e pode substituir o placeholder sem mudar o layout.
- Nenhuma tela inclui login, internet, telemetria ou leitura de conteúdo; as únicas informações tratadas são atividade, duração e o caminho do CSV (RNF-02).

## Lacunas nos requisitos

- **Alteração de especificação pendente para o CSV:** separar o nome do aplicativo e o nome da atividade em colunas diferentes e definir o schema completo (nomes das colunas, cabeçalho, ordem, separador, codificação, fuso e precisão dos segundos). O design assume que a coluna do aplicativo guarda sempre o nome do app e a coluna da atividade guarda o nome digitado quando existir; falta definir se, sem nome personalizado, a coluna de atividade fica vazia ou repete o nome do app.
- Validação do nome da atividade não definida (limite de caracteres, espaços em branco, nomes duplicados ou vazios); o design assume texto livre de linha única, sem bloqueio de duplicidade, e campo em branco remove a personalização.
- Comportamento ao renomear a atividade para sessões antigas: o design assume que cada sessão mantém o nome gravado no CSV (sem renomear o histórico); se a especificação quiser refletir o novo nome retroativamente, será preciso ajustar o contrato de dados.
- Como o app é escolhido/configurado e como múltiplos passatempos serão adicionados, removidos e ordenados não está definido; nesta versão há um único item e o gerenciamento fica fora das telas.
- A redação das notificações do sistema nos requisitos ainda menciona “leitura” ou um app específico (RF-03, RF-04, RF-05 e RF-07); o design propõe textos genéricos (“Sessão ativa”, “Sessão iniciada”, “Bloco de N min concluído”, “Sessão registrada: X min”) e aguarda a atualização da especificação.
- Formato/precisão do tempo decorrido na notificação persistente (por exemplo, minutos inteiros ou `mm:ss`) e redação exata dos avisos de bloco não definidos.
- Comportamento em falha de escrita durante o registro automático de uma sessão (se a sessão é perdida, se há nova tentativa automática, se o usuário é avisado na hora) não definido; o design prevê o erro de escrita em Configurações e o erro de leitura no Histórico.
- Momento de solicitar novamente a permissão de notificações quando negada não definido; o design oferece atalhos não bloqueantes na Início e em Configurações.
- Não há definição de como o app confirma o retorno das telas do sistema (Android não garante callback de resultado para Acesso ao uso); o design assume atualização dos status ao retomar o app.

## Ideias fora de escopo

- Gerenciamento de múltiplos passatempos: adicionar/remover itens, escolher o app associado, definir nomes por item, seletor de apps e estado de app indisponível/não instalado.
- Mesclar arquivos `sessoes.csv` no conflito de pasta.
- Ações na notificação persistente (pausar, retomar, encerrar) e tela própria de sessão ativa.
- Produção das ilustrações finais do Caco para a tela de boas-vindas e o estado vazio do Histórico com arte vetorial/tratada; nesta etapa ficam como referência/placeholder e a ficha V2 precisa de tratamento de transparência.
- Gráficos, metas, sequências, conquistas ou gamificação no Histórico.
- Navegação por períodos passados, filtros personalizados ou comparação entre períodos.
- Widget de tela inicial, atalho direto do Android ou bloco de configurações rápidas.
- Bloqueio ou limitação de redes sociais e qualquer medição de uso fora dos passatempos configurados.
- Backup, sincronização em nuvem, login ou múltiplos dispositivos.
- Temas personalizados, paletas alternativas, fontes configuráveis ou seletor de aparência separado do sistema.
- Notificações com ações, sons personalizados ou vibração configurável.
- Outros idiomas além do português do Brasil.
- Onboarding em múltiplas páginas, carrossel ou tour guiado.
- Exportação de resumo em texto/imagem em vez do CSV.
