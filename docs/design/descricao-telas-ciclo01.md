# Descrição das telas — Retome (ciclo 01)

Contrato visual das telas novas e alteradas do ciclo 01, em modo evolução, seguindo os fundamentos de `docs/design/estilo-base-ciclo01.md`. Este arquivo substitui a seção “2. Início” de `docs/02-interfaces.md` e acrescenta as telas e fluxos de gerenciamento de passatempos; as telas de boas-vindas/permissões, Histórico, Configurações e notificações permanecem como em `docs/02-interfaces.md` e não mudam neste ciclo. Base 360 × 800 dp, fluida de 360 a 430 dp, tema claro e escuro, pt-BR. As 5 imagens claras de referência (`08`–`12`) serão geradas no Stitch e as escuras derivadas pela troca dos tokens; os arquivos `02`, `03` e `04` de `docs/design/telas/` ficam substituídos/obsoletos conforme o índice no fim deste arquivo.

## Modelo de passatempo e lista

- O usuário pode configurar vários passatempos; cada um associa um app de destino (pacote e rótulo obtido em tempo de execução) a um nome personalizado opcional e a um arquivo de leitura opcional. O mesmo app pode ter vários passatempos e nomes duplicados são permitidos.
- **Nome exibido:** é o nome personalizado quando preenchido; caso contrário, é o nome do app. Quando há nome personalizado, o nome do app aparece como linha secundária em `textMuted`. O nome do app nunca é fixado no código; nos mockups usa-se o placeholder “Nome do app” e um ícone genérico de app.
- **Nome personalizado:** texto de linha única, até 40 caracteres após remover espaços das pontas; campo vazio remove a personalização e volta ao nome do app; não há bloqueio de duplicidade.
- **Arquivo vinculado:** no máximo um por passatempo; o Retome nunca copia nem lê o conteúdo do arquivo e não o apaga ao desvincular ou remover o passatempo; a permissão persistente de leitura é liberada quando a URI não estiver mais referenciada por outro passatempo e nunca a permissão da pasta do CSV. O CSV e o Histórico não mudam de formato neste ciclo.
- **Ícone e disponibilidade:** na V1 o ícone é sempre o ícone do app de destino obtido do Android, com fallback genérico (quadrado arredondado com glifo abstrato em `surfaceMuted`/`outline`) quando o app está indisponível. A disponibilidade é derivada em tempo de execução (app instalado/habilitado/com intent de abertura; arquivo acessível e com permissão; tipo aceito) e não persistida.
- **Ordem:** premissa de design: ordem de criação, sem reordenação nesta versão (ver “Lacunas nos requisitos”).
- **Requisitos relacionados:** RF-01, RF-02, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

## 1. Início (alterada)

**Arquivos de referência:** `08-inicio-lista-claro-360x800` e `08-inicio-lista-escuro-360x800` (substituem `02-inicio-padrao-claro/escuro-360x800`); `09-inicio-vazio-claro-360x800` e `09-inicio-vazio-escuro-360x800` (novos); `10-inicio-bloqueado-claro-360x800` e `10-inicio-bloqueado-escuro-360x800` (substituem `03-inicio-bloqueado-claro/escuro-360x800`). Estados sem imagem própria: aviso de notificações, carregando, erro de leitura das configurações, passatempo indisponível/falha ao abrir (diálogos na seção 5).

**Layout:** cabeçalho com símbolo pequeno e simplificado do Caco em tinta à esquerda e wordmark “Retome”; ação textual “Editar” à direita (alvo de 48 dp, rótulo “Editar passatempos”), exibida quando há passatempos e a leitura das configurações terminou. Sem barra inferior de navegação. O conteúdo rola verticalmente em coluna única e pode conter, nesta ordem: painel de alerta bloqueante de Acesso ao uso (quando faltar a permissão); aviso inline de notificações (quando o Acesso ao uso estiver concedido, as notificações não, e houver ao menos um passatempo); rótulo de seção “PASSATEMPOS” em caixa alta; lista vertical de cartões de passatempo com 12 dp entre eles; cartão agrupado com “Histórico” (ícone de relógio, subtítulo “Sessões e totais”, seta) e “Configurações” (ícone de ajustes, subtítulo “Blocos, CSV e permissões”, seta), separados por divisor. Não há mais o cartão de destaque, o rótulo “PASSATEMPO”, o chip “Blocos de N min” nem o lápis de editar nome na Início.

