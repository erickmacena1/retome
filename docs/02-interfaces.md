# Interfaces e contrato visual — Retome

Versão: 1.3 — 2026-12-31

Este documento é o contrato textual de interfaces do Retome. As imagens em `docs/design/telas/` e `docs/design/icones/` são a referência visual; em caso de divergência, vale este texto e a divergência deve ser questionada antes de alterar a implementação. Os entregáveis originais do designer permanecem em `docs/design/`; o delta visual do ciclo 01 está em `docs/design/estilo-base-ciclo01.md` e `docs/design/descricao-telas-ciclo01.md`.

## Plataforma, escopo e jornadas

- **Plataforma:** celular Android em modo retrato, larguras de 360 a 430 dp, base de referência de 360 × 800 dp; app pessoal no Samsung com Android 16; interface em português do Brasil.
- **Tema:** claro e escuro; padrão seguindo o tema do sistema, com escolha manual em Configurações (Sistema, Claro ou Escuro).
- **Jornadas:** configurar passatempos (escolher app de destino, nome opcional e arquivo de leitura opcional), editar/remover e iniciar um passatempo em dois toques (abrir o Retome e tocar no cartão); sessão ativa monitorada em segundo plano com notificação persistente e avisos de bloco; encerramento automático ao sair do app associado ou bloquear a tela, com notificação final e registro no CSV; consultar histórico por Dia/Semana/Mês, ver total por atividade e lista de sessões e exportar o CSV; configurar intervalo, pasta do CSV e permissões; primeira execução com boas-vindas e explicação das permissões.
- **Telas do sistema:** seletor de pastas, folha de compartilhamento, telas de permissão e notificações são exibidos pelo Android e não são redesenhados.

## Estilo base e tokens visuais

### Identidade e tom

- **Direção:** “Papel e tinta” — acolhedora, calma, natural e editorial, com personalidade gráfica vinda do Caco.
- **Promessa visual:** uma interface calma, silenciosa e espaçosa; os passatempos configurados são os protagonistas da Início, sem ruído e sem confirmação.
- **Tom de voz:** curto, direto e gentil em pt-BR; orienta sem culpar, sem gamificação e sem exclamações em excesso.
- **Referências:** identidade compartilhada do Caco em grafismo expressivo (traço preto artesanal, áreas preenchidas e espaços transparentes); a interface usa formas limpas e funcionais, sem imitar o traço à mão nos componentes.
- **Plataforma:** Android nativo, celular em retrato, tema claro/escuro com padrão do sistema e escolha manual em Configurações, sem login, backend ou internet.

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

- Azul acinzentado (`accent`) é a cor de interação e informação; amarelo mostarda (`warning`) marca atenção e pendência; vermelho queimado (`danger`) é reservado a erro, indisponibilidade de app/arquivo/tipo e ação destrutiva.
- O Caco nunca é colorido com cores de acento: usa tinta preta (`#171717`) no tema claro e tinta clara (`#F5F2EB`) no escuro, sempre com áreas transparentes.
- Status e problemas nunca dependem só de cor: sempre têm ícone + texto (“Concedida”, “Pendente”, “Negada”, “Arquivo indisponível” etc.).
- Não usar gradientes, vidro, sombras fortes nem cores fora da paleta.

### Tipografia

- **Família:** Plus Jakarta Sans (Google Fonts) para toda a interface, com fallback para sans-serif do sistema; números tabulares (`tabular-nums`) em tempos e durações.
- **Escala:**
  - Título de boas-vindas / destaque: 28/34 sp, peso 700.
  - Título de tela (topo) e de estado vazio (Início e Histórico): 20/26 sp, peso 700.
  - Título de seção: 18/24 sp, peso 600.
  - Título de cartão / item e nome de arquivo: 16/22 sp, peso 600.
  - Seção de formulário: 13/18 sp, peso 600 em `textMuted`; etiqueta em caixa alta 12/16 sp, peso 700.
  - Corpo: 16/24 sp, peso 400; corpo secundário: 14/20 sp, peso 400/500.
  - Botão: 16/20 sp, peso 600; rótulo de status: 13/18 sp, peso 600.
  - Legenda: 12/16 sp, peso 500; rótulo de seção em caixa alta: 12/16 sp, peso 700, letter-spacing 0.06em.
- **Regras:** textos em pt-BR com acentuação correta; sem caixa alta em frases longas; títulos e nomes de app/arquivo podem quebrar em até duas linhas com reticências apenas se excederem, mantendo o nome completo em acessibilidade; nunca truncar rótulos de ação ou status com reticências.

### Espaçamento e grade

- Grade base de 4 dp; ritmo vertical em 8, 12, 16, 24 e 32 dp.
- Coluna única; margem lateral de 20 dp em 360–399 dp e 24 dp a partir de 400 dp; largura máxima de conteúdo 480 dp, centralizada.
- Tamanho de referência: 360 × 800 dp; layouts fluidos de 360 a 430 dp de largura, sem mudança de estrutura ou número de colunas; telas com muito conteúdo rolam verticalmente.
- Área de toque mínima de 48 × 48 dp; botões primários com 52 dp de altura; linhas de lista com 56 dp mínimas; espaçamento mínimo de 8 dp entre alvos.
- Respeitar as barras do sistema (status e navegação) como chrome do Android; não desenhar barras próprias.

### Raios, bordas e sombras

- Botões, campos e controles segmentados: raio 12 dp; segmento interno do controle segmentado: raio 10 dp.
- Cartões: raio 16 dp; campo de seleção de app e cartão de arquivo vinculado: raio 12 dp.
- Dialogs: raio 24 dp; chips: raio total (999 dp).
- Cartões com 1 dp de borda `border`; cartões de alerta/erro com 1,5 dp da cor semântica; botões secundários com 1,5 dp de `outline`.
- Sem sombra em cartões; sombra discreta apenas em dialogs (elevação 2) e nunca como principal separação visual. No tema escuro, usar bordas em vez de sombra.

### Componentes recorrentes

