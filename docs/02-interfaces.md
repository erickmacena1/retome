# Interfaces e contrato visual — Retome

Versão: 1.1 — 2026-12-22

Este documento é o contrato textual de interfaces do Retome. As imagens em `docs/design/telas/` e `docs/design/icones/` são a referência visual; em caso de divergência, vale este texto e a divergência deve ser questionada antes de alterar a implementação. Os entregáveis originais do designer permanecem em `docs/design/`.

## Plataforma, escopo e jornadas

- **Plataforma:** celular Android em modo retrato, larguras de 360 a 430 dp, base de referência de 360 × 800 dp; app pessoal no Samsung com Android 16; interface em português do Brasil.
- **Tema:** claro e escuro, seguindo o tema do sistema.
- **Jornadas:** iniciar leitura em dois toques (abrir o Retome e tocar no cartão do passatempo); sessão ativa monitorada em segundo plano com notificação persistente e avisos de bloco; encerramento automático ao sair do app associado ou bloquear a tela, com notificação final e registro no CSV; consultar histórico por Dia/Semana/Mês, ver total por atividade e lista de sessões e exportar o CSV; configurar intervalo, pasta do CSV e permissões; primeira execução com boas-vindas e explicação das permissões.
- **Telas do sistema:** seletor de pastas, folha de compartilhamento, telas de permissão e notificações são exibidos pelo Android e não são redesenhados.

## Estilo base e tokens visuais

### Identidade e tom

- **Direção:** “Papel e tinta” — acolhedora, calma, natural e editorial, com personalidade gráfica vinda do Caco.
- **Promessa visual:** uma interface calma, silenciosa e espaçosa; o passatempo escolhido é sempre o protagonista da Início, sem ruído e sem confirmação.
- **Tom de voz:** curto, direto e gentil em pt-BR; orienta sem culpar, sem gamificação e sem exclamações em excesso.
- **Referências:** identidade compartilhada do Caco em grafismo expressivo (traço preto artesanal, áreas preenchidas e espaços transparentes); a interface usa formas limpas e funcionais, sem imitar o traço à mão nos componentes.
- **Plataforma:** Android nativo, celular em retrato, tema claro/escuro seguindo o sistema, sem login, backend ou internet.

### Paleta

#### Tema claro

| Token | Hex | Uso |
|---|---|---|
| `bg` | `#F5F2EB` | Fundo de tela (papel quente) |
| `surface` | `#FFFDF9` | Cartões, dialogs e superfícies elevadas |
| `surfaceMuted` | `#ECE6DA` | Controles agrupados, skeleton e estados neutros |
| `text` | `#171717` | Texto principal, títulos e tinta |
| `textMuted` | `#57524A` | Texto secundário e legendas |
| `border` | `#D8D1C4` | Bordas discretas de cartões e divisores |
| `outline` | `#6B655B` | Contornos de campos, botões secundários e foco de estrutura |
| `primary` / `onPrimary` | `#171717` / `#FFFDF9` | Botão primário e ação principal |
| `accent` | `#4E7385` | Links, ícones de destaque, seleção e informação |
| `accentTint` / `onAccentTint` | `#DDE8ED` / `#171717` | Fundo de destaque suave e status “Concedida” |
| `warning` | `#D5AD58` | Realce de atenção e borda de estado pendente |
| `warningTint` / `onWarningTint` | `#F6EACD` / `#5B430D` | Fundo de aviso e status “Pendente” |
| `danger` | `#B24B3C` | Erro, status “Negada” e ação destrutiva |
| `onDanger` | `#FFFDF9` | Texto sobre botão destrutivo |
| `dangerTint` / `onDangerTint` | `#F7DDD8` / `#7A2C22` | Fundo de erro e status “Negada” |

#### Tema escuro

| Token | Hex | Uso |
|---|---|---|
| `bg` | `#171717` | Fundo de tela (tinta) |
| `surface` | `#232220` | Cartões, dialogs e superfícies elevadas |
| `surfaceMuted` | `#2D2B27` | Controles agrupados, skeleton e estados neutros |
| `text` | `#F5F2EB` | Texto principal e tinta clara |
| `textMuted` | `#BDB6A8` | Texto secundário e legendas |
| `border` | `#3D3A33` | Bordas discretas de cartões e divisores |
| `outline` | `#8E8779` | Contornos de campos, botões secundários e foco de estrutura |
| `primary` / `onPrimary` | `#F5F2EB` / `#171717` | Botão primário e ação principal |
| `accent` | `#9EBFCE` | Links, ícones de destaque, seleção e informação |
| `accentTint` / `onAccentTint` | `#263840` / `#F5F2EB` | Fundo de destaque suave e status “Concedida” |
| `warning` | `#E1BC6B` | Realce de atenção e borda de estado pendente |
| `warningTint` / `onWarningTint` | `#3B3120` / `#F3DFB0` | Fundo de aviso e status “Pendente” |
| `danger` | `#E58F7F` | Erro, status “Negada” e ação destrutiva |
| `onDanger` | `#171717` | Texto sobre botão destrutivo |
| `dangerTint` / `onDangerTint` | `#3D2421` / `#F6C4BA` | Fundo de erro e status “Negada” |

#### Papéis e regras de cor

