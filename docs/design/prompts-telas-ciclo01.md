# Prompts de telas — Retome (ciclo 01)

Prompts de ajuste e de novas telas para o ciclo 01 no Google Stitch, na **mesma sessão e projeto já existentes** do Retome. Esta entrega gera 5 imagens de referência no tema claro (`08`–`12`) em 3 envios, sem recriar as telas do zero:

- **Prompt 1 (ajuste):** edita a tela existente da Início padrão (`02`) e origina `08-inicio-lista-claro-360x800`.
- **Prompt 2 (ajuste):** edita a tela existente da Início bloqueada (`03`) e origina `10-inicio-bloqueado-claro-360x800`.
- **Prompt 3 (novas telas):** acrescenta `09-inicio-vazio-claro-360x800`, `11-passatempos-lista-claro-360x800` e `12-adicionar-passatempo-preenchido-claro-360x800` no mesmo projeto, seguindo o mesmo estilo.

A divisão em 3 envios está registrada em `docs/design/notas-ferramenta-ciclo01.md`: a edição é feita por tela selecionada no projeto e a geração de telas novas é um fluxo separado, com limite de até 5 telas por geração. O tema escuro não é gerado no Stitch: depois de gerar e exportar as telas claras em imagem e HTML, as versões escuras `...-escuro-360x800` são derivadas pela troca dos tokens de `docs/design/estilo-base-ciclo01.md` e da tinta do Caco, sem mudar layout nem componentes.

- **Antes do Prompt 1:** abra o projeto existente do Retome na mesma sessão, em modo **App**, tela Android retrato 360 × 800 dp, tema claro; mantenha a ficha `docs/design/referencias/ficha.png` e a ilustração do Caco já usada no Histórico vazio como referência. Não crie projeto novo e não recrie as telas que não mudam (`01`, `05`, `06`, `07`); a tela `04-inicio-editar-nome` fica obsoleta e não deve ser editada.
- **Nomes dos arquivos claros:** `NN-tela-estado-claro-360x800.png`; os arquivos finais escuros derivados usarão `escuro` no lugar de `claro`.
- **Marcas de apps:** nenhuma marca real deve aparecer. Onde a interface exibe o nome do app em tempo de execução, os prompts usam literalmente o placeholder **“Nome do app”**; o ícone de app é um placeholder genérico (quadrado arredondado com glifo abstrato). **“Meu livro”**, **“Meus exercícios”** e **“Meu livro.epub”** são apenas exemplos sintéticos.
- **Caco:** usar a ficha apenas como referência de grafismo (traço preto grosso, áreas preenchidas, espaços transparentes, sem preenchimento branco, gradiente, 3D, sombra ou moldura). As ilustrações geradas são placeholders.

## Prompt 1 — ajuste da Início padrão para lista de passatempos (1 tela)

Copie o bloco abaixo inteiro, incluindo o bloco de diretrizes gerais de `docs/design/estilo-base-ciclo01.md`. Selecione a tela existente da Início padrão (`02-inicio-padrao`) no projeto e use o modo de edição da tela, sem recriar o projeto.