- **Top app bar:** altura 56 dp; seta de voltar à esquerda em telas secundárias; título da tela em 20/26 sp, peso 700; ação textual à direita opcional (ex.: “Exportar”), com alvo de 48 dp.
- **Botão primário:** preenchido em `primary`, texto `onPrimary`, 52 dp de altura, raio 12 dp; estado desabilitado em `surfaceMuted` com texto `textMuted` e borda `border`.
- **Botão secundário:** contorno 1,5 dp `outline`, fundo transparente, texto `text`; mesma altura e raio do primário.
- **Botão de texto:** apenas rótulo em `accent` ou `text`, alvo de 48 dp, sem caixa.
- **Cartão:** `surface`, borda 1 dp `border`, raio 16 dp, padding de 16–20 dp.
- **Cartão de passatempo (Início):** `surface`, raio 16 dp, borda 1 dp `border`, padding de 16 dp, altura mínima de 72 dp; ícone do app de 40 dp (fallback genérico em `surfaceMuted`/`outline`); nome exibido em 16/22 sp peso 600 em até duas linhas; nome do app em 13/18 sp `textMuted` quando há nome personalizado; chip de problema de 28 dp em `dangerTint`/`onDangerTint`; `arrow_forward` 24 dp em `text` se disponível e `chevron_right` em `textMuted` se com problema. O cartão inteiro inicia a sessão no toque e abre a edição daquele passatempo no toque longo, sem iniciar sessão; não contém lápis, lixeira, menu nem botão de confirmação. Bloqueado por Acesso ao uso: visível, sem setas e sem iniciar sessão; o toque longo continua abrindo a edição.
- **Cartão de gestão de passatempo (Passatempos):** mesma identificação do cartão de passatempo, com ações de texto “Editar” em `accent` e “Remover” em `danger`, 16/20 sp peso 600, alvos de 48 dp, 8 dp entre elas e alinhadas à direita; o cartão não é acionável por inteiro.
- **Painel de alerta bloqueante:** `surface`, raio 16 dp, borda 1,5 dp `warning` (pendente) ou `danger` (negado), padding de 16–20 dp; chip de status de 28 dp, corpo 14/20 sp, botão primário de 52 dp e link de texto de 48 dp. Diferente do aviso inline, bloqueia o início de sessão.
- **Campo de seleção de app:** cartão `surface`, raio 12 dp, borda 1 dp `border`, altura mínima de 64 dp, padding horizontal de 16 dp; ícone do app de 40 dp, nome do app em 16/22 sp peso 600 e `chevron_right` em `textMuted`; alvo de toque inteiro.
- **Seção de formulário:** rótulo 13/18 sp peso 600 em `textMuted` com etiqueta em caixa alta 12/16 sp peso 700 à direita (“OBRIGATÓRIO” ou “OPCIONAL”).
- **Cartão de arquivo vinculado:** `surface`, raio 12 dp, borda 1 dp `border`, padding de 16 dp; sem arquivo, ícone de clipe, “Nenhum arquivo vinculado” e ação “Escolher arquivo”; selecionado, ícone de arquivo, nome em 16/22 sp peso 600 em até duas linhas e ações “Trocar” e “Desvincular” em `accent`, alvos de 48 dp, 8 dp entre elas.
- **Ações inferiores do formulário:** barra fixa acima da área segura com “Cancelar” (secundário) e “Salvar” (primário), lado a lado, 52 dp, 12 dp entre eles; “Salvar” fica desabilitado sem app ou com erro bloqueante de arquivo.
- **Controle segmentado:** trilho em `surfaceMuted`, raio 12 dp, altura 48 dp; segmento selecionado em `primary` com texto `onPrimary`; segmentos não selecionados em `textMuted`.
- **Chip de status:** pílula de 28–32 dp de altura, ícone de 16 dp + rótulo 13/18 sp peso 600; cores conforme seção de acessibilidade.
- **Linha de lista:** ícone 24 dp à esquerda, título 16/22 sp peso 500, subtítulo 13/18 sp em `textMuted`, seta à direita; alvo de 56 dp.
- **Campo numérico:** altura 52 dp, borda 1,5 dp `outline`, raio 12 dp, sufixo “min” em `textMuted`; foco com borda `accent` de 2 dp; acompanhado de botões − e + de 48 dp.
- **Campo de texto:** altura 52 dp, borda 1,5 dp `outline`, raio 12 dp, rótulo e texto de apoio em 13/18 sp `textMuted`; foco com borda `accent` de 2 dp; linha única.
- **Aviso inline:** fundo `warningTint` com texto `onWarningTint`, ícone de 20 dp, texto 14/20 sp; não bloqueia a ação principal.
- **Erro inline / painel de erro:** fundo `dangerTint` com texto `onDangerTint`, ícone de 20–24 dp; ações “Tentar novamente” (primária) e “Escolher outra pasta” / “Abrir Configurações” (secundária/texto).
- **Dialog:** superfície `surface`, raio 24 dp, padding de 24 dp, scrim de 32% preto; título 20/26 sp peso 600, corpo 15/22 sp; ações alinhadas à direita, destrutiva preenchida em `danger`/`onDanger`.
- **Indicador de carregamento:** spinner circular de 32 dp em `accent` com legenda 14/20 sp em `textMuted`.
- **Movimento:** transições de estado de 150–200 ms com curva padrão; sem animação essencial; respeitar a opção de reduzir movimento do sistema.

### Iconografia e personagem

- **Ícones funcionais:** Material Symbols Rounded, lineares, 24 dp (20 e 28 dp em casos específicos), traço consistente; nunca usar emoji como ícone.
- **Caco:** sagui-de-tufo-branco em grafismo expressivo, contorno preto grosso e irregular, áreas pretas preenchidas, áreas internas e externas transparentes (o fundo da tela aparece através do personagem), sem preenchimento branco sólido, sem gradiente, sem sombra e sem 3D.
- **Onde o Caco aparece:** ilustração na tela de boas-vindas/permissões; ilustração no estado vazio do Histórico; ilustração no estado vazio da Início; símbolo pequeno e simplificado no cabeçalho da Início ao lado do nome “Retome”. Não aparece em Passatempos, formulário, seleção de app, diálogos, erros, carregamento ou Configurações.
- **Variação de tema:** no tema claro, tinta `#171717`; no tema escuro, tinta `#F5F2EB` (versão clara alternativa autorizada pelo guia).
- **Uso seguro:** as ilustrações geradas nas telas são referências/placeholders; usar a ficha V2 (`docs/design/referencias/ficha.png`) como referência principal e substituir por arte final tratada quando disponível, sem moldura e sem fundo próprio.

### Acessibilidade e contraste

- Contraste verificado: texto principal sobre fundo 16,04:1 (claro) e 16,04:1 (escuro); texto secundário 6,93:1/8,90:1; `accent` como texto 4,56:1/9,22:1; texto `onDanger` sobre `danger` 5,21:1 (claro) e 7,31:1 (escuro); textos de chips de status ≥7,37:1.
- Todo texto normal deve ter contraste mínimo 4,5:1 e texto grande mínimo 3:1; componentes e ícones essenciais, 3:1.
- Não usar apenas cor para status, seleção ou erro; sempre acompanhar de ícone e/ou texto.
- Alvos de toque mínimos de 48 dp; permitir que botões e linhas cresçam com fonte ampliada, sem cortar texto; suportar escala de fonte do Android e rolagem vertical.
- Rótulos de acessibilidade em pt-BR para ações, controles e status: cabeçalho “Editar passatempos”; cartão disponível “Iniciar sessão de [nome exibido]”; cartão com problema “[nome exibido], indisponível: [motivo]”, motivo “App indisponível”, “Arquivo indisponível” ou “Tipo não aceito”, com ação “Toque para saber mais”; ação de toque longo “Editar [nome exibido]” no cartão da Início; cartão bloqueado “[nome exibido], indisponível: Acesso ao uso pendente” (ou “negado”), sem ação de início; gestão “Editar [nome exibido]” e “Remover [nome exibido]”; “Escolher app” anuncia o estado “Selecionado”; ações de arquivo incluem o nome do arquivo; erros e avisos inline são anunciados.
- Ordem de foco lógica, títulos de tela anunciados e foco visível de 2 dp em `accent`.

## Telas, modelo de dados e comportamentos

Contrato visual das telas de referência de `docs/design/estilo-base.md` e do delta do ciclo 01 em `docs/design/estilo-base-ciclo01.md` e `docs/design/descricao-telas-ciclo01.md`. São 9 conjuntos de imagens de referência no tema claro e escuro (`01`, `05`, `06`, `07` inalterados e `08`–`12` novos ou substitutos), na base de 360 × 800 dp, fluídas de 360 a 430 dp, em português do Brasil. As 18 imagens finais estão em `docs/design/telas/` e os HTMLs adaptados em `docs/design/telas/html/`; os estados não gerados como imagem estão especificados abaixo e usam os componentes recorrentes. As antigas telas `02`, `03` e `04` foram substituídas por `08`, `10` e pelo fluxo de adicionar/editar/remover passatempos, e seus arquivos foram removidos.

### Modelo de passatempo, nome exibido e CSV