- Azul acinzentado (`accent`) é a cor de interação e informação; amarelo mostarda (`warning`) marca atenção e pendência; vermelho queimado (`danger`) é reservado a erro e ação destrutiva.
- O Caco nunca é colorido com cores de acento: usa tinta preta (`#171717`) no tema claro e tinta clara (`#F5F2EB`) no escuro, sempre com áreas transparentes.
- Status nunca dependem só de cor: sempre têm ícone + texto (“Concedida”, “Pendente”, “Negada”).
- Não usar gradientes, vidro, sombras fortes nem cores fora da paleta.

### Tipografia

- **Família:** Plus Jakarta Sans (Google Fonts) para toda a interface, com fallback para sans-serif do sistema; números tabulares (`tabular-nums`) em tempos e durações.
- **Escala:**
  - Hero / nome da atividade: 32/36 sp, peso 700.
  - Título de boas-vindas / destaque: 28/34 sp, peso 700.
  - Título de tela (topo): 20/26 sp, peso 700.
  - Título de seção: 18/24 sp, peso 600.
  - Título de cartão / item: 16/22 sp, peso 600.
  - Corpo: 16/24 sp, peso 400; corpo secundário: 14/20 sp, peso 400/500.
  - Botão: 16/20 sp, peso 600; rótulo de status: 13/18 sp, peso 600.
  - Legenda: 12/16 sp, peso 500; rótulo de seção em caixa alta: 12/16 sp, peso 700, letter-spacing 0.06em.
- **Regras:** textos em pt-BR com acentuação correta; sem caixa alta em frases longas; títulos podem quebrar em até duas linhas; nunca truncar rótulos de ação ou status com reticências.

### Espaçamento e grade

- Grade base de 4 dp; ritmo vertical em 8, 12, 16, 24 e 32 dp.
- Coluna única; margem lateral de 20 dp em 360–399 dp e 24 dp a partir de 400 dp; largura máxima de conteúdo 480 dp, centralizada.
- Tamanho de referência: 360 × 800 dp; layouts fluidos de 360 a 430 dp de largura, sem mudança de estrutura ou número de colunas; telas com muito conteúdo rolam verticalmente.
- Área de toque mínima de 48 × 48 dp; botões primários com 52 dp de altura; linhas de lista com 56 dp mínimas; espaçamento mínimo de 8 dp entre alvos.
- Respeitar as barras do sistema (status e navegação) como chrome do Android; não desenhar barras próprias.

### Raios, bordas e sombras

- Botões, campos e controles segmentados: raio 12 dp; segmento interno do controle segmentado: raio 10 dp.
- Cartões: raio 16 dp; cartão de destaque da Início: raio 20 dp.
- Dialogs: raio 24 dp; chips: raio total (999 dp).
- Cartões com 1 dp de borda `border`; cartões de alerta/erro com 1,5 dp da cor semântica; botões secundários com 1,5 dp de `outline`.
- Sem sombra em cartões; sombra discreta apenas em dialogs (elevação 2) e nunca como principal separação visual. No tema escuro, usar bordas em vez de sombra.

### Componentes recorrentes

- **Top app bar:** altura 56 dp; seta de voltar à esquerda em telas secundárias; título da tela em 20/26 sp, peso 700; ação textual à direita opcional (ex.: “Exportar”), com alvo de 48 dp.
- **Botão primário:** preenchido em `primary`, texto `onPrimary`, 52 dp de altura, raio 12 dp; estado desabilitado em `surfaceMuted` com texto `textMuted` e borda `border`.
- **Botão secundário:** contorno 1,5 dp `outline`, fundo transparente, texto `text`; mesma altura e raio do primário.
- **Botão de texto:** apenas rótulo em `accent` ou `text`, alvo de 48 dp, sem caixa.
- **Cartão:** `surface`, borda 1 dp `border`, raio 16 dp, padding de 16–20 dp.
- **Cartão de destaque (Início):** `surface`, raio 20 dp, padding de 24 dp; é o alvo principal de toque para iniciar a sessão, sem botão de confirmação separado; o ícone de editar nome é um alvo separado de 48 dp no canto superior direito e não inicia a sessão.
- **Controle segmentado:** trilho em `surfaceMuted`, raio 12 dp, altura 48 dp; segmento selecionado em `primary` com texto `onPrimary`; segmentos não selecionados em `textMuted`.
- **Chip de status:** pílula de 28–32 dp de altura, ícone de 16 dp + rótulo 13/18 sp peso 600; cores conforme seção de acessibilidade.
- **Linha de lista:** ícone 24 dp à esquerda, título 16/22 sp peso 500, subtítulo 13/18 sp em `textMuted`, seta à direita; alvo de 56 dp.
- **Campo numérico:** altura 52 dp, borda 1,5 dp `outline`, raio 12 dp, sufixo “min” em `textMuted`; foco com borda `accent` de 2 dp; acompanhado de botões − e + de 48 dp.
- **Campo de texto:** altura 52 dp, borda 1,5 dp `outline`, raio 12 dp, rótulo e texto de apoio em 13/18 sp `textMuted`; foco com borda `accent` de 2 dp; linha única.
- **Aviso inline:** fundo `warningTint` com texto `onWarningTint`, ícone de 20 dp, texto 14/20 sp; não bloqueia a ação principal.
- **Erro inline / painel de erro:** fundo `dangerTint` com texto `onDangerTint`, ícone de 20–24 dp; ações “Tentar novamente” (primária) e “Escolher outra pasta” / “Abrir Configurações” (secundária/texto).
- **Dialog:** superfície `surface`, raio 24 dp, padding de 24 dp, scrim de 32% preto; título 20/26 sp peso 600, corpo 15/22 sp; ações alinhadas à direita, destrutiva em `danger`.
- **Indicador de carregamento:** spinner circular de 32 dp em `accent` com legenda 14/20 sp em `textMuted`.
- **Movimento:** transições de estado de 150–200 ms com curva padrão; sem animação essencial; respeitar a opção de reduzir movimento do sistema.