```text
Retome Android app design system — Brazilian Portuguese (pt-BR), light theme for this cycle.
Product: a calm personal Android app for starting chosen pastimes, logging sessions to CSV and viewing history. Home lists configured pastimes; tapping a pastime card starts its session in at most two taps, with no confirmation. Editing or removing pastimes happens only in the separate "Passatempos" screen opened by the Home header text action "Editar"; pastime cards never contain edit/remove controls. Each pastime has a runtime app name (default title), optional custom activity name (title when set, app name secondary) and optional linked file. Never use real app brands/logos; use "Nome do app" for runtime app names and a neutral generic app icon (rounded square with an abstract glyph).
"Paper and ink": warm, calm, editorial, spacious. Light: bg #F5F2EB, surface #FFFDF9, surfaceMuted #ECE6DA, text #171717, muted #57524A, border #D8D1C4, outline #6B655B. Accents: blue-gray #4E7385 (links, selection, info), mustard #D5AD58 with tint #F6EACD/#5B430D (warning/pending), burnt red #B24B3C with tint #F7DDD8/#7A2C22 (errors/unavailable/destructive). Primary button #171717 bg, #FFFDF9 text; destructive #B24B3C bg, #FFFDF9 text. Minimal shadows; use borders.
Font: Plus Jakarta Sans 400-700; screen title 20sp bold, empty-state heading 20sp bold, item title 16sp semibold, body 15-16sp, secondary 13sp muted, labels 12-14sp; tabular numbers. Never truncate action or status labels with ellipsis.
Layout: Android portrait 360x800dp, single column, 20dp margins, 4dp grid, max content width 480dp. Cards radius 16dp + 1dp border; buttons/fields 12dp; dialogs 24dp; touch targets 48dp+; primary buttons 52dp. Standard Android status bar only; no bottom navigation.
Components: ink primary button, outlined secondary button, text button, grouped cards, status chips (icon + text), list rows with chevrons, text field with supporting text, centered modal dialog with scrim, blocking alert panel (surface card, 1.5dp semantic border, status chip, body, action).
Caco: white-tufted marmoset in bold hand-drawn black ink style: thick expressive outlines, varied line weight, filled ink areas, transparent negative space, no white fills/gradients/3D/shadows/frame. Show only where specified. Other icons: Material Symbols Rounded 24dp. App icons are runtime app icons; use a generic rounded square with an abstract glyph in mockups.
Copy: Brazilian Portuguese with accents. Light-theme screens only. Do not design Android system screens (file picker, permissions, notifications), share sheet or folder picker; do not add extra features or navigation. Keep existing Retome screens, tokens, typography and Caco unchanged unless specified.

Continue in the existing Retome project and session. Keep the existing light-theme tokens, typography, components and header. Edit the existing Home default screen (the one with the single hero card "PASSATEMPO", large "Nome do app" title, pencil icon, "Blocos de 15 min" chip and arrow) into the new Home list screen named 08-inicio-lista-claro-360x800. Light theme only.
- Keep the header's small Caco symbol + wordmark "Retome" at left; add the text action "Editar" at top right (48dp touch target, same text action style used elsewhere; no icon).
- Remove the single hero card and every element of it: no "PASSATEMPO" label, no 32sp title, no pencil icon, no "Toque para iniciar a sessão.", no "Blocos de 15 min" chip, no big arrow.
- Add a small uppercase section label "PASSATEMPOS" (12sp, bold, letter-spacing 0.06em, muted) and a vertical list of 3 pastime cards with 12dp gaps. Each card: surface #FFFDF9, radius 16dp, 1dp border #D8D1C4, padding 16dp, full width; the whole card is the tap target to start the session; no pencil, trash, menu or button inside the card.
- Card 1: generic app icon (40dp rounded square with abstract glyph) left; title "Meu livro" (16sp semibold); secondary line "Nome do app" (13sp, #57524A); ink arrow_forward 24dp at right.
- Card 2: generic app icon; title "Nome do app" (no secondary line); ink arrow_forward at right.
- Card 3: generic app icon; title "Meus exercícios"; secondary "Nome do app"; small danger status chip "Arquivo indisponível" with error icon (28dp pill, background #F7DDD8, text and icon #7A2C22, 13sp semibold) below the text; muted chevron_right at right instead of the start arrow.
- Keep the grouped card below unchanged: row "Histórico" (clock icon, subtitle "Sessões e totais", chevron) and row "Configurações" (sliders icon, subtitle "Blocos, CSV e permissões", chevron), separated by a divider.
- Keep #F5F2EB background, 20dp side margins, generous vertical spacing; no bottom navigation, no extra cards or features, light theme only.
```

## Prompt 2 — ajuste da Início bloqueada para lista com painel de aviso (1 tela)