- Vários passatempos por usuário; o mesmo app pode ter vários passatempos e nomes duplicados são permitidos; a ordem é a de criação, sem reordenação nesta versão.
- Cada passatempo tem um **nome do app** (rótulo do aplicativo em tempo de execução, nunca fixado no código), um **nome personalizado** opcional (campo “Nome” no formulário) e um **arquivo vinculado** opcional, no máximo um.
- **Nome:** campo de linha única, texto livre, até 60 caracteres após remover espaços das pontas, sem bloqueio de duplicidade; vazio remove a personalização e volta ao nome do app. Selecionar ou trocar o arquivo preenche o campo com o nome do arquivo sem a extensão final, mantendo-o editável, sem sobrescrever texto digitado manualmente no formulário atual; a origem do nome não é persistida, então reabrir e trocar o arquivo em uma edição posterior também atualiza o nome. “Desvincular” limpa o nome personalizado e volta ao nome do app.
- **Nome exibido:** é o nome personalizado quando preenchido; caso contrário, é o nome do app. Com nome personalizado, o nome do app aparece como linha secundária (13/18 sp `textMuted`) na Início e no Histórico; sem nome personalizado, aparece apenas o nome do app.
- **Arquivo vinculado:** o Retome nunca copia, lê nem apaga o arquivo do usuário; o vínculo é referenciado por URI de conteúdo com permissão persistente de leitura, liberada quando a URI não estiver mais referenciada por outro passatempo e nunca a permissão da pasta do CSV.
- **Disponibilidade:** derivada em tempo de execução (app instalado/habilitado/com intent de abertura; arquivo acessível, com permissão e de tipo aceito), não persistida. Itens indisponíveis não iniciam sessão e oferecem caminho para editar, revincular ou remover.
- **Nome do app nos mockups:** os prompts usam literalmente “Nome do app” como placeholder do nome real e um ícone genérico de app (quadrado arredondado com glifo abstrato); nenhuma marca real é exibida. **“Meu livro”, “Meus exercícios” e “Meu livro.epub”** são dados sintéticos.
- **CSV:** cada sessão registra o nome do app (`aplicativo`), o nome personalizado (`atividade`, vazio quando não houver), início, fim e duração em segundos; o schema e as regras completas estão em `docs/01-especificacao.md` (RF-08, RF-20). O CSV mantém `aplicativo,atividade,inicio,fim,duracao_segundos`, sem `PastimeId`, URI ou nome de arquivo; timestamps são ISO 8601 em UTC com milissegundos e o campo `inicio` é o identificador natural do registro; a interface exibe os horários no fuso local e não edita o CSV. Sessões já gravadas mantêm os nomes registrados.

### 1. Boas-vindas e permissões

**Arquivo de referência:** `01-boas-vindas-permissoes-claro-360x800` (o arquivo escuro derivado será `01-boas-vindas-permissoes-escuro-360x800`).

**Entrada e objetivo:** tela dedicada exibida na primeira abertura e reaberta por “Entender as permissões” em Configurações ou na Início. Explica por que o Retome precisa do Acesso ao uso e das notificações e encaminha para as telas do sistema, sem redesenhá-las.

**Layout:** sem barra de navegação; no primeiro acesso, sem seta de voltar; quando aberta por Configurações ou pela Início, seta de voltar no topo à esquerda. No topo, wordmark “Retome” à esquerda; ilustração do Caco em tinta ao centro (meio corpo ou busto acolhedor, sem moldura); título e subtítulo; dois cartões de permissão empilhados; nota de privacidade; botão principal fixo na parte inferior acima da área segura, com texto de apoio quando desabilitado. Os dois cartões têm título, descrição, chip de status (ícone + texto) e ação. “Acesso ao uso” traz o rótulo pequeno “OBRIGATÓRIA”; “Notificações” não bloqueia a sessão.

**Textos e estados:**
- **Pendente (01):** título “Vamos preparar suas sessões”; subtítulo “O Retome registra suas sessões e precisa de duas permissões do Android.”.
  - Acesso ao uso: descrição “Permite perceber quando você sai do passatempo para encerrar a sessão e registrar o tempo real.”; chip “Pendente” (tom de atenção); botão “Conceder acesso”.
  - Notificações: descrição “Mostra o tempo decorrido durante a sessão, os avisos de bloco e a confirmação ao final.”; chip “Pendente”; botão “Ativar notificações”.
  - Rodapé: “O Retome registra apenas atividade e duração — nunca o conteúdo dos apps.”.
  - Botão principal desabilitado “Continuar”, com apoio “Conceda o Acesso ao uso para continuar.”.
- **Negada (não gerada):** mesmo layout; Acesso ao uso com chip “Negada” (tom de erro) e apoio “Sem o Acesso ao uso, a sessão não pode ser iniciada.”; Notificações com chip “Negada” e apoio “Você pode continuar, mas não verá o tempo decorrido nem os avisos.”; ações “Conceder acesso” e “Ativar notificações” mantidas; “Continuar” continua desabilitado se o Acesso ao uso não estiver concedido.
- **Concedida (não gerada):** título “Tudo pronto”; subtítulo “As permissões estão concedidas. Você já pode começar.”; ambos os cartões com chip “Concedida” (tom de destaque, ícone de check) e sem botão de ação; botão principal habilitado “Começar” (na abertura via Configurações ou Início, “Concluir”); Caco sorridente; nota de privacidade mantida.
- **Variação combinada:** Acesso ao uso concedido e notificações pendentes/negadas mantêm os cartões com seus status individuais e habilitam o botão principal, pois notificações não bloqueiam a sessão; o apoio de notificações negadas permanece visível.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; rolagem vertical quando o conteúdo ou a fonte ampliada não couber; botão principal acompanha o fluxo ou fica fixo acima da área segura sem cobrir os cartões; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md` (o escuro é derivado do HTML da tela clara); Caco e wordmark em tinta `#171717` no claro e `#F5F2EB` no escuro; cartões em `surface` com borda de 1 dp; chips usam fundo tingido + texto e ícone de alto contraste.

**Comportamentos e interações:** “Conceder acesso” abre a tela do sistema de Acesso ao uso; “Ativar notificações” abre a solicitação/configuração de notificações do Android; ao retornar ao app, os status são relidos e a tela atualiza (sem avanço automático). Sem Acesso ao uso, o botão “Continuar” fica desabilitado e não inicia sessão. Notificações negadas não impedem “Continuar”. “Começar” leva à Início; “Concluir” volta à origem (Configurações ou Início) quando a tela foi aberta por lá. A ilustração do Caco é decorativa para leitores de tela; rótulos e estados são anunciados pelos cartões.

**Requisitos atendidos:** RF-12, RF-11 (acesso pela Configurações), RF-01 (destino do botão principal), RNF-01, RNF-02, RNF-07.

### 2. Início

**Arquivos de referência:** `08-inicio-lista-claro/escuro-360x800` (substitui a antiga tela de Início padrão, removida), `09-inicio-vazio-claro/escuro-360x800` (novo) e `10-inicio-bloqueado-claro/escuro-360x800` (substitui a antiga tela de Início bloqueado, removida). Sem imagem própria: aviso de notificações, carregando, erro de leitura das configurações e diálogos (seção 8).

**Entrada e objetivo:** tela inicial do app; exibe os passatempos configurados e permite iniciar um deles em até dois toques, adicionar quando não há nenhum e acessar Passatempos, Histórico e Configurações.

**Layout:** cabeçalho com símbolo pequeno do Caco + wordmark “Retome” e ação textual “Editar” à direita (rótulo “Editar passatempos”), visível quando há passatempos e a leitura terminou. Conteúdo em coluna única: painel de alerta bloqueante de Acesso ao uso (se faltar a permissão); aviso inline de notificações (se Acesso ao uso concedido, notificações pendentes e houver ao menos um passatempo); rótulo “PASSATEMPOS”; área central que centraliza verticalmente a lista de cartões de passatempo no espaço disponível quando ela cabe na tela (com rolagem, a lista alinha pelo topo); cartão agrupado com “Histórico” (subtítulo “Sessões e totais”) e “Configurações” (subtítulo “Blocos, CSV e permissões”), como no estilo base, alinhado ao rodapé acima da área segura. Saem o cartão de destaque, o rótulo “PASSATEMPO”, o chip “Blocos de N min” e o lápis de editar nome. Sem barra inferior de navegação.