### Iconografia e personagem

- **Ícones funcionais:** Material Symbols Rounded, lineares, 24 dp (20 e 28 dp em casos específicos), traço consistente; nunca usar emoji como ícone.
- **Caco:** sagui-de-tufo-branco em grafismo expressivo, contorno preto grosso e irregular, áreas pretas preenchidas, áreas internas e externas transparentes (o fundo da tela aparece através do personagem), sem preenchimento branco sólido, sem gradiente, sem sombra e sem 3D.
- **Onde o Caco aparece:** ilustração na tela de boas-vindas/permissões; ilustração no estado vazio do Histórico; símbolo pequeno e simplificado no cabeçalho da Início ao lado do nome “Retome”. Não aparece nas demais telas, estados de erro, carregamento ou Configurações.
- **Variação de tema:** no tema claro, tinta `#171717`; no tema escuro, tinta `#F5F2EB` (versão clara alternativa autorizada pelo guia).
- **Uso seguro:** as ilustrações geradas nas telas são referências/placeholders; usar a ficha V2 (`docs/design/referencias/ficha.png`) como referência principal e substituir por arte final tratada quando disponível, sem moldura e sem fundo próprio.

### Acessibilidade e contraste

- Contraste verificado: texto principal sobre fundo 16,04:1 (claro) e 16,04:1 (escuro); texto secundário 6,93:1/8,90:1; `accent` como texto 4,56:1/9,22:1; texto `onDanger` sobre `danger` 5,21:1 (claro) e 7,31:1 (escuro); textos de chips de status ≥7,37:1.
- Todo texto normal deve ter contraste mínimo 4,5:1 e texto grande mínimo 3:1; componentes e ícones essenciais, 3:1.
- Não usar apenas cor para status, seleção ou erro; sempre acompanhar de ícone e/ou texto.
- Alvos de toque mínimos de 48 dp; permitir que botões e linhas cresçam com fonte ampliada, sem cortar texto; suportar escala de fonte do Android e rolagem vertical.
- Rótulos de acessibilidade em pt-BR para ações, controles e status; o cartão da Início é um botão acessível com rótulo “Iniciar sessão de [nome exibido da atividade]” e o ícone de lápis é anunciado como “Editar nome da atividade”.
- Ordem de foco lógica, títulos de tela anunciados e foco visível de 2 dp em `accent`.

## Telas, modelo de dados e comportamentos

Contrato visual das telas de referência de `docs/design/prompts-telas.md`, seguindo os fundamentos de `docs/design/estilo-base.md`. São 4 áreas funcionais e 7 telas de referência no tema claro (`01`–`07`), na base de 360 × 800 dp, fluídas de 360 a 430 dp, em português do Brasil. As 14 imagens finais (7 claras + 7 escuras derivadas pela troca dos tokens de `estilo-base.md`, sem mudar estrutura nem layout) estão em `docs/design/telas/` e os HTMLs adaptados em `docs/design/telas/html/`; os estados não gerados como imagem estão especificados abaixo e usam os componentes recorrentes.

### Modelo de passatempo, nome exibido e CSV

- Cada item de passatempo tem um **nome do app** (rótulo do aplicativo em tempo de execução, exibido por padrão; nunca fixado no código) e um **nome da atividade** opcional, digitado pelo usuário.
- **Nome exibido:** é o nome da atividade quando preenchido; caso contrário, é o nome do app. Quando há nome de atividade personalizado, o nome do app aparece como informação secundária (no cartão da Início e no Histórico). Sem nome personalizado, aparece apenas o nome do app.
- **Nesta versão** existe um único passatempo configurado no app; o cartão e o Histórico já são desenhados para repetir o padrão para outros itens no futuro, mas o gerenciamento de vários apps fica fora das telas.
- **Nome do app nos mockups:** os prompts usam literalmente “Nome do app” como placeholder do nome real e um ícone genérico de app (quadrado arredondado com glifo abstrato); nenhuma marca real é exibida. **“Meu livro”** é exemplo de nome de atividade digitado pelo usuário.
- **CSV:** cada sessão registra o nome do app (`aplicativo`), o nome personalizado da atividade (`atividade`, vazio quando não houver), início, fim e duração em segundos; o schema e as regras completas estão em `docs/01-especificacao.md` (RF-08). Os timestamps são ISO 8601 em UTC com milissegundos e o campo `inicio` é o identificador natural do registro; a interface exibe os horários no fuso local. A interface não edita o CSV.

### 1. Boas-vindas e permissões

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

### 2. Início

