# Estilo base — Retome (ciclo 01)

> Modo evolução, ciclo 01. Base anterior: `docs/design/estilo-base.md`. Mudanças deste ciclo marcadas com **[ciclo 01]**; o restante permanece igual.

## Mudanças do ciclo 01

- A Início passa a listar passatempos em cartões; o cartão de destaque único e o lápis de editar nome saem da Início, e o título hero 32/36 deixa de ser usado na lista.
- Novos componentes: cartão de passatempo, cartão de gestão de passatempo, painel de alerta bloqueante, campo de seleção (app), seção e ações inferiores do formulário.
- Semântica de cor corrigida: indisponibilidade de app/arquivo/tipo usa `danger`/`dangerTint`; `warning` fica para pendência e atenção; status nunca depende só de cor.
- O Caco passa a aparecer também no estado vazio da Início; continua ausente de Passatempos, formulário, seleção de app, erros, carregamento e Configurações.
- Rótulos de acessibilidade atualizados para o cabeçalho, os cartões de passatempo e as ações de gestão; a regra do lápis é removida.
- Bloco de diretrizes gerais atualizado para o ciclo 01.

## Identidade e tom

- **Direção:** “Papel e tinta” — acolhedora, calma, natural e editorial, com personalidade gráfica vinda do Caco.
- **Promessa visual:** uma interface calma, silenciosa e espaçosa; **[ciclo 01]** os passatempos configurados são os protagonistas da Início, sem ruído e sem confirmação para iniciar.
- **Tom de voz:** curto, direto e gentil em pt-BR; orienta sem culpar, sem gamificação e sem exclamações em excesso.
- **Referências:** identidade compartilhada do Caco em grafismo expressivo (traço preto artesanal, áreas preenchidas e espaços transparentes); a interface usa formas limpas e funcionais, sem imitar o traço à mão nos componentes.
- **Plataforma:** Android nativo, celular em retrato, tema claro/escuro seguindo o sistema, sem login, backend ou internet.

## Paleta

### Tema claro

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
| `danger` | `#B24B3C` | Erro, status “Negada”, indisponibilidade e ação destrutiva |
| `onDanger` | `#FFFDF9` | Texto sobre botão destrutivo |
| `dangerTint` / `onDangerTint` | `#F7DDD8` / `#7A2C22` | Fundo de erro, status “Negada” e indisponibilidade |

### Tema escuro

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
| `danger` | `#E58F7F` | Erro, status “Negada”, indisponibilidade e ação destrutiva |
| `onDanger` | `#171717` | Texto sobre botão destrutivo |
| `dangerTint` / `onDangerTint` | `#3D2421` / `#F6C4BA` | Fundo de erro, status “Negada” e indisponibilidade |

### Papéis e regras de cor

- Azul acinzentado (`accent`) é a cor de interação e informação; amarelo mostarda (`warning`) marca atenção e pendência; vermelho queimado (`danger`) é reservado a erro, indisponibilidade e ação destrutiva.
- **[ciclo 01]** Indicador de problema no item, aviso de indisponibilidade e painel de bloqueio negado usam `danger`/`dangerTint` com ícone + texto; o painel de Acesso ao uso pendente e o aviso de notificações usam `warning`/`warningTint`. Nunca usar só a cor para indicar estado.
- O Caco nunca é colorido com cores de acento: usa tinta preta (`#171717`) no tema claro e tinta clara (`#F5F2EB`) no escuro, sempre com áreas transparentes.
- Status nunca dependem só de cor: sempre têm ícone + texto (“Concedida”, “Pendente”, “Negada”, “App indisponível”, “Arquivo indisponível”, “Tipo não aceito”).
- Não usar gradientes, vidro, sombras fortes nem cores fora da paleta.

## Tipografia