**Textos e estados:**
- **Lista (08):** exemplos “Meu livro” / “Nome do app”, “Nome do app” e “Meus exercícios” / “Nome do app” com chip “Arquivo indisponível”; Acesso ao uso e notificações concedidos. Itens disponíveis têm `arrow_forward`; itens com problema têm chip de motivo + `chevron_right`. Tocar em item disponível inicia a sessão imediatamente, sem confirmação; tocar em item com problema abre “Passatempo indisponível” (seção 8).
- **Vazio (09):** sem passatempos; cabeçalho só com símbolo e “Retome” (sem “Editar”); sem rótulo, lista ou aviso. No centro, ilustração do Caco em tinta no mesmo tratamento do vazio do Histórico, título “Nenhum passatempo ainda”, corpo “Adicione um passatempo para iniciar uma sessão em dois toques.” e botão primário centralizado “Adicionar passatempo”. O cartão agrupado fica alinhado ao rodapé, abaixo do bloco central.
- **Bloqueado por Acesso ao uso (10):** no topo, painel de alerta bloqueante com chip “Acesso ao uso pendente” (tom de aviso, borda `warning`) ou “Acesso ao uso negado” (tom de erro, borda `danger`), corpo “Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo.”, botão primário “Conceder acesso” e link “Entender as permissões”. Abaixo, rótulo “PASSATEMPOS” e os mesmos cartões sem setas, sem iniciar sessão e com o indicador de problema ainda visível. “Editar” permanece habilitado; o aviso de notificações não aparece.
- **Aviso de notificações (sem imagem):** aviso inline `warningTint`/`onWarningTint` acima do rótulo, ícone de sino desligado, texto “Notificações desativadas. O tempo decorrido e os avisos de bloco não serão exibidos.” e ação de texto “Ativar”; sem fechar e sem bloquear os cartões.
- **Carregando (sem imagem):** sem “Editar”, lista, rótulo, aviso ou cartão agrupado; spinner com legenda “Carregando passatempos...”.
- **Erro de leitura das configurações (sem imagem):** sem “Editar” nem lista; painel de erro com título “Não foi possível ler seus passatempos”, corpo “Não conseguimos abrir as configurações dos passatempos. Tente novamente.” e botão primário “Tentar novamente”; cartão agrupado permanece.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; cartões fluídos na largura disponível; rolagem vertical quando o conteúdo ou a fonte ampliada não couber; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; Caco do cabeçalho e da ilustração do vazio em `#171717` no claro e `#F5F2EB` no escuro; fundo `bg`, cartões `surface`; o painel bloqueado usa `warning` ou `danger` na borda/chip; o aviso de notificações usa `warningTint`/`onWarningTint`; problemas de passatempo usam `dangerTint`/`onDangerTint`.

**Comportamentos e interações:** cartão disponível abre o app de destino (lançamento normal sem arquivo; `ACTION_VIEW` com URI, MIME, pacote e permissão de leitura com arquivo) e inicia a sessão; há apenas uma sessão ativa e não existe tela de sessão ativa. Se a abertura falhar em runtime, nenhuma sessão começa nem é registrada e aparece “Não foi possível abrir o passatempo” (seção 8). Indicadores e status de permissão são recalculados ao entrar/retomar a tela. “Editar” abre “Passatempos”; o toque longo em qualquer cartão de passatempo (disponível, indisponível ou bloqueado) abre “Editar passatempo” daquele item sem iniciar sessão; os cartões agrupados navegam para “Histórico” e “Configurações”. “Conceder acesso” abre a tela do sistema de Acesso ao uso; “Entender as permissões” abre as boas-vindas/permissões com seta de voltar e botão “Concluir” retornando à Início; “Ativar” abre a solicitação/configuração de notificações do Android. “Adicionar passatempo” no vazio abre o formulário em modo adicionar e retorna à Início atualizada. O cartão disponível anuncia “Iniciar sessão de [nome exibido]”; o cartão com problema anuncia “[nome exibido], indisponível: [motivo]” e “Toque para saber mais”; o bloqueado anuncia indisponibilidade por Acesso ao uso e não oferece início.

**Requisitos atendidos:** RF-01, RF-02, RF-12, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

### 3. Passatempos

**Referência:** `11-passatempos-lista-claro-360x800` e `11-passatempos-lista-escuro-360x800` (novos). Sem imagem própria: vazio, carregando e erro de leitura.

**Entrada e objetivo:** gerenciamento dos passatempos, aberto por “Editar” na Início; permite adicionar, editar e remover sem iniciar sessão.

**Layout:** top app bar com seta de voltar e título “Passatempos”; sem Caco. Lista vertical rolável de cartões de gestão de passatempo, com 12 dp entre eles, e rodapé fixo com botão primário “Adicionar passatempo” (52 dp), acima da área segura, com padding inferior na lista. Cada cartão traz a identificação do cartão de passatempo e as ações de texto “Editar” (`accent`) e “Remover” (`danger`), alinhadas à direita; o cartão não é acionável por inteiro.

**Textos e estados:**
- **Lista (11):** três exemplos: “Meu livro” / “Nome do app”; “Nome do app”; “Meus exercícios” / “Nome do app” com chip “Arquivo indisponível”; botão inferior mantido.
- **Vazio (sem imagem):** sem Caco; título “Nenhum passatempo configurado”, corpo “Adicione um passatempo para começar.” e botão inferior “Adicionar passatempo”; seta de voltar mantida.
- **Carregando (sem imagem):** spinner e legenda “Carregando passatempos...”; sem lista e sem botão inferior.
- **Erro (sem imagem):** painel com título “Não foi possível ler seus passatempos”, corpo “Não conseguimos abrir as configurações dos passatempos. Tente novamente.” e botão primário “Tentar novamente”; sem lista e sem botão inferior.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; lista rolável e botão inferior fixo acima da área segura; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; sem Caco; cartões `surface`; ação “Editar” em `accent`; ação “Remover” em `danger`; chip de problema em `dangerTint`/`onDangerTint`.

**Comportamentos e interações:** “Editar” abre “Editar passatempo” com origem “Passatempos”; “Remover” abre “Remover passatempo?” (seção 8) e, confirmado, remove o cartão e permanece em “Passatempos” atualizada (vazio se era o último), sem apagar arquivo, CSV ou histórico e liberando a permissão persistente da URI quando não houver outra referência. “Adicionar passatempo” abre o formulário em modo adicionar e retorna para “Passatempos” atualizada; a seta de voltar retorna à Início atualizada. Lista rolável e legível por leitor de tela; rótulos “Editar [nome exibido]” e “Remover [nome exibido]”.

**Requisitos atendidos:** RF-01, RF-17, RF-18, RF-19, RNF-01, RNF-07.

### 4. Adicionar e editar passatempo

**Referência:** `12-adicionar-passatempo-preenchido-claro/escuro-360x800` (novo, modo adicionar preenchido). Sem imagem própria: modo editar, formulário vazio, validações de arquivo e app/arquivo indisponível.

**Entrada e objetivo:** formulário de adicionar ou editar passatempo, aberto pela Início (estado vazio ou diálogo de indisponibilidade) ou por “Passatempos”; permite escolher app de destino, definir nome e vincular arquivo.