**Arquivos de referência:** `02-inicio-padrao-claro-360x800`, `03-inicio-bloqueado-claro-360x800`, `04-inicio-editar-nome-claro-360x800` (os arquivos escuros derivados usarão `escuro` no lugar de `claro`).

**Layout:** cabeçalho com símbolo pequeno e simplificado do Caco em tinta à esquerda e wordmark “Retome”; sem barra inferior de navegação. Cartão de destaque do passatempo ocupando o centro, com rótulo “PASSATEMPO”, título com o nome exibido, botão de ícone de lápis no canto superior direito (alvo de 48 dp, sem texto), texto “Toque para iniciar a sessão.”, chip informativo “Blocos de N min” com ícone de relógio e indicação visual de toque (seta). Quando há nome de atividade personalizado, uma linha secundária logo abaixo do título mostra o nome do app em `textMuted`. Abaixo, um cartão agrupado com duas linhas separadas: “Histórico” (ícone de relógio, subtítulo “Sessões e totais”, seta) e “Configurações” (ícone de ajustes, subtítulo “Blocos, CSV e permissões”, seta). O valor dos blocos acompanha o intervalo configurado.

**Textos e estados:**
- **Padrão (02):** Acesso ao uso e notificações concedidos; o cartão da Início é o alvo de toque que abre o app associado e inicia a sessão, sem confirmação nem escolha de duração; o lápis é um alvo separado que abre o diálogo de edição e não inicia a sessão. No mockup não há nome personalizado, então o título é o placeholder “Nome do app”; com nome personalizado, o título passa a ser o nome da atividade e o nome do app aparece como linha secundária.
- **Bloqueado (03):** Acesso ao uso pendente ou negado. O cartão mantém o título exibido, ganha borda de 1,5 dp em tom de atenção e chip “Acesso ao uso pendente” (ou “Acesso ao uso negado”); corpo “Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo.”; botão principal “Conceder acesso” e link “Entender as permissões”. O corpo do cartão não é acionável e nenhuma sessão começa; o lápis continua habilitado para editar o nome. As linhas de Histórico e Configurações continuam ativas.
- **Diálogo de edição de nome (04):** Home padrão escurecida por scrim de 32%, com diálogo modal centralizado de raio 24 dp. Título “Nome da atividade”; linha somente leitura com ícone genérico do app, rótulo “Aplicativo” e o nome do app; campo de texto de linha única rotulado “Nome da atividade”, preenchido com o nome personalizado atual (exemplo “Meu livro”; vazio quando não há nome personalizado) e texto de apoio “Se ficar em branco, mostramos o nome do app.”; ações alinhadas à direita: “Cancelar” (botão de texto) e “Salvar” (botão primário preenchido em tinta). Sem teclado visível no mockup.
- **Aviso de notificações (não gerado):** Acesso ao uso concedido e notificações pendentes ou negadas. O cartão da Início permanece ativo; acima dele aparece um aviso inline não bloqueante, em tom de atenção, com ícone de sino desligado, texto “Notificações desativadas. O tempo decorrido e os avisos de bloco não serão exibidos.” e ação “Ativar”. O aviso não tem fechar e permanece enquanto a permissão não for concedida.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; o cartão de destaque se expande na largura disponível; o diálogo se adapta à largura com margem mínima de 24 dp e não estoura em 360 dp; rolagem vertical apenas quando necessário por fonte ampliada; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; Caco do cabeçalho em `#171717` no claro e `#F5F2EB` no escuro; fundo `bg`, cartões `surface`; o cartão bloqueado usa `warning` na borda/chip; o aviso de notificações usa `warningTint`/`onWarningTint`; o diálogo usa `surface` com scrim de 32% preto.

**Comportamentos e interações:** toque no cartão ativo inicia imediatamente a abertura do app associado e a sessão (sem confirmação); só existe uma sessão por vez e, como voltar ao Retome encerra a sessão pelo RF-06, não há tela de sessão ativa no app. O lápis abre o diálogo de nome; a linha do app é somente informativa e não editável nesta versão. “Salvar” com texto aplica o nome exibido na Início, no Histórico e nas próximas sessões; salvar em branco remove o nome personalizado e volta ao nome do app; “Cancelar” ou voltar do sistema fecha sem alterar. Sessões já registradas mantêm o nome gravado no CSV. O nome da atividade é texto de linha única, com até 40 caracteres após remover espaços das pontas; duplicados são permitidos. “Conceder acesso” abre a tela do sistema de Acesso ao uso; “Entender as permissões” abre a tela de boas-vindas/permissões; “Ativar” abre a permissão/configuração de notificações do Android. Ao retomar o app, os status de permissão são atualizados. As linhas “Histórico” e “Configurações” navegam para as respectivas telas. O cartão é um botão acessível com rótulo “Iniciar sessão de [nome exibido da atividade]”; o lápis é anunciado como “Editar nome da atividade”; quando bloqueado, o cartão é anunciado como indisponível e o botão “Conceder acesso” conduz a ação. O diálogo prende o foco e pode ser fechado por “Cancelar” ou pelo botão de voltar.

**Requisitos atendidos:** RF-01, RF-02, RF-06 (retorno ao app encerra a sessão antes de mostrar a Início), RF-12, RF-13, RF-14, RNF-01, RNF-07.

### 3. Histórico