- **Família:** Plus Jakarta Sans (Google Fonts) para toda a interface, com fallback para sans-serif do sistema; números tabulares (`tabular-nums`) em tempos e durações.
- **Escala:**
  - Hero / nome da atividade: 32/36 sp, peso 700 — **[ciclo 01]** não usado na lista da Início.
  - Título de boas-vindas / destaque: 28/34 sp, peso 700.
  - Título de tela (topo): 20/26 sp, peso 700.
  - **[ciclo 01]** Título de estado vazio (Início e Histórico): 20/26 sp, peso 700.
  - Título de seção: 18/24 sp, peso 600.
  - Título de cartão / item: 16/22 sp, peso 600; **[ciclo 01]** nome exibido do passatempo no cartão, em até duas linhas.
  - Corpo: 16/24 sp, peso 400; corpo secundário: 14/20 sp, peso 400/500.
  - Botão: 16/20 sp, peso 600; rótulo de status: 13/18 sp, peso 600.
  - Legenda: 12/16 sp, peso 500; rótulo de seção em caixa alta: 12/16 sp, peso 700, letter-spacing 0.06em.
- **Regras:** textos em pt-BR com acentuação correta; sem caixa alta em frases longas; títulos podem quebrar em até duas linhas; nunca truncar rótulos de ação ou status com reticências. **[ciclo 01]** Nomes de app e de arquivo podem quebrar em até duas linhas, com reticências apenas se excederem, mantendo o nome completo no rótulo de acessibilidade.

## Espaçamento e grade

- Grade base de 4 dp; ritmo vertical em 8, 12, 16, 24 e 32 dp.
- Coluna única; margem lateral de 20 dp em 360–399 dp e 24 dp a partir de 400 dp; largura máxima de conteúdo 480 dp, centralizada.
- Tamanho de referência: 360 × 800 dp; layouts fluidos de 360 a 430 dp de largura, sem mudança de estrutura ou número de colunas; telas com muito conteúdo rolam verticalmente.
- Área de toque mínima de 48 × 48 dp; botões primários com 52 dp de altura; linhas de lista com 56 dp mínimas; espaçamento mínimo de 8 dp entre alvos.
- **[ciclo 01]** Cartões de passatempo com altura mínima de 72 dp e padding de 16 dp; ações do cabeçalho e das linhas de gestão com alvo mínimo de 48 dp; barra de ações do formulário e botão “Adicionar passatempo” com 52 dp de altura.
- Respeitar as barras do sistema (status e navegação) como chrome do Android; não desenhar barras próprias.

## Raios, bordas e sombras

- Botões, campos e controles segmentados: raio 12 dp; segmento interno do controle segmentado: raio 10 dp.
- Cartões: raio 16 dp. **[ciclo 01]** O cartão de destaque da Início (raio 20 dp) foi removido; cartões de passatempo, de gestão e painel de alerta usam raio 16 dp.
- Dialogs: raio 24 dp; chips: raio total (999 dp).
- Cartões com 1 dp de borda `border`; cartões de alerta/erro com 1,5 dp da cor semântica; botões secundários com 1,5 dp de `outline`.
- Sem sombra em cartões; sombra discreta apenas em dialogs (elevação 2) e nunca como principal separação visual. No tema escuro, usar bordas em vez de sombra.

## Componentes recorrentes