**Cartão de passatempo:** `surface`, raio 16 dp, borda 1 dp `border`, padding de 16 dp, altura mínima de 72 dp; ícone do app de 40 dp à esquerda; nome exibido em 16/22 sp peso 600 em até duas linhas; nome do app em 13/18 sp `textMuted` logo abaixo quando há nome personalizado; indicador de problema em chip de 28 dp (`dangerTint`/`onDangerTint`, ícone de erro de 16 dp + rótulo 13/18 sp peso 600) quando indisponível; à direita, `arrow_forward` em `text` nos itens disponíveis e `chevron_right` em `textMuted` nos itens com problema. O cartão inteiro é o alvo de toque e inicia a sessão nos itens disponíveis; não contém lápis, lixeira, menu nem botão de confirmação.

**Textos e estados:**
- **Padrão/lista (08):** três itens de exemplo: “Meu livro” com nome secundário “Nome do app”; “Nome do app” sem nome personalizado; “Meus exercícios” com nome secundário “Nome do app” e chip “Arquivo indisponível”. Acesso ao uso e notificações concedidos. Tocar num item disponível inicia a sessão imediatamente, sem confirmação; tocar num item com problema não inicia sessão e abre o diálogo “Passatempo indisponível” (seção 5).
- **Vazio (09):** sem passatempos configurados. Cabeçalho apenas com o símbolo do Caco e “Retome” (sem “Editar”); sem rótulo “PASSATEMPOS”, lista ou aviso de notificações. No centro, ilustração do Caco em tinta (pose calma, mesmo tratamento do vazio do Histórico, sem moldura, fundo transparente), título “Nenhum passatempo ainda”, corpo “Adicione um passatempo para iniciar uma sessão em dois toques.” e botão primário centralizado “Adicionar passatempo” (52 dp). Abaixo, o cartão agrupado com “Histórico” e “Configurações”. Sem Caco adicional.
- **Bloqueado por Acesso ao uso (10):** Acesso ao uso pendente ou negado. No topo do conteúdo, painel de alerta bloqueante (`surface`, raio 16 dp, borda 1,5 dp `warning` para pendente ou `danger` para negado, padding 16–20 dp) com ícone de atenção/erro + chip “Acesso ao uso pendente” (tom de aviso) ou “Acesso ao uso negado” (tom de erro), corpo “Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo.”, botão primário “Conceder acesso” e link “Entender as permissões” em `accent`. Abaixo do painel, rótulo “PASSATEMPOS” e a mesma lista de cartões, porém sem `arrow_forward` nem `chevron_right` e sem iniciar sessão; o indicador de problema de um item ainda é exibido. A ação “Editar” do cabeçalho permanece habilitada e o aviso de notificações não aparece neste estado. O gerenciamento continua acessível por “Editar”.
- **Aviso de notificações (não gerado):** Acesso ao uso concedido e notificações pendentes ou negadas, com ao menos um passatempo. Aviso inline não bloqueante acima do rótulo “PASSATEMPOS”, em `warningTint`/`onWarningTint`, ícone de sino desligado, texto “Notificações desativadas. O tempo decorrido e os avisos de bloco não serão exibidos.” e ação de texto “Ativar” (alvo de 48 dp). Sem fechar; permanece enquanto a permissão não for concedida. Os cartões continuam ativos.
- **Carregando (não gerado):** cabeçalho sem “Editar”; indicador circular de 32 dp em `accent` e legenda “Carregando passatempos...” no centro; sem lista, rótulo, cartão agrupado ou aviso.
- **Erro de leitura das configurações (não gerado):** cabeçalho sem “Editar”; painel de erro em `dangerTint`/`onDangerTint` com ícone de erro, título “Não foi possível ler seus passatempos”, corpo “Não conseguimos abrir as configurações dos passatempos. Tente novamente.” e botão primário “Tentar novamente”; sem lista; o cartão agrupado com “Histórico” e “Configurações” permanece visível abaixo.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; largura máxima de conteúdo 480 dp; os cartões e o painel se expandem na largura disponível; rolagem vertical quando houver muitos itens ou fonte ampliada; sem outro ponto de quebra. Com fonte ampliada, cartões e painéis crescem e os textos quebram sem cortar rótulos de ação ou status.