**Arquivos de referência:** `05-historico-vazio-claro-360x800`, `06-historico-dados-claro-360x800` (os arquivos escuros derivados usarão `escuro` no lugar de `claro`). `06` usa o período Semana como imagem de referência de “com dados”; Dia, Mês, carregando e erro não têm arquivo próprio e são especificados abaixo.

**Layout:** top app bar com seta de voltar, título “Histórico” e ação textual “Exportar” com ícone de compartilhar à direita (habilitada apenas quando há dados). Em “com dados”: controle segmentado “Dia | Semana | Mês” com segmento selecionado preenchido em tinta; cartão de resumo com rótulo do período e intervalo de datas, tempo total em destaque com números tabulares e legenda de quantidade de sessões; seção “Por atividade” com uma linha por atividade do período, exibindo o nome da atividade como título principal ou, na ausência dele, o nome do app, o nome do app como texto secundário quando houver nome personalizado, e o total do período à direita; seção “Sessões” com lista agrupada por dia, cada sessão mostrando horário de início, nome exibido e duração. Sem gráficos.

**Textos e estados:**
- **Carregando (não gerado):** top app bar com “Exportar” desabilitado; indicador circular em `accent` e legenda “Carregando sessões...” no centro; sem controle segmentado nem cartões.
- **Vazio (05):** top app bar com “Exportar” desabilitado; ilustração do Caco em tinta ao centro (expressão calma; placeholder permitido); título “Nenhuma sessão registrada ainda”; corpo “Quando você iniciar um passatempo pelo Retome, suas sessões aparecem aqui.”; botão secundário “Ir para o Início”; sem controle segmentado nem resumo.
- **Com dados (06):** o arquivo de referência usa o período Semana. Períodos do calendário local: Dia = hoje (“Hoje · 20 dez”, exemplo “50 min”, “2 sessões”, linha de atividade “Meu livro” com secundário “Nome do app” e total “50 min”); Semana = segunda a domingo (“Esta semana · 14–20 dez”, exemplo “2 h 10 min”, “8 sessões”, linha de atividade “Meu livro” / “Nome do app” com total “2 h 10 min”, sessões agrupadas em “Hoje, 20 dez” e “Ontem, 19 dez”); Mês = mês atual (“Este mês · dezembro”, exemplo “9 h 25 min”, “34 sessões”, linha de atividade “Meu livro” / “Nome do app” com total “9 h 25 min”, lista agrupada por dia). Dia usa “Hoje · [data]”, Semana usa “Esta semana · [início]–[fim]” e Mês usa “Este mês · [mês]”. Sessões com menos de 1 minuto não são registradas nem exibidas; os horários são exibidos no fuso local a partir dos timestamps UTC do CSV; totais são exibidos em horas e minutos inteiros arredondados para baixo. “Exportar” habilitado.
- **Erro de leitura (não gerado):** top app bar com “Exportar” desabilitado; painel de erro com ícone em tom de erro, título “Não foi possível ler o arquivo de sessões”, corpo “Não conseguimos abrir o sessoes.csv na pasta atual. Verifique se o arquivo existe ou escolha outra pasta.”; botão principal “Tentar novamente” e botão secundário “Abrir Configurações”; sem controle segmentado.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; em “com dados”, o conteúdo rola verticalmente (resumo, atividade e lista) e a top app bar permanece no topo; a lista cresce conforme o número de sessões; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; nenhum Caco em carregando/erro; no vazio, Caco em `#171717` no claro e `#F5F2EB` no escuro; cartões em `surface`; painel de erro em `dangerTint`/`onDangerTint`; segmento ativo em `primary`/`onPrimary`.

**Comportamentos e interações:** a leitura do CSV atual acontece ao entrar na tela e ao retomar o app; o estado “Carregando” aparece enquanto a leitura não termina. “Tentar novamente” relê o CSV e sai do erro; “Abrir Configurações” navega para Configurações. Alternar Dia/Semana/Mês filtra os dados já lidos, sem nova leitura do arquivo; os três períodos reutilizam o mesmo componente de resumo, atividade e lista. A seção “Por atividade” agrupa pelo nome do app e pelo nome da atividade registrado em cada sessão; quando o nome da atividade existe, ele é o texto principal e o nome do app fica como secundário; sem nome personalizado, o nome do app é o texto principal. Sessões e totais refletem os nomes gravados em cada registro. “Exportar” compartilha o `sessoes.csv` atual pela folha de compartilhamento do Android (tela do sistema, não redesenhada); fica desabilitado em vazio, carregando e erro. “Ir para o Início” volta à Início; a seta de voltar também retorna à Início. A lista é rolável e cada sessão é legível linearmente por leitor de tela.

**Requisitos atendidos:** RF-08 (leitura do CSV), RF-09, RF-10, RF-07 (padrão de exibição de duração em minutos), RF-01 (navegação), RNF-01, RNF-07.

### 4. Configurações

**Arquivo de referência:** `07-configuracoes-padrao-claro-360x800` (o arquivo escuro derivado será `07-configuracoes-padrao-escuro-360x800`). Os estados de pendências, erro de escrita do CSV e conflito de arquivo não têm arquivo próprio e são especificados abaixo.