- **Top app bar:** altura 56 dp; seta de voltar à esquerda em telas secundárias; título da tela em 20/26 sp, peso 700; ação textual à direita opcional (ex.: “Exportar”, “Adicionar”), com alvo de 48 dp.
- **[ciclo 01] Cabeçalho da Início:** símbolo pequeno e simplificado do Caco em tinta à esquerda + wordmark “Retome”; ação textual “Editar” à direita (alvo de 48 dp, rótulo de acessibilidade “Editar passatempos”), exibida apenas quando há passatempos e a lista está carregada.
- **Botão primário:** preenchido em `primary`, texto `onPrimary`, 52 dp de altura, raio 12 dp; estado desabilitado em `surfaceMuted` com texto `textMuted` e borda `border`.
- **Botão secundário:** contorno 1,5 dp `outline`, fundo transparente, texto `text`; mesma altura e raio do primário.
- **Botão de texto:** apenas rótulo em `accent` ou `text`, alvo de 48 dp, sem caixa. **[ciclo 01]** Ação destrutiva de texto usa `danger`.
- **Botão destrutivo preenchido:** fundo `danger`, texto `onDanger`, 52 dp de altura, raio 12 dp; usado em confirmações (ex.: “Remover”, “Descartar”).
- **Cartão:** `surface`, borda 1 dp `border`, raio 16 dp, padding de 16–20 dp.
- **[ciclo 01] Cartão de passatempo (Início):** `surface`, raio 16 dp, borda 1 dp `border`, padding 16 dp, altura mínima 72 dp; ícone do app de 40 dp à esquerda (fallback genérico em `surfaceMuted`/`outline` quando o app está indisponível); nome exibido 16/22 sp peso 600 em até duas linhas; nome do app em 13/18 sp `textMuted` quando há nome personalizado; indicador de problema em chip de 28 dp (`dangerTint`/`onDangerTint`, ícone de 16 dp + texto 13/18 sp peso 600) quando indisponível; seta `arrow_forward` de 24 dp em `text` nos itens disponíveis e `chevron_right` em `textMuted` nos itens com problema. O cartão inteiro é o alvo de toque para iniciar a sessão; não contém lápis, lixeira, menu nem botão de confirmação. Quando bloqueado por Acesso ao uso, o cartão permanece visível, sem setas e sem iniciar sessão.
- **[ciclo 01] Cartão de gestão de passatempo (Passatempos):** `surface`, raio 16 dp, borda 1 dp `border`, padding 16 dp; mesma identificação do cartão de passatempo (ícone, nome exibido, nome do app secundário, indicador de problema); rodapé com ações de texto “Editar” em `accent` e “Remover” em `danger`, cada uma com alvo de 48 dp e 8 dp entre elas, alinhadas à direita. O cartão não é alvo de toque inteiro.
- **[ciclo 01] Painel de alerta bloqueante:** `surface`, raio 16 dp, borda 1,5 dp `warning` (pendente) ou `danger` (negado), padding 16–20 dp; chip de status de 28 dp com ícone + texto, corpo 14/20 sp, botão primário de 52 dp e link de texto de 48 dp. Diferente do aviso inline, bloqueia a ação de iniciar sessão.
- **Controle segmentado:** trilho em `surfaceMuted`, raio 12 dp, altura 48 dp; segmento selecionado em `primary` com texto `onPrimary`; segmentos não selecionados em `textMuted`.
- **Chip de status:** pílula de 28–32 dp de altura, ícone de 16 dp + rótulo 13/18 sp peso 600; cores conforme seção de acessibilidade.
- **Linha de lista:** ícone 24 dp à esquerda, título 16/22 sp peso 500, subtítulo 13/18 sp em `textMuted`, seta à direita; alvo de 56 dp. **[ciclo 01]** Em “Escolher app”, a linha usa ícone do app de 40 dp, nome 16/22 sp peso 500/600 e check de seleção em `accent` à direita no item atual, sem seta; o alvo mínimo é 64 dp.
- **Campo numérico:** altura 52 dp, borda 1,5 dp `outline`, raio 12 dp, sufixo “min” em `textMuted`; foco com borda `accent` de 2 dp; acompanhado de botões − e + de 48 dp.
- **Campo de texto:** altura 52 dp, borda 1,5 dp `outline`, raio 12 dp, rótulo e texto de apoio em 13/18 sp `textMuted`; foco com borda `accent` de 2 dp; linha única. **[ciclo 01]** O campo de nome aceita até 40 caracteres e mostra contador “N/40” na linha de apoio, à direita.
- **[ciclo 01] Campo de seleção (app):** cartão `surface`, raio 12 dp, borda 1 dp `border`, altura mínima 64 dp, padding horizontal de 16 dp; ícone do app de 40 dp (ou placeholder genérico) à esquerda, nome do app em 16/22 sp peso 600, `chevron_right` em `textMuted` à direita; alvo de toque inteiro.
- **[ciclo 01] Seção de formulário:** rótulo 13/18 sp peso 600 em `textMuted` com etiqueta opcional em caixa alta 12/16 sp peso 700 (“OBRIGATÓRIO” ou “OPCIONAL”) à direita; campos e apoios abaixo.
- **[ciclo 01] Cartão de arquivo vinculado:** `surface`, raio 12 dp, borda 1 dp `border`, padding 16 dp; estado sem arquivo com ícone de clipe, texto “Nenhum arquivo vinculado” e ação de texto “Escolher arquivo” (48 dp); estado selecionado com ícone de arquivo, nome do arquivo em 16/22 sp peso 600 (até duas linhas), e ações de texto “Trocar” e “Desvincular” em `accent` (48 dp cada, 8 dp entre elas).
- **[ciclo 01] Ações inferiores do formulário:** barra fixa acima da área segura com botões “Cancelar” (secundário) e “Salvar” (primário), lado a lado, 52 dp de altura, 12 dp entre eles; “Salvar” desabilitado sem app selecionado ou com erro bloqueante de arquivo.
- **Aviso inline:** fundo `warningTint` com texto `onWarningTint`, ícone de 20 dp, texto 14/20 sp; não bloqueia a ação principal. **[ciclo 01]** Usado no aviso de notificações da Início e nos avisos de arquivo com tipo desconhecido.
- **Erro inline / painel de erro:** fundo `dangerTint` com texto `onDangerTint`, ícone de 20–24 dp; ações “Tentar novamente” (primária) e “Escolher outra pasta” / “Abrir Configurações” (secundária/texto). **[ciclo 01]** Também usado nos erros bloqueantes de arquivo, no erro de leitura das configurações e no diálogo de indisponibilidade.
- **Dialog:** superfície `surface`, raio 24 dp, padding de 24 dp, scrim de 32% preto; título 20/26 sp peso 600, corpo 15/22 sp; ações alinhadas à direita, destrutiva em `danger`; prende o foco e fecha por “Cancelar” ou voltar do sistema.
- **Indicador de carregamento:** spinner circular de 32 dp em `accent` com legenda 14/20 sp em `textMuted`.
- **Movimento:** transições de estado de 150–200 ms com curva padrão; sem animação essencial; respeitar a opção de reduzir movimento do sistema.