Use na mesma sessão/projeto, depois de conferir o Prompt 1. Selecione a tela existente da Início bloqueada (`03-inicio-bloqueado`) e use o modo de edição.

```text
Continue in the same Retome project and session, following the design system and general guidelines already sent. Light theme only. Edit the existing Home blocked screen (single hero card with mustard border, "Acesso ao uso pendente" chip, "Conceder acesso" button and "Entender as permissões" link) into the new Home blocked screen with the pastime list, named 10-inicio-bloqueado-claro-360x800.
- Keep the header's small Caco symbol + wordmark "Retome" at left; add the enabled text action "Editar" at top right (48dp touch target, no icon).
- Replace the single hero card with a blocking alert panel at the top of the content: surface #FFFDF9 card, radius 16dp, 1.5dp mustard #D5AD58 border, padding 16-20dp. Inside: warning icon + status chip "Acesso ao uso pendente" (background #F6EACD, text/icon #5B430D, 28dp pill), body "Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo.", ink primary button "Conceder acesso" (52dp, full width), and text link "Entender as permissões" (#4E7385, 48dp target). Do not include a notification banner.
- Below the panel add the small uppercase label "PASSATEMPOS" and the same 3 pastime cards as in 08 ("Meu livro" / "Nome do app"; "Nome do app"; "Meus exercícios" / "Nome do app" with the danger chip "Arquivo indisponível"), same icons, radius, borders and padding. On this blocked screen remove arrow_forward and chevron_right from all cards; cards are visible but not tappable to start, and still have no edit/remove controls inside.
- Keep the grouped card "Histórico" and "Configurações" below unchanged. 20dp side margins, #F5F2EB background, no bottom navigation, no extra content, light theme only.
```

## Prompt 3 — novas telas: Início vazia, Passatempos e formulário (3 telas)

Use na mesma sessão/projeto, depois de conferir o Prompt 2.

```text
Continue in the same Retome project and session; follow the design system, tokens and general guidelines already sent and match the existing screens exactly. Light theme only. Generate 3 new light-theme screens, 360x800dp, same 20dp side margins, typography, spacing, components and no bottom navigation. Use "Nome do app" for runtime app names and the generic app icon; never real app brands.
1. 09-inicio-vazio-claro-360x800 — Home empty. Header: small Caco symbol + wordmark "Retome" only (no "Editar" action). No list and no "PASSATEMPOS" label. Centered Caco ink illustration (calm pose, same graphic placeholder style as the existing History empty illustration, transparent background, no frame); heading "Nenhum passatempo ainda" (20sp bold, max two lines); body "Adicione um passatempo para iniciar uma sessão em dois toques." (16sp, body/muted); centered ink primary button "Adicionar passatempo" (52dp). Below, the grouped card with rows "Histórico" (clock icon, subtitle "Sessões e totais", chevron) and "Configurações" (sliders icon, subtitle "Blocos, CSV e permissões", chevron). Spacious editorial layout.
2. 11-passatempos-lista-claro-360x800 — "Passatempos" management screen. Top app bar: back arrow, title "Passatempos" (20sp bold). No Caco. Scrollable vertical list of 3 management cards: (1) generic app icon, "Meu livro", secondary "Nome do app"; (2) generic app icon, "Nome do app"; (3) generic app icon, "Meus exercícios", secondary "Nome do app", danger status chip "Arquivo indisponível" (background #F7DDD8, text/icon #7A2C22, icon + text). Each card: surface #FFFDF9, radius 16dp, 1dp border #D8D1C4, padding 16dp; below the identity row, a right-aligned action row with text actions "Editar" (ink or #4E7385) and "Remover" (#B24B3C), 16sp semibold, each 48dp touch target, 8dp gap. The card itself is not a tap target. Fixed bottom primary ink button "Adicionar passatempo" (52dp, full width within 20dp margins) above the safe area; bottom padding on the list so cards are not obscured.
3. 12-adicionar-passatempo-preenchido-claro-360x800 — Add-pastime form, filled state. Top app bar: back arrow, title "Adicionar passatempo". No Caco. Vertical scroll content:
- Section label "Aplicativo" with small uppercase tag "OBRIGATÓRIO" at right; app selector card (surface, radius 12dp, 1dp border #D8D1C4, min 64dp) with generic app icon, text "Nome do app" (16sp semibold), chevron_right at right.
- Section label "Nome da atividade" with tag "OPCIONAL"; single-line text field with value "Meu livro" (52dp, radius 12dp, 1.5dp outline border, accent focus border); supporting line "Se ficar em branco, mostramos o nome do app." at left and counter "9/40" at right, 13sp muted.
- Section label "Arquivo vinculado" with tag "OPCIONAL"; selected-file card (surface, radius 12dp, 1dp border #D8D1C4, padding 16dp) with file icon, filename "Meu livro.epub" (16sp semibold), and text actions "Trocar" and "Desvincular" in #4E7385 (16sp semibold, 48dp targets, 8dp gap).
- Fixed bottom action bar above the safe area: outlined secondary button "Cancelar" and ink primary button "Salvar" side by side (52dp height, 12dp gap). No keyboard, no "Remover passatempo" button, no bottom navigation, light theme.
```