**Layout:** top app bar com seta de voltar e título “Configurações”; seções com rótulo em caixa alta e cartões: “SESSÃO” com “Intervalo dos blocos” (descrição, campo numérico com sufixo “min” e botões − e +); “ARMAZENAMENTO” com “Pasta do CSV” (valor, legenda “sessoes.csv”, botão de escolher/alterar pasta); “PERMISSÕES” com duas linhas, “Acesso ao uso” e “Notificações”, cada uma com descrição, chip de status, apoio condicional e ação; abaixo do cartão de permissões, botão de texto “Entender as permissões”. Rola verticalmente.

**Textos e estados:**
- **Padrão (07):** intervalo “15 min”; pasta “Armazenamento interno do app” (pasta não escolhida) com botão “Escolher pasta”; Acesso ao uso “Concedida” com descrição “Encerra a sessão quando você sai do passatempo.” e ação “Gerenciar”; Notificações “Concedida” com descrição “Mostra o tempo decorrido durante a sessão, os avisos de bloco e a confirmação final.” e ação “Gerenciar”.
- **Pendências (não gerado):** pasta escolhida “Downloads/Retome” com botão “Alterar pasta”; Acesso ao uso com chip “Pendente” (tom de atenção), apoio “Sem esta permissão, a sessão não pode ser iniciada.” e ação “Conceder”; Notificações com chip “Negada” (tom de erro), apoio “Você pode continuar, mas não verá o tempo decorrido nem os avisos.” e ação “Ativar”. Intervalo permanece “15 min”.
- **Erro de escrita do CSV (não gerado):** mesmo layout com pasta escolhida, permissões concedidas e intervalo “15 min”; abaixo da linha de pasta, cartão inline de erro em `dangerTint`, não bloqueante: ícone de erro, título “Não foi possível salvar o sessoes.csv”, corpo “A pasta escolhida está indisponível ou sem permissão de escrita. N sessões aguardando gravação.”, botão pequeno “Tentar novamente” e botão secundário/texto “Escolher outra pasta”. O erro não impede iniciar uma nova sessão nem abre popups; novas tentativas ocorrem ao abrir o Retome, ao iniciar uma sessão e ao tocar em “Tentar novamente”.
- **Conflito de arquivo (não gerado):** tela de Configurações (pasta “Downloads/Retome”, permissões concedidas, intervalo “15 min”) escurecida por scrim de 32% com diálogo modal centralizado: título “Já existe um sessoes.csv”; corpo “A pasta escolhida já contém um arquivo de sessões. Substituir o arquivo existente pelo atual?”; ações “Cancelar” (texto) e “Substituir” (botão destrutivo preenchido). Não há opção de mesclar.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; rolagem vertical; o diálogo se adapta à largura com margem mínima de 24 dp e não deve estourar em 360 dp; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; sem Caco; cartões em `surface`; chips de status com ícone + texto; erro em `dangerTint`/`onDangerTint`; diálogo em `surface` com botão destrutivo em `danger`/`onDanger`.

**Comportamentos e interações:** o campo “Intervalo dos blocos” aceita inteiros de 5 a 120; os botões − e + alteram em passos de 5 e o toque no valor permite digitar o número exato; valor fora do intervalo mostra erro inline “Use um valor entre 5 e 120 minutos.” e não é salvo; valor válido é aplicado ao confirmar/sair do campo, sem botão “Salvar”. “Escolher pasta”/“Alterar pasta” abre o seletor de pastas do Android (tela do sistema, não redesenhada); se a pasta de destino já contiver `sessoes.csv`, abre o diálogo de conflito; “Cancelar” fecha o diálogo e mantém a pasta atual; “Substituir” copia o arquivo atual sobre o do destino e atualiza a pasta; se a cópia falhar, exibe o erro inline; cancelar o seletor do sistema não altera nada. As ações “Conceder”/“Ativar”/“Gerenciar” abrem as telas do sistema correspondentes (Acesso ao uso ou notificações) e os status são relidos ao retomar o app. “Entender as permissões” abre a tela de boas-vindas/permissões. “Tentar novamente” no erro de escrita repete a gravação e remove o cartão de erro se funcionar; “Escolher outra pasta” abre o seletor. O diálogo prende o foco e pode ser fechado por “Cancelar” ou botão de voltar do sistema, sem substituir o arquivo.

**Requisitos atendidos:** RF-08, RF-11, RF-12, RF-15, RF-01 (acesso pela Início), RNF-01, RNF-07.

### 5. Notificações e telas do sistema (não desenhadas)

- **Notificação persistente (RF-03):** exibida pelo Android durante a sessão ativa, com o texto “Sessão ativa · X min” (minutos inteiros arredondados para baixo, 0 min no primeiro minuto, atualizada ao menos a cada minuto) e sem botões de ação; o Retome não tem tela de sessão ativa.
- **Notificação inicial (RF-04):** “Sessão iniciada”, com som padrão do sistema e vibração leve.
- **Avisos de bloco (RF-05):** notificação do sistema “Bloco de N min concluído” (N dinâmico) a cada bloco de N minutos concluído, com som padrão.
- **Notificação final (RF-07):** “Sessão registrada: X min”, com X em minutos inteiros arredondados para baixo; som padrão do sistema. Sessões com menos de 1 minuto são descartadas e não geram notificação final.
- **Folha de compartilhamento (RF-09) e seletor de pastas (RF-08):** telas do sistema Android acionadas por “Exportar” e “Escolher pasta”/“Alterar pasta”; não redesenhadas.
- **Telas de permissão do Android (RF-11, RF-12):** Acesso ao uso e notificações são concedidos nas telas do sistema Android; o app apenas explica, mostra status e encaminha.