**Tema:** claro e escuro com os tokens de `estilo-base-ciclo01.md`; fundo `bg`, cartões e painéis `surface`; Caco e wordmark em `#171717` no claro e `#F5F2EB` no escuro; chip de indisponibilidade em `dangerTint`/`onDangerTint`; painel pendente em `warning`/`warningTint` e negado em `danger`/`dangerTint`; aviso de notificações em `warningTint`/`onWarningTint`.

**Comportamentos e interações:** tocar num cartão disponível abre o app de destino (intent normal de lançamento sem arquivo; `ACTION_VIEW` com URI, MIME, pacote e permissão de leitura quando houver arquivo) e inicia a sessão, sem confirmação; há apenas uma sessão ativa e não existe tela de sessão ativa no app. Se a abertura falhar em tempo de execução, nenhuma sessão começa nem é registrada e aparece o diálogo “Não foi possível abrir o passatempo” (seção 5). Tocar num cartão com problema abre o diálogo “Passatempo indisponível”. Os dados de disponibilidade são recalculados ao entrar/retomar a tela. “Editar” abre a tela “Passatempos”; as linhas “Histórico” e “Configurações” navegam para as respectivas telas. “Conceder acesso” abre a tela do sistema de Acesso ao uso; “Entender as permissões” abre a tela de boas-vindas/permissões com seta de voltar e botão “Concluir” retornando à Início; “Ativar” abre a solicitação/configuração de notificações do Android; ao retomar o app, os status de permissão são relidos. “Adicionar passatempo” no vazio abre o formulário em modo adicionar e, ao salvar, retorna à Início com o novo item. Rótulos de acessibilidade conforme `estilo-base-ciclo01.md`.

**Requisitos atendidos:** RF-01, RF-02 (abertura normal e erros de app/arquivo), RF-12 (bloqueio e aviso), RF-14 (nome exibido), RF-17 (caminho de gerenciamento), RF-18 (ícone e disponibilidade), RF-19 (arquivo vinculado na abertura), RNF-01, RNF-02, RNF-07.

## 2. Passatempos (nova)

**Arquivo de referência:** `11-passatempos-lista-claro-360x800` e `11-passatempos-lista-escuro-360x800` (novos). Estados sem imagem própria: vazio, carregando e erro de leitura.

**Layout:** top app bar com seta de voltar (retorna à Início) e título “Passatempos” em 20/26 sp peso 700. Sem Caco. Lista vertical rolável de cartões de gestão de passatempo, com 12 dp entre eles; rodapé fixo acima da área segura com botão primário “Adicionar passatempo” (52 dp, largura disponível) e padding inferior na lista para não cobrir os cartões. Cada cartão de gestão tem a mesma identificação do cartão de passatempo da Início (ícone do app de 40 dp, nome exibido 16/22 sp peso 600, nome do app 13/18 sp `textMuted` quando houver nome personalizado, indicador de problema em chip de 28 dp `dangerTint`/`onDangerTint` quando indisponível) e um rodapé com ações de texto alinhadas à direita: “Editar” em `accent` e “Remover” em `danger`, 16/20 sp peso 600, cada uma com alvo de 48 dp e 8 dp entre elas. O cartão em si não é acionável; apenas as ações são alvo de toque.