## Iconografia e personagem

- **Ícones funcionais:** Material Symbols Rounded, lineares, 24 dp (20 e 28 dp em casos específicos), traço consistente; nunca usar emoji como ícone.
- **[ciclo 01] Ícones de app:** nos cartões, no formulário e em “Escolher app”, usar o ícone do app de destino obtido do Android em 40 dp; nos mockups e estados sem app real, quadrado arredondado com glifo abstrato, nunca marca real. Fallback para app indisponível: mesmo quadrado arredondado genérico em `surfaceMuted`/`outline`.
- **Caco:** sagui-de-tufo-branco em grafismo expressivo, contorno preto grosso e irregular, áreas pretas preenchidas, áreas internas e externas transparentes (o fundo da tela aparece através do personagem), sem preenchimento branco sólido, sem gradiente, sem sombra e sem 3D.
- **Onde o Caco aparece:** ilustração na tela de boas-vindas/permissões; ilustração no estado vazio do Histórico; **[ciclo 01]** ilustração no estado vazio da Início; símbolo pequeno e simplificado no cabeçalho da Início ao lado do nome “Retome”. Não aparece em Passatempos, formulário, seleção de app, diálogos, estados de erro, carregamento ou Configurações.
- **Variação de tema:** no tema claro, tinta `#171717`; no tema escuro, tinta `#F5F2EB` (versão clara alternativa autorizada pelo guia).
- **Uso seguro:** as ilustrações geradas nas telas são referências/placeholders; usar a ficha V2 (`docs/design/referencias/ficha.png`) como referência principal e substituir por arte final tratada quando disponível, sem moldura e sem fundo próprio. A ilustração do vazio da Início segue o mesmo tratamento da do vazio do Histórico.

## Acessibilidade e contraste