### Premissas de design

- Foram geradas 7 telas de referência no tema claro no Stitch; as versões escuras foram derivadas dos HTMLs exportados pela troca dos tokens de `estilo-base.md`, sem novo prompt de geração e sem mudar layout ou componentes. As imagens finais estão em `docs/design/telas/`.
- O nome exibido do passatempo é o nome da atividade quando preenchido e o nome do app quando vazio; o nome do app nunca é fixado no app e os mockups usam o placeholder “Nome do app”.
- O diálogo de edição de nome fica na Início, aberto pelo lápis do cartão de destaque. O nome do app associado é somente leitura nesta versão; a escolha/gestão de apps fica fora do escopo atual.
- Alterar o nome da atividade atualiza a exibição atual e as sessões seguintes; sessões já gravadas mantêm o nome registrado no CSV. A coluna `aplicativo` recebe sempre o nome do app e a coluna `atividade` recebe o nome personalizado quando existir, ficando vazia quando não houver.
- O CSV tem cabeçalho `aplicativo,atividade,inicio,fim,duracao_segundos`, codificação UTF-8, separador vírgula, timestamps ISO 8601 UTC com milissegundos (`YYYY-MM-DDTHH:MM:SS.sssZ`), duração em segundos e escape RFC 4180; `inicio` é o identificador natural do registro.
- O lápis de editar nome permanece habilitado também no estado bloqueado por Acesso ao uso, pois editar o nome não inicia sessão.
- “Exportar” fica visível, porém desabilitado, em Histórico vazio, carregando e com erro; habilita apenas quando há dados carregados.
- O Histórico mostra apenas o período corrente (hoje, semana atual de segunda a domingo e mês atual), sem navegação para períodos passados; a lista é agrupada por dia no fuso local; os dados de exemplo do arquivo 06 são ilustrativos e dinâmicos na implementação.
- Totais do Histórico são arredondados para baixo em minutos inteiros e formatados como “X h Y min” ou “Y min”; sessões com menos de 1 minuto não são gravadas nem exibidas.
- O intervalo dos blocos aceita qualquer inteiro entre 5 e 120; −/+ passam de 5 em 5 e o valor pode ser digitado diretamente; valor fora do intervalo mostra erro inline e não é salvo; valor válido é aplicado ao sair do campo, sem botão “Salvar”.
- Na primeira execução, a tela de boas-vindas não tem seta de voltar; aberta por Configurações, tem seta de voltar e o botão principal vira “Concluir”.
- O aviso de notificações na Início não é dispensável e aparece sempre que a permissão de notificações não estiver concedida e a sessão puder iniciar.
- As ilustrações do Caco nas telas são referências/placeholders gerados na ferramenta; o fundo bege gerado pelo Stitch foi removido e substituído por transparência (tinta `#171717` no claro e `#F5F2EB` no escuro), sem moldura. A arte final deve usar a ficha V2 tratada e pode substituir o placeholder sem mudar o layout.
- Nenhuma tela inclui login, internet, telemetria ou leitura de conteúdo; as únicas informações tratadas são aplicativo, nome da atividade, duração e o caminho do CSV (RNF-02).

## Índice de imagens de telas

Os arquivos abaixo estão em `docs/design/telas/` e representam as 7 telas de referência nos temas claro e escuro. As imagens exportadas seguem a base de 360 × 800 dp do contrato (recorte real das exportações conforme `docs/design/notas-ferramenta.md`). Os HTMLs adaptados em `docs/design/telas/html/` são referência técnica de layout e cores, não parte do contrato textual.