**Layout:** top app bar com seta de voltar e título “Adicionar passatempo” ou “Editar passatempo”; sem Caco. Conteúdo rolável com seções “Aplicativo” (etiqueta “OBRIGATÓRIO”), “Nome” (etiqueta “OPCIONAL”) e “Arquivo vinculado” (etiqueta “OPCIONAL”), usando os componentes de formulário e arquivo de `estilo-base-ciclo01.md`. Barra inferior fixa com “Cancelar” (secundário) e “Salvar” (primário), lado a lado, 52 dp, acima da área segura e do teclado. No modo editar, ação de texto “Remover passatempo” com ícone de lixeira em `danger` ao fim do conteúdo rolável. Sem teclado nos mockups.

**Campos e estados:**
- **Aplicativo:** cartão de seleção; vazio com ícone genérico, “Escolher app” e apoio “Escolha um app para continuar.”; selecionado com ícone e nome do app; tocar abre “Escolher app” (seção 5) e permite trocar. No modo editar com app indisponível, o nome continua visível e surge apoio em `dangerTint`/`onDangerTint`: título “App indisponível” e corpo “O app deste passatempo não está instalado, está desativado ou não pode ser aberto. Escolha outro app ou remova o passatempo.”; o campo continua tocável.
- **Nome:** campo de texto de linha única; apoio “Se ficar em branco, mostramos o nome do app.” à esquerda e contador “N/60” à direita; limite de 60 caracteres após remover espaços das pontas; vazio volta ao nome do app; não bloqueia duplicidade.
- **Arquivo vinculado — sem arquivo:** cartão com ícone de clipe, “Nenhum arquivo vinculado” e ação “Escolher arquivo”; tocar abre o seletor de arquivos do Android (`ACTION_OPEN_DOCUMENT`, tela do sistema não redesenhada); cancelar não altera o formulário.
- **Arquivo vinculado — selecionado:** nome do arquivo (ex.: “Meu livro.epub”) em até duas linhas e ações “Trocar” e “Desvincular”. Ao selecionar/trocar, preencher “Nome” com o nome do arquivo sem a extensão final (ex.: “Meu livro”), sem sobrescrever texto digitado manualmente no formulário atual; a origem do nome não é persistida, então trocar o arquivo em uma edição posterior também atualiza o nome. “Desvincular” limpa o nome personalizado e volta ao nome do app.
- **Erros e avisos de arquivo:** tipo não aceito — erro `dangerTint`/`onDangerTint` “Tipo de arquivo não aceito” / “O app escolhido não abre este tipo de arquivo. Troque o arquivo ou desvincule para salvar.” (não salva vínculo; bloqueia “Salvar”); tipo desconhecido — aviso `warningTint`/`onWarningTint` “Tipo de arquivo desconhecido” / “Não foi possível identificar o tipo deste arquivo. Você pode salvar, mas o app escolhido pode não abri-lo.” (permite salvar); provedor sem permissão persistente — erro “Sem permissão para o arquivo” / “Não foi possível manter o acesso a este arquivo. Escolha outro arquivo.” (não salva vínculo; bloqueia “Salvar”); no modo editar com arquivo indisponível — erro “Arquivo indisponível” / “O arquivo vinculado foi movido, apagado ou está sem permissão de leitura. Troque o arquivo ou desvincule.” (o vínculo inválido não é mantido ao salvar).

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; conteúdo rolável e ações inferiores fixas acima da área segura e do teclado; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; sem Caco; cartões e campos em `surface`; ações “Trocar” e “Desvincular” em `accent`; erros em `dangerTint`/`onDangerTint`, avisos em `warningTint`/`onWarningTint`; ação destrutiva em `danger`/`onDanger`.

**Comportamentos e interações:** “Salvar” fica desabilitado sem app ou com erro bloqueante de arquivo (tipo não aceito ou provedor sem permissão persistente); não bloqueia por nome vazio, duplicado ou tipo desconhecido. Ao salvar, aplica o nome sem espaços nas pontas, persiste o passatempo e o vínculo válido, solicita a permissão persistente de leitura quando houver arquivo (sem copiar nem ler o conteúdo e sem afetar a pasta do CSV) e retorna à origem atualizada: Início (vazio ou diálogo de indisponibilidade) ou Passatempos (“Editar”/“Adicionar passatempo”). Se a gravação da configuração falhar, o formulário permanece aberto com os dados preenchidos e mostra erro inline, sem aplicar a alteração. No modo editar, “Remover passatempo” abre “Remover passatempo?” e, confirmado, remove e retorna à origem atualizada, preservando arquivo, CSV e histórico. Voltar ou “Cancelar” com alterações não salvas abre “Descartar alterações?”; sem alterações, volta direto.

**Requisitos atendidos:** RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

### 5. Escolher app

**Sem imagem gerada.**

**Entrada e objetivo:** seleção do app de destino a partir do formulário de adicionar/editar passatempo; permite escolher ou trocar entre apps lançáveis instalados.

**Layout:** top app bar com seta de voltar e título “Escolher app”; sem Caco. Lista vertical rolável de apps lançáveis instalados, em linhas de “Escolher app” definidas em `estilo-base-ciclo01.md`, com check no app selecionado (sem seta). Sem busca nesta versão.

**Textos e estados:** carregando com spinner e “Carregando apps...”; vazio com “Nenhum app disponível” / “Não encontramos apps que possam ser abertos pelo Retome.”; erro em painel `dangerTint`/`onDangerTint` com “Não foi possível listar os apps” / “Não conseguimos ler os apps instalados. Tente novamente.” e botão “Tentar novamente”.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; lista rolável; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; sem Caco; itens em `surface`; check em `accent`; erro em `dangerTint`/`onDangerTint`.

**Comportamentos e interações:** só apps lançáveis instalados; tocar seleciona e retorna imediatamente ao formulário com nome e pacote do app; tocar no já selecionado apenas retorna; voltar sem escolher mantém o app atual; o item atual anuncia “Selecionado”.

**Requisitos atendidos:** RF-02, RF-17, RF-18, RNF-01, RNF-07.

### 6. Histórico

**Arquivos de referência:** `05-historico-vazio-claro-360x800`, `06-historico-dados-claro-360x800` (os arquivos escuros derivados usarão `escuro` no lugar de `claro`). `06` usa o período Semana como imagem de referência de “com dados”; ao abrir a tela, o período inicial é Dia. Dia, Mês, carregando e erro não têm arquivo próprio e são especificados abaixo.

**Layout:** top app bar com seta de voltar, título “Histórico” e ação textual “Exportar” com ícone de compartilhar à direita (habilitada apenas quando há dados). Em “com dados”: controle segmentado “Dia | Semana | Mês” com segmento selecionado preenchido em tinta, iniciando em “Dia” ao abrir a tela; cartão de resumo com rótulo do período e intervalo de datas, tempo total em destaque com números tabulares e legenda de quantidade de sessões; seção “Por passatempo” com uma linha por agrupamento do período, exibindo o nome personalizado como título principal ou, na ausência dele, o nome do app, o nome do app como texto secundário quando houver nome personalizado, e o total do período à direita; seção “Sessões” com lista agrupada por dia, cada sessão mostrando horário de início, nome exibido e duração. Sem gráficos.