**Textos e estados:**
- **Lista (11):** três exemplos: “Meu livro” / “Nome do app”; “Nome do app”; “Meus exercícios” / “Nome do app” com chip “Arquivo indisponível”. Botão inferior “Adicionar passatempo” sempre visível no estado com dados.
- **Vazio (não gerado):** sem passatempos; sem Caco; título “Nenhum passatempo configurado” e corpo “Adicione um passatempo para começar.” centralizados; botão inferior “Adicionar passatempo” mantido; seta de voltar no topo.
- **Carregando (não gerado):** top app bar com seta e título; spinner de 32 dp em `accent` e legenda “Carregando passatempos...”; sem lista e sem botão inferior.
- **Erro de leitura (não gerado):** top app bar com seta e título; painel `dangerTint`/`onDangerTint` com título “Não foi possível ler seus passatempos”, corpo “Não conseguimos abrir as configurações dos passatempos. Tente novamente.” e botão primário “Tentar novamente”; sem lista e sem botão inferior.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; largura máxima de conteúdo 480 dp; lista rola verticalmente; sem outro ponto de quebra; cartões crescem com fonte ampliada e nomes quebram em até duas linhas.

**Tema:** claro e escuro com os tokens de `estilo-base-ciclo01.md`; fundo `bg`, cartões `surface`, borda 1 dp `border`, chip de problema em `dangerTint`/`onDangerTint`; “Editar” em `accent`, “Remover” em `danger`; botão inferior em `primary`/`onPrimary`.

**Comportamentos e interações:** “Editar” abre “Editar passatempo” com os dados atuais e origem “Passatempos”; “Remover” abre o diálogo “Remover passatempo?” (seção 5). Confirmada a remoção, o cartão some e a tela permanece em “Passatempos” atualizada; se era o último, mostra o estado vazio. Remover nunca apaga o arquivo do usuário, o CSV ou o histórico de sessões; a permissão persistente do arquivo é liberada quando não houver outro passatempo usando a mesma URI. “Adicionar passatempo” abre o formulário em modo adicionar; ao salvar, volta para “Passatempos” atualizada. A seta de voltar retorna à Início já atualizada. Lista rolável e cada cartão legível linearmente por leitor de tela; rótulos das ações “Editar [nome exibido]” e “Remover [nome exibido]”.

**Requisitos atendidos:** RF-01, RF-17, RF-18, RF-19 (remoção preserva arquivo/histórico), RNF-01, RNF-07.

## 3. Adicionar/editar passatempo (novo)

**Arquivo de referência:** `12-adicionar-passatempo-preenchido-claro-360x800` e `12-adicionar-passatempo-preenchido-escuro-360x800` (novos; estado preenchido do modo adicionar). Modo editar, formulário vazio, validações de arquivo e app/arquivo indisponível são especificados aqui e não têm imagem própria.

**Layout:** tela cheia em coluna única com top app bar (seta de voltar à esquerda; título “Adicionar passatempo” ou “Editar passatempo” em 20/26 sp peso 700). Sem Caco. Conteúdo rolável com as seções “Aplicativo”, “Nome da atividade” e “Arquivo vinculado”, cada uma com rótulo 13/18 sp peso 600 em `textMuted` e etiqueta em caixa alta 12/16 sp peso 700 à direita (“OBRIGATÓRIO” em Aplicativo; “OPCIONAL” em Nome da atividade e Arquivo vinculado). Barra inferior fixa acima da área segura com “Cancelar” (botão secundário) e “Salvar” (botão primário) lado a lado, 52 dp, 12 dp entre eles. No modo editar, ação destrutiva de texto “Remover passatempo” com ícone de lixeira em `danger` ao final do conteúdo rolável, antes da barra inferior. Sem teclado visível no mockup.