| Arquivo | Tela/estado representado | Tema | Tamanho | Requisitos atendidos |
|---|---|---|---|---|
| `01-boas-vindas-permissoes-claro-360x800.png` | Boas-vindas e permissões — permissões pendentes | claro | 360×800 dp (base) | RF-12, RF-11, RF-01, RNF-01, RNF-02, RNF-07 |
| `01-boas-vindas-permissoes-escuro-360x800.png` | Boas-vindas e permissões — permissões pendentes | escuro | 360×800 dp (base) | RF-12, RF-11, RF-01, RNF-01, RNF-02, RNF-07 |
| `02-inicio-padrao-claro-360x800.png` | Início — padrão | claro | 360×800 dp (base) | RF-01, RF-02, RF-05, RF-10, RF-11, RF-14, RNF-01, RNF-07 |
| `02-inicio-padrao-escuro-360x800.png` | Início — padrão | escuro | 360×800 dp (base) | RF-01, RF-02, RF-05, RF-10, RF-11, RF-14, RNF-01, RNF-07 |
| `03-inicio-bloqueado-claro-360x800.png` | Início — bloqueado por falta de Acesso ao uso | claro | 360×800 dp (base) | RF-01, RF-12, RF-14, RNF-01, RNF-07 |
| `03-inicio-bloqueado-escuro-360x800.png` | Início — bloqueado por falta de Acesso ao uso | escuro | 360×800 dp (base) | RF-01, RF-12, RF-14, RNF-01, RNF-07 |
| `04-inicio-editar-nome-claro-360x800.png` | Início — diálogo de edição do nome da atividade | claro | 360×800 dp (base) | RF-01, RF-14, RNF-01, RNF-07 |
| `04-inicio-editar-nome-escuro-360x800.png` | Início — diálogo de edição do nome da atividade | escuro | 360×800 dp (base) | RF-01, RF-14, RNF-01, RNF-07 |
| `05-historico-vazio-claro-360x800.png` | Histórico — vazio | claro | 360×800 dp (base) | RF-01, RF-09, RF-10, RNF-01, RNF-07 |
| `05-historico-vazio-escuro-360x800.png` | Histórico — vazio | escuro | 360×800 dp (base) | RF-01, RF-09, RF-10, RNF-01, RNF-07 |
| `06-historico-dados-claro-360x800.png` | Histórico — com dados (Semana) | claro | 360×800 dp (base) | RF-07, RF-08, RF-09, RF-10, RNF-01, RNF-07 |
| `06-historico-dados-escuro-360x800.png` | Histórico — com dados (Semana) | escuro | 360×800 dp (base) | RF-07, RF-08, RF-09, RF-10, RNF-01, RNF-07 |
| `07-configuracoes-padrao-claro-360x800.png` | Configurações — padrão | claro | 360×800 dp (base) | RF-01, RF-08, RF-11, RF-12, RF-15, RNF-01, RNF-07 |
| `07-configuracoes-padrao-escuro-360x800.png` | Configurações — padrão | escuro | 360×800 dp (base) | RF-01, RF-08, RF-11, RF-12, RF-15, RNF-01, RNF-07 |

Estados especificados em texto e sem imagem própria: permissões negadas e concedidas, aviso de notificações na Início, Histórico carregando e com erro de leitura, Configurações com pendências, erro de escrita do CSV e conflito de pasta, além dos estados de notificação do sistema (seção 5 acima).

## Índice de ícones e marca

Os arquivos finais estão em `docs/design/icones/`; a direção aprovada é “Caco em tinta sobre papel” (ícone Android, sem logo com o nome). A montagem das camadas adaptativas Android (background/foreground/monochrome) fica para a implementação.

| Arquivo | Conteúdo e uso | Requisitos |
|---|---|---|
| `marca-icone-cor-108dp.svg` | Master colorido do ícone (fundo papel + Caco), viewBox 108×108, referência para derivar as camadas Android | RNF-01, RNF-07 |
| `marca-icone-cor-512.png` | Ícone colorido em PNG 512×512 opaco, sem cantos arredondados (referência de alta resolução/prévia) | RNF-01, RNF-07 |
| `marca-fundo-cor-108dp.svg` | Camada de fundo do ícone adaptativo: retângulo sólido #F5F2EB 108×108 | RNF-01 |
| `marca-frente-cor-108dp.svg` | Camada de frente do ícone adaptativo: Caco em #171717, vazados transparentes, 108×108 | RNF-01 |
| `marca-icone-mono-108dp.svg` | Camada monocromática/alpha do ícone adaptativo: mesmo caminho e silhueta da frente, uma cor sobre transparente | RNF-01 |

Referências de identidade (não são telas nem ícones de produção): `docs/design/referencias/Guia de referência.md` e `docs/design/referencias/ficha.png` (ficha V2 do Caco, que pode precisar de tratamento de transparência nas áreas brancas internas).

## Cobertura, verificações e observações

- **Cobertura:** as 7 telas cobrem as jornadas de primeira execução/permissões, Início (padrão, bloqueado e edição de nome), Histórico (vazio e com dados) e Configurações; as imagens cobrem os temas claro e escuro e a base 360 × 800 dp, com fluidez de 360 a 430 dp definida no texto para validação na implementação.
- **Comparação imagem × texto:** as 14 imagens foram comparadas visualmente com a descrição; layout, textos, estados e paleta estão coerentes. A imagem `06-historico-dados` usa dados ilustrativos e a soma das sessões visíveis não fecha com o total exibido (mock); além disso, ela contém uma linha “menos de 1 min” que ficou obsoleta com a regra de descartar sessões abaixo de 1 minuto — vale o contrato textual e a implementação não deve exibir essas sessões.
- **Camada monocromática:** `marca-icone-mono-108dp.svg` reutiliza o mesmo caminho da camada de frente em uma cor sobre transparente, servindo como máscara alpha para ícones temáticos do Android; o ícone colorido é uma peça opaca de papel (#F5F2EB) com tinta #171717.
- **Decisões de especificação consolidadas nesta fase:** CSV com colunas `aplicativo,atividade,inicio,fim,duracao_segundos`, timestamps UTC ISO 8601 com milissegundos e `inicio` como identificador natural; nome da atividade opcional com limite de 40 caracteres e vazio removendo a personalização; textos de notificação genéricos; sessões com menos de 1 minuto descartadas; checkpoint interno por minuto para recuperação; pendências de gravação não bloqueiam novas sessões; notificações não bloqueiam a sessão; conflito de pasta somente com cancelar ou substituir, sem mesclar; histórico restrito aos períodos correntes.
- **Ideias fora de escopo:** registradas em `docs/ideias.md`.