**Textos e estados:**
- **Carregando (não gerado):** top app bar com “Exportar” desabilitado; indicador circular em `accent` e legenda “Carregando sessões...” no centro; sem controle segmentado nem cartões.
- **Vazio (05):** top app bar com “Exportar” desabilitado; ilustração do Caco em tinta ao centro (expressão calma; placeholder permitido); título “Nenhuma sessão registrada ainda”; corpo “Quando você iniciar um passatempo pelo Retome, suas sessões aparecem aqui.”; botão secundário “Ir para o Início”; sem controle segmentado nem resumo.
- **Com dados (06):** o arquivo de referência usa o período Semana como exemplo; ao abrir a tela, o período selecionado é Dia. Períodos do calendário local: Dia = hoje (“Hoje · 20 dez”, exemplo “50 min”, “2 sessões”, linha de atividade “Meu livro” com secundário “Nome do app” e total “50 min”); Semana = segunda a domingo (“Esta semana · 14–20 dez”, exemplo “2 h 10 min”, “8 sessões”, linha de atividade “Meu livro” / “Nome do app” com total “2 h 10 min”, sessões agrupadas em “Hoje, 20 dez” e “Ontem, 19 dez”); Mês = mês atual (“Este mês · dezembro”, exemplo “9 h 25 min”, “34 sessões”, linha de atividade “Meu livro” / “Nome do app” com total “9 h 25 min”, lista agrupada por dia). Dia usa “Hoje · [data]”, Semana usa “Esta semana · [início]–[fim]” e Mês usa “Este mês · [mês]”. Sessões com menos de 1 minuto não são registradas nem exibidas; os horários são exibidos no fuso local a partir dos timestamps UTC do CSV; totais são exibidos em horas e minutos inteiros arredondados para baixo. “Exportar” habilitado.
- **Erro de leitura (não gerado):** top app bar com “Exportar” desabilitado; painel de erro com ícone em tom de erro, título “Não foi possível ler o arquivo de sessões”, corpo “Não conseguimos abrir o sessoes.csv na pasta atual. Verifique se o arquivo existe ou escolha outra pasta.”; botão principal “Tentar novamente” e botão secundário “Abrir Configurações”; sem controle segmentado.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; em “com dados”, o conteúdo rola verticalmente (resumo, atividade e lista) e a top app bar permanece no topo; a lista cresce conforme o número de sessões; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; nenhum Caco em carregando/erro; no vazio, Caco em `#171717` no claro e `#F5F2EB` no escuro; cartões em `surface`; painel de erro em `dangerTint`/`onDangerTint`; segmento ativo em `primary`/`onPrimary`.

**Comportamentos e interações:** a leitura do CSV atual acontece ao entrar na tela e ao retomar o app; o estado “Carregando” aparece enquanto a leitura não termina. “Tentar novamente” relê o CSV e sai do erro; “Abrir Configurações” navega para Configurações. Ao abrir a tela, “Dia” fica selecionado por padrão; alternar Dia/Semana/Mês filtra os dados já lidos, sem nova leitura do arquivo; os três períodos reutilizam o mesmo componente de resumo, passatempo e lista. A seção “Por passatempo” agrupa pelo nome do app e pelo nome personalizado registrado em cada sessão; quando o nome personalizado existe, ele é o texto principal e o nome do app fica como secundário; sem nome personalizado, o nome do app é o texto principal. Sessões e totais refletem os nomes gravados em cada registro; dois passatempos do mesmo app com o mesmo nome continuam agrupados, pois o CSV não recebe `PastimeId`. “Exportar” compartilha o `sessoes.csv` atual pela folha de compartilhamento do Android (tela do sistema, não redesenhada); fica desabilitado em vazio, carregando e erro. “Ir para o Início” volta à Início; a seta de voltar também retorna à Início. A lista é rolável e cada sessão é legível linearmente por leitor de tela.

**Requisitos atendidos:** RF-08 (leitura do CSV), RF-09, RF-10, RF-07 (padrão de exibição de duração em minutos), RF-01 (navegação), RF-20 (agrupamento sem alterar o CSV), RNF-01, RNF-07.

### 7. Configurações

**Arquivo de referência:** `07-configuracoes-padrao-claro-360x800` (o arquivo escuro derivado será `07-configuracoes-padrao-escuro-360x800`). Os estados de pendências, erro de escrita do CSV e conflito de arquivo não têm arquivo próprio e são especificados abaixo.

**Layout:** top app bar com seta de voltar e título “Configurações”; seções com rótulo em caixa alta e cartões: “SESSÃO” com “Intervalo dos blocos” (descrição, campo numérico com sufixo “min” e botões − e +); “APARÊNCIA” com “Tema” e controle segmentado “Sistema | Claro | Escuro” (padrão “Sistema”); “ARMAZENAMENTO” com “Pasta do CSV” (valor, legenda “sessoes.csv”, botão de escolher/alterar pasta); “PERMISSÕES” com duas linhas, “Acesso ao uso” e “Notificações”, cada uma com descrição, chip de status, apoio condicional e ação; abaixo do cartão de permissões, botão de texto “Entender as permissões”. Rola verticalmente.

**Textos e estados:**
- **Padrão (07):** intervalo “15 min”; tema “Sistema” selecionado; pasta “Armazenamento interno do app” (pasta não escolhida) com botão “Escolher pasta”; Acesso ao uso “Concedida” com descrição “Encerra a sessão quando você sai do passatempo.” e ação “Gerenciar”; Notificações “Concedida” com descrição “Mostra o tempo decorrido durante a sessão, os avisos de bloco e a confirmação final.” e ação “Gerenciar”.
- **Pendências (não gerado):** pasta escolhida “Downloads/Retome” com botão “Alterar pasta”; Acesso ao uso com chip “Pendente” (tom de atenção), apoio “Sem esta permissão, a sessão não pode ser iniciada.” e ação “Conceder”; Notificações com chip “Negada” (tom de erro), apoio “Você pode continuar, mas não verá o tempo decorrido nem os avisos.” e ação “Ativar”. Intervalo permanece “15 min”.
- **Erro de escrita do CSV (não gerado):** mesmo layout com pasta escolhida, permissões concedidas e intervalo “15 min”; abaixo da linha de pasta, cartão inline de erro em `dangerTint`, não bloqueante: ícone de erro, título “Não foi possível salvar o sessoes.csv”, corpo “A pasta escolhida está indisponível ou sem permissão de escrita. N sessões aguardando gravação.”, botão pequeno “Tentar novamente” e botão secundário/texto “Escolher outra pasta”. O erro não impede iniciar uma nova sessão nem abre popups; novas tentativas ocorrem ao abrir o Retome, ao iniciar uma sessão e ao tocar em “Tentar novamente”.
- **Conflito de arquivo (não gerado):** tela de Configurações (pasta “Downloads/Retome”, permissões concedidas, intervalo “15 min”) escurecida por scrim de 32% com diálogo modal centralizado: título “Já existe um sessoes.csv”; corpo “A pasta escolhida já contém um arquivo de sessões. Substituir o arquivo existente pelo atual?”; ações “Cancelar” (texto) e “Substituir” (botão destrutivo preenchido). Não há opção de mesclar.

**Tamanhos e quebra:** base 360 × 800 dp; margens de 20 dp (360–399 dp) e 24 dp (a partir de 400 dp); coluna única; rolagem vertical; o diálogo se adapta à largura com margem mínima de 24 dp e não deve estourar em 360 dp; sem outro ponto de quebra.

**Tema:** claro e escuro com os tokens de `estilo-base.md`; sem Caco; cartões em `surface`; chips de status com ícone + texto; erro em `dangerTint`/`onDangerTint`; diálogo em `surface` com botão destrutivo em `danger`/`onDanger`.