## Prompts de ajuste

Use individualmente na mesma sessão, quando necessário, sem repetir o bloco de diretrizes gerais.

1. **Sem marca real:** “Replace any real app brand name, icon or logo with the literal placeholder "Nome do app" and the neutral generic app icon (rounded square with an abstract glyph). Keep "Meu livro", "Meus exercícios" and "Meu livro.epub" as synthetic copy. Never show real brands.”
2. **Textos e acentos:** “Verify all copy is Brazilian Portuguese with accents and no truncated labels or ellipsis. Fit these exact labels: "Retome", "Editar", "PASSATEMPOS", "Meu livro", "Meus exercícios", "Nome do app", "Arquivo indisponível", "Histórico", "Configurações", "Passatempos", "Remover", "Adicionar passatempo", "Aplicativo", "OBRIGATÓRIO", "Nome da atividade", "OPCIONAL", "Se ficar em branco, mostramos o nome do app.", "Arquivo vinculado", "Trocar", "Desvincular", "Cancelar", "Salvar". Preserve the layout.”
3. **Caco somente onde cabe:** “On 09-inicio-vazio keep Caco as a black ink #171717 graphic placeholder matching the existing History empty illustration: thick expressive outlines, filled ink areas, transparent negative space, no white fill, gradient, 3D, shadow or frame. On 08 and 10 keep only the small Caco symbol in the header. Do not add Caco to 11 or 12.”
4. **Sem resquícios do cartão antigo:** “On 08 and 10 remove every remnant of the old single hero card: no pencil icon, no large 32sp title, no "Toque para iniciar a sessão.", no "Blocos de 15 min" chip, no edit/remove controls inside Home cards. On 08 the cards start sessions; on 10 the cards are blocked and not tappable. Keep "Editar" only as the header text action.”
5. **Gestão e formulário:** “On 11 keep only the explicit text actions "Editar" and "Remover" inside each Passatempos card, "Remover" in #B24B3C, and the fixed bottom "Adicionar passatempo" primary button; no Caco and no bottom navigation. On 12 keep the filled form state: app "Nome do app", name "Meu livro", file "Meu livro.epub" with "Trocar"/"Desvincular", supporting text "Se ficar em branco, mostramos o nome do app." and counter "9/40", bottom "Cancelar"/"Salvar". No keyboard, no remove button.”
6. **Escopo e tema:** “Keep light theme only. Do not add bottom navigation, extra screens, charts, extra cards, dark theme variants, real app brands or logos. Preserve 360x800dp portrait, single column, 20dp margins, existing Retome tokens and components, and keep the unchanged screens untouched.”
