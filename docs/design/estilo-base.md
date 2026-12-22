# Estilo base — Retome

## Identidade e tom

- **Direção:** “Papel e tinta” — acolhedora, calma, natural e editorial, com personalidade gráfica vinda do Caco.
- **Promessa visual:** uma interface de leitura silenciosa e espaçosa; o passatempo ReadEra é sempre o protagonista da Início, sem ruído e sem confirmação.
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
| `danger` | `#B24B3C` | Erro, status “Negada” e ação destrutiva |
| `onDanger` | `#FFFDF9` | Texto sobre botão destrutivo |
| `dangerTint` / `onDangerTint` | `#F7DDD8` / `#7A2C22` | Fundo de erro e status “Negada” |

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
| `danger` | `#E58F7F` | Erro, status “Negada” e ação destrutiva |
| `onDanger` | `#171717` | Texto sobre botão destrutivo |
| `dangerTint` / `onDangerTint` | `#3D2421` / `#F6C4BA` | Fundo de erro e status “Negada” |

### Papéis e regras de cor

- Azul acinzentado (`accent`) é a cor de interação e informação; amarelo mostarda (`warning`) marca atenção e pendência; vermelho queimado (`danger`) é reservado a erro e ação destrutiva.
- O Caco nunca é colorido com cores de acento: usa tinta preta (`#171717`) no tema claro e tinta clara (`#F5F2EB`) no escuro, sempre com áreas transparentes.
- Status nunca dependem só de cor: sempre têm ícone + texto (“Concedida”, “Pendente”, “Negada”).
- Não usar gradientes, vidro, sombras fortes nem cores fora da paleta.

## Tipografia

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

## Espaçamento e grade

- Grade base de 4 dp; ritmo vertical em 8, 12, 16, 24 e 32 dp.
- Coluna única; margem lateral de 20 dp em 360–399 dp e 24 dp a partir de 400 dp; largura máxima de conteúdo 480 dp, centralizada.
- Tamanho de referência: 360 × 800 dp; layouts fluidos de 360 a 430 dp de largura, sem mudança de estrutura ou número de colunas; telas com muito conteúdo rolam verticalmente.
- Área de toque mínima de 48 × 48 dp; botões primários com 52 dp de altura; linhas de lista com 56 dp mínimas; espaçamento mínimo de 8 dp entre alvos.
- Respeitar as barras do sistema (status e navegação) como chrome do Android; não desenhar barras próprias.

## Raios, bordas e sombras

- Botões, campos e controles segmentados: raio 12 dp; segmento interno do controle segmentado: raio 10 dp.
- Cartões: raio 16 dp; cartão de destaque da Início: raio 20 dp.
- Dialogs: raio 24 dp; chips: raio total (999 dp).
- Cartões com 1 dp de borda `border`; cartões de alerta/erro com 1,5 dp da cor semântica; botões secundários com 1,5 dp de `outline`.
- Sem sombra em cartões; sombra discreta apenas em dialogs (elevação 2) e nunca como principal separação visual. No tema escuro, usar bordas em vez de sombra.

## Componentes recorrentes

- **Top app bar:** altura 56 dp; seta de voltar à esquerda em telas secundárias; título da tela em 20/26 sp, peso 700; ação textual à direita opcional (ex.: “Exportar”), com alvo de 48 dp.
- **Botão primário:** preenchido em `primary`, texto `onPrimary`, 52 dp de altura, raio 12 dp; estado desabilitado em `surfaceMuted` com texto `textMuted` e borda `border`.
- **Botão secundário:** contorno 1,5 dp `outline`, fundo transparente, texto `text`; mesma altura e raio do primário.
- **Botão de texto:** apenas rótulo em `accent` ou `text`, alvo de 48 dp, sem caixa.
- **Cartão:** `surface`, borda 1 dp `border`, raio 16 dp, padding de 16–20 dp.
- **Cartão de destaque (Início):** `surface`, raio 20 dp, padding de 24 dp; é o próprio alvo de toque do passatempo, sem botão de confirmação separado.
- **Controle segmentado:** trilho em `surfaceMuted`, raio 12 dp, altura 48 dp; segmento selecionado em `primary` com texto `onPrimary`; segmentos não selecionados em `textMuted`.
- **Chip de status:** pílula de 28–32 dp de altura, ícone de 16 dp + rótulo 13/18 sp peso 600; cores conforme seção de acessibilidade.
- **Linha de lista:** ícone 24 dp à esquerda, título 16/22 sp peso 500, subtítulo 13/18 sp em `textMuted`, seta à direita; alvo de 56 dp.
- **Campo numérico:** altura 52 dp, borda 1,5 dp `outline`, raio 12 dp, sufixo “min” em `textMuted`; foco com borda `accent` de 2 dp; acompanhado de botões − e + de 48 dp.
- **Aviso inline:** fundo `warningTint` com texto `onWarningTint`, ícone de 20 dp, texto 14/20 sp; não bloqueia a ação principal.
- **Erro inline / painel de erro:** fundo `dangerTint` com texto `onDangerTint`, ícone de 20–24 dp; ações “Tentar novamente” (primária) e “Escolher outra pasta” / “Abrir Configurações” (secundária/texto).
- **Dialog:** superfície `surface`, raio 24 dp, padding de 24 dp, scrim de 32% preto; título 20/26 sp peso 600, corpo 15/22 sp; ações alinhadas à direita, destrutiva em `danger`.
- **Indicador de carregamento:** spinner circular de 32 dp em `accent` com legenda 14/20 sp em `textMuted`.
- **Movimento:** transições de estado de 150–200 ms com curva padrão; sem animação essencial; respeitar a opção de reduzir movimento do sistema.