**Campos e estados:**
- **Aplicativo (obrigatório):** campo de seleção em cartão `surface` com raio 12 dp, borda 1 dp `border`, altura mínima 64 dp, ícone do app de 40 dp, nome do app em 16/22 sp peso 600 e `chevron_right` à direita. Vazio: ícone genérico, texto “Escolher app” em `textMuted` e apoio “Escolha um app para continuar.”; tocar abre “Escolher app”. Selecionado: ícone e nome do app; tocar de novo permite trocar. No modo editar com app indisponível: o texto do app continua visível e surge apoio em `dangerTint`/`onDangerTint` com título “App indisponível” e corpo “O app deste passatempo não está instalado, está desativado ou não pode ser aberto. Escolha outro app ou remova o passatempo.”; o campo continua tocável para trocar.
- **Nome da atividade (opcional):** campo de texto de linha única, 52 dp, raio 12 dp, borda 1,5 dp `outline`, foco com 2 dp em `accent`; apoio “Se ficar em branco, mostramos o nome do app.” à esquerda e contador “N/40” à direita (13/18 sp, `textMuted`). Limite de 40 caracteres após remover espaços das pontas; duplicados permitidos; campo vazio remove a personalização e exibe o nome do app.
- **Arquivo vinculado (opcional):**
  - **Sem arquivo:** cartão de arquivo vinculado com ícone de clipe, texto “Nenhum arquivo vinculado” em 16/22 sp peso 600 e ação de texto “Escolher arquivo” em `accent` (48 dp). Tocar abre o seletor de arquivos do Android (`ACTION_OPEN_DOCUMENT`), tela do sistema não redesenhada. Cancelar o seletor não altera o formulário.
  - **Arquivo selecionado:** mesmo cartão com ícone de arquivo, nome do arquivo em 16/22 sp peso 600 em até duas linhas (exemplo: “Meu livro.epub”), ações de texto “Trocar” e “Desvincular” em `accent` (48 dp, 8 dp entre elas). “Trocar” abre o seletor do sistema; “Desvincular” remove o vínculo e limpa o nome personalizado (o campo volta ao nome do app).
  - **Tipo não aceito pelo app escolhido:** erro inline `dangerTint`/`onDangerTint` com ícone de erro, título “Tipo de arquivo não aceito” e corpo “O app escolhido não abre este tipo de arquivo. Troque o arquivo ou desvincule para salvar.”; o vínculo não é salvo e “Salvar” fica desabilitado até trocar ou desvincular.
  - **MIME desconhecido:** aviso inline `warningTint`/`onWarningTint` com ícone de atenção, título “Tipo de arquivo desconhecido” e corpo “Não foi possível identificar o tipo deste arquivo. Você pode salvar, mas o app escolhido pode não abri-lo.”; o salvamento é permitido com o aviso.
  - **Provedor sem permissão persistente:** erro inline `dangerTint`/`onDangerTint` com ícone de erro, título “Sem permissão para o arquivo” e corpo “Não foi possível manter o acesso a este arquivo. Escolha outro arquivo.”; o vínculo não é salvo e “Salvar” fica desabilitado até trocar ou desvincular.
  - **No modo editar com arquivo indisponível/sem permissão:** erro inline `dangerTint`/`onDangerTint` com título “Arquivo indisponível” e corpo “O arquivo vinculado foi movido, apagado ou está sem permissão de leitura. Troque o arquivo ou desvincule.”; o vínculo inválido não é mantido ao salvar.
- **Nome preenchido pelo arquivo:** ao selecionar ou trocar o arquivo, o campo “Nome da atividade” é preenchido com o nome do arquivo sem a extensão final (ex.: “Meu livro.epub” → “Meu livro”), mantendo-o editável, apenas se o usuário ainda não tiver digitado manualmente no formulário atual; nome digitado manualmente no formulário atual não é sobrescrito. A origem do nome não é persistida: ao reabrir um passatempo e trocar o arquivo, o nome acompanha o novo arquivo. Desvincular o arquivo limpa o nome personalizado e volta ao nome do app.