- Contraste verificado: texto principal sobre fundo 16,04:1 (claro) e 16,04:1 (escuro); texto secundário 6,93:1/8,90:1; `accent` como texto 4,56:1/9,22:1; texto `onDanger` sobre `danger` 5,21:1 (claro) e 7,31:1 (escuro); textos de chips de status ≥7,37:1.
- Todo texto normal deve ter contraste mínimo 4,5:1 e texto grande mínimo 3:1; componentes e ícones essenciais, 3:1.
- Não usar apenas cor para status, seleção ou erro; sempre acompanhar de ícone e/ou texto.
- Alvos de toque mínimos de 48 dp; permitir que botões e linhas cresçam com fonte ampliada, sem cortar texto; suportar escala de fonte do Android e rolagem vertical.
- **[ciclo 01] Rótulos de acessibilidade:**
  - Cabeçalho da Início: ação “Editar” anunciada como “Editar passatempos”.
  - Cartão de passatempo disponível: botão “Iniciar sessão de [nome exibido]”; com problema: “[nome exibido], indisponível: [motivo]” com o motivo (“App indisponível”, “Arquivo indisponível” ou “Tipo não aceito”) e ação “Toque para saber mais”; bloqueado por Acesso ao uso: “[nome exibido], indisponível: Acesso ao uso pendente” (ou “negado”), sem ação de início.
  - Cartão de gestão: ações “Editar [nome exibido]” e “Remover [nome exibido]”; o indicador de problema é lido como status.
  - “Escolher app”: cada linha anuncia o nome do app e o estado “Selecionado” no item atual; a ação de voltar é anunciada.
  - Formulário: campos anunciam rótulo, valor, obrigatoriedade e texto de apoio; ações “Trocar” e “Desvincular” incluem o nome do arquivo; erros e avisos inline são anunciados.
  - Diálogos: título anunciado ao abrir, foco preso e ações com rótulos completos.
- Ordem de foco lógica, títulos de tela anunciados e foco visível de 2 dp em `accent`.

## Bloco de diretrizes gerais (copiar literalmente no Prompt 1 — somente tema claro)

```text
Retome Android app design system — Brazilian Portuguese (pt-BR), light theme for this cycle.
Product: a calm personal Android app for starting chosen pastimes, logging sessions to CSV and viewing history. Home lists configured pastimes; tapping a pastime card starts its session in at most two taps, with no confirmation. Editing or removing pastimes happens only in the separate "Passatempos" screen opened by the Home header text action "Editar"; pastime cards never contain edit/remove controls. Each pastime has a runtime app name (default title), optional custom activity name (title when set, app name secondary) and optional linked file. Never use real app brands/logos; use "Nome do app" for runtime app names and a neutral generic app icon (rounded square with an abstract glyph).
"Paper and ink": warm, calm, editorial, spacious. Light: bg #F5F2EB, surface #FFFDF9, surfaceMuted #ECE6DA, text #171717, muted #57524A, border #D8D1C4, outline #6B655B. Accents: blue-gray #4E7385 (links, selection, info), mustard #D5AD58 with tint #F6EACD/#5B430D (warning/pending), burnt red #B24B3C with tint #F7DDD8/#7A2C22 (errors/unavailable/destructive). Primary button #171717 bg, #FFFDF9 text; destructive #B24B3C bg, #FFFDF9 text. Minimal shadows; use borders.
Font: Plus Jakarta Sans 400-700; screen title 20sp bold, empty-state heading 20sp bold, item title 16sp semibold, body 15-16sp, secondary 13sp muted, labels 12-14sp; tabular numbers. Never truncate action or status labels with ellipsis.
Layout: Android portrait 360x800dp, single column, 20dp margins, 4dp grid, max content width 480dp. Cards radius 16dp + 1dp border; buttons/fields 12dp; dialogs 24dp; touch targets 48dp+; primary buttons 52dp. Standard Android status bar only; no bottom navigation.
Components: ink primary button, outlined secondary button, text button, grouped cards, status chips (icon + text), list rows with chevrons, text field with supporting text, centered modal dialog with scrim, blocking alert panel (surface card, 1.5dp semantic border, status chip, body, action).
Caco: white-tufted marmoset in bold hand-drawn black ink style: thick expressive outlines, varied line weight, filled ink areas, transparent negative space, no white fills/gradients/3D/shadows/frame. Show only where specified. Other icons: Material Symbols Rounded 24dp. App icons are runtime app icons; use a generic rounded square with an abstract glyph in mockups.
Copy: Brazilian Portuguese with accents. Light-theme screens only. Do not design Android system screens (file picker, permissions, notifications), share sheet or folder picker; do not add extra features or navigation. Keep existing Retome screens, tokens, typography and Caco unchanged unless specified.
```