## Iconografia e personagem

- **Ícones funcionais:** Material Symbols Rounded, lineares, 24 dp (20 e 28 dp em casos específicos), traço consistente; nunca usar emoji como ícone.
- **Caco:** sagui-de-tufo-branco em grafismo expressivo, contorno preto grosso e irregular, áreas pretas preenchidas, áreas internas e externas transparentes (o fundo da tela aparece através do personagem), sem preenchimento branco sólido, sem gradiente, sem sombra e sem 3D.
- **Onde o Caco aparece:** ilustração na tela de boas-vindas/permissões; ilustração no estado vazio do Histórico; símbolo pequeno e simplificado no cabeçalho da Início ao lado do nome “Retome”. Não aparece nas demais telas, estados de erro, carregamento ou Configurações.
- **Variação de tema:** no tema claro, tinta `#171717`; no tema escuro, tinta `#F5F2EB` (versão clara alternativa autorizada pelo guia).
- **Uso seguro:** as ilustrações geradas nas telas são referências/placeholders; usar a ficha V2 (`docs/design/referencias/ficha.png`) como referência principal e substituir por arte final tratada quando disponível, sem moldura e sem fundo próprio.

## Acessibilidade e contraste

- Contraste verificado: texto principal sobre fundo 16,04:1 (claro) e 16,04:1 (escuro); texto secundário 6,93:1/8,90:1; `accent` como texto 4,56:1/9,22:1; texto `onDanger` sobre `danger` 5,21:1 (claro) e 7,31:1 (escuro); textos de chips de status ≥7,37:1.
- Todo texto normal deve ter contraste mínimo 4,5:1 e texto grande mínimo 3:1; componentes e ícones essenciais, 3:1.
- Não usar apenas cor para status, seleção ou erro; sempre acompanhar de ícone e/ou texto.
- Alvos de toque mínimos de 48 dp; permitir que botões e linhas cresçam com fonte ampliada, sem cortar texto; suportar escala de fonte do Android e rolagem vertical.
- Rótulos de acessibilidade em pt-BR para ações, controles e status; o cartão da Início é um único botão acessível com rótulo “Abrir ReadEra e iniciar sessão de leitura”.
- Ordem de foco lógica, títulos de tela anunciados e foco visível de 2 dp em `accent`.

## Bloco de diretrizes gerais (copiar literalmente no Prompt 1)

```text
Design the Android app Retome in Brazilian Portuguese (pt-BR).
Product: a calm personal Android app that replaces unconscious social media opening with ReadEra. Opening Retome and tapping the ReadEra card starts a reading session in at most two taps, with no confirmation.
Visual direction "Paper and ink": warm, calm, editorial, spacious. Light theme: bg #F5F2EB, surface #FFFDF9, text #171717, muted #57524A, border #D8D1C4, outline #6B655B. Dark theme: bg #171717, surface #232220, text #F5F2EB, muted #BDB6A8, border #3D3A33, outline #8E8779.
Accents: blue-gray #4E7385 / #9EBFCE (links, selection, info), mustard #D5AD58 / #E1BC6B (pending/warning), burnt red #B24B3C / #E58F7F (errors, destructive only) for light/dark. Primary button: #171717 bg, #FFFDF9 text (light); #F5F2EB bg, #171717 text (dark). Destructive button: #B24B3C bg, #FFFDF9 text (light); #E58F7F bg, #171717 text (dark). Minimal shadows; use borders and spacing.
Typography: Plus Jakarta Sans, weights 400/500/600/700; hero 32sp bold, screen titles 20sp bold, section titles 16-18sp semibold, body 15-16sp, labels 12-14sp; tabular numbers for times.
Layout: Android phone portrait 360x800dp, single column, 20dp side margins, 4dp spacing grid, vertical gaps 8/12/16/24/32dp. Cards radius 16dp with 1dp border; buttons and fields radius 12dp; dialogs radius 24dp. Touch targets 48dp+; primary buttons 52dp high. Top app bar: back arrow on secondary screens, title left, optional right text action. Use only the standard Android status bar as chrome; no browser chrome.
Components: ink-filled primary button, outlined secondary button, text button, grouped cards, segmented control with ink-selected segment, status chips with icon and text, list rows with chevrons.
Character Caco: white-tufted marmoset in bold hand-drawn black ink cartoon style: thick expressive outlines, varied line weight, filled ink areas, transparent negative space, no white fills, no gradients, no 3D. Use off-white ink on dark theme. Show Caco only where specified. Other icons: Material Symbols Rounded, 24dp, 2dp stroke.
Copy: all interface text in Brazilian Portuguese with correct accents; no lorem ipsum. Do not design Android system screens, the share sheet, or the folder picker. Do not add extra features or navigation.
```