**Comportamentos e interações:** o campo “Intervalo dos blocos” aceita inteiros de 5 a 120; os botões − e + alteram em passos de 5 e o toque no valor permite digitar o número exato; valor fora do intervalo mostra erro inline “Use um valor entre 5 e 120 minutos.” e não é salvo; valor válido é aplicado ao confirmar/sair do campo, sem botão “Salvar”. “Escolher pasta”/“Alterar pasta” abre o seletor de pastas do Android (tela do sistema, não redesenhada); se a pasta de destino já contiver `sessoes.csv`, abre o diálogo de conflito; “Cancelar” fecha o diálogo e mantém a pasta atual; “Substituir” copia o arquivo atual sobre o do destino e atualiza a pasta; se a cópia falhar, exibe o erro inline; cancelar o seletor do sistema não altera nada. As ações “Conceder”/“Ativar”/“Gerenciar” abrem as telas do sistema correspondentes (Acesso ao uso ou notificações) e os status são relidos ao retomar o app. A escolha em “APARÊNCIA” (Sistema, Claro ou Escuro) é aplicada imediatamente em todo o app, persiste entre aberturas e não tem botão “Salvar”; “Sistema” volta a seguir o tema do Android. “Entender as permissões” abre a tela de boas-vindas/permissões com seta de voltar e botão “Concluir” retornando à Configurações. “Tentar novamente” no erro de escrita repete a gravação e remove o cartão de erro se funcionar; “Escolher outra pasta” abre o seletor. O diálogo prende o foco e pode ser fechado por “Cancelar” ou botão de voltar do sistema, sem substituir o arquivo.

**Requisitos atendidos:** RF-08, RF-11, RF-12, RF-15, RF-01 (acesso pela Início), RNF-01, RNF-07.

### 8. Diálogos e estados sem imagem

Os diálogos seguem o componente Dialog do estilo base; a ação destrutiva é preenchida em `danger`/`onDanger`.

- **Passatempo indisponível:** título “Passatempo indisponível”; corpo conforme o motivo: app — “O app deste passatempo não está instalado, está desativado ou não pode ser aberto.”; arquivo — “O arquivo vinculado foi movido, apagado ou está sem permissão de leitura.”; tipo — “O app escolhido não aceita o tipo deste arquivo.”; ações “Cancelar” (texto) e “Editar” (primário). Abre ao tocar em cartão com problema na Início; “Editar” abre “Editar passatempo” com origem na Início; “Cancelar” fecha sem sessão.
- **Não foi possível abrir o passatempo:** título “Não foi possível abrir o passatempo”; corpo “O app ou o arquivo não pôde ser aberto. Verifique o passatempo ou tente novamente.”; ações “Cancelar” e “Editar”. Abre em falha de abertura em runtime; nenhuma sessão começa ou é registrada; a disponibilidade é recalculada ao fechar.
- **Remover passatempo?:** título “Remover passatempo?”; corpo “O passatempo será removido da lista. O arquivo do usuário, o CSV e o histórico de sessões não serão apagados.”; ações “Cancelar” e “Remover” (destrutivo). Confirma a remoção descrita em “Passatempos”/formulário; cancelar mantém tudo.
- **Descartar alterações?:** título “Descartar alterações?”; corpo “As alterações não salvas serão perdidas.”; ações “Continuar editando” e “Descartar” (destrutivo). “Descartar” volta à origem sem salvar.
- **Demais estados sem imagem:** validações e permissões do formulário (seção 4), aviso de notificações e bloqueio/erro da Início (seção 2) e estados de “Escolher app” (seção 5), sempre com ícone + texto, sem depender só de cor.

**Requisitos atendidos:** RF-02, RF-12, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-02, RNF-07.

### 9. Notificações e telas do sistema (não desenhadas)

- **Notificação persistente (RF-03):** exibida pelo Android durante a sessão ativa, com o texto “Sessão ativa · X min” (minutos inteiros arredondados para baixo, 0 min no primeiro minuto, atualizada ao menos a cada minuto) e sem botões de ação; o Retome não tem tela de sessão ativa.
- **Notificação inicial (RF-04):** “Sessão iniciada”, com som padrão do sistema e vibração leve.
- **Avisos de bloco (RF-05):** notificação do sistema “Bloco de N min concluído” (N dinâmico) a cada bloco de N minutos concluído, com som padrão.
- **Notificação final (RF-07):** “Sessão registrada: X min”, com X em minutos inteiros arredondados para baixo; som padrão do sistema. Sessões com menos de 1 minuto são descartadas e não geram notificação final.
- **Folha de compartilhamento (RF-09) e seletor de pastas (RF-08):** telas do sistema Android acionadas por “Exportar” e “Escolher pasta”/“Alterar pasta”; não redesenhadas.
- **Telas de permissão do Android (RF-11, RF-12):** Acesso ao uso e notificações são concedidos nas telas do sistema Android; o app apenas explica, mostra status e encaminha.

### Premissas de design

- Foram geradas 5 telas novas/ajustadas no tema claro no Stitch sobre o projeto existente (`08`, `09` e `12` novas; `10` substitui `03`; `08` substitui `02`); as versões escuras foram derivadas dos HTMLs exportados pela troca dos tokens de `estilo-base.md`, sem novo prompt de geração e sem mudar layout ou componentes. As telas `01`, `05`, `06` e `07` permanecem inalteradas em sua geração original; as antigas `02`, `03` e `04` foram removidas. As 18 imagens finais estão em `docs/design/telas/`. As imagens `07`, `08`, `10` e `12` foram geradas antes dos ajustes do Marco 01 (seção “APARÊNCIA”, centralização vertical com cartão agrupado no rodapé, contador “N/60” e toque longo nos cartões); não houve nova rodada de design e vale o contrato textual.
- A ordem dos passatempos é a de criação, sem reordenação nesta versão.
- “Editar” na Início fica visível apenas com passatempos e leitura das configurações concluída; oculto em vazio, carregando e erro.
- Textos de estados não previstos pelo briefing original foram propostos pelo design e incorporados a este contrato; a imagem é referência visual e vale o texto.
- “Exportar” fica visível, porém desabilitado, em Histórico vazio, carregando e com erro; habilita apenas quando há dados carregados.
- O Histórico mostra apenas o período corrente (hoje, semana atual de segunda a domingo e mês atual), sem navegação para períodos passados; a lista é agrupada por dia no fuso local; os dados de exemplo do arquivo 06 são ilustrativos e dinâmicos na implementação.
- Totais do Histórico são arredondados para baixo em minutos inteiros e formatados como “X h Y min” ou “Y min”; sessões com menos de 1 minuto não são gravadas nem exibidas.
- O intervalo dos blocos aceita qualquer inteiro entre 5 e 120; −/+ passam de 5 em 5 e o valor pode ser digitado diretamente; valor fora do intervalo mostra erro inline e não é salvo; valor válido é aplicado ao sair do campo, sem botão “Salvar”.
- Na primeira execução, a tela de boas-vindas não tem seta de voltar; aberta por Configurações ou pela Início, tem seta de voltar e o botão principal vira “Concluir”, retornando à origem.
- O aviso de notificações na Início não é dispensável e aparece quando Acesso ao uso está concedido, notificações não estão concedidas e há ao menos um passatempo; não bloqueia os cartões.
- As ilustrações do Caco nas telas são referências/placeholders gerados na ferramenta; o fundo bege gerado pelo Stitch foi removido e substituído por transparência (tinta `#171717` no claro e `#F5F2EB` no escuro), sem moldura. A arte final deve usar a ficha V2 tratada e pode substituir o placeholder sem mudar o layout.
- Nenhuma tela inclui login, internet, telemetria ou leitura de conteúdo; as únicas informações tratadas são aplicativo, nome personalizado, pacote/URI e nome de arquivo vinculados localmente, duração e o caminho do CSV, sem expor URI ou nome de arquivo em logs, relatórios ou no CSV (RNF-02).

## Índice de imagens de telas