**Validação, salvar e remover:**
- “Salvar” fica desabilitado sem app selecionado ou enquanto houver erro bloqueante de arquivo (tipo não aceito ou provedor sem permissão persistente). Não há bloqueio por nome vazio, por nome duplicado ou por tipo desconhecido (este mostra aviso).
- “Salvar” aplica o nome após remover espaços das pontas, persiste o passatempo e o vínculo válido, atualiza a exibição atual e as sessões seguintes e retorna à tela de origem já atualizada (Início, se aberto pelo diálogo de indisponibilidade; “Passatempos”, se aberto por “Editar” ou “Adicionar passatempo”; Início, se aberto pelo vazio). Sessões já registradas no CSV mantêm os nomes gravados.
- No modo editar, “Remover passatempo” abre o diálogo de remoção; confirmada, remove o passatempo e retorna à tela de origem atualizada, preservando arquivo do usuário, CSV e histórico. Cancelar o diálogo mantém o formulário.
- Voltar (seta ou botão do sistema) ou “Cancelar” com alterações não salvas abre o diálogo “Descartar alterações?”; sem alterações, volta direto para a origem. “Salvar” em andamento desabilita as ações até concluir (não há spinner próprio; usar estado desabilitado).

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; largura máxima de conteúdo 480 dp; rolagem vertical do conteúdo; a barra inferior acompanha a borda inferior respeitando a área segura e o teclado aberto (o conteúdo rola para o campo focado não ficar coberto); cartões e campos crescem com fonte ampliada; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base-ciclo01.md`; fundo `bg`, campos e cartões `surface` ou transparentes com bordas conforme componente; foco em `accent`; erros em `dangerTint`/`onDangerTint`; aviso de MIME desconhecido em `warningTint`/`onWarningTint`; sem Caco.

**Comportamentos e interações:** seleção de app em tela dedicada; abrir o seletor de arquivos do sistema não altera o formulário se cancelado; a permissão persistente de leitura é solicitada ao selecionar o arquivo (`takePersistableUriPermission`); trocar/desvincular libera a permissão quando a URI não estiver mais referenciada por outro passatempo; o arquivo nunca é copiado nem lido; a pasta do CSV não é afetada. Rótulos de acessibilidade para campos, obrigatoriedade, contador, ações de arquivo com o nome do arquivo, erros e avisos anunciados; ordem de foco lógica.

**Requisitos atendidos:** RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

## 4. Escolher app (nova, sem imagem gerada)

**Layout:** top app bar com seta de voltar e título “Escolher app” em 20/26 sp peso 700. Sem Caco. Lista vertical rolável de apps lançáveis instalados, em cartão agrupado (`surface`, raio 16 dp, borda 1 dp `border`) com linhas separadas por divisores; cada linha tem alvo mínimo de 64 dp, ícone do app de 40 dp à esquerda e nome do app em 16/22 sp peso 500/600. Seleção única: o app atual mostra check em `accent` à direita (e fundo `accentTint` discreto, se necessário); sem seta. Tocar num app seleciona-o e retorna imediatamente ao formulário com o app preenchido; tocar no app já selecionado apenas retorna. Sem campo de busca nesta versão.

**Textos e estados:** carregando: spinner de 32 dp em `accent` e legenda “Carregando apps...”; lista vazia: título “Nenhum app disponível” e corpo “Não encontramos apps que possam ser abertos pelo Retome.”, sem Caco e com seta de voltar no topo; erro: painel `dangerTint`/`onDangerTint` com título “Não foi possível listar os apps”, corpo “Não conseguimos ler os apps instalados. Tente novamente.” e botão primário “Tentar novamente”.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20/24 dp; coluna única; largura máxima 480 dp; lista rola verticalmente; linhas e fontes ampliadas crescem sem cortar o nome do app.

**Tema:** claro e escuro com os tokens de `estilo-base-ciclo01.md`; fundo `bg`, cartão `surface`; ícones de app reais em tempo de execução (placeholder genérico nos mockups); seleção com check + `accentTint`; sem Caco.

**Comportamentos e interações:** a lista contém apenas apps lançáveis instalados, obtidos do Android; ao escolher, o formulário recebe nome e pacote do app e fecha esta tela; o app selecionado é anunciado pelo leitor de tela como “Selecionado”; voltar sem escolher mantém o app atual do formulário; erro permite “Tentar novamente”.

**Requisitos atendidos:** RF-02, RF-17, RF-18, RNF-01, RNF-07.

## 5. Diálogos e estados não gerados como imagem

Os diálogos seguem o componente Dialog de `estilo-base-ciclo01.md`: superfície `surface`, raio 24 dp, padding 24 dp, scrim de 32% preto, título 20/26 sp peso 600, corpo 15/22 sp, ações alinhadas à direita, foco preso, fechamento por “Cancelar” ou voltar do sistema; ação destrutiva preenchida em `danger`/`onDanger`.

- **Passatempo indisponível:** aberto ao tocar num cartão com indicador de problema na Início (não inicia sessão). Título “Passatempo indisponível”; corpo conforme o motivo: app indisponível — “O app deste passatempo não está instalado, está desativado ou não pode ser aberto.”; arquivo indisponível — “O arquivo vinculado foi movido, apagado ou está sem permissão de leitura.”; tipo não aceito — “O app escolhido não aceita o tipo deste arquivo.”. Ações: “Cancelar” (texto) e “Editar” (primário). “Editar” abre “Editar passatempo” com origem na Início; “Cancelar” fecha sem iniciar sessão. Não oferece remover direto; a remoção fica na tela de edição/Passatempos.
- **Não foi possível abrir o passatempo:** aberto quando a abertura do app/arquivo falha em tempo de execução. Título “Não foi possível abrir o passatempo”; corpo “O app ou o arquivo não pôde ser aberto. Verifique o passatempo ou tente novamente.”; ações “Cancelar” (texto) e “Editar” (primário). Nenhuma sessão começa nem é registrada; a disponibilidade é recalculada ao fechar.
- **Remover passatempo?:** aberto por “Remover” no cartão de gestão ou por “Remover passatempo” no formulário de edição. Título “Remover passatempo?”; corpo “O passatempo será removido da lista. O arquivo do usuário, o CSV e o histórico de sessões não serão apagados.”; ações “Cancelar” (texto) e “Remover” (destrutivo preenchido). Confirmar remove apenas o passatempo, libera a permissão persistente do arquivo quando não houver outra referência e volta para a origem atualizada; cancelar mantém tudo.
- **Descartar alterações?:** aberto ao voltar ou “Cancelar” com alterações não salvas no formulário. Título “Descartar alterações?”; corpo “As alterações não salvas serão perdidas.”; ações “Continuar editando” (texto) e “Descartar” (destrutivo preenchido). “Descartar” volta para a origem sem salvar.
- **Estados de validação e permissão já descritos:** erros/avisos inline do formulário (seção 3), painel de bloqueio e aviso de notificações da Início (seção 1), erro de leitura das configurações em Início/Passatempos (seções 1 e 2) e estados de “Escolher app” (seção 4). Todos usam `dangerTint`/`onDangerTint` ou `warningTint`/`onWarningTint`, com ícone + texto, sem depender só de cor.

**Requisitos atendidos:** RF-02, RF-12, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

## Imagens de referência do ciclo 01

As imagens claras serão geradas/editadas no Stitch conforme `docs/design/prompts-telas-ciclo01.md`; as escuras serão derivadas dos HTMLs claros pela troca dos tokens de `estilo-base-ciclo01.md`, sem mudar layout nem componentes. Nomes no padrão `NN-tela-estado-tema-tamanho.png`, em `docs/design/telas/`.

| Arquivo | Tela/estado representado | Tema | Tamanho | Relação com o ciclo anterior | Requisitos atendidos |
|---|---|---|---|---|---|
| `08-inicio-lista-claro-360x800.png` | Início — lista de passatempos (com item com problema) | claro | 360×800 dp (base) | substitui `02-inicio-padrao-claro-360x800.png` | RF-01, RF-02, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `08-inicio-lista-escuro-360x800.png` | Início — lista de passatempos (com item com problema) | escuro | 360×800 dp (base) | substitui `02-inicio-padrao-escuro-360x800.png` | RF-01, RF-02, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `09-inicio-vazio-claro-360x800.png` | Início — vazio | claro | 360×800 dp (base) | novo | RF-01, RF-17, RNF-01, RNF-07 |
| `09-inicio-vazio-escuro-360x800.png` | Início — vazio | escuro | 360×800 dp (base) | novo | RF-01, RF-17, RNF-01, RNF-07 |
| `10-inicio-bloqueado-claro-360x800.png` | Início — bloqueado por falta de Acesso ao uso | claro | 360×800 dp (base) | substitui `03-inicio-bloqueado-claro-360x800.png` | RF-01, RF-12, RF-17, RF-18, RNF-01, RNF-07 |
| `10-inicio-bloqueado-escuro-360x800.png` | Início — bloqueado por falta de Acesso ao uso | escuro | 360×800 dp (base) | substitui `03-inicio-bloqueado-escuro-360x800.png` | RF-01, RF-12, RF-17, RF-18, RNF-01, RNF-07 |
| `11-passatempos-lista-claro-360x800.png` | Passatempos — lista de gestão | claro | 360×800 dp (base) | novo | RF-01, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `11-passatempos-lista-escuro-360x800.png` | Passatempos — lista de gestão | escuro | 360×800 dp (base) | novo | RF-01, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `12-adicionar-passatempo-preenchido-claro-360x800.png` | Adicionar passatempo — formulário preenchido | claro | 360×800 dp (base) | novo | RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `12-adicionar-passatempo-preenchido-escuro-360x800.png` | Adicionar passatempo — formulário preenchido | escuro | 360×800 dp (base) | novo | RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |

Observações: `04-inicio-editar-nome-claro/escuro-360x800.png` fica obsoleto (a edição de nome agora é no formulário) e as telas `01`, `05`, `06` e `07` permanecem sem alteração. Sem imagem própria neste ciclo: vazio/carregando/erro de “Passatempos”, “Editar passatempo”, “Escolher app”, diálogos, aviso de notificações, carregando/erro da Início e validações de arquivo; todos estão especificados em texto neste arquivo.

## Lacunas nos requisitos

- **Ordem dos passatempos:** a especificação não define ordenação; o design assume ordem de criação e nenhuma reordenação nesta versão.
- **Erro de abertura em tempo de execução:** a mensagem e o fluxo de feedback não estão definidos; o design assume o diálogo “Não foi possível abrir o passatempo” com “Cancelar” e “Editar”, sem iniciar sessão nem registrar sessão fantasma.
- **Salvar com erro bloqueante de arquivo:** RF-19 diz para não salvar o vínculo quando o tipo conhecido não é aceito ou o provedor não dá permissão persistente; o design assume manter “Salvar” desabilitado até o usuário trocar ou desvincular o arquivo, em vez de salvar o passatempo silenciosamente sem o vínculo. Confirmar se essa é a intenção.
- **Textos de estados não previstos:** mensagens de vazio da Início/Passatempos, carregando, erro de leitura das configurações, rótulos de problema, painel de bloqueio, avisos de validação e diálogos foram propostos pelo design e precisam ser confirmados na consolidação.
- **Visibilidade da ação “Editar” na Início:** o design assume exibi-la apenas quando há passatempos e a leitura das configurações terminou (oculta em vazio, carregando e erro).
- **Boas-vindas abertas pela Início:** o contrato anterior só previa a abertura por Configurações; o design assume que, aberta por “Entender as permissões” na Início bloqueada, a tela de boas-vindas usa seta de voltar e botão “Concluir”, retornando à Início.
- **Falha ao salvar a configuração do passatempo:** comportamento de erro de armazenamento ao salvar o formulário não está definido nem desenhado neste ciclo.
- **Nomes longos:** a especificação não define o limite visual de nomes de app (rótulo do Android) ou de arquivo; o design assume até duas linhas com reticências apenas se excederem, mantendo o nome completo no rótulo de acessibilidade.
- **Preenchimento do nome ao escolher arquivo:** a especificação não define a interação entre nome e arquivo; o design assume preencher “Nome da atividade” com o nome do arquivo sem a extensão final ao selecionar/trocar o arquivo, sem sobrescrever edição manual do formulário atual, e limpar o nome personalizado ao desvincular.
- **Busca em “Escolher app”:** não há requisito de busca; a tela é apenas uma lista rolável de apps lançáveis.

## Ideias fora de escopo

- Ícones predefinidos e imagem personalizada por passatempo (V2), explicitamente adiados no briefing.
- Busca, filtro, ordenação, reordenação ou edição em massa de passatempos; duplicar passatempo.
- Ações de editar/remover ou menu de contexto diretamente no cartão da Início (fora do modelo aprovado com a tela “Passatempos”).
- Indicador do arquivo vinculado no cartão da Início (ícone de clipe ou nome do arquivo).
- Geração de imagens de referência no Stitch para “Escolher app”, “Editar passatempo”, diálogos, aviso de notificações, carregamento/erro e validações de arquivo neste ciclo (ficaram em texto).
- Backup, importação/exportação da configuração de passatempos ou sincronização entre aparelhos.
- Widget, atalho direto para um passatempo ou ações na notificação persistente.