Os arquivos abaixo estão em `docs/design/telas/` e representam as 9 telas/estados de referência nos temas claro e escuro (18 imagens). As imagens exportadas seguem a base de 360 × 800 dp do contrato (recorte real das exportações conforme `docs/design/notas-ferramenta.md` e `docs/design/notas-ferramenta-ciclo01.md`; as alturas exportadas são 390 × 884 px e, em `10`, 390 × 931 px). Os HTMLs adaptados em `docs/design/telas/html/` são referência técnica de layout e cores, não parte do contrato textual.

| Arquivo | Tela/estado representado | Tema | Tamanho | Relação com o ciclo anterior | Requisitos atendidos |
|---|---|---|---|---|---|
| `01-boas-vindas-permissoes-claro-360x800.png` | Boas-vindas e permissões — permissões pendentes | claro | 360×800 dp (base) | inalterada | RF-12, RF-11, RF-01, RNF-01, RNF-02, RNF-07 |
| `01-boas-vindas-permissoes-escuro-360x800.png` | Boas-vindas e permissões — permissões pendentes | escuro | 360×800 dp (base) | inalterada | RF-12, RF-11, RF-01, RNF-01, RNF-02, RNF-07 |
| `05-historico-vazio-claro-360x800.png` | Histórico — vazio | claro | 360×800 dp (base) | inalterada | RF-01, RF-09, RF-10, RNF-01, RNF-07 |
| `05-historico-vazio-escuro-360x800.png` | Histórico — vazio | escuro | 360×800 dp (base) | inalterada | RF-01, RF-09, RF-10, RNF-01, RNF-07 |
| `06-historico-dados-claro-360x800.png` | Histórico — com dados (Semana) | claro | 360×800 dp (base) | inalterada; rótulo da seção ajustado para “Por passatempo” | RF-07, RF-08, RF-09, RF-10, RNF-01, RNF-07 |
| `06-historico-dados-escuro-360x800.png` | Histórico — com dados (Semana) | escuro | 360×800 dp (base) | inalterada; rótulo da seção ajustado para “Por passatempo” | RF-07, RF-08, RF-09, RF-10, RNF-01, RNF-07 |
| `07-configuracoes-padrao-claro-360x800.png` | Configurações — padrão | claro | 360×800 dp (base) | inalterada | RF-01, RF-08, RF-11, RF-12, RF-15, RNF-01, RNF-07 |
| `07-configuracoes-padrao-escuro-360x800.png` | Configurações — padrão | escuro | 360×800 dp (base) | inalterada | RF-01, RF-08, RF-11, RF-12, RF-15, RNF-01, RNF-07 |
| `08-inicio-lista-claro-360x800.png` | Início — lista de passatempos | claro | 360×800 dp (base) | substitui `02-inicio-padrao` (removida) | RF-01, RF-02, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `08-inicio-lista-escuro-360x800.png` | Início — lista de passatempos | escuro | 360×800 dp (base) | substitui `02-inicio-padrao` (removida) | RF-01, RF-02, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `09-inicio-vazio-claro-360x800.png` | Início — vazio | claro | 360×800 dp (base) | novo | RF-01, RF-17, RNF-01, RNF-07 |
| `09-inicio-vazio-escuro-360x800.png` | Início — vazio | escuro | 360×800 dp (base) | novo | RF-01, RF-17, RNF-01, RNF-07 |
| `10-inicio-bloqueado-claro-360x800.png` | Início — bloqueado por falta de Acesso ao uso | claro | 360×800 dp (base) | substitui `03-inicio-bloqueado` (removida) | RF-01, RF-12, RF-17, RF-18, RNF-01, RNF-07 |
| `10-inicio-bloqueado-escuro-360x800.png` | Início — bloqueado por falta de Acesso ao uso | escuro | 360×800 dp (base) | substitui `03-inicio-bloqueado` (removida) | RF-01, RF-12, RF-17, RF-18, RNF-01, RNF-07 |
| `11-passatempos-lista-claro-360x800.png` | Passatempos — lista | claro | 360×800 dp (base) | novo | RF-01, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `11-passatempos-lista-escuro-360x800.png` | Passatempos — lista | escuro | 360×800 dp (base) | novo | RF-01, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `12-adicionar-passatempo-preenchido-claro-360x800.png` | Adicionar passatempo — preenchido | claro | 360×800 dp (base) | novo | RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |
| `12-adicionar-passatempo-preenchido-escuro-360x800.png` | Adicionar passatempo — preenchido | escuro | 360×800 dp (base) | novo | RF-01, RF-14, RF-17, RF-18, RF-19, RNF-01, RNF-07 |

Estados especificados em texto e sem imagem própria: permissões negadas e concedidas; Início carregando, erro de leitura das configurações e aviso de notificações; Passatempos vazio, carregando e erro; Adicionar/editar vazio, modo edição, validações de arquivo e app/arquivo indisponível; Escolher app carregando, vazio e erro; diálogos e estados de abertura; Histórico carregando e erro de leitura; Configurações com pendências, erro de escrita do CSV e conflito de pasta; e os estados de notificação do sistema (seção 9). As imagens antigas `02`, `03` e `04` foram removidas de `docs/design/telas/` e `docs/design/telas/html/`.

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

- **Cobertura:** as 9 telas/estados de referência (18 imagens) cobrem as jornadas de primeira execução/permissões, Início (lista, vazio, bloqueado e aviso de notificações), Passatempos (lista, vazio, carregando e erro), adicionar/editar/remover passatempo, escolher app, Histórico (vazio e com dados) e Configurações; as imagens cobrem os temas claro e escuro e a base 360 × 800 dp, com fluidez de 360 a 430 dp definida no texto para validação na implementação.
- **Comparação imagem × texto:** as telas novas/alteradas foram conferidas pelos HTMLs adaptados, textos, estados e dimensões; as telas `01`, `05` e `07` permanecem as mesmas do ciclo anterior e a `06` manteve layout e dados, com o rótulo da seção ajustado para “Por passatempo” (RF-10). A conferência visual fina em execução deve ser feita por agente com capacidade de ver imagens, em claro/escuro e 360–430 dp. A imagem `06-historico-dados` usa dados ilustrativos e a soma das sessões visíveis não fecha com o total exibido (mock); além disso, ela contém uma linha “menos de 1 min” que ficou obsoleta com a regra de descartar sessões abaixo de 1 minuto — vale o contrato textual e a implementação não deve exibir essas sessões.
- **Camada monocromática:** `marca-icone-mono-108dp.svg` reutiliza o mesmo caminho da camada de frente em uma cor sobre transparente, servindo como máscara alpha para ícones temáticos do Android; o ícone colorido é uma peça opaca de papel (#F5F2EB) com tinta #171717.
- **Decisões de especificação consolidadas nesta fase:** CSV mantém `aplicativo,atividade,inicio,fim,duracao_segundos`, timestamps UTC ISO 8601 com milissegundos e `inicio` como identificador natural; nome personalizado opcional (campo “Nome”), até 60 caracteres, com vazio removendo a personalização e preenchimento pelo nome do arquivo sem extensão; vários passatempos por usuário, inclusive do mesmo app; arquivo vinculado opcional com permissão persistente de leitura; disponibilidade derivada em runtime; sessões de passatempos do mesmo app com o mesmo nome continuam agrupadas no Histórico; textos de notificação genéricos; sessões com menos de 1 minuto descartadas; checkpoint interno por minuto para recuperação; pendências de gravação não bloqueiam novas sessões; notificações não bloqueiam a sessão; conflito de pasta somente com cancelar ou substituir, sem mesclar; histórico restrito aos períodos correntes com abertura em Dia; aparência Sistema/Claro/Escuro; toque longo na Início abre a edição do passatempo; lista de passatempos centralizada verticalmente com cartão agrupado no rodapé.
- **Ideias fora de escopo:** registradas em `docs/ideias.md`.
